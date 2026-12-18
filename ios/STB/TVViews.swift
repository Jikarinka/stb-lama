import SwiftUI
import AVKit
import WebKit

/// Tampilan yang muncul di TV (layar eksternal).
struct TVRootView: View {
    @ObservedObject var s = AppState.shared

    var body: some View {
        ZStack {
            Color(red: 0.04, green: 0.06, blue: 0.08).ignoresSafeArea()
            switch s.route {
            case .home: HomeView()
            case .web(let u): WebContainer(url: u).ignoresSafeArea()
            case .video: VideoPlayer(player: s.player).ignoresSafeArea()
            }
        }
    }
}

struct HomeView: View {
    @ObservedObject var s = AppState.shared

    var body: some View {
        VStack(alignment: .leading, spacing: 24) {
            HStack {
                Text("Beranda").font(.largeTitle.bold())
                Spacer()
                Text(Date(), style: .time).font(.largeTitle)
            }
            LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 16), count: s.columns), spacing: 16) {
                ForEach(Array(s.tiles.enumerated()), id: \.element.id) { i, t in
                    VStack(spacing: 10) {
                        Image(systemName: t.symbol).font(.system(size: 40))
                        Text(t.title).font(.callout).lineLimit(1)
                    }
                    .frame(maxWidth: .infinity, minHeight: 130)
                    .background(i == s.selection ? Color.blue : Color.white.opacity(0.1))
                    .clipShape(RoundedRectangle(cornerRadius: 16))
                    .scaleEffect(i == s.selection ? 1.08 : 1)
                    .animation(.easeOut(duration: 0.12), value: s.selection)
                }
            }
            Spacer()
        }
        .padding(48)
        .foregroundColor(.white)
    }
}

struct WebContainer: UIViewRepresentable {
    let url: URL

    func makeCoordinator() -> Coordinator { Coordinator() }

    func makeUIView(context: Context) -> WKWebView {
        let cfg = WKWebViewConfiguration()
        cfg.allowsInlineMediaPlayback = true
        cfg.mediaTypesRequiringUserActionForPlayback = []
        let w = WKWebView(frame: .zero, configuration: cfg)
        // UA smart TV agar YouTube memberi antarmuka TV. Bisa berubah sewaktu-waktu.
        w.customUserAgent = "Mozilla/5.0 (SMART-TV; Linux; Tizen 6.0) AppleWebKit/537.36 (KHTML, like Gecko) 76.0.3809.146/6.0 TV Safari/537.36"
        context.coordinator.web = w
        w.load(URLRequest(url: url))
        return w
    }

    func updateUIView(_ uiView: WKWebView, context: Context) {}

    final class Coordinator {
        weak var web: WKWebView?
        private var token: NSObjectProtocol?
        init() {
            token = NotificationCenter.default.addObserver(forName: .stbScroll, object: nil, queue: .main) { [weak self] n in
                if let dy = n.object as? Int {
                    self?.web?.evaluateJavaScript("window.scrollBy(0,\(dy))")
                }
            }
        }
        deinit { if let t = token { NotificationCenter.default.removeObserver(t) } }
    }
}
