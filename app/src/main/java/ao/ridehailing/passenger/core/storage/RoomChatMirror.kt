package ao.ridehailing.passenger.core.storage

import ao.ridehailing.passenger.core.data.ChatMirror
import ao.ridehailing.passenger.core.model.ChatLine
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomChatMirror @Inject constructor(
    private val dao: ChatDao,
) : ChatMirror {
    override suspend fun add(line: ChatLine) {
        dao.insert(
            ChatEntity(
                id = line.id,
                rideId = line.rideId,
                sender = line.sender,
                text = line.text,
                imageUrl = line.imageUrl,
                sentAt = line.sentAt,
                purgeAfter = null,
            ),
        )
    }

    suspend fun purge(now: Long) {
        dao.purge(now)
    }
}
