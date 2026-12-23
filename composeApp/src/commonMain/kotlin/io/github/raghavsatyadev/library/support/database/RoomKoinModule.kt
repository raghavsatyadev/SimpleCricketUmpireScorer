package io.github.raghavsatyadev.library.support.database

import androidx.room3.RoomDatabase
import androidx.sqlite.SQLiteDriver
import io.github.raghavsatyadev.library.support.repository.MatchRecordRepository
import io.github.raghavsatyadev.library.support.repository.MatchRecordRepositoryImpl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.core.module.Module
import org.koin.dsl.module

/** Provides the database builder and the [SQLiteDriver] that opens its file. */
expect fun platformDatabaseModule(): Module

val commonDatabaseModule = module {
  single {
    get<RoomDatabase.Builder<AppDatabase>>()
      .setDriver(get<SQLiteDriver>())
      .setQueryCoroutineContext(Dispatchers.IO)
      .addMigrations(*MigrationUtil.migrations)
      .build()
  }
  single { get<AppDatabase>().matchRecordDao() }
  single<MatchRecordRepository> { MatchRecordRepositoryImpl(get()) }
}
