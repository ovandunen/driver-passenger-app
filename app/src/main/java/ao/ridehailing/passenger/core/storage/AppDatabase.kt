package ao.ridehailing.passenger.core.storage

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase

@Entity(tableName = "chat")
data class ChatEntity(
    @PrimaryKey val id: String,
    val rideId: String,
    val sender: String,
    val text: String,
    val imageUrl: String?,
    val sentAt: Long,
    val purgeAfter: Long?,
)

@Entity(tableName = "ride_cache")
data class RideEntity(
    @PrimaryKey val id: String,
    val phase: String,
    val payload: String,
    val updatedAt: Long,
)

@Entity(tableName = "outbox")
data class OutboxEntity(
    @PrimaryKey val id: String,
    val kind: String,
    val rideId: String,
    val payload: String,
    val createdAt: Long,
)

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat WHERE rideId = :rideId ORDER BY sentAt")
    suspend fun list(rideId: String): List<ChatEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ChatEntity)

    @Query("DELETE FROM chat WHERE purgeAfter IS NOT NULL AND purgeAfter < :now")
    suspend fun purge(now: Long)
}

@Dao
interface RideDao {
    @Query("SELECT * FROM ride_cache WHERE id = :id")
    suspend fun get(id: String): RideEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(entity: RideEntity)
}

@Dao
interface OutboxDao {
    @Query("SELECT * FROM outbox WHERE rideId = :rideId")
    suspend fun list(rideId: String): List<OutboxEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: OutboxEntity)

    @Query("DELETE FROM outbox WHERE rideId = :rideId")
    suspend fun clear(rideId: String)
}

@Database(
    entities = [ChatEntity::class, RideEntity::class, OutboxEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao
    abstract fun rideDao(): RideDao
    abstract fun outboxDao(): OutboxDao
}
