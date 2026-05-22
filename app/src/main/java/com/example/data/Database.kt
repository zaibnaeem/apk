package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// --- Entities ---

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val email: String,
    val passwordHash: String,
    val balance: Double = 10000.0 // Default starting balance
)

@Entity(tableName = "trades")
data class Trade(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val coinPair: String,
    val isLong: Boolean,
    val entryPrice: Double,
    val exitPrice: Double = 0.0,
    val stopLoss: Double = 0.0,
    val takeProfit: Double = 0.0,
    val riskPercent: Double = 1.0,
    val positionSize: Double = 0.0,
    val leverage: Double = 1.0,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isClosed: Boolean = false,
    val realizedPnl: Double = 0.0,
    val roiPercent: Double = 0.0,
    val riskRewardRatio: Double = 0.0,
    val quantity: Double = 0.0,
    val tradeAmount: Double = 0.0,
    val liquidationPrice: Double = 0.0,
    val tp1: Double = 0.0,
    val tp2: Double = 0.0,
    val tp3: Double = 0.0,
    val aiFeedback: String = ""
)

// --- DAOs ---

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun getUserById(id: Int): Flow<User?>

    @Query("UPDATE users SET balance = :balance WHERE id = :userId")
    suspend fun updateBalance(userId: Int, balance: Double)

    @Update
    suspend fun updateUser(user: User)
}

@Dao
interface TradeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrade(trade: Trade): Long

    @Update
    suspend fun updateTrade(trade: Trade)

    @Query("SELECT * FROM trades WHERE userId = :userId ORDER BY timestamp DESC")
    fun getTradesForUser(userId: Int): Flow<List<Trade>>

    @Query("DELETE FROM trades WHERE id = :id")
    suspend fun deleteTradeById(id: Int)

    @Query("DELETE FROM trades WHERE userId = :userId")
    suspend fun clearAllTradesForUser(userId: Int)
}

// --- AppDatabase ---

@Database(entities = [User::class, Trade::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun tradeDao(): TradeDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "zb_trade_journal_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
