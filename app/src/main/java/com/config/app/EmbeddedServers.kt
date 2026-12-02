package com.config.app

import android.content.Context
import android.util.Base64

object EmbeddedServers {
    private const val PROFILE_ID = "aeza_emb_514"
    private const val ENDPOINT = "45.137.42.227:4500"

    private fun validKey(value: String): Boolean = try {
        Base64.decode(value, Base64.DEFAULT).size == 32
    } catch (e: IllegalArgumentException) {
        false
    }

    private fun matches(server: ServerInfo): Boolean =
        server.peerEndpoint == ENDPOINT &&
        validKey(server.interfacePrivateKey) &&
        validKey(server.peerPublicKey) &&
        server.interfaceMtu == "1280" &&
        server.jc == "4" && server.jmin == "40" && server.jmax == "70" &&
        server.s1 == "25" && server.s2 == "45" &&
        server.h1 == "193486127" && server.h2 == "471835269" &&
        server.h3 == "739281564" && server.h4 == "968147325"

    fun load(context: Context): List<ServerInfo> =
        ServerStorage(context).loadServers().filter { it.id == PROFILE_ID && matches(it) }.take(1)

    fun all(context: Context): List<ServerInfo> = load(context)

    fun migrate(context: Context): List<ServerInfo> {
        val storage = ServerStorage(context)
        val old = storage.loadServers()
        val profile = old.firstOrNull { it.id == PROFILE_ID && matches(it) }
            ?: old.firstOrNull { matches(it) }
            ?: return emptyList()
        val normalized = profile.copy(id = PROFILE_ID, name = "Aeza")
        if (old != listOf(normalized)) storage.saveServers(listOf(normalized))
        return listOf(normalized)
    }

    fun importProfile(context: Context, text: String): Boolean {
        val profile = WgConfigParser.parse(text) ?: return false
        if (!matches(profile)) return false
        ServerStorage(context).saveServers(listOf(profile.copy(id = PROFILE_ID, name = "Aeza")))
        return true
    }
}
