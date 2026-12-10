package com.bix.bixcalculator.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * GitHub Releases（公開リポジトリ）から最新版を取得・ダウンロードする。
 */
class UpdateRepository(private val repo: String) {

    suspend fun fetchLatestRelease(): Release = withContext(Dispatchers.IO) {
        val connection = open(
            "https://api.github.com/repos/$repo/releases/latest",
            headers = mapOf("Accept" to "application/vnd.github+json")
        )
        try {
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            parseRelease(JSONObject(body))
        } finally {
            connection.disconnect()
        }
    }

    suspend fun downloadApk(url: String, destination: File, onProgress: (Float?) -> Unit) =
        withContext(Dispatchers.IO) {
            destination.parentFile?.mkdirs()
            val temp = File(destination.parentFile, destination.name + ".part")
            val connection = open(url)
            try {
                val total = connection.contentLengthLong.takeIf { it > 0 }
                connection.inputStream.use { input ->
                    temp.outputStream().use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        var downloaded = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            onProgress(total?.let { downloaded.toFloat() / it })
                        }
                    }
                }
                if (!temp.renameTo(destination)) {
                    temp.copyTo(destination, overwrite = true)
                    temp.delete()
                }
            } finally {
                connection.disconnect()
                temp.delete()
            }
        }

    /**
     * 接続して応答コードを確認する。ヘッダーは接続前にしか設定できない
     * （接続後に setRequestProperty すると IllegalStateException になる）ため、ここで渡す。
     */
    private fun open(url: String, headers: Map<String, String> = emptyMap()): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            instanceFollowRedirects = true
            headers.forEach { (name, value) -> setRequestProperty(name, value) }
            if (responseCode !in 200..299) {
                disconnect()
                error("HTTP $responseCode: $url")
            }
        }

    private fun parseRelease(json: JSONObject): Release {
        val assets = json.optJSONArray("assets")?.let { array ->
            (0 until array.length()).map { i ->
                val asset = array.getJSONObject(i)
                ReleaseAsset(asset.getString("name"), asset.getString("browser_download_url"))
            }
        }.orEmpty()
        return Release(
            tagName = json.getString("tag_name"),
            notes = json.optString("body"),
            assets = assets
        )
    }

    private companion object {
        const val TIMEOUT_MS = 15_000
    }
}
