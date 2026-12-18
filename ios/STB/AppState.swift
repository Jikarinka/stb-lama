import SwiftUI
import AVKit

enum Route: Equatable {
    case home
    case web(URL)
    case video(URL)
}

struct Tile: Identifiable {
    let id = UUID()
    let title: String
    let symbol: String
    let route: Route
}

/// Status bersama antara layar HP (remote) dan layar TV.
final class AppState: ObservableObject {
    static let shared = AppState()

    @Published var tvConnected = false
    @Published var selection = 0
    @Published var tiles: [Tile] = [
        Tile(title: "YouTube", symbol: "play.rectangle.fill", route: .web(URL(string: "https://www.youtube.com/tv")!)),
        Tile(title: "Twitch", symbol: "gamecontroller.fill", route: .web(URL(string: "https://www.twitch.tv")!)),
        Tile(title: "Google", symbol: "globe", route: .web(URL(string: "https://www.google.com")!)),
    ]
    @Published var route: Route = .home {
        didSet {
            if case .video(let u) = route {
                player.replaceCurrentItem(with: AVPlayerItem(url: u))
                player.play()
            } else {
                player.pause()
            }
        }
    }

    let player = AVPlayer()
    let columns = 5

    func press(_ key: String) {
        DispatchQueue.main.async { self.handle(key) }
    }

    private func handle(_ key: String) {
        switch route {
        case .home:
            let last = tiles.count - 1
            guard last >= 0 else { return }
            switch key {
            case "left": selection = max(0, selection - 1)
            case "right": selection = min(last, selection + 1)
            case "up": selection = max(0, selection - columns)
            case "down": selection = min(last, selection + columns)
            case "ok": route = tiles[selection].route
            default: break
            }
        case .web:
            switch key {
            case "back", "home": route = .home
            case "up": NotificationCenter.default.post(name: .stbScroll, object: -300)
            case "down": NotificationCenter.default.post(name: .stbScroll, object: 300)
            default: break
            }
        case .video:
            switch key {
            case "back", "home": route = .home
            case "ok": player.timeControlStatus == .paused ? player.play() : player.pause()
            case "left": seek(-10)
            case "right": seek(10)
            default: break
            }
        }
    }

    private func seek(_ s: Double) {
        let t = player.currentTime().seconds + s
        player.seek(to: CMTime(seconds: max(0, t), preferredTimescale: 600))
    }

    func addCustom(_ text: String) {
        guard let u = URL(string: text), ["http", "https"].contains(u.scheme) else { return }
        let isVideo = ["mp4", "m3u8", "mov", "m4v"].contains(u.pathExtension.lowercased())
        tiles.append(Tile(title: u.host ?? text,
                          symbol: isVideo ? "film.fill" : "link",
                          route: isVideo ? .video(u) : .web(u)))
    }
}

extension Notification.Name {
    static let stbScroll = Notification.Name("stb.scroll")
}
