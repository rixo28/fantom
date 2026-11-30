package com.fantom.app.data

object SeedData {

    fun friends(): List<Friend> = listOf(
        Friend(1, "Emma", "🌸", 0, 48.8566, 2.3522),
        Friend(2, "Lucas", "🎧", 1, 48.8738, 2.2950),
        Friend(3, "Inès", "🎬", 2, 48.8467, 2.3760),
        Friend(4, "Théo", "⚽", 3, 48.8846, 2.3384),
        Friend(5, "Jade", "🌵", 4, 48.8534, 2.3488),
        Friend(6, "Noah", "🎸", 5, 48.8330, 2.3255)
    )

    fun messages(now: Long): List<Message> {
        val day = 24 * 60 * 60 * 1000L
        return listOf(
            Message(friendId = 1, fromMe = false, type = MessageType.TEXT, text = "Salut ! On se voit ce soir ?", sentAt = now - 3_600_000, expiresAt = now + day),
            Message(friendId = 1, fromMe = true, type = MessageType.TEXT, text = "Oui carrément, à 20h ?", sentAt = now - 3_000_000, expiresAt = now + day),
            Message(friendId = 1, fromMe = false, type = MessageType.SNAP, sentAt = now - 2_400_000, expiresAt = now + day),
            Message(friendId = 2, fromMe = false, type = MessageType.TEXT, text = "Regarde le coucher de soleil 🌅", sentAt = now - 7_200_000, expiresAt = now + day),
            Message(friendId = 2, fromMe = false, type = MessageType.SNAP, sentAt = now - 7_000_000, expiresAt = now + day),
            Message(friendId = 3, fromMe = true, type = MessageType.TEXT, text = "Bien reçu !", sentAt = now - 26 * 3_600_000, expiresAt = now + day),
            Message(friendId = 4, fromMe = false, type = MessageType.TEXT, text = "Match samedi, tu viens ?", sentAt = now - 1_800_000, expiresAt = now + day),
            Message(friendId = 5, fromMe = false, type = MessageType.SNAP, sentAt = now - 5_400_000, expiresAt = now + day),
            Message(friendId = 6, fromMe = false, type = MessageType.TEXT, text = "Nouvelle guitare 🎸🔥", sentAt = now - 900_000, expiresAt = now + day)
        )
    }
}
