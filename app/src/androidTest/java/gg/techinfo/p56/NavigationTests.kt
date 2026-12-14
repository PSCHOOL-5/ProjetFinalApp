package gg.techinfo.p56

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import gg.techinfo.p56.ui.theme.ProjetVideTheme
import org.junit.Rule
import org.junit.Test

class NavigationTests {
    @get:Rule val regles = createComposeRule()

    @Test fun naviguerEntreTroisEcrans() {
        regles.setContent {
            val vm = androidx.compose.runtime.remember {
                MeteoViewModel(object : SourceMeteo {
                    override suspend fun getMeteo(ville: Ville) = Meteo("2026-12-01T12:00", 5.0, 70, 10.0, 0)
                }, object : ProfilDao {
                    override suspend fun insertProfil(profil: Profil) {}
                    override suspend fun getAllUsers(): List<Profil> = emptyList()
                    override suspend fun updateProfil(profil: Profil) {}
                    override suspend fun deleteUser(profil: Profil) {}
                })
            }
            ProjetVideTheme { ApplicationMeteo(vm) }
        }
        regles.onNodeWithTag("ecran_accueil").assertExists()
        regles.onNodeWithTag("nav_meteo").performClick()
        regles.onNodeWithTag("ecran_meteo").assertExists()
        regles.onNodeWithTag("nav_profils").performClick()
        regles.onNodeWithTag("ecran_profils").assertExists()
        regles.onNodeWithTag("nav_accueil").performClick()
        regles.onNodeWithTag("ecran_accueil").assertExists()
    }
}
