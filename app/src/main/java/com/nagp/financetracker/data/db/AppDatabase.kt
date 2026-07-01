package com.nagp.financetracker.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.nagp.financetracker.data.db.entities.TransactionEntity
import com.nagp.financetracker.data.db.entities.UserCategoryEntity
import net.sqlcipher.database.SupportFactory

@Database(
    entities = [TransactionEntity::class, UserCategoryEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        private const val DB_NAME = "finance_tracker.db"

        fun create(context: Context): AppDatabase {
            val passphrase = KeystoreHelper.getOrCreatePassphrase(context)
            // SupportFactory accepts raw bytes directly as the encryption key
            val factory = SupportFactory(passphrase)

            return Room.databaseBuilder(context, AppDatabase::class.java, DB_NAME)
                .openHelperFactory(factory)
                .fallbackToDestructiveMigration()
                .build()
        }
    }
}
