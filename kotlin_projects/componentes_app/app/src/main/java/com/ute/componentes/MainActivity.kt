// MainActivity.kt
package com.ute.componentes


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.ute.componentes.ui.components.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                // ◀ CAMBIA AQUÍ para probar cada paso:
                //EjercicioBasicoTextField()
                //Paso01_TextFieldMpScreen()
                //EjercicioTrapecio()
                //EjercicioDescuento()
                //EjercicioBasicoTextFieldConteo()
                //EjercicioBasicoTextFieldConteoConBoton()
                // Paso01_TextFieldScreen()
                //Paso02_CardScreen()
                //Paso02_CardMpScreen()
                //EjercicioBasicoLazyColumn()
                //Paso03_LazyColumnScreen()
                //Paso03_LazyColumnMpScreen()
                //EjercicioBasicoScaffold()
                //Paso04_ScaffoldScreen()
                //Paso04_ScaffoldMpScreen()
                //Paso05_NavBarMpScreen()
                //Paso05_NavBarScreen()
                //Paso06_DialogosScreen()   // ← paso activo
                //Paso06_DialogosMpScreen()
                //EjercicioTrapecioMp()
                //EjercicioBasicoTextFieldConteoMp()
                //EjercicioBasicoTextFieldMp()
                //EjercicioBasicoScaffoldMp()
                //EjercicioBasicoLazyColumnMp()
                EjercicioBasicoTextFieldConteoConBotonMp()
            }
        }
    }
}