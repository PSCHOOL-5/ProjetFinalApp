package gg.techinfo.p56

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import gg.techinfo.p56.ui.theme.ProjetVideTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = AppDatabase.getDatabase(this).userDao()
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MeteoViewModel(DepotMeteo(), dao) as T
            }
        }
        setContent {
            ProjetVideTheme {
                val vm: MeteoViewModel = viewModel(factory = factory)
                ApplicationMeteo(vm)
            }
        }
    }
}

enum class Ecran(val route: String, val titre: String, val symbole: String) {
    ACCUEIL("accueil", "Accueil", "⌂"),
    METEO("meteo", "Météo", "☀"),
    PROFILS("profils", "Profils", "●")
}

@Composable
fun ApplicationMeteo(vm: MeteoViewModel) {
    val navController = rememberNavController()
    val entree by navController.currentBackStackEntryAsState()
    val route = entree?.destination?.route ?: Ecran.ACCUEIL.route
    val naviguer: (Ecran) -> Unit = { ecran ->
        navController.navigate(ecran.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
            val tablette = maxWidth >= 600.dp
            Row(Modifier.fillMaxSize()) {
                if (tablette) {
                    NavigationRail(modifier = Modifier.testTag("navigation_rail")) {
                        Ecran.values().forEach { ecran ->
                            NavigationRailItem(
                                selected = route == ecran.route,
                                onClick = { naviguer(ecran) },
                                icon = { Text(ecran.symbole) },
                                label = { Text(ecran.titre) },
                                modifier = Modifier.testTag("nav_${ecran.route}")
                            )
                        }
                    }
                }
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    NavHost(
                        navController = navController,
                        startDestination = Ecran.ACCUEIL.route,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(Ecran.ACCUEIL.route) {
                            EcranAccueil(onMeteo = { naviguer(Ecran.METEO) },
                                onProfils = { naviguer(Ecran.PROFILS) },
                                tablette = tablette)
                        }
                        composable(Ecran.METEO.route) { EcranMeteo(vm, tablette) }
                        composable(Ecran.PROFILS.route) { EcranProfils(vm, tablette) }
                    }
                    if (!tablette) {
                        NavigationBar(modifier = Modifier.testTag("navigation_bar")) {
                            Ecran.values().forEach { ecran ->
                                NavigationBarItem(
                                    selected = route == ecran.route,
                                    onClick = { naviguer(ecran) },
                                    icon = { Text(ecran.symbole) },
                                    label = { Text(ecran.titre) },
                                    modifier = Modifier.testTag("nav_${ecran.route}")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
