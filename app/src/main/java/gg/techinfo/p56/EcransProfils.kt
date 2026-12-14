package gg.techinfo.p56

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import java.io.ByteArrayOutputStream

@Composable
fun EcranProfils(vm: MeteoViewModel, tablette: Boolean = false) {
    var aSupprimer by remember { mutableStateOf<Profil?>(null) }
    val edition = vm.edition
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("ecran_profils"),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Mes profils", style = MaterialTheme.typography.headlineMedium) }
        if (vm.erreurProfil.isNotEmpty()) item {
            Text(vm.erreurProfil, color = MaterialTheme.colorScheme.error)
        }
        if (vm.operationProfil) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        if (edition != null) {
            item { FormulaireProfil(vm, edition, tablette) }
        } else {
            item { Button(onClick = vm::nouveauProfil, enabled = !vm.operationProfil) { Text("Ajouter un profil") } }
            if (vm.profils.isEmpty() && !vm.operationProfil) item { Text("Aucun profil enregistré.") }
            items(vm.profils, key = { it.id }) { profil ->
                CarteProfil(profil, !vm.operationProfil,
                    onModifier = { vm.modifierProfil(profil) }, onSupprimer = { aSupprimer = profil })
            }
        }
    }
    aSupprimer?.let { profil ->
        AlertDialog(
            onDismissRequest = { aSupprimer = null },
            title = { Text("Supprimer le profil ?") },
            text = { Text("Voulez-vous supprimer ${profil.nom} ?") },
            confirmButton = { TextButton(onClick = { vm.supprimerProfil(profil); aSupprimer = null }) { Text("Confirmer") } },
            dismissButton = { TextButton(onClick = { aSupprimer = null }) { Text("Annuler") } }
        )
    }
}

@Composable
fun CarteProfil(profil: Profil, actif: Boolean = true, onModifier: () -> Unit, onSupprimer: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PhotoProfil(profil.photo, Modifier.size(64.dp))
                Column(Modifier.weight(1f)) {
                    Text(profil.nom, style = MaterialTheme.typography.titleLarge)
                    Text("Rôle : ${profil.role.libelle}")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onModifier, enabled = actif) { Text("Modifier") }
                TextButton(onClick = onSupprimer, enabled = actif) { Text("Supprimer", color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}

@Composable
private fun FormulaireProfil(vm: MeteoViewModel, profil: Profil, tablette: Boolean) {
    val contexte = LocalContext.current
    var menuOuvert by remember { mutableStateOf(false) }
    var erreurPhoto by remember { mutableStateOf("") }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) { vm.changerPhoto(encodeJpegToBase64(bitmap)); erreurPhoto = "" }
    }
    val galerie = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            try {
                // Limiter la taille de la photo stockée en base64 dans ROOM.
                val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                contexte.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
                var facteur = 1
                while (maxOf(options.outWidth, options.outHeight) / facteur > 512) facteur *= 2
                val bitmap = contexte.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = facteur })
                }
                if (bitmap != null) { vm.changerPhoto(encodeJpegToBase64(bitmap)); erreurPhoto = "" }
                else erreurPhoto = "Photo illisible."
            } catch (e: Exception) { erreurPhoto = "Impossible de lire cette photo." }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(if (profil.id == 0) "Nouveau profil" else "Modifier le profil", style = MaterialTheme.typography.titleLarge)
        if (tablette) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                PhotoProfil(profil.photo, Modifier.size(120.dp))
                OutlinedTextField(value = profil.nom, onValueChange = vm::changerNom,
                    label = { Text("Nom complet") }, singleLine = true, modifier = Modifier.weight(1f).testTag("champ_nom"), enabled = !vm.operationProfil)
            }
        } else {
            PhotoProfil(profil.photo, Modifier.size(120.dp))
            OutlinedTextField(value = profil.nom, onValueChange = vm::changerNom,
                label = { Text("Nom complet") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("champ_nom"), enabled = !vm.operationProfil)
        }
        OutlinedButton(enabled = !vm.operationProfil, onClick = {
            try { camera.launch(null) } catch (e: Exception) { erreurPhoto = "Caméra indisponible. Choisissez une image." }
        }) { Text("Prendre une photo") }
        OutlinedButton(enabled = !vm.operationProfil, onClick = { galerie.launch("image/*") }) { Text("Choisir une image") }
        if (erreurPhoto.isNotEmpty()) Text(erreurPhoto, color = MaterialTheme.colorScheme.error)
        Box {
            OutlinedButton(enabled = !vm.operationProfil, onClick = { menuOuvert = true }) { Text("Rôle : ${profil.role.libelle}") }
            DropdownMenu(expanded = menuOuvert, onDismissRequest = { menuOuvert = false }) {
                Role.values().forEach { role ->
                    DropdownMenuItem(text = { Text(role.libelle) }, onClick = { vm.changerRole(role); menuOuvert = false })
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = vm::sauvegarderProfil, enabled = vm.profilValide() && !vm.operationProfil) { Text("Sauvegarder") }
            TextButton(onClick = vm::annuler, enabled = !vm.operationProfil) { Text("Annuler") }
        }
    }
}

@Composable
private fun PhotoProfil(photo: String, modifier: Modifier) {
    val bitmap = remember(photo) { decodeBase64ToBitmap(photo) }
    if (bitmap != null) {
        Image(bitmap.asImageBitmap(), contentDescription = "Photo du profil", contentScale = ContentScale.Crop,
            modifier = modifier.clip(RoundedCornerShape(12.dp)))
    } else {
        Surface(modifier = modifier, shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
            Box(contentAlignment = Alignment.Center) { Text("Photo") }
        }
    }
}

// Fonctions reprises du principe d'encodage JPEG/Base64 du projet ROOM.
fun encodeJpegToBase64(bitmap: Bitmap): String {
    val flux = ByteArrayOutputStream()
    val ratio = minOf(1f, 256f / maxOf(bitmap.width, bitmap.height))
    val image = if (ratio < 1f) Bitmap.createScaledBitmap(bitmap,
        maxOf(1, (bitmap.width * ratio).toInt()), maxOf(1, (bitmap.height * ratio).toInt()), true) else bitmap
    image.compress(Bitmap.CompressFormat.JPEG, 80, flux)
    return Base64.encodeToString(flux.toByteArray(), Base64.NO_WRAP)
}

fun decodeBase64ToBitmap(photo: String): Bitmap? = try {
    val octets = Base64.decode(photo, Base64.DEFAULT)
    BitmapFactory.decodeByteArray(octets, 0, octets.size)
} catch (e: Exception) { null }
