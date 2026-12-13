package com.ute.techdash_mp.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ute.techdash_mp.ui.ajustes.PantallaAjustes
import com.ute.techdash_mp.ui.hardware.DashboardHardware
import com.ute.techdash_mp.ui.hardware.gps.PantallaGPS
import com.ute.techdash_mp.ui.hardware.sensores.PantallaSensores
import com.ute.techdash_mp.ui.tareas.PantallaTareas
import com.ute.techdash_mp.ui.media.PantallaStreaming

@Composable
fun TechDashNavGraph() {
    val navController = rememberNavController()
    NavHost(navController, startDestination = "dashboard") {
        composable("dashboard") { PantallaDashboard(navController) }
        composable("gps")       { PantallaGPS() }
        composable("sensores")  { PantallaSensores() }
        composable("hardware")  { DashboardHardware() }
        composable("ajustes")   { PantallaAjustes() }
        composable("tareas")    { PantallaTareas() }    // ← nuevo (p19)
        composable("streaming") { PantallaStreaming() }
    }
}