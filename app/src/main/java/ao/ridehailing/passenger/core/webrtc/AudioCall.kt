package ao.ridehailing.passenger.core.webrtc

class AudioCall {
    fun trackKind(): String = org.webrtc.MediaStreamTrack.AUDIO_TRACK_KIND

    fun signalling(callId: String?): String = "wss://api.example.ao/v1/calls/${callId ?: "pending"}/signal"
}
