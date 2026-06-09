package com.nabethse.integrador.core.messaging

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.nabethse.integrador.core.data.SecurityManager

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        // Verificamos si la notificación trae datos
        remoteMessage.data.let { data ->
            val action = data["action"]
            if (action == "remote_wipe") {
                Log.d("FCM", "Comando de eliminación remota recibido")
                val securityManager = SecurityManager(applicationContext)
                securityManager.clearSensitiveData()
                // Opcional: Podrías disparar un broadcast o evento para cerrar sesión si es necesario
            }
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM", "Nuevo token: $token")
        // Aquí se enviaría el token al servidor para poder enviar notificaciones específicas a este usuario
    }
}
