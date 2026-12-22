package ao.ridehailing.passenger

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import ao.ridehailing.passenger.core.mqtt.MqttEndpointStore
import ao.ridehailing.passenger.core.mqtt.MqttExtras
import ao.ridehailing.passenger.core.mqtt.MqttService
import ao.ridehailing.passenger.core.mqtt.PassengerOnline
import ao.ridehailing.passenger.feature.ride.RideSync
import ao.ridehailing.passenger.core.storage.RoomChatMirror
import ao.ridehailing.passenger.core.ui.theme.PassengerTheme
import ao.ridehailing.passenger.di.AppScope
import ao.ridehailing.passenger.navigation.PassengerRoot
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var mirror: RoomChatMirror
    @Inject lateinit var endpoints: MqttEndpointStore
    @Inject lateinit var online: PassengerOnline
    @Inject lateinit var rides: RideSync
    @Inject @AppScope lateinit var scope: CoroutineScope

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyBroker(intent)
        rides.ride.value
        scope.launch { mirror.purge(System.currentTimeMillis()) }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.POST_NOTIFICATIONS,
                ),
                1,
            )
        }
        ContextCompat.startForegroundService(this, Intent(this, MqttService::class.java))
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE),
            navigationBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE),
        )
        setContent {
            PassengerTheme {
                PassengerRoot()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (applyBroker(intent)) scope.launch { online.start(null) }
    }

    private fun applyBroker(intent: Intent?): Boolean {
        val endpoint = MqttExtras.from(intent) ?: return false
        endpoints.save(endpoint)
        return true
    }
}
