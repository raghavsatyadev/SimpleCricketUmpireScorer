package io.github.raghavsatyadev.scus

import android.app.backup.BackupAgent
import android.app.backup.BackupDataInput
import android.app.backup.BackupDataOutput
import android.app.backup.FullBackupDataOutput
import android.content.Context
import android.os.ParcelFileDescriptor
import android.util.Log
import io.github.raghavsatyadev.library.support.Constants
import io.github.raghavsatyadev.library.support.database.MatchRecordDao
import io.github.raghavsatyadev.library.support.database.withMatchRecordDao
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.koin.core.context.GlobalContext

/**
 * Android Auto Backup and device-transfer agent for SCUS.
 *
 * The live Room database (`scus_encrypted.db`) is SQLCipher-encrypted with a device-bound
 * AndroidKeyStore key that cannot leave the device, and runs in WAL mode. Instead of backing up raw
 * database/WAL files (which would be undecryptable after restore or risk WAL mismatch), this agent
 * exports a consistent transactional JSON snapshot of all matches during [onFullBackup], lets
 * Android include it (plus settings preferences) per `data_extraction_rules.xml` /
 * `backup_rules.xml`, and deletes the temporary snapshot immediately afterward.
 *
 * On restore, [onRestoreFinished] imports the snapshot into the new device's encrypted database and
 * deletes the restored snapshot file. [ScusBackupRestore.importPendingIfPresent] also runs on app
 * startup as a fallback if restore finished without running the hook.
 */
class ScusBackupAgent : BackupAgent() {
  override fun onBackup(
    oldState: ParcelFileDescriptor?,
    data: BackupDataOutput?,
    newState: ParcelFileDescriptor?,
  ) {
    // Full backup only (android:fullBackupOnly="true").
  }

  override fun onRestore(
    data: BackupDataInput?,
    appVersionCode: Int,
    newState: ParcelFileDescriptor?,
  ) {
    // Full backup only (android:fullBackupOnly="true").
  }

  override fun onFullBackup(data: FullBackupDataOutput) {
    ScusBackupRestore.withFullBackup(this) { super.onFullBackup(data) }
  }

  override fun onRestoreFinished() {
    super.onRestoreFinished()
    ScusBackupRestore.importPendingIfPresent(this)
  }
}

internal object ScusBackupRestore {
  private const val TAG = "ScusBackupRestore"
  private const val BACKUP_DIR = "backup"
  private const val SNAPSHOT_NAME = "matches_backup.json"

  private val json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
  }

  private val restoreLock = Any()

  fun snapshotFile(context: Context): File = File(File(context.filesDir, BACKUP_DIR), SNAPSHOT_NAME)

  private fun tempSnapshotFile(snapshot: File): File =
    File(snapshot.parentFile, "$SNAPSHOT_NAME.tmp")

  fun withFullBackup(context: Context, performBackup: () -> Unit) {
    synchronized(restoreLock) {
      importPendingIfPresentLocked(context)
      val snapshotFile = snapshotFile(context)
      if (snapshotFile.exists()) {
        throw IOException("Pending backup restore has not been imported yet")
      }
      try {
        exportSnapshot(context, snapshotFile)
        performBackup()
      } finally {
        deleteSnapshot(snapshotFile)
      }
    }
  }

  fun exportSnapshot(context: Context, target: File) {
    if (
      GlobalContext.getOrNull()?.getOrNull<MatchRecordDao>() == null &&
        !context.getDatabasePath(Constants.DB.ENCRYPTED_NAME).exists() &&
        !context.getDatabasePath(Constants.DB.NAME).exists()
    ) {
      deleteSnapshot(target)
      return
    }
    val records =
      try {
        runBlocking(Dispatchers.IO) { withMatchRecordDao(context) { it.getAll() } }
      } catch (e: Throwable) {
        Log.w(TAG, "Failed to read matches for backup", e)
        throw e
      }
    if (records.isEmpty()) {
      deleteSnapshot(target)
      return
    }
    target.parentFile?.mkdirs()
    val tmp = tempSnapshotFile(target)
    try {
      tmp.writeText(json.encodeToString(records))
      if (target.exists()) target.delete()
      if (!tmp.renameTo(target)) {
        tmp.copyTo(target, overwrite = true)
      }
    } catch (e: Throwable) {
      Log.w(TAG, "Failed to write backup snapshot", e)
      deleteSnapshot(target)
      throw e
    } finally {
      runCatching { if (tmp.exists()) tmp.delete() }
    }
  }

  fun importPendingIfPresent(context: Context) {
    synchronized(restoreLock) { importPendingIfPresentLocked(context) }
  }

  private fun importPendingIfPresentLocked(context: Context) {
    val snapshot = snapshotFile(context)
    deleteSnapshot(tempSnapshotFile(snapshot))
    if (!snapshot.exists()) return
    val records =
      try {
        json.decodeFromString<List<MatchRecord>>(snapshot.readText())
      } catch (e: SerializationException) {
        Log.w(TAG, "Discarding corrupt backup snapshot", e)
        deleteSnapshot(snapshot)
        return
      } catch (e: Throwable) {
        Log.w(TAG, "Failed to read restored backup snapshot", e)
        return
      }
    val imported = runCatching {
      if (records.isNotEmpty()) {
        runBlocking(Dispatchers.IO) {
          withMatchRecordDao(context) { dao -> dao.insertIgnore(records) }
        }
      }
    }
      .onFailure { Log.w(TAG, "Failed to import restored matches", it) }
      .isSuccess
    if (imported) {
      deleteSnapshot(snapshot)
    }
  }

  fun deleteSnapshot(file: File) {
    runCatching {
      if (file.exists()) file.delete()
      val parent = file.parentFile
      if (parent != null && parent.isDirectory && parent.list()?.isEmpty() == true) {
        parent.delete()
      }
    }
  }
}
