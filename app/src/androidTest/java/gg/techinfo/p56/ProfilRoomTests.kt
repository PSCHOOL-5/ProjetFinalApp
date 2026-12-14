package gg.techinfo.p56

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ProfilRoomTests {
    @Test fun operationsCRUD() = runBlocking {
        val contexte = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(contexte, AppDatabase::class.java).build()
        try {
            val dao = db.userDao()
            dao.insertProfil(Profil(nom = "Alex", photo = "photo-test", role = Role.MEMBRE))
            val profil = dao.getAllUsers().single()
            assertEquals("Alex", profil.nom)
            dao.updateProfil(profil.copy(nom = "Sam", role = Role.ADMIN))
            val modifie = dao.getAllUsers().single()
            assertEquals("Sam", modifie.nom)
            assertEquals(Role.ADMIN, modifie.role)
            dao.deleteUser(modifie)
            assertTrue(dao.getAllUsers().isEmpty())
        } finally { db.close() }
    }
}
