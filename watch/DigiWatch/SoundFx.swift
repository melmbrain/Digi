import AVFoundation

/// Plays the shared Chiptune cues as square-wave beeps (90s buzzer feel), built from flat [hz, ms, hz, ms, …] data.
final class SoundFx {
    private let engine = AVAudioEngine()
    private let player = AVAudioPlayerNode()
    private let sampleRate = 22_050.0
    private let format: AVAudioFormat
    private var started = false

    init() {
        format = AVAudioFormat(standardFormatWithSampleRate: sampleRate, channels: 1)!
        engine.attach(player)
        engine.connect(player, to: engine.mainMixerNode, format: format)
    }

    /// tone = flat [hz, ms, hz, ms, …]; hz 0 is a rest.
    func play(_ tone: [Int]) {
        guard tone.count >= 2 else { return }
        guard let buffer = render(tone) else { return }
        do {
            try AVAudioSession.sharedInstance().setCategory(.playback, mode: .default, options: [.mixWithOthers])
            try AVAudioSession.sharedInstance().setActive(true)
            if !started { try engine.start(); started = true }
            player.stop()
            player.scheduleBuffer(buffer, at: nil, options: .interrupts)
            player.play()
        } catch {
            // Audio is optional; ignore failures (e.g. session busy)
        }
    }

    private func render(_ tone: [Int]) -> AVAudioPCMBuffer? {
        var totalFrames = 0
        var i = 0
        while i + 1 < tone.count { totalFrames += tone[i + 1] * Int(sampleRate) / 1000; i += 2 }
        guard totalFrames > 0, let buffer = AVAudioPCMBuffer(pcmFormat: format, frameCapacity: AVAudioFrameCount(totalFrames)) else { return nil }
        buffer.frameLength = AVAudioFrameCount(totalFrames)
        let out = buffer.floatChannelData![0]
        let fade = 40
        var f = 0
        i = 0
        while i + 1 < tone.count {
            let hz = tone[i], ms = tone[i + 1]
            let count = ms * Int(sampleRate) / 1000
            for k in 0..<count where f < totalFrames {
                let edge = Float(min(k, count - k, fade)) / Float(fade)
                if hz == 0 {
                    out[f] = 0
                } else {
                    let phase = Double(k) * Double(hz) / sampleRate
                    out[f] = (phase.truncatingRemainder(dividingBy: 1.0) < 0.5 ? 0.22 : -0.22) * edge
                }
                f += 1
            }
            i += 2
        }
        return buffer
    }
}
