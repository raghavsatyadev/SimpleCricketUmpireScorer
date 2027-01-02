package io.github.raghavsatyadev.library.support.database

import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.SQLiteDriver
import io.github.raghavsatyadev.appkit.database.EncryptedDatabaseDriver
import io.github.raghavsatyadev.library.support.Constants
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
private fun iosDocumentDirPath(): String {
  val documentDirectory =
    NSFileManager.defaultManager.URLForDirectory(
      directory = NSDocumentDirectory,
      inDomain = NSUserDomainMask,
      appropriateForURL = null,
      create = false,
      error = null,
    )
  return requireNotNull(documentDirectory?.path)
}

actual fun platformDatabaseModule(): Module = module {
  single<RoomDatabase.Builder<AppDatabase>> {
    val dbFilePath = "${iosDocumentDirPath()}/${Constants.DB.ENCRYPTED_NAME}"
    Room.databaseBuilder<AppDatabase>(name = dbFilePath)
  }
  single<SQLiteDriver> {
    EncryptedDatabaseDriver(plainFilePath = "${iosDocumentDirPath()}/${Constants.DB.NAME}")
  }
}
