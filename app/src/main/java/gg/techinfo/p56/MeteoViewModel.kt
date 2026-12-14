package gg.techinfo.p56

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class MeteoViewModel(
    private val depot: SourceMeteo,
    private val profilDao: ProfilDao
) : ViewModel() {
    var ville by mutableStateOf(Ville.MONTREAL)
        private set
    var meteo by mutableStateOf<Meteo?>(null)
        private set
    var chargement by mutableStateOf(false)
        private set
    var erreurMeteo by mutableStateOf("")
        private set
    private var requete: Job? = null

    var profils by mutableStateOf<List<Profil>>(emptyList())
        private set
    var edition by mutableStateOf<Profil?>(null)
        private set
    var operationProfil by mutableStateOf(false)
        private set
    var erreurProfil by mutableStateOf("")
        private set

    init { chargerProfils() }

    fun choisirVille(nouvelleVille: Ville) {
        ville = nouvelleVille
        actualiserMeteo()
    }

    fun actualiserMeteo() {
        requete?.cancel()
        val villeDemandee = ville
        chargement = true
        erreurMeteo = ""
        meteo = null
        requete = viewModelScope.launch {
            try {
                meteo = depot.getMeteo(villeDemandee)
                chargement = false
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                erreurMeteo = "Impossible de charger la météo. Vérifiez votre connexion et réessayez."
                chargement = false
            }
        }
    }

    fun chargerProfils() = operation { profils = profilDao.getAllUsers() }

    fun nouveauProfil() {
        if (!operationProfil) { edition = Profil(); erreurProfil = "" }
    }

    fun modifierProfil(profil: Profil) {
        if (!operationProfil) { edition = profil.copy(); erreurProfil = "" }
    }

    fun changerNom(nom: String) { if (!operationProfil) edition = edition?.copy(nom = nom) }
    fun changerPhoto(photo: String) { if (!operationProfil) edition = edition?.copy(photo = photo) }
    fun changerRole(role: Role) { if (!operationProfil) edition = edition?.copy(role = role) }
    fun annuler() { if (!operationProfil) { edition = null; erreurProfil = "" } }

    fun profilValide(): Boolean {
        val profil = edition ?: return false
        return profil.nom.isNotBlank() && profil.photo.isNotBlank()
    }

    fun sauvegarderProfil() {
        val profil = edition ?: return
        if (!profilValide()) {
            erreurProfil = "Le nom et la photo sont obligatoires."
            return
        }
        operation {
            val profilNettoye = profil.copy(nom = profil.nom.trim())
            if (profil.id == 0) profilDao.insertProfil(profilNettoye)
            else profilDao.updateProfil(profilNettoye)
            edition = null
            profils = profilDao.getAllUsers()
        }
    }

    fun supprimerProfil(profil: Profil) = operation {
        profilDao.deleteUser(profil)
        if (edition?.id == profil.id) edition = null
        profils = profilDao.getAllUsers()
    }

    // Room exécute ses méthodes suspend hors du thread principal.
    private fun operation(action: suspend () -> Unit) {
        if (operationProfil) return
        operationProfil = true
        erreurProfil = ""
        viewModelScope.launch {
            try { action() }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { erreurProfil = "Erreur de la base de données. Réessayez." }
            finally { operationProfil = false }
        }
    }
}
