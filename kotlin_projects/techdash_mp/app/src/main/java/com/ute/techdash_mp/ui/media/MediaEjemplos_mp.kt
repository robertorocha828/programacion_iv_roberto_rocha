package com.ute.techdash_mp.ui.media

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.PlayerSurface
import androidx.media3.ui.compose.SURFACE_TYPE_SURFACE_VIEW

// 📁 Puedes declarar esto al principio de ReproductorVideoUrl_mp.kt o en ui/media/MediaEjemplos_mp.kt
// URLs de ejemplo para pruebas (fuentes públicas y gratuitas)
object MediaEjemplos {
    // Video MP4 directo
    const val VIDEO_MP4   =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"

    // Video HLS (streaming adaptativo)
    const val VIDEO_HLS   =
        "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.iss/.m3u8"

    // Audio MP3 directo
    const val AUDIO_MP3   =
        "https://www.soundhelix.com/utes/mp3/SoundHelix-Song-1.mp3"

    // Radio online (stream continuo)
    const val RADIO_STREAM =
        "https://stream.live.vc.bbcmedia.co.uk/bbc_world_service"
}