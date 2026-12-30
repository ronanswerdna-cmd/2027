
package com.example.data

import android.content.Context
import com.example.domain.AppAnnouncement
import com.example.domain.AppFeedPayload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

object CryptoMGConfig {
    const val SUPABASE_URL =
        "https://c--7cba941a-0fc9-4d77-9faa-759c000cbca8-prod.lovable.cloud"

    const val SUPABASE_ANON_KEY =
        "sb_publishable_yhYqWhkyhDwt-t_wTtvdkg_Nzlhn7ap"
    
    // Airtel Money
    const val AIRTEL_NUMBER = "0330910425"
    const val AIRTEL_NAME = "RONANANDREWS"

    // MVola
    const val MVOLA_NUMBER = "0387203022"
    const val MVOLA_NAME = "RATSIMAZAFY RONAN ANDREWS"


    const val FACEBOOK_PROFILE_URL =
        "https://www.facebook.com/profile.php?id=61586812282195"

    const val DEFAULT_CONTACT_LABEL =
        "Contacter Crypto MG sur Facebook"

    const val DEFAULT_CONTACT_URL = https://www.facebook.com/profile.php?id=6158681228219
}

class CryptoMGBackendClient(context: Context) {

    private fun applySupabaseHeaders(conn: HttpURLConnection) {
        val key = CryptoMGConfig.SUPABASE_ANON_KEY.trim()
        conn.setRequestProperty("apikey", key)

        if (!key.startsWith("sb_publishable_") &&
            !key.startsWith("sb_secret_")
        ) {
            conn.setRequestProperty("Authorization", "Bearer $key")
        }
    }

    suspend fun fetchAppFeed(): AppFeedPayload =
        withContext(Dispatchers.IO) {

            val fallbackAnnouncement = AppAnnouncement(
                id = "welcome-cryptomg",
                title = "Bienvenue sur PR Work — Crypto MG",
                message = "Connectez vos comptes PR.SOCIAL et Instagram.",
                versionName = "1.1",
                apkDownloadUrl = null,
                isMandatory = false,
                createdAt = "Aujourd'hui"
            )

            runCatching {
                val base = CryptoMGConfig.SUPABASE_URL.trimEnd('/')

                val annUrl = URL(
                    "$base/rest/v1/app_announcements?select=*&order=created_at.desc&limit=10"
                )

                val annConn =
                    (annUrl.openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 10_000
                        readTimeout = 10_000
                        setRequestProperty("Accept", "application/json")
                        applySupabaseHeaders(this)
                    }

                val annBody =
                    annConn.inputStream.bufferedReader().use { it.readText() }

                annConn.disconnect()

                val list = mutableListOf<AppAnnouncement>()
                val arr = JSONArray(annBody)

                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue

                    list.add(
                        AppAnnouncement(
                            id = item.optString("id", "ann-$i"),
                            title = item.optString(
                                "title",
                                "Nouveauté PR Work"
                            ),
                            message = item.optString("message", ""),
                            versionName = item.optString("version_name", ""),
                            apkDownloadUrl = item.optString("apk_download_url")
                                .takeIf { it.isNotBlank() && it != "null" },
                            isMandatory = item.optBoolean(
                                "is_mandatory",
                                false
                            ),
                            createdAt = item.optString("created_at", "")
                                .take(10)
                        )
                    )
                }

                if (list.isEmpty()) {
                    list.add(fallbackAnnouncement)
                }

                var contactLabel =
                    CryptoMGConfig.DEFAULT_CONTACT_LABEL

                var contactUrl =
                    CryptoMGConfig.DEFAULT_CONTACT_URL

                runCatching {
                    val setUrl = URL(
                        "$base/rest/v1/admin_settings?select=*&limit=1"
                    )

                    val setConn =
                        (setUrl.openConnection() as HttpURLConnection).apply {
                            requestMethod = "GET"
                            connectTimeout = 8_000
                            readTimeout = 8_000
                            setRequestProperty("Accept", "application/json")
                            applySupabaseHeaders(this)
                        }

                    val setBody =
                        setConn.inputStream.bufferedReader().use { it.readText() }

                    setConn.disconnect()

                    val setArr = JSONArray(setBody)

                    if (setArr.length() > 0) {
                        val obj = setArr.getJSONObject(0)

                        contactLabel = obj.optString(
                            "contact_label",
                            contactLabel
                        ).ifBlank { contactLabel }

                        contactUrl = obj.optString(
                            "contact_url",
                            contactUrl
                        ).ifBlank { contactUrl }
                    }
                }

                AppFeedPayload(
                    announcements = list,
                    contactLabel = contactLabel,
                    contactUrl = contactUrl
                )

            }.getOrElse {
                AppFeedPayload(
                    announcements = listOf(fallbackAnnouncement),
                    contactLabel = CryptoMGConfig.DEFAULT_CONTACT_LABEL,
                    contactUrl = CryptoMGConfig.DEFAULT_CONTACT_URL
                )
            }
        }
}
