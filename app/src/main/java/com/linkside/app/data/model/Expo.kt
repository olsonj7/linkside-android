package com.linkside.app.data.model

data class ExpoStatus(
    val joined: Boolean = false,
    val qualified: Boolean = false,
    val inviteCount: Int = 0,
    val spinToken: String? = null,
    val spinUsed: Boolean? = null,
)

data class ExpoJoinRequest(
    val eventId: String,
)

data class ExpoJoinResponse(
    val ok: Boolean = true,
    val joined: Boolean? = null,
    val qualified: Boolean = false,
    val inviteCount: Int = 0,
    val spinToken: String? = null,
    val spinUsed: Boolean? = null,
    val error: String? = null,
) {
    fun toStatus(): ExpoStatus = ExpoStatus(
        joined = joined ?: true,
        qualified = qualified,
        inviteCount = inviteCount,
        spinToken = spinToken,
        spinUsed = spinUsed,
    )
}

data class ExpoStatusResponse(
    val ok: Boolean = true,
    val joined: Boolean = false,
    val qualified: Boolean = false,
    val inviteCount: Int = 0,
    val spinToken: String? = null,
    val spinUsed: Boolean? = null,
    val error: String? = null,
) {
    fun toStatus(): ExpoStatus = ExpoStatus(
        joined = joined,
        qualified = qualified,
        inviteCount = inviteCount,
        spinToken = spinToken,
        spinUsed = spinUsed,
    )
}

data class ExpoSpinTokenResponse(
    val ok: Boolean = true,
    val token: String? = null,
    val error: String? = null,
)

const val EXPO_INVITES_NEEDED = 3

fun expoFriendsStillNeeded(inviteCount: Int, needed: Int = EXPO_INVITES_NEEDED): Int =
    (needed - inviteCount).coerceAtLeast(0)
