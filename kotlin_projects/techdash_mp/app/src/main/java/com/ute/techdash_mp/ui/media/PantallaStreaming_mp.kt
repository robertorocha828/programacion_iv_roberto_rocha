package com.ute.techdash_mp.ui.media
import com.ute.techdash_mp.ui.mediapackage.ReproductorVideoUrl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaStreaming() {
    var modo by remember { mutableStateOf<ModoMedia>("video") }

    // Playlists de ejemplo
    val playlistAudio = remember {
        listOf(
            PistaAudio(
                id       = 1,
                titulo   = "Bienvenida a aspirantes",
                artista  = "Universidad UTE",
                urlAudio = "https://www.soundhelix.com/utes/mp3/SoundHelix-Song-1.mp3"
            ),
            PistaAudio(
                id       = 2,
                titulo   = "Guía de inscripción",
                artista  = "Universidad UTE",
                urlAudio = "https://www.soundhelix.com/utes/mp3/SoundHelix-Song-2.mp3"
            ),
            PistaAudio(
                id       = 3,
                titulo   = "Cómo prepararte para la entrevista",
                artista  = "Universidad UTE",
                urlAudio = "https://www.soundhelix.com/utes/mp3/SoundHelix-Song-3.mp3"
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Media institucional", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Selector de modo
            TabRow(selectedTabIndex = if (modo == "video") 0 else 1) {
                Tab(
                    selected = modo == "video",
                    onClick  = { modo = "video" },
                    text     = { Text("Video") },
                    icon     = { Icon(Icons.Default.VideoLibrary, null) }
                )
                Tab(
                    selected = modo == "audio",
                    onClick  = { modo = "audio" },
                    text     = { Text("Audio") },
                    icon     = { Icon(Icons.Default.LibraryMusic, null) }
                )
            }

            when (modo) {
                "video" -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Reproductor de video
                        ReproductorVideoUrl(
                            url      = MediaEjemplos.VIDEO_MP4,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                        )

                        Spacer(Modifier.height(16.dp))

                        // Información del video
                        Column(Modifier.padding(16.dp)) {
                            Text("Video de demostración · Admisiones 2026",
                                style      = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold)
                            Text("Video de prueba: película animada de código abierto · Blender Foundation",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AssistChip(onClick = {}, label = { Text("HD") })
                                AssistChip(onClick = {}, label = { Text("Open Source") })
                            }
                        }
                    }
                }

                "audio" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        ReproductorAudio(
                            playlist = playlistAudio,
                            modifier = TODO(),
                            seekToMediaItem = TODO(),
                        )
                    }
                }
            }
        }
    }
}

// Alias de tipo para el modo de media
private typealias ModoMedia = String