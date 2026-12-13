package com.ute.techdash_mp

import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.ute.techdash_mp.ui.permisos.PantallaConPermiso
import com.ute.techdash_mp.ui.permisos.PantallaPermisos
import com.ute.techdash_mp.ui.permisos.SolicitarPermisosMultiples
import com.ute.techdash_mp.ui.multimedia.PantallaCamara
import com.ute.techdash_mp.ui.multimedia.SelectorGaleria
import com.ute.techdash_mp.ui.multimedia.VisorImagen
import com.ute.techdash_mp.ui.multimedia.PantallaMultimedia
import com.ute.techdash_mp.ui.hardware.gps.PantallaGPS
import com.ute.techdash_mp.ui.hardware.sensores.PantallaSensores


import androidx.compose.ui.platform.LocalContext
import com.ute.techdash_mp.ui.hardware.red.BannerConectividad
import com.ute.techdash_mp.ui.hardware.red.ConectividadRepository
import androidx.compose.runtime.getValue


import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ute.techdash_mp.ui.theme.Techdash_mpTheme
import com.ute.techdash_mp.ui.hardware.DashboardHardware
import com.ute.techdash_mp.ui.hardware.PantallaMenu



import com.ute.techdash_mp.ui.TechDashNavGraph
import crearCanalesNotificacion


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        crearCanalesNotificacion(this)
        enableEdgeToEdge()
        setContent {
            Techdash_mpTheme {
                //PantallaConPermiso()
                //SolicitarPermisosMultiples()
                /*PantallaPermisos (
                    onTodosConcedidos = { /* en páginas siguientes aquí irá navController.navigate("dashboard") */ }
                )*/
                /*PantallaCamara(
                    onFotoTomada = { uri -> Log.d("TechDashMP", "Foto guardada: $uri") },
                    onCerrar     = {}
                )*/
                /*var uriActual by remember { mutableStateOf<Uri?>(null) }
                Column {
                    SelectorGaleria(onImagenSeleccionada = { uriActual = it })
                    uriActual?.let { VisorImagen(uri = it) }
                }*/
                //PantallaMultimedia()
                //PantallaGPS()
                //PantallaSensores()
                /*val context = LocalContext.current
                val repositorioRed = remember { ConectividadRepository(context) }
                Column {
                    BannerConectividad(repositorioRed)
                    PantallaSensores()    // sustituye por PantallaGPS() si prefieres
                }
                */
                /*val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "menu") {
                    composable("menu")      { PantallaMenu(navController) }
                    composable("gps")       { PantallaGPS() }
                    composable("sensores")  { PantallaSensores() }
                    composable("dashboard") { DashboardHardware() }
                }*/
                //TechDashNavGraph()
                val contexto = LocalContext.current
                val repositorioRed = remember { ConectividadRepository(contexto) }
                Column {
                    BannerConectividad(repositorioRed)
                    TechDashNavGraph()
                }
            }
        }
    }
}