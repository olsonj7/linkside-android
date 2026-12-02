package com.linkside.app.push

import android.content.Intent

/** Deep-link target parsed from a push notification tap or FCM data payload. */
sealed class PushRoute {
    data class RoundSummary(val teeTimeId: String) : PushRoute()
    data class PlayerOfTheDay(val teeTimeId: String) : PushRoute()
    data class TeeTime(val id: String) : PushRoute()
    data class Trip(val id: String) : PushRoute()
    data class Tournament(val id: String, val invite: Boolean = false, val groupName: String? = null) : PushRoute()
    data class IdeaThread(val id: String) : PushRoute()
    data class Outing(val id: String) : PushRoute()
    data class Expo(val eventId: String) : PushRoute()
}

object PushRouter {
    private val lock = Any()
    private var pending: PushRoute? = null
    private val listeners = mutableListOf<(PushRoute) -> Unit>()

    fun publish(route: PushRoute) {
        synchronized(lock) {
            pending = route
            listeners.toList().forEach { it(route) }
        }
    }

    fun consumePending(): PushRoute? = synchronized(lock) {
        pending.also { pending = null }
    }

    fun addListener(listener: (PushRoute) -> Unit) {
        synchronized(lock) {
            listeners.add(listener)
            pending?.let(listener)
        }
    }

    fun removeListener(listener: (PushRoute) -> Unit) {
        synchronized(lock) {
            listeners.remove(listener)
        }
    }
}

object PushIntentParser {
    fun parse(intent: Intent?): PushRoute? {
        if (intent == null) return null
        // linkside://tournament/<id>?group=<name> and linkside://trip/<id>
        intent.data?.takeIf { it.scheme == "linkside" }?.let { uri ->
            val id = uri.pathSegments.firstOrNull()?.takeIf { it.isNotBlank() }
            when (uri.host) {
                "tournament" -> if (id != null) {
                    val group = uri.getQueryParameter("group")?.takeIf { it.isNotBlank() }
                    return PushRoute.Tournament(id, invite = true, groupName = group)
                }
                "trip" -> if (id != null) return PushRoute.Trip(id)
                "outing" -> if (id != null) return PushRoute.Outing(id)
                "expo" -> {
                    val eventId = uri.getQueryParameter("event")?.takeIf { it.isNotBlank() }
                    if (eventId != null) return PushRoute.Expo(eventId)
                }
            }
        }
        val teeTimeId = intent.getStringExtra(EXTRA_TEE_TIME_ID)
        if (!teeTimeId.isNullOrBlank()) {
            val playerOfTheDay = intent.getBooleanExtra(EXTRA_PLAYER_OF_THE_DAY, false)
            val roundRecap = intent.getBooleanExtra(EXTRA_ROUND_RECAP, false)
            return when {
                playerOfTheDay || roundRecap -> PushRoute.RoundSummary(teeTimeId)
                else -> PushRoute.TeeTime(teeTimeId)
            }
        }
        intent.getStringExtra(EXTRA_TRIP_ID)?.takeIf { it.isNotBlank() }?.let {
            return PushRoute.Trip(it)
        }
        intent.getStringExtra(EXTRA_TOURNAMENT_ID)?.takeIf { it.isNotBlank() }?.let {
            val invite = intent.getBooleanExtra(EXTRA_TOURNAMENT_INVITE, false)
            val group = intent.getStringExtra(EXTRA_TOURNAMENT_GROUP)?.takeIf { g -> g.isNotBlank() }
            return PushRoute.Tournament(it, invite, group)
        }
        intent.getStringExtra(EXTRA_IDEA_THREAD_ID)?.takeIf { it.isNotBlank() }?.let {
            return PushRoute.IdeaThread(it)
        }
        intent.getStringExtra(EXTRA_OUTING_ID)?.takeIf { it.isNotBlank() }?.let {
            return PushRoute.Outing(it)
        }
        intent.getStringExtra(EXTRA_EXPO_EVENT_ID)?.takeIf { it.isNotBlank() }?.let {
            return PushRoute.Expo(it)
        }
        return null
    }

    fun parseData(data: Map<String, String>): PushRoute? {
        val teeTimeId = data["teeTimeId"]
        if (!teeTimeId.isNullOrBlank()) {
            val playerOfTheDay = data["playerOfTheDay"] == "true" || data["playerOfTheDay"] == "1"
            val roundRecap = data["roundRecap"] == "true" || data["roundRecap"] == "1"
            return when {
                playerOfTheDay || roundRecap -> PushRoute.RoundSummary(teeTimeId)
                else -> PushRoute.TeeTime(teeTimeId)
            }
        }
        data["tripId"]?.takeIf { it.isNotBlank() }?.let { return PushRoute.Trip(it) }
        data["tournamentId"]?.takeIf { it.isNotBlank() }?.let {
            val invite = data["tournamentInvite"] == "true" || data["tournamentInvite"] == "1"
            val group = data["group"]?.takeIf { g -> g.isNotBlank() }
            return PushRoute.Tournament(it, invite, group)
        }
        data["ideaThreadId"]?.takeIf { it.isNotBlank() }?.let { return PushRoute.IdeaThread(it) }
        data["outingId"]?.takeIf { it.isNotBlank() }?.let { return PushRoute.Outing(it) }
        data["eventId"]?.takeIf { it.isNotBlank() && data["type"] == "expo" }?.let { return PushRoute.Expo(it) }
        data["expoEventId"]?.takeIf { it.isNotBlank() }?.let { return PushRoute.Expo(it) }
        return null
    }

    fun applyToIntent(intent: Intent, route: PushRoute) {
        intent.removeExtra(EXTRA_TEE_TIME_ID)
        intent.removeExtra(EXTRA_ROUND_RECAP)
        intent.removeExtra(EXTRA_PLAYER_OF_THE_DAY)
        intent.removeExtra(EXTRA_TRIP_ID)
        intent.removeExtra(EXTRA_TOURNAMENT_ID)
        intent.removeExtra(EXTRA_TOURNAMENT_INVITE)
        intent.removeExtra(EXTRA_TOURNAMENT_GROUP)
        intent.removeExtra(EXTRA_IDEA_THREAD_ID)
        intent.removeExtra(EXTRA_OUTING_ID)
        intent.removeExtra(EXTRA_EXPO_EVENT_ID)
        when (route) {
            is PushRoute.RoundSummary -> {
                intent.putExtra(EXTRA_TEE_TIME_ID, route.teeTimeId)
                intent.putExtra(EXTRA_ROUND_RECAP, true)
            }
            is PushRoute.PlayerOfTheDay -> {
                intent.putExtra(EXTRA_TEE_TIME_ID, route.teeTimeId)
                intent.putExtra(EXTRA_PLAYER_OF_THE_DAY, true)
            }
            is PushRoute.TeeTime -> intent.putExtra(EXTRA_TEE_TIME_ID, route.id)
            is PushRoute.Trip -> intent.putExtra(EXTRA_TRIP_ID, route.id)
            is PushRoute.Tournament -> {
                intent.putExtra(EXTRA_TOURNAMENT_ID, route.id)
                intent.putExtra(EXTRA_TOURNAMENT_INVITE, route.invite)
                if (!route.groupName.isNullOrBlank()) intent.putExtra(EXTRA_TOURNAMENT_GROUP, route.groupName)
            }
            is PushRoute.IdeaThread -> intent.putExtra(EXTRA_IDEA_THREAD_ID, route.id)
            is PushRoute.Outing -> intent.putExtra(EXTRA_OUTING_ID, route.id)
            is PushRoute.Expo -> intent.putExtra(EXTRA_EXPO_EVENT_ID, route.eventId)
        }
    }

    const val EXTRA_TEE_TIME_ID = "teeTimeId"
    const val EXTRA_ROUND_RECAP = "roundRecap"
    const val EXTRA_PLAYER_OF_THE_DAY = "playerOfTheDay"
    const val EXTRA_TRIP_ID = "tripId"
    const val EXTRA_TOURNAMENT_ID = "tournamentId"
    const val EXTRA_TOURNAMENT_INVITE = "tournamentInvite"
    const val EXTRA_TOURNAMENT_GROUP = "tournamentGroup"
    const val EXTRA_IDEA_THREAD_ID = "ideaThreadId"
    const val EXTRA_OUTING_ID = "outingId"
    const val EXTRA_EXPO_EVENT_ID = "expoEventId"
}
