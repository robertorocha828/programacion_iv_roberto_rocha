// mp · Autor: Roberto Rocha · Admisiones UTE
// MainActivity_mp.kt — versión de la página 2: inyecta el repositorio para probar la conexión
package com.rocha.shopapp_mp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.rocha.shopapp_mp.domain.model.Category
import com.rocha.shopapp_mp.domain.repository.CategoryRepository
import com.rocha.shopapp_mp.theme.ShopAppTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var categoryRepository: CategoryRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShopAppTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    var categories by remember { mutableStateOf<List<Category>>(emptyList()) }
                    var status     by remember { mutableStateOf("Conectando...") }

                    LaunchedEffect(Unit) {
                        categoryRepository.getCategories()
                            .onSuccess {
                                categories = it
                                status     = "✅ ${it.size} áreas académicas del backend"
                            }
                            .onFailure {
                                status = "❌ ${it.message}"
                            }
                    }

                    VerificationScreen(
                        connectionStatus = status,
                        categories       = categories,
                    )
                }
            }
        }
    }
}