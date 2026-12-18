package id.gama.stb

import java.net.ServerSocket
import java.net.Socket
import kotlin.concurrent.thread

/** Server HTTP mini (tanpa library) untuk remote lewat browser HP lain. */
class RemoteServer(private val port: Int = 8080) {
    private var server: ServerSocket? = null

    fun start() {
        thread(isDaemon = true) {
            val ss = try { ServerSocket(port) } catch (e: Exception) { return@thread }
            server = ss
            while (!ss.isClosed) {
                val s = try { ss.accept() } catch (e: Exception) { break }
                thread(isDaemon = true) { handle(s) }
            }
        }
    }

    fun stop() { try { server?.close() } catch (_: Exception) {} }

    private fun handle(s: Socket) {
        s.use {
            val line = it.getInputStream().bufferedReader().readLine() ?: return
            val target = line.split(" ").getOrNull(1) ?: "/"
            val path = target.substringBefore("?")
            val query = target.substringAfter("?", "")
            val pinOk = query.split("&").any { q -> q == "pin=" + KeyBus.pin }

            val status: String
            val type: String
            val body: String
            if (!pinOk) {
                status = "403 Forbidden"; type = "text/plain"; body = "PIN salah. Buka URL lengkap dari layar HP."
            } else if (path.startsWith("/k/")) {
                KeyBus.send(path.removePrefix("/k/"))
                status = "200 OK"; type = "text/plain"; body = "ok"
            } else {
                status = "200 OK"; type = "text/html; charset=utf-8"; body = PAGE
            }
            val bytes = body.toByteArray()
            val out = it.getOutputStream()
            out.write("HTTP/1.1 $status\r\nContent-Type: $type\r\nContent-Length: ${bytes.size}\r\nConnection: close\r\n\r\n".toByteArray())
            out.write(bytes)
            out.flush()
        }
    }

    companion object {
        private const val PAGE = """<!doctype html><meta name=viewport content="width=device-width,initial-scale=1"><title>STB Remote</title>
<style>body{margin:0;background:#0b0f14;color:#fff;font-family:sans-serif;display:grid;place-items:center;min-height:100vh}
.g{display:grid;grid-template-columns:repeat(3,92px);gap:12px}button{height:92px;border:0;border-radius:20px;background:#1a222c;color:#fff;font-size:22px}button:active{background:#2f6bff}</style>
<div class=g><span></span><button onclick="k('up')">&#9650;</button><span></span>
<button onclick="k('left')">&#9664;</button><button onclick="k('ok')">OK</button><button onclick="k('right')">&#9654;</button>
<span></span><button onclick="k('down')">&#9660;</button><span></span>
<button onclick="k('back')">Back</button><button onclick="k('home')">Home</button></div>
<script>var p=new URLSearchParams(location.search).get('pin')||'';function k(x){fetch('/k/'+x+'?pin='+p);if(navigator.vibrate)navigator.vibrate(20)}</script>"""
    }
}
