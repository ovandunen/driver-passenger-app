package ao.ridehailing.passenger.core.network

object ApiErrorParser {
    fun message(body: String): String? = quoted(body, "message")

    fun code(body: String): String = quoted(body, "code").orEmpty()

    private fun quoted(body: String, key: String): String? {
        val token = "\"$key\""
        val start = body.indexOf(token)
        if (start < 0) return null
        val open = body.indexOf('"', start + token.length)
        if (open < 0) return null
        val close = body.indexOf('"', open + 1)
        if (close < 0) return null
        val text = body.substring(open + 1, close)
        return text.ifBlank { null }
    }
}
