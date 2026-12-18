import SwiftUI

/// Layar iPhone = remote (D-pad, touchpad, tambah link).
struct RemoteView: View {
    @ObservedObject var s = AppState.shared
    @State private var url = ""

    var body: some View {
        VStack(spacing: 16) {
            Text(s.tvConnected ? "TV terhubung" : "Colok adaptor HDMI ke iPhone")
                .font(.headline)
            Text(RemoteServer.shared.info).font(.footnote).multilineTextAlignment(.center)

            VStack(spacing: 8) {
                key("▲", "up")
                HStack(spacing: 8) { key("◀", "left"); key("OK", "ok"); key("▶", "right") }
                key("▼", "down")
                HStack(spacing: 8) { key("Back", "back"); key("Home", "home") }
            }

            RoundedRectangle(cornerRadius: 20)
                .fill(Color.gray.opacity(0.2))
                .overlay(Text("Touchpad: geser / ketuk").foregroundColor(.secondary))
                .frame(height: 140)
                .gesture(DragGesture(minimumDistance: 24).onEnded { v in
                    let dx = v.translation.width, dy = v.translation.height
                    if abs(dx) > abs(dy) { s.press(dx > 0 ? "right" : "left") }
                    else { s.press(dy > 0 ? "down" : "up") }
                })
                .onTapGesture { s.press("ok") }

            HStack {
                TextField("https://... (web atau .mp4/.m3u8)", text: $url)
                    .textInputAutocapitalization(.never).autocorrectionDisabled()
                    .textFieldStyle(.roundedBorder)
                Button("Tambah") { s.addCustom(url); url = "" }
            }
            Spacer()
        }
        .padding()
    }

    private func key(_ label: String, _ k: String) -> some View {
        Button { s.press(k) } label: {
            Text(label).font(.title2).frame(width: 84, height: 60)
                .background(Color.gray.opacity(0.25)).clipShape(RoundedRectangle(cornerRadius: 14))
        }
    }
}
