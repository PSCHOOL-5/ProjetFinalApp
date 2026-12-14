package gg.techinfo.p56

import android.content.Context
import androidx.room.*

enum class Role(val libelle: String) {
    ADMIN("Administrateur"), MEMBRE("Membre"), INVITE("Invité")
}

@Entity(tableName = "profils")
data class Profil(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nom: String = "",
    val photo: String = "",
    val role: Role = Role.MEMBRE
)

@Dao
interface ProfilDao {
    @Insert
    suspend fun insertProfil(profil: Profil)

    @Query("SELECT * FROM profils ORDER BY id")
    suspend fun getAllUsers(): List<Profil>

    @Update
    suspend fun updateProfil(profil: Profil)

    @Delete
    suspend fun deleteUser(profil: Profil)
}

@Database(entities = [Profil::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): ProfilDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "profils.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
