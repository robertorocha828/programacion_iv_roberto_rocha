package com.ute.techdash.ui.mediapackage

import android.content.ContentResolver
import android.net.Uri
import androidx.annotation.OptIn
import androidx.annotation.RawRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector
import androidx.media3.ui.compose.PlayerSurface
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW

// 📁 Nuevo archivo → ui/media/ReproductorVideoUrl.kt
@Composable
fun ReproductorVideoUrl(
    url:      String,
    modifier: Modifier = Modifier,
    titulo:   String = "Video en streaming",
) {
    val uri = remember(url) { url.toUri() }
    ReproductorVideoUrl(
        uri      = uri,
        modifier = modifier,
        titulo   = titulo,
    )
}

@Composable
fun ReproductorVideoUrl(
    @RawRes rawResId: Int,
    modifier: Modifier = Modifier,
    titulo:   String = "Video local",
) {
    val context = LocalContext.current
    val uri = remember(context, rawResId) {
        Uri.Builder()
            .scheme(ContentResolver.SCHEME_ANDROID_RESOURCE)
            .authority(context.packageName)
            .path(rawResId.toString())
            .build()
    }
    ReproductorVideoUrl(
        uri      = uri,
        modifier = modifier,
        titulo   = titulo,
    )
}

@OptIn(UnstableApi::class)
@Composable
fun ReproductorVideoUrl(
    uri:      Uri,
    modifier: Modifier = Modifier,
    titulo:   String = "Video",
) {
    val context        = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var usarDecoderSoftware by remember(uri) { mutableStateOf(false) }
    var mensajeError        by remember(uri) { mutableStateOf<String?>(null) }

    // El reproductor se recrea si cambia la URI o si se activa el fallback por software
    val reproductor = remember(uri, usarDecoderSoftware) {
        val renderersFactory = DefaultRenderersFactory(context).apply {
            setEnableDecoderFallback(true)
            if (usarDecoderSoftware) {
                setMediaCodecSelector { mimeType, requiresSecureDecoder, requiresTunnelingDecoder ->
                    MediaCodecSelector.DEFAULT
                        .getDecoderInfos(mimeType, requiresSecureDecoder, requiresTunnelingDecoder)
                        .sortedBy { if (it.softwareOnly) 0 else 1 }
                }
            }
        }
        ExoPlayer.Builder(context, renderersFactory).build().apply {
            val item = MediaItem.Builder()
                .setUri(uri)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(titulo)
                        .build()
                )
                .build()
            setMediaItem(item)
            prepare()
            playWhenReady = true
        }
    }

    // Pausar/reanudar con el ciclo de vida y liberar al salir o cambiar de fuente
    DisposableEffect(lifecycleOwner, reproductor) {
        val errorListener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                if (!usarDecoderSoftware) {
                    usarDecoderSoftware = true
                } else {
                    mensajeError = error.localizedMessage ?: "Error al reproducir el video"
                }
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> reproductor.play()
                Lifecycle.Event.ON_PAUSE  -> reproductor.pause()
                else -> {}
            }
        }
        reproductor.addListener(errorListener)
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            reproductor.removeListener(errorListener)
            lifecycleOwner.lifecycle.removeObserver(observer)
            reproductor.release()
        }
    }

    Box(modifier = modifier.background(Color.Black)) {
        key(reproductor) {
            PlayerSurface(
                player      = reproductor,
                surfaceType = SURFACE_TYPE_TEXTURE_VIEW,
                modifier    = Modifier.fillMaxSize()
            )
        }
        ControlesReproductor(reproductor = reproductor)
        mensajeError?.let { msg ->
            Text(
                text     = msg,
                color    = Color.White,
                style    = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(16.dp)
            )
        }
    }
}

@Composable
fun ControlesReproductor(reproductor: Player) {
    var reproduciendo by remember(reproductor) { mutableStateOf(reproductor.isPlaying) }
    var progreso      by remember(reproductor) { mutableFloatStateOf(0f) }
    var buffering     by remember(reproductor) { mutableStateOf(false) }
    var duracion      by remember(reproductor) { mutableLongStateOf(0L) }
    var silenciado    by remember(reproductor) { mutableStateOf(reproductor.volume == 0f) }
    var visible       by remember { mutableStateOf(true) }

    // Ocultar controles automáticamente tras 3 segundos de inactividad
    LaunchedEffect(visible) {
        if (visible) {
            kotlinx.coroutines.delay(3_000)
            visible = false
        }
    }

    // Actualizar estado del reproductor
    LaunchedEffect(reproductor) {
        while (true) {
            reproduciendo = reproductor.isPlaying
            buffering     = reproductor.playbackState == Player.STATE_BUFFERING
            duracion      = reproductor.duration.coerceAtLeast(0)
            progreso      = if (duracion > 0)
                reproductor.currentPosition.toFloat() / duracion else 0f
            kotlinx.coroutines.delay(500)
        }
    }

    // Listener para detectar eventos del reproductor
    DisposableEffect(reproductor) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                buffering = state == Player.STATE_BUFFERING
            }
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                reproduciendo = isPlaying
            }
        }
        reproductor.addListener(listener)
        onDispose { reproductor.removeListener(listener) }
    }

    // Capa de controles — tap para mostrar/ocultar
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable { visible = !visible }
    ) {
        // Spinner de buffering
        if (buffering) {
            CircularProgressIndicator(
                color    = Color.White,
                modifier = Modifier.align(Alignment.Center).size(48.dp)
            )
        }

        // Controles visibles
        AnimatedVisibility(
            visible = visible,
            enter   = fadeIn(),
            exit    = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                        )
                    )
                    .padding(16.dp)
            ) {
                // Barra de progreso interactiva
                Slider(
                    value         = progreso,
                    onValueChange = { valor ->
                        if (duracion > 0L) {
                            reproductor.seekTo((valor * duracion).toLong())
                        }
                    },
                    colors   = SliderDefaults.colors(
                        thumbColor       = Color.White,
                        activeTrackColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    // Tiempo
                    Text(
                        "${formatearTiempo(reproductor.currentPosition)} / ${formatearTiempo(duracion)}",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall
                    )

                    // Botones centrales
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(onClick = {
                            reproductor.seekTo(
                                (reproductor.currentPosition - 10_000).coerceAtLeast(0)
                            )
                        }) {
                            Icon(Icons.Default.Replay10, null,
                                tint = Color.White, modifier = Modifier.size(28.dp))
                        }

                        IconButton(
                            onClick  = {
                                if (reproductor.isPlaying) reproductor.pause()
                                else reproductor.play()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                        ) {
                            Icon(
                                if (reproduciendo) Icons.Default.Pause
                                else               Icons.Default.PlayArrow,
                                null,
                                tint     = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        IconButton(onClick = {
                            reproductor.seekTo(
                                (reproductor.currentPosition + 10_000)
                                    .coerceAtMost(duracion)
                            )
                        }) {
                            Icon(Icons.Default.Forward10, null,
                                tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                    }

                    // Silenciar
                    IconButton(onClick = {
                        silenciado = !silenciado
                        reproductor.volume = if (silenciado) 0f else 1f
                    }) {
                        Icon(
                            if (!silenciado) Icons.Default.VolumeUp
                            else Icons.Default.VolumeOff,
                            null, tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

fun formatearTiempo(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val seg  = (ms / 1000) % 60
    val min  = (ms / 1000) / 60
    val hora = min / 60
    return if (hora > 0) "%d:%02d:%02d".format(hora, min % 60, seg)
    else                 "%d:%02d".format(min, seg)
}