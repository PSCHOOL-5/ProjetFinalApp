package gg.techinfo.p56

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

@Composable
fun EcranAccueil(onMeteo: () -> Unit, onProfils: () -> Unit, tablette: Boolean = false) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("ecran_accueil"),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Météo Québec", style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary)
            Text("Consultez les conditions météo de trois villes du Québec et gérez vos profils locaux.")
        }
        item {
            if (tablette) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    CarteAccueil("Conditions météo", "Température, humidité et vent.", "Voir la météo", onMeteo, Modifier.weight(1f))
                    CarteAccueil("Mes profils", "Créez et modifiez les profils.", "Gérer les profils", onProfils, Modifier.weight(1f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CarteAccueil("Conditions météo", "Température, humidité et vent.", "Voir la météo", onMeteo)
                    CarteAccueil("Mes profils", "Créez et modifiez les profils.", "Gérer les profils", onProfils)
                }
            }
        }
        item { Text("Données météo : Open-Meteo", style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
private fun CarteAccueil(titre: String, texte: String, bouton: String, action: () -> Unit, modifier: Modifier = Modifier.fillMaxWidth()) {
    Card(modifier = modifier) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(titre, style = MaterialTheme.typography.titleLarge)
            Text(texte)
            Button(onClick = action) { Text(bouton) }
        }
    }
}

@Composable
fun EcranMeteo(vm: MeteoViewModel, tablette: Boolean = false) {
    // Au premier affichage, le ViewModel appelle l'API.
    LaunchedEffect(Unit) {
        if (vm.meteo == null && !vm.chargement && vm.erreurMeteo.isEmpty()) vm.actualiserMeteo()
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("ecran_meteo"),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Conditions météo", style = MaterialTheme.typography.headlineMedium) }
        item {
            var ouvert by remember { mutableStateOf(false) }
            Box {
                OutlinedButton(onClick = { ouvert = true }, modifier = Modifier.testTag("choix_ville")) {
                    Text("Ville : ${vm.ville.nom}")
                }
                DropdownMenu(expanded = ouvert, onDismissRequest = { ouvert = false }) {
                    Ville.values().forEach { ville ->
                        DropdownMenuItem(text = { Text(ville.nom) }, onClick = {
                            ouvert = false
                            vm.choisirVille(ville)
                        })
                    }
                }
            }
        }
        item { Button(onClick = vm::actualiserMeteo, enabled = !vm.chargement) { Text("Actualiser") } }
        if (vm.chargement) item { CircularProgressIndicator(); Text("Chargement…") }
        if (vm.erreurMeteo.isNotEmpty()) item {
            Text(vm.erreurMeteo, color = MaterialTheme.colorScheme.error)
        }
        val donnees = vm.meteo
        if (donnees != null) item { CarteMeteo(donnees, tablette) }
        item { Text("Source : Open-Meteo (données de modèles météorologiques)", style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
fun CarteMeteo(meteo: Meteo, tablette: Boolean = false) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(descriptionMeteo(meteo.code), style = MaterialTheme.typography.titleLarge)
            Text("${meteo.temperature} °C", style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.primary)
            val humidite = "Humidité : ${meteo.humidite} %"
            val vent = "Vent : ${meteo.vent} km/h"
            if (tablette) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    Text(humidite); Text(vent)
                }
            } else {
                Text(humidite); Text(vent)
            }
            Text("Heure locale : ${meteo.time.replace('T', ' ')}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
