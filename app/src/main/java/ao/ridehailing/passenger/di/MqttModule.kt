package ao.ridehailing.passenger.di

import ao.ridehailing.passenger.BuildConfig
import ao.ridehailing.passenger.core.mqtt.HiveMqttGateway
import ao.ridehailing.passenger.core.mqtt.MqttConnectionManager
import ao.ridehailing.passenger.core.mqtt.MqttEndpointStore
import ao.ridehailing.passenger.core.mqtt.MqttGateway
import ao.ridehailing.passenger.core.mqtt.MqttMessageBus
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MqttModule {
    @Provides
    @Singleton
    fun gateway(): MqttGateway = HiveMqttGateway()

    @Provides
    @Singleton
    fun bus(): MqttMessageBus = MqttMessageBus()

    @Provides
    @Singleton
    @AppScope
    fun appScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Provides
    @Singleton
    fun manager(
        gateway: MqttGateway,
        bus: MqttMessageBus,
        @AppScope scope: CoroutineScope,
        endpoints: MqttEndpointStore,
        tokens: ao.ridehailing.passenger.core.storage.TokenStore,
    ): MqttConnectionManager = MqttConnectionManager(
        gateway,
        bus,
        scope,
        brokerHost = {
            endpoints.current()?.host ?: ao.ridehailing.passenger.core.mqtt.MqttUrl.host(BuildConfig.MQTT_URL)
        },
        brokerPort = {
            endpoints.current()?.port ?: runCatching {
                ao.ridehailing.passenger.core.mqtt.MqttUrl.port(BuildConfig.MQTT_URL)
            }.getOrDefault(0)
        },
        tls = { ao.ridehailing.passenger.core.mqtt.MqttUrl.tls(BuildConfig.MQTT_URL) && endpoints.current() == null },
        username = {
            BuildConfig.MQTT_USERNAME.ifBlank { tokens.passengerId().orEmpty() }
        },
        password = {
            BuildConfig.MQTT_PASSWORD.ifBlank { tokens.token().orEmpty() }
        },
        certPin = BuildConfig.MQTT_CERT_PIN,
    )
}
