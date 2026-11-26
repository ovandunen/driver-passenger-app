package ao.ridehailing.passenger.core.mqtt

class MessageDeduper(
    private val now: () -> Long = { System.currentTimeMillis() },
    private val windowMs: Long = 60_000,
) {
    private val seen = LinkedHashMap<String, Long>()

    fun firstTime(id: String): Boolean {
        if (id.isEmpty()) return false
        val time = now()
        val iterator = seen.entries.iterator()
        while (iterator.hasNext()) {
            if (time - iterator.next().value > windowMs) iterator.remove()
        }
        val previous = seen[id]
        if (previous != null && time - previous <= windowMs) return false
        seen[id] = time
        return true
    }
}
