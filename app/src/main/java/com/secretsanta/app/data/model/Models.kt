package com.secretsanta.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val id: String = "",
    @SerialName("first_name") val firstName: String = "",
    @SerialName("last_name") val lastName: String = "",
    @SerialName("avatar_url") val avatarUrl: String = "",
    val interests: List<String> = emptyList(),
    val dislikes: List<String> = emptyList(),
    @SerialName("shirt_size") val shirtSize: String = "",
    val wishlist: String = ""
) {
    val fullName: String
        get() = listOf(firstName, lastName).filter { it.isNotBlank() }.joinToString(" ").ifBlank { "Friend" }
}

@Serializable
data class SantaGroup(
    val id: String = "",
    val name: String = "",
    @SerialName("invite_code") val inviteCode: String = "",
    val budget: String = "",
    @SerialName("exchange_date") val exchangeDate: String = "",
    @SerialName("created_by") val createdBy: String = "",
    @SerialName("is_drawn") val isDrawn: Boolean = false
)

@Serializable
data class GroupMember(
    @SerialName("group_id") val groupId: String,
    @SerialName("user_id") val userId: String
)

@Serializable
data class Exclusion(
    val id: String = "",
    @SerialName("group_id") val groupId: String,
    @SerialName("user_a") val userA: String,
    @SerialName("user_b") val userB: String
)

@Serializable
data class Assignment(
    @SerialName("group_id") val groupId: String,
    @SerialName("giver_id") val giverId: String,
    @SerialName("receiver_id") val receiverId: String,
    @SerialName("gift_status") val giftStatus: String = "Brainstorming"
)

@Serializable
data class ChatMessage(
    val id: String = "",
    @SerialName("channel_type") val channelType: String = "group",
    @SerialName("group_id") val groupId: String? = null,
    @SerialName("sender_id") val senderId: String = "",
    @SerialName("recipient_id") val recipientId: String? = null,
    @SerialName("is_from_santa") val isFromSanta: Boolean = false,
    val body: String = "",
    @SerialName("created_at") val createdAt: String = ""
)

@Serializable
data class CustomSticker(
    val id: String = "",
    @SerialName("group_id") val groupId: String? = null,
    @SerialName("created_by") val createdBy: String = "",
    @SerialName("image_url") val imageUrl: String = "",
    @SerialName("created_at") val createdAt: String = ""
)

data class QuestionnaireCategory(
    val title: String,
    val options: List<String>
)

/**
 * Pre-made propositions so friends can tap what they like without writing paragraphs.
 */
object QuestionnaireCatalog {
    val interestCategories = listOf(
        QuestionnaireCategory(
            title = "Drinks & Snacks",
            options = listOf(
                "Coffee", "Tea / Matcha", "Dark Chocolate", "Milk Chocolate",
                "Sweets & Candy", "Savory Snacks", "Craft Soda / Juice"
            )
        ),
        QuestionnaireCategory(
            title = "Hobbies & Free Time",
            options = listOf(
                "Video Games", "Books & Manga", "Anime", "Movies & Series",
                "Music & Vinyl", "Photography", "Cooking & Baking",
                "Gym / Running", "Art & DIY", "Travel", "Pets & Animals"
            )
        ),
        QuestionnaireCategory(
            title = "Style & Cozy",
            options = listOf(
                "Warm Socks / Hoodies", "Jewelry / Accessories", "Perfume / Skincare",
                "Candles & Room Decor", "Plants", "Tech & Gadgets",
                "Desk Setup", "Board Games", "Stationery & Notebooks"
            )
        ),
        QuestionnaireCategory(
            title = "Favorite Colors",
            options = listOf("Black / Neutral", "Warm / Earthy", "Pastel", "Bright / Colorful", "Red / Burgundy")
        ),
        QuestionnaireCategory(
            title = "Gift Vibe",
            options = listOf("Practical & Useful", "Funny / Meme", "Cozy & Relaxing", "Handmade", "Experience / Ticket", "Surprise Me!")
        )
    )

    val dislikeOptions = listOf(
        "Nuts", "Dairy / Lactose", "Alcohol", "Strong Perfume", "Spicy Food", "Clothes (sizing)", "Clutter / Knick-knacks"
    )

    val shirtSizes = listOf("XS", "S", "M", "L", "XL", "XXL", "Skip")

    val giftStatuses = listOf("Brainstorming", "Bought", "Wrapped", "Ready")

    private val ideaMap = mapOf(
        "Coffee" to listOf("Specialty coffee beans", "Insulated travel mug", "Milk frother or pour-over dripper"),
        "Tea / Matcha" to listOf("Loose-leaf tea sampler", "Matcha whisk set", "Double-wall glass mug"),
        "Dark Chocolate" to listOf("70%+ single-origin chocolate bars", "Dark chocolate sea-salt truffles"),
        "Milk Chocolate" to listOf("Artisan milk chocolate box", "Hot cocoa bomb set"),
        "Sweets & Candy" to listOf("Imported candy variety pack", "Gourmet gummy or caramel box"),
        "Savory Snacks" to listOf("Gourmet nuts/jerky/chips box", "Truffle or hot sauce trio", "Cheese & cracker kit"),
        "Craft Soda / Juice" to listOf("Craft soda tasting pack", "Reusable glass bottle", "Mocktail syrup set"),
        "Video Games" to listOf("Steam/PSN/Nintendo gift card", "Desk mat or controller stand", "Cozy gaming socks"),
        "Books & Manga" to listOf("Bestseller paperback or manga vol.", "Clip-on reading light", "Canvas tote bag + bookmark"),
        "Anime" to listOf("Anime manga volume or art book", "Minimalist keychain / acrylic stand", "Themed ramen bowl"),
        "Movies & Series" to listOf("Cinema gift voucher", "Gourmet popcorn & seasoning kit", "Cozy movie-night blanket"),
        "Music & Vinyl" to listOf("Band merch or vinyl record", "Headphone stand", "Portable mini Bluetooth speaker"),
        "Photography" to listOf("Disposable film camera", "Mini tripod / phone lens", "Photo album or instant film pack"),
        "Cooking & Baking" to listOf("Quality olive oil or spice set", "Silicone baking mat / apron", "Digital kitchen thermometer"),
        "Gym / Running" to listOf("Insulated gym bottle", "Resistance bands set", "Microfiber sports towel"),
        "Art & DIY" to listOf("Sketchbook & fineliner pens", "Paint-by-numbers / LEGO mini set", "Air-dry clay starter kit"),
        "Travel" to listOf("Packing cubes set", "Passport cover / luggage tag", "Portable neck pillow"),
        "Pets & Animals" to listOf("Cute pet-themed mug or socks", "Treats/toy for their pet", "Custom pet photo magnet"),
        "Warm Socks / Hoodies" to listOf("Merino or fleece cozy socks", "Oversized blanket hoodie", "Soft knit beanie"),
        "Jewelry / Accessories" to listOf("Minimalist bracelet or ring", "Leather cardholder", "Sunglasses or watch tray"),
        "Perfume / Skincare" to listOf("Hand cream & lip balm gift set", "Sheet mask bundle", "Travel perfume atomizer"),
        "Candles & Room Decor" to listOf("Soy scented candle", "Warm LED desk/fairy lamp", "Minimalist ceramic planter"),
        "Plants" to listOf("Easy-care succulent in ceramic pot", "Herb growing kit", "Glass propagation vase"),
        "Tech & Gadgets" to listOf("Magnetic power bank", "Braided USB-C cable organizer", "Smart tracker tag"),
        "Desk Setup" to listOf("Minimalist desk mat", "Monitor light bar or mug warmer", "Cable management tray"),
        "Board Games" to listOf("Compact card game (Codenames, Uno Flip)", "Travel chess / dice tray", "Party trivia game"),
        "Stationery & Notebooks" to listOf("Dotted hardcover journal", "Smooth gel pen pack", "Desk calendar or sticky note set"),
        "Practical & Useful" to listOf("Everyday multi-tool / keychain light", "Quality umbrella", "Phone stand for desk"),
        "Funny / Meme" to listOf("Custom printed mug", "Ridiculous socks", "Mini desktop novelty item"),
        "Cozy & Relaxing" to listOf("Weighted eye mask", "Bath salts / shower steamers", "Plush throw blanket"),
        "Handmade" to listOf("Homemade cookies in a jar", "Framed photo + handwritten card", "Custom playlist + small treat"),
        "Experience / Ticket" to listOf("Cinema / coffee shop voucher", "Escape room or bowling pass", "Museum or concert contribution"),
        "Surprise Me!" to listOf("Mystery snack box", "Blind-box collectible", "Curated self-care mini bundle")
    )

    fun suggestGiftIdeas(interests: List<String>): List<String> {
        if (interests.isEmpty()) {
            return listOf(
                "Ask them an anonymous question in Chat!",
                "Cozy throw blanket or insulated mug",
                "Snack & hot chocolate gift box"
            )
        }
        return interests
            .flatMap { ideaMap[it].orEmpty() }
            .distinct()
            .take(6)
    }
}
