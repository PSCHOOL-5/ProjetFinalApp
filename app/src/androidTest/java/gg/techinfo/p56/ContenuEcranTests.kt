package gg.techinfo.p56

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import gg.techinfo.p56.ui.theme.ProjetVideTheme
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertTrue

class ContenuEcranTests {
    @get:Rule val regles = createComposeRule()

    @Test fun carteAfficheLesDonnees() {
        regles.setContent {
            ProjetVideTheme { CarteMeteo(Meteo("2026-12-01T12:00", 5.0, 70, 10.0, 3)) }
        }
        regles.onNodeWithText("5.0 °C").assertExists()
        regles.onNodeWithText("Humidité : 70 %").assertExists()
        regles.onNodeWithText("Vent : 10.0 km/h").assertExists()
        regles.onNodeWithText("Couvert").assertExists()
    }

    @Test fun carteProfilAfficheNomRoleEtBouton() {
        var modification = false
        regles.setContent {
            ProjetVideTheme {
                CarteProfil(Profil(nom = "Alex", role = Role.ADMIN),
                    onModifier = { modification = true }, onSupprimer = {})
            }
        }
        regles.onNodeWithText("Alex").assertExists()
        regles.onNodeWithText("Rôle : Administrateur").assertExists()
        regles.onNodeWithText("Modifier").performClick()
        regles.runOnIdle { assertTrue(modification) }
    }
}
