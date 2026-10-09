import UserNotifications

/// Local notification for the next pet call while the app is closed (original rules, night included).
/// watchOS can't run background timers reliably, so we schedule one local notification when the app leaves the
/// foreground, at the next predicted call time, and refresh it each time the app is used.
enum AlertScheduler {
    private static let id = "digi.call"

    static func requestAuthorization() {
        UNUserNotificationCenter.current().requestAuthorization(options: [.alert, .sound]) { _, _ in }
    }

    /// nextMillis = epoch ms of the next call (0 = nothing coming). lines = what needs care, for the body text.
    static func schedule(nextMillis: Int64, lines: [String], enabled: Bool) {
        let center = UNUserNotificationCenter.current()
        center.removePendingNotificationRequests(withIdentifiers: [id])
        guard enabled, nextMillis > 0 else { return }
        let seconds = Double(nextMillis) / 1000 - Date().timeIntervalSince1970
        guard seconds > 1 else { return }

        let content = UNMutableNotificationContent()
        content.title = "Your Digimon calls"
        content.body = lines.isEmpty ? "Someone needs care." : lines.joined(separator: "\n")
        content.sound = .default

        let trigger = UNTimeIntervalNotificationTrigger(timeInterval: seconds, repeats: false)
        center.add(UNNotificationRequest(identifier: id, content: content, trigger: trigger))
    }

    static func cancel() {
        UNUserNotificationCenter.current().removePendingNotificationRequests(withIdentifiers: [id])
    }
}
