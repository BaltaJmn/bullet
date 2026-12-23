import GoogleMobileAds
import Shared
import UIKit
import UserMessagingPlatform

/// AdMob on iPhone: the consent form (UMP) and the banner. Who sees it and when is decided in Kotlin
/// (AdPolicy.kt). No App Tracking Transparency: ads run without the advertising identifier.
final class Ads: NSObject, AdsBridge, BannerViewDelegate {
    /// `-banner`: the strip without the week nor asking Google for the consent, to check the layout.
    static let forced: Bool = {
        #if DEBUG
        return ProcessInfo.processInfo.arguments.contains("-banner")
        #else
        return false
        #endif
    }()

    /// Debug, TestFlight and App Review get Google's test ad: tapping our own real ads is invalid traffic.
    /// TestFlight and App Review have no receipt on disk, or the sandbox one; the App Store always has it.
    private static let unit: String = {
        let test = "ca-app-pub-3940256099942544/2435281174"
        #if DEBUG
        return test
        #else
        guard let receipt = Bundle.main.appStoreReceiptURL, FileManager.default.fileExists(atPath: receipt.path),
              receipt.lastPathComponent != "sandboxReceipt" else { return test }
        return "ca-app-pub-1605179202100483/8184843123"
        #endif
    }()

    private var asked = false
    private var started = false

    func start() {
        guard !asked else { return }
        asked = true
        if Self.forced { return startAdMob() }
        ConsentInformation.shared.requestConsentInfoUpdate(with: RequestParameters()) { _ in
            DispatchQueue.main.async {
                // Also after a failed update (offline): the last answer may be enough.
                ConsentForm.loadAndPresentIfRequired(from: Self.top()) { _ in self.settle() }
            }
        }
    }

    /// After the form, or after the choice was changed in Ajustes: without leave to ask for ads, no banner.
    private func settle() {
        guard ConsentInformation.shared.canRequestAds else { return report(false) }
        started ? report(true) : startAdMob()
    }

    private func startAdMob() {
        started = true
        MobileAds.shared.requestConfiguration.maxAdContentRating = .general
        MobileAds.shared.start { _ in DispatchQueue.main.async { self.report(true) } }
    }

    private func report(_ canRequest: Bool) {
        IosAds.shared.settled(canRequest: canRequest,
                              privacyOptions: ConsentInformation.shared.privacyOptionsRequirementStatus == .required)
    }

    func banner() -> UIView {
        let banner = BannerView(adSize: AdSizeBanner)
        banner.adUnitID = Self.unit
        banner.rootViewController = Self.top()
        banner.delegate = self
        banner.load(Request())
        return banner
    }

    func bannerViewDidReceiveAd(_ bannerView: BannerView) { IosAds.shared.result(ok: true) }

    func bannerView(_ bannerView: BannerView, didFailToReceiveAdWithError error: Error) { IosAds.shared.result(ok: false) }

    func showPrivacyOptions() {
        guard let top = Self.top() else { return }
        ConsentForm.presentPrivacyOptionsForm(from: top) { _ in self.settle() }
    }

    private static func top() -> UIViewController? {
        let scenes = UIApplication.shared.connectedScenes.compactMap { $0 as? UIWindowScene }
        var top = (scenes.first { $0.activationState == .foregroundActive } ?? scenes.first)?.keyWindow?.rootViewController
        while let presented = top?.presentedViewController { top = presented }
        return top
    }
}
