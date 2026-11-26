package ao.ridehailing.passenger.di

import android.content.Context
import androidx.room.Room
import ao.ridehailing.passenger.core.data.AuthRepository
import ao.ridehailing.passenger.core.data.ChatMirror
import ao.ridehailing.passenger.core.data.ChatRepository
import ao.ridehailing.passenger.core.data.Clock
import ao.ridehailing.passenger.core.data.DevFlags
import ao.ridehailing.passenger.core.data.HistoryRepository
import ao.ridehailing.passenger.core.data.HomeRepository
import ao.ridehailing.passenger.core.data.ImageCompressor
import ao.ridehailing.passenger.core.data.MockAuth
import ao.ridehailing.passenger.core.data.MockChat
import ao.ridehailing.passenger.core.data.MockHistory
import ao.ridehailing.passenger.core.data.MockHome
import ao.ridehailing.passenger.core.data.MockPay
import ao.ridehailing.passenger.core.data.MockProfile
import ao.ridehailing.passenger.core.data.MockPromo
import ao.ridehailing.passenger.core.data.MockRides
import ao.ridehailing.passenger.core.data.MockSafety
import ao.ridehailing.passenger.core.data.PayRepository
import ao.ridehailing.passenger.core.data.ProfileRepository
import ao.ridehailing.passenger.core.data.PromoRepository
import ao.ridehailing.passenger.core.data.RideRepository
import ao.ridehailing.passenger.core.data.SafetyRepository
import ao.ridehailing.passenger.core.data.WorkScheduler
import ao.ridehailing.passenger.core.payment.ByteShrinker
import ao.ridehailing.passenger.core.storage.AppDatabase
import ao.ridehailing.passenger.core.storage.ChatDao
import ao.ridehailing.passenger.core.storage.EncryptedTokenStore
import ao.ridehailing.passenger.core.storage.RoomChatMirror
import ao.ridehailing.passenger.core.storage.TokenStore
import ao.ridehailing.passenger.core.mqtt.MqttPaymentNotice
import ao.ridehailing.passenger.core.mqtt.MqttRideHail
import ao.ridehailing.passenger.core.mqtt.PaymentNotice
import ao.ridehailing.passenger.core.mqtt.RideHail
import ao.ridehailing.passenger.core.work.AndroidWorkScheduler
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object StorageModule {
    @Provides
    @Singleton
    fun tokens(@ApplicationContext context: Context): TokenStore = EncryptedTokenStore(context)

    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        "passenger.db",
    ).fallbackToDestructiveMigration().build()

    @Provides
    fun chatDao(database: AppDatabase): ChatDao = database.chatDao()

    @Provides
    @Singleton
    fun clock(): Clock = Clock { System.currentTimeMillis() }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun auth(impl: MockAuth): AuthRepository
    @Binds @Singleton abstract fun home(impl: MockHome): HomeRepository
    @Binds @Singleton abstract fun rides(impl: MockRides): RideRepository
    @Binds @Singleton abstract fun pay(impl: MockPay): PayRepository
    @Binds @Singleton abstract fun chat(impl: MockChat): ChatRepository
    @Binds @Singleton abstract fun profile(impl: MockProfile): ProfileRepository
    @Binds @Singleton abstract fun history(impl: MockHistory): HistoryRepository
    @Binds @Singleton abstract fun promo(impl: MockPromo): PromoRepository
}

@Module
@InstallIn(SingletonComponent::class)
abstract class AdapterModule {
    @Binds @Singleton abstract fun safety(impl: MockSafety): SafetyRepository
    @Binds @Singleton abstract fun flags(impl: ao.ridehailing.passenger.core.data.BuildDevFlags): DevFlags
    @Binds @Singleton abstract fun images(impl: ByteShrinker): ImageCompressor
    @Binds @Singleton abstract fun mirror(impl: RoomChatMirror): ChatMirror
    @Binds @Singleton abstract fun work(impl: AndroidWorkScheduler): WorkScheduler
    @Binds @Singleton abstract fun hail(impl: MqttRideHail): RideHail
    @Binds @Singleton abstract fun payments(impl: MqttPaymentNotice): PaymentNotice
}
