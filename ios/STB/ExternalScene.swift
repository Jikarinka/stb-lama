import SwiftUI
import UIKit

/// Dipanggil iOS saat layar HDMI dicolok: kita pasang UI TV di window baru.
final class ExternalSceneDelegate: NSObject, UIWindowSceneDelegate {
    var window: UIWindow?

    func scene(_ scene: UIScene, willConnectTo session: UISceneSession, options: UIScene.ConnectionOptions) {
        guard let ws = scene as? UIWindowScene else { return }
        let w = UIWindow(windowScene: ws)
        w.rootViewController = UIHostingController(rootView: TVRootView())
        w.isHidden = false
        window = w
        AppState.shared.tvConnected = true
    }

    func sceneDidDisconnect(_ scene: UIScene) {
        window = nil
        AppState.shared.tvConnected = false
    }
}
