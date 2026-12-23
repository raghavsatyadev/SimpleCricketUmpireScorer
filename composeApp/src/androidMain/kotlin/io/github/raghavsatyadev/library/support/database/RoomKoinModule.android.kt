package io.github.raghavsatyadev.library.support.database

import android.content.Context
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.SQLiteDriver
import io.github.raghavsatyadev.appkit.database.EncryptedDatabaseDriver
import io.github.raghavsatyadev.library.support.Constants
import kotlinx.coroutines.Dispatchers
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformDatabaseModule(): Module = module {
  single<RoomDatabase.Builder<AppDatabase>> {
    val context = androidContext()
    val dbFile = context.getDatabasePath(Constants.DB.ENCRYPTED_NAME)
    Room.databaseBuilder<AppDatabase>(context = context, name = dbFile.absolutePath)
  }
  single<SQLiteDriver> {
    val context = androidContext()
    // Versions up to 1.1.5 kept the matches here unencrypted; the driver moves them across.
    EncryptedDatabaseDriver(context, plainFile = context.getDatabasePath(Constants.DB.NAME))
  }
}

/**
 * Runs [block] against [MatchRecordDao], reusing the live Koin-managed database when available or
 * opening and closing a standalone encrypted [AppDatabase] when Android launches the process in
 * restricted backup/restore mode (where `CoreApp.onCreate()` does not run).
 */
suspend fun <T> withMatchRecordDao(context: Context, block: suspend (MatchRecordDao) -> T): T {
  val koinDao = GlobalContext.getOrNull()?.getOrNull<MatchRecordDao>()
  if (koinDao != null) return block(koinDao)
  val appContext = context.applicationContext ?: context
  val db =
    Room.databaseBuilder<AppDatabase>(
        context = appContext,
        name = appContext.getDatabasePath(Constants.DB.ENCRYPTED_NAME).absolutePath,
      )
      .setDriver(
        EncryptedDatabaseDriver(
          appContext,
          plainFile = appContext.getDatabasePath(Constants.DB.NAME),
        )
      )
      .setQueryCoroutineContext(Dispatchers.IO)
      .addMigrations(*MigrationUtil.migrations)
      .build()
  return try {
    block(db.matchRecordDao())
  } finally {
    db.close()
  }
}
