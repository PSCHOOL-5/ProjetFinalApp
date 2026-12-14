package gg.techinfo.p56

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class MeteoViewModelTests {
    private val dispatcher = StandardTestDispatcher()
    @Before fun preparer() { Dispatchers.setMain(dispatcher) }
    @After fun terminer() { Dispatchers.resetMain() }

    private class FauxDepot : SourceMeteo {
        var derniereVille: Ville? = null
        var enErreur = false
        override suspend fun getMeteo(ville: Ville): Meteo {
            derniereVille = ville
            if (enErreur) throw IOException("Pas de réseau")
            return Meteo("2026-12-01T12:00", 5.0, 70, 10.0, 3)
        }
    }

    private class FauxDao : ProfilDao {
        private val liste = mutableListOf<Profil>()
        private var prochainId = 1
        override suspend fun insertProfil(profil: Profil) { liste.add(profil.copy(id = prochainId++)) }
        override suspend fun getAllUsers(): List<Profil> = liste.toList()
        override suspend fun updateProfil(profil: Profil) {
            val indice = liste.indexOfFirst { it.id == profil.id }
            liste[indice] = profil
        }
        override suspend fun deleteUser(profil: Profil) { liste.removeAll { it.id == profil.id } }
    }

    @Test fun choisirVilleChargeLesDonnees() = runTest(dispatcher) {
        val depot = FauxDepot()
        val vm = MeteoViewModel(depot, FauxDao())
        vm.choisirVille(Ville.LAVAL)
        assertTrue(vm.chargement)
        advanceUntilIdle()
        assertEquals(Ville.LAVAL, vm.ville)
        assertEquals(Ville.LAVAL, depot.derniereVille)
        assertEquals(5.0, vm.meteo!!.temperature, 0.01)
        assertFalse(vm.chargement)
    }

    @Test fun erreurReseauPuisNouvelEssai() = runTest(dispatcher) {
        val depot = FauxDepot().apply { enErreur = true }
        val vm = MeteoViewModel(depot, FauxDao())
        vm.actualiserMeteo()
        advanceUntilIdle()
        assertTrue(vm.erreurMeteo.isNotEmpty())
        assertNull(vm.meteo)
        assertFalse(vm.chargement)
        depot.enErreur = false
        vm.actualiserMeteo()
        advanceUntilIdle()
        assertNotNull(vm.meteo)
        assertEquals("", vm.erreurMeteo)
    }

    @Test fun profilCRUD() = runTest(dispatcher) {
        val vm = MeteoViewModel(FauxDepot(), FauxDao())
        advanceUntilIdle()
        vm.nouveauProfil()
        assertFalse(vm.profilValide())
        vm.changerNom("Alex")
        vm.changerPhoto("photo-test")
        vm.changerRole(Role.ADMIN)
        assertTrue(vm.profilValide())
        vm.sauvegarderProfil()
        advanceUntilIdle()
        assertEquals(1, vm.profils.size)
        assertEquals(Role.ADMIN, vm.profils.first().role)
        vm.modifierProfil(vm.profils.first())
        vm.changerNom("Alexandre")
        vm.sauvegarderProfil()
        advanceUntilIdle()
        assertEquals("Alexandre", vm.profils.first().nom)
        assertEquals(1, vm.profils.size)
        vm.supprimerProfil(vm.profils.first())
        advanceUntilIdle()
        assertTrue(vm.profils.isEmpty())
    }

    @Test fun codeNeige() { assertEquals("Neige", descriptionMeteo(73)) }
}
