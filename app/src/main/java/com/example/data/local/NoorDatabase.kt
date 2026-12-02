package com.example.data.local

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
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "quran_bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String, // "surah:ayah"
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahNameAr: String,
    val surahNameEn: String,
    val ayahTextPreview: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasbih_counters")
data class TasbihCounterEntity(
    @PrimaryKey val id: String,
    val titleAr: String,
    val titleEn: String,
    val titleFr: String,
    val arabicPhrase: String,
    val targetCount: Int,
    val sessionCount: Int,
    val lifetimeCount: Long,
    val isCustom: Boolean = false
)

@Entity(tableName = "adhkar_progress")
data class AdhkarProgressEntity(
    @PrimaryKey val dhikrId: String,
    val categoryId: String,
    val currentCount: Int,
    val targetCount: Int,
    val dateKey: String
)

@Entity(tableName = "ramadan_day_logs")
data class RamadanDayEntity(
    @PrimaryKey val dateKey: String,
    val isFasting: Boolean = false,
    val tarawihRakaat: Int = 0,
    val qiyamDone: Boolean = false,
    val sadaqahGiven: Boolean = false,
    val deedCharity: Boolean = false,
    val deedDuaParents: Boolean = false,
    val deedSmileKindness: Boolean = false,
    val deedSunnahPrayers: Boolean = false
)

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM quran_bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM quran_bookmarks")
    suspend fun getAllOnce(): List<BookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(bookmark: BookmarkEntity)

    @Query("DELETE FROM quran_bookmarks WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM quran_bookmarks")
    suspend fun clearAll()
}

@Dao
interface TasbihDao {
    @Query("SELECT * FROM tasbih_counters ORDER BY isCustom ASC, id ASC")
    fun observeAll(): Flow<List<TasbihCounterEntity>>

    @Query("SELECT * FROM tasbih_counters")
    suspend fun getAllOnce(): List<TasbihCounterEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: TasbihCounterEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(items: List<TasbihCounterEntity>)

    @Query("UPDATE tasbih_counters SET sessionCount = sessionCount + 1, lifetimeCount = lifetimeCount + 1 WHERE id = :id")
    suspend fun increment(id: String)

    @Query("UPDATE tasbih_counters SET sessionCount = 0 WHERE id = :id")
    suspend fun resetSession(id: String)

    @Query("DELETE FROM tasbih_counters WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustom(id: String)

    @Query("DELETE FROM tasbih_counters")
    suspend fun clearAll()
}

@Dao
interface AdhkarDao {
    @Query("SELECT * FROM adhkar_progress WHERE dateKey = :dateKey")
    fun observeForDate(dateKey: String): Flow<List<AdhkarProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: AdhkarProgressEntity)

    @Query("DELETE FROM adhkar_progress WHERE dhikrId = :dhikrId")
    suspend fun resetOne(dhikrId: String)

    @Query("DELETE FROM adhkar_progress")
    suspend fun clearAll()
}

@Dao
interface RamadanDao {
    @Query("SELECT * FROM ramadan_day_logs WHERE dateKey = :dateKey")
    fun observeDay(dateKey: String): Flow<RamadanDayEntity?>

    @Query("SELECT * FROM ramadan_day_logs ORDER BY dateKey DESC")
    fun observeAllDays(): Flow<List<RamadanDayEntity>>

    @Query("SELECT * FROM ramadan_day_logs")
    suspend fun getAllOnce(): List<RamadanDayEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(day: RamadanDayEntity)

    @Query("DELETE FROM ramadan_day_logs")
    suspend fun clearAll()
}

@Database(
    entities = [
        BookmarkEntity::class,
        TasbihCounterEntity::class,
        AdhkarProgressEntity::class,
        RamadanDayEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NoorDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun tasbihDao(): TasbihDao
    abstract fun adhkarDao(): AdhkarDao
    abstract fun ramadanDao(): RamadanDao

    companion object {
        @Volatile
        private var INSTANCE: NoorDatabase? = null

        fun getInstance(context: Context): NoorDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NoorDatabase::class.java,
                    "noor_companion.db"
                ).build().also { INSTANCE = it }
            }
        }

        val defaultTasbihPresets = listOf(
            TasbihCounterEntity("subhanallah", "سبحان الله", "SubhanAllah", "SoubhanAllah", "سُبْحَانَ اللَّهِ", 33, 0, 0),
            TasbihCounterEntity("alhamdulillah", "الحمد لله", "Alhamdulillah", "Al-Hamdoulillah", "الْحَمْدُ لِلَّهِ", 33, 0, 0),
            TasbihCounterEntity("allahuakbar", "الله أكبر", "Allahu Akbar", "Allahou Akbar", "اللَّهُ أَكْبَرُ", 34, 0, 0),
            TasbihCounterEntity("astaghfirullah", "أستغفر الله", "Astaghfirullah", "Astaghfiroullah", "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ", 100, 0, 0),
            TasbihCounterEntity("salawat", "الصلاة على النبي", "Salawat", "Salat ala an-Nabi", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ", 10, 0, 0)
        )
    }
}
