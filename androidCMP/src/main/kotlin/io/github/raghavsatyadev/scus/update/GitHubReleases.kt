package io.github.raghavsatyadev.scus.update

import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONObject

private const val LATEST_RELEASE_URL =
  "https://api.github.com/repos/raghavsatyadev/SimpleCricketUmpireScorer/releases/latest"
private const val TIMEOUT_MILLIS = 15_000

data class AppUpdate(val version: String, val notes: String, val apkUrl: String, val apkSize: Long)

/** The latest published GitHub release, or null when it has no APK. */
suspend fun fetchLatestRelease(): AppUpdate? =
  withContext(Dispatchers.IO) {
    val connection = open(LATEST_RELEASE_URL, accept = "application/vnd.github+json")
    val release =
      try {
        JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
      } finally {
        connection.disconnect()
      }
    val assets = release.getJSONArray("assets")
    val apk =
      (0 until assets.length()).map(assets::getJSONObject).firstOrNull {
        it.getString("name").endsWith(".apk", ignoreCase = true)
      } ?: return@withContext null
    AppUpdate(
      version = release.getString("tag_name").removePrefix("v"),
      notes = if (release.isNull("body")) "" else release.getString("body").trim(),
      apkUrl = apk.getString("browser_download_url"),
      apkSize = apk.optLong("size"),
    )
  }

/**
 * Whether [candidate] is a higher dotted version than [current]; false when either is unreadable.
 */
fun isNewerVersion(candidate: String, current: String): Boolean {
  val new = versionParts(candidate) ?: return false
  val old = versionParts(current) ?: return false
  for (index in 0 until maxOf(new.size, old.size)) {
    val difference = new.getOrElse(index) { 0 } - old.getOrElse(index) { 0 }
    if (difference != 0) return difference > 0
  }
  return false
}

private fun versionParts(version: String): List<Int>? {
  val parts = version.substringBefore('-').split('.').map(String::toIntOrNull)
  return parts.filterNotNull().takeIf { it.size == parts.size }
}

/** Downloads the APK of [update] to [target], reporting progress from 0 to 1. */
suspend fun downloadApk(
  update: AppUpdate,
  target: File,
  onProgress: suspend (Float) -> Unit,
): Unit =
  withContext(Dispatchers.IO) {
    val directory = target.parentFile ?: throw IOException("No download directory")
    directory.mkdirs()
    target.delete()
    val partial = File(directory, "${target.name}.part")
    val connection = open(update.apkUrl, accept = "application/octet-stream")
    try {
      var copied = 0L
      var reported = 0
      connection.inputStream.use { input ->
        partial.outputStream().use { output ->
          val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
          while (true) {
            ensureActive()
            val read = input.read(buffer)
            if (read < 0) break
            output.write(buffer, 0, read)
            copied += read
            if (update.apkSize > 0) {
              val percent = (copied * 100 / update.apkSize).toInt()
              if (percent != reported) {
                reported = percent
                onProgress(percent / 100f)
              }
            }
          }
        }
      }
      if (update.apkSize > 0 && copied != update.apkSize) throw IOException("Incomplete download")
      if (!partial.renameTo(target)) throw IOException("Could not save the download")
    } finally {
      partial.delete()
      connection.disconnect()
    }
  }

private fun open(url: String, accept: String): HttpURLConnection {
  if (!url.startsWith("https://")) throw IOException("Not an HTTPS address")
  val connection = URL(url).openConnection() as HttpURLConnection
  connection.connectTimeout = TIMEOUT_MILLIS
  connection.readTimeout = TIMEOUT_MILLIS
  // GitHub rejects API requests that have no User-Agent.
  connection.setRequestProperty("User-Agent", "SCUS-Updater")
  connection.setRequestProperty("Accept", accept)
  try {
    val code = connection.responseCode
    if (code != HttpURLConnection.HTTP_OK) throw IOException("HTTP $code")
  } catch (error: IOException) {
    connection.disconnect()
    throw error
  }
  return connection
}
