package com.nabethse.integrador

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.nabethse.integrador.features.login.data.repository.LoginRepositoryImpl
import com.nabethse.integrador.features.login.domain.usecase.LoginUseCase
import com.nabethse.integrador.features.login.presentation.LoginScreen
import com.nabethse.integrador.features.login.presentation.LoginViewModel
import com.nabethse.integrador.ui.theme.IntegradorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Bloquear capturas de pantalla y grabaciones para seguridad
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        // Inicialización manual de dependencias (Clean Architecture)
        val repository = LoginRepositoryImpl()
        val loginUseCase = LoginUseCase(repository)
        val viewModel = LoginViewModel(loginUseCase)

        enableEdgeToEdge()
        setContent {
            IntegradorTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    LoginScreen(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
