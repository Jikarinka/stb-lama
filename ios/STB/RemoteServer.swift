import Foundation
import Network

/// Server HTTP mini agar HP lain bisa jadi remote. Hanya aktif selama app terbuka.
final class RemoteServer {
    static let shared = RemoteServer()
    let pin = String(Int.random(in: 1000...9999))
    private var listener: NWListener?

    var info: String { "Remote web (HP lain):\nhttp://\(Self.localIP()):8080/?pin=\(pin)" }

    func start() {
        guard listener == nil, let l = try? NWListener(using: .tcp, on: 8080) else { return }
        l.newConnectionHandler = { [weak self] c in self?.serve(c) }
        l.start(queue: .global())
        listener = l
    }

    private func serve(_ c: NWConnection) {
        c.start(queue: .global())
        c.receive(minimumIncompleteLength: 1, maximumLength: 4096) { [weak self] data, _, _, _ in
            guard let self = self else { c.cancel(); return }
            let req = String(data: data ?? Data(), encoding: .utf8) ?? ""
            let target = req.split(separator: " ").dropFirst().first.map(String.init) ?? "/"
            let comps = URLComponents(string: "http://x" + target)
            let pinOk = comps?.queryItems?.first(where: { $0.name == "pin" })?.value == self.pin
            var status = "200 OK", type = "text/html; charset=utf-8", body = Self.page
            if !pinOk {
                status = "403 Forbidden"; type = "text/plain"; body = "PIN salah. Buka URL lengkap dari layar iPhone."
            } else if let path = comps?.path, path.hasPrefix("/k/") {
                AppState.shared.press(String(path.dropFirst(3)))
                type = "text/plain"; body = "ok"
            }
            let bytes = Data(body.utf8)
            var head = "HTTP/1.1 \(status)\r\nContent-Type: \(type)\r\nContent-Length: \(bytes.count)\r\nConnection: close\r\n\r\n"
            head.append("")
            c.send(content: Data(head.utf8) + bytes, completion: .contentProcessed { _ in c.cancel() })
        }
    }

    static func localIP() -> String {
        var addr = "?"
        var ifa: UnsafeMutablePointer<ifaddrs>?
        guard getifaddrs(&ifa) == 0, let first = ifa else { return addr }
        defer { freeifaddrs(ifa) }
        for p in sequence(first: first, next: { $0.pointee.ifa_next }) {
            let i = p.pointee
            guard i.ifa_addr.pointee.sa_family == UInt8(AF_INET), String(cString: i.ifa_name) == "en0" else { continue }
            var host = [CChar](repeating: 0, count: Int(NI_MAXHOST))
            getnameinfo(i.ifa_addr, socklen_t(i.ifa_addr.pointee.sa_len), &host, socklen_t(host.count), nil, 0, NI_NUMERICHOST)
            addr = String(cString: host)
        }
        return addr
    }

    static let page = """
    <!doctype html><meta name=viewport content="width=device-width,initial-scale=1"><title>STB Remote</title>
    <style>body{margin:0;background:#0b0f14;color:#fff;font-family:sans-serif;display:grid;place-items:center;min-height:100vh}
    .g{display:grid;grid-template-columns:repeat(3,92px);gap:12px}button{height:92px;border:0;border-radius:20px;background:#1a222c;color:#fff;font-size:22px}button:active{background:#2f6bff}</style>
    <div class=g><span></span><button onclick="k('up')">&#9650;</button><span></span>
    <button onclick="k('left')">&#9664;</button><button onclick="k('ok')">OK</button><button onclick="k('right')">&#9654;</button>
    <span></span><button onclick="k('down')">&#9660;</button><span></span>
    <button onclick="k('back')">Back</button><button onclick="k('home')">Home</button></div>
    <script>var p=new URLSearchParams(location.search).get('pin')||'';function k(x){fetch('/k/'+x+'?pin='+p);if(navigator.vibrate)navigator.vibrate(20)}</script>
    """
}
