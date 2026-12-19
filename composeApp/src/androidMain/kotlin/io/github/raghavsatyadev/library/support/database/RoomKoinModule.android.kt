package io.github.raghavsatyadev.library.support.database

import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.SQLiteDriver
import io.github.raghavsatyadev.appkit.database.EncryptedDatabaseDriver
import io.github.raghavsatyadev.library.support.Constants
import org.koin.android.ext.koin.androidContext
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
