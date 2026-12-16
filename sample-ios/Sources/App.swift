import SampleShared
import SwiftUI

@main
struct SquaresSampleApp: App {
    var body: some Scene {
        WindowGroup {
            Board().ignoresSafeArea()
        }
    }
}

private struct Board: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
