package com.config.app

import android.content.Context
import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

object EmbeddedServers {
    private const val PROFILE_ID = "aeza_emb_514"

    fun load(context: Context): List<ServerInfo> =
        ServerStorage(context).loadServers().filter { it.id == PROFILE_ID }.take(1)

    fun all(context: Context): List<ServerInfo> = load(context)

    fun unlock(context: Context, activation: String): Boolean {
        var key: ByteArray? = null
        var plaintext: ByteArray? = null
        return try {
            val decoded = Base64.decode(activation.trim(), Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
            key = decoded
            if (decoded.size != 16) return false
            val blob = context.assets.open("server1.enc").bufferedReader().use {
                Base64.decode(it.readText().trim(), Base64.DEFAULT)
            }
            if (blob.size <= 28) return false
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(decoded, "AES"), GCMParameterSpec(128, blob.copyOfRange(0, 12)))
            val clear = cipher.doFinal(blob.copyOfRange(12, blob.size))
            plaintext = clear
            val profile = WgConfigParser.parse(clear.toString(Charsets.UTF_8))
                ?.copy(id = PROFILE_ID, name = "Aeza") ?: return false
            ServerStorage(context).saveServers(listOf(profile))
            true
        } catch (e: Exception) {
            false
        } finally {
            key?.fill(0)
            plaintext?.fill(0)
        }
    }
}
