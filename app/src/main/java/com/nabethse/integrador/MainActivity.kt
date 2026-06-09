package com.nabethse.integrador

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.google.firebase.messaging.FirebaseMessaging
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.nabethse.integrador.core.data.SecurityManager
import com.nabethse.integrador.features.home.presentation.HomeScreen
import com.nabethse.integrador.features.login.data.repository.LoginRepositoryImpl
import com.nabethse.integrador.features.login.domain.usecase.LoginUseCase
import com.nabethse.integrador.features.login.presentation.LoginScreen
import com.nabethse.integrador.features.login.presentation.LoginViewModel
import com.nabethse.integrador.ui.theme.IntegradorTheme

class MainActivity : ComponentActivity() {
    private lateinit var securityManager: SecurityManager
    private val inactivityHandler = Handler(Looper.getMainLooper())
    private val inactivityTimeout: Long = 15 * 1000 // 15 segundos

    private val logoutRunnable = Runnable {
        performLogout()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        securityManager = SecurityManager(this)

        // Obtener y mostrar el token de FCM en el Logcat para pruebas
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Log.d("FCM_TOKEN", "Tu token actual es: ${task.result}")
            }
        }

        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )



        val repository = LoginRepositoryImpl()
        val loginUseCase = LoginUseCase(repository)
        val viewModel = LoginViewModel(loginUseCase)

        enableEdgeToEdge()
        setContent {
            IntegradorTheme {
                val navController = rememberNavController()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "login",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("login") {
                            // Si ya hay éxito en el ViewModel, navegamos a Home
                            LaunchedEffect(viewModel.loginSuccess) {
                                if (viewModel.loginSuccess) {
                                    // Guardar token y tiempo en almacenamiento encriptado
                                    securityManager.saveToken("fake-jwt-token-123")
                                    securityManager.saveLastInteractionTime(System.currentTimeMillis())
                                    // Asignar información a los campos sensibles de forma automática
                                    securityManager.populateSensitiveData()
                                    
                                    navController.navigate("home") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                    resetInactivityTimer()
                                }
                            }

                            LoginScreen(
                                viewModel = viewModel
                            )
                        }
                        composable("home") {
                            HomeScreen(
                                username = viewModel.username,
                                securityManager = securityManager,
                                onLogout = { performLogout() }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        resetInactivityTimer()
    }

    private fun resetInactivityTimer() {
        inactivityHandler.removeCallbacks(logoutRunnable)
        inactivityHandler.postDelayed(logoutRunnable, inactivityTimeout)
        
        // Guardar la variable de tiempo en el almacén encriptado cada vez que interactúa
        securityManager.saveLastInteractionTime(System.currentTimeMillis())
    }

    private fun performLogout() {
        securityManager.clearData()
        // Reiniciar la actividad para volver al login de forma limpia
        finish()
        startActivity(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        inactivityHandler.removeCallbacks(logoutRunnable)
    }
}
