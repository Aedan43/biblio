package com.espa.mybiblio

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.espa.mybiblio.data.remote.LoanRemoteModel
import com.espa.mybiblio.data.remote.RetrofitClient
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onMenuClick: () -> Unit = {},
    userRole: String?, // "membre" ou "bibliothecaire"
    onLogout: () -> Unit,
    onNavigateToDigitalCard: (String) -> Unit,
    onNavigateToWishlist: () -> Unit,
    onNavigateToImport: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    
    var isLoading by remember { mutableStateOf(false) }
    var loans by remember { mutableStateOf<List<LoanRemoteModel>>(emptyList()) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var profilePhotoUri by remember { mutableStateOf<Uri?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            profilePhotoUri = uri
            scope.launch {
                try {
                    val file = uriToFile(context, uri)
                    val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                    val body = MultipartBody.Part.createFormData("photo", file.name, requestFile)
                    val response = RetrofitClient.api.updateProfilePhoto(body)
                    if (response.isSuccessful) {
                        Toast.makeText(context, "Photo mise à jour !", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Erreur lors de l'upload", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        if (userRole == "membre") {
            try {
                loans = RetrofitClient.api.getLoans()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    val activeCount = loans.count { it.status == "active" }
    val totalFines = loans.sumOf { it.late_fee }
    val isLibrarian = userRole == "bibliothecaire"

    if (showPasswordDialog) {
        ChangePasswordDialog(
            onDismiss = { showPasswordDialog = false },
            onConfirm = { old, new -> 
                scope.launch {
                    try {
                        val response = RetrofitClient.api.changePassword(mapOf("old_password" to old, "new_password" to new))
                        if (response.isSuccessful) {
                            Toast.makeText(context, "Mot de passe modifié", Toast.LENGTH_SHORT).show()
                            showPasswordDialog = false
                        } else {
                            Toast.makeText(context, "Erreur lors de la modification", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(context, "Erreur réseau", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isLibrarian) "Espace Bibliothécaire" else "Mon Profil", fontWeight = FontWeight.Bold, color = Color(0xFF004D73)) },
                navigationIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color(0xFF004D73))
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Settings, contentDescription = null, tint = Color(0xFF004D73))
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF1F3F5))
                .verticalScroll(scrollState)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile Header
            Box(contentAlignment = Alignment.BottomEnd) {
                AsyncImage(
                    model = profilePhotoUri ?: (if (isLibrarian) "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&q=80&w=200" 
                            else "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&q=80&w=200"),
                    contentDescription = "Photo de profil",
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, Color.LightGray, RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
                Surface(
                    color = Color(0xFF004D73),
                    shape = CircleShape,
                    modifier = Modifier
                        .size(32.dp)
                        .offset(x = 8.dp, y = 8.dp)
                        .border(2.dp, Color.White, CircleShape)
                        .clickable { photoPickerLauncher.launch("image/*") }
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.padding(6.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(if (isLibrarian) "Sarah Bernard" else "Jean Dupont", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(if (isLibrarian) "s.bernard@mybiblio.com" else "jean.dupont@email.com", fontSize = 14.sp, color = Color.Gray)

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                color = if (isLibrarian) Color(0xFF004D73) else Color(0xFFFFE169),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (isLibrarian) "BIBLIOTHÉCAIRE" else "LECTEUR",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isLibrarian) Color.White else Color.Black
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Stats Row adaptative
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (isLibrarian) {
                    StatBox(label = "LIVRES GÉRÉS", value = "2,450", icon = Icons.Default.MenuBook, modifier = Modifier.weight(1f))
                    StatBox(label = "ACTIONS JOUR", value = "42", icon = Icons.Default.Bolt, modifier = Modifier.weight(1f), color = Color(0xFF2E678E), isDark = true)
                } else {
                    StatBox(label = "AMENDES", value = "${String.format("%.2f", totalFines)}€", icon = Icons.Default.Payments, modifier = Modifier.weight(1f), color = if (totalFines > 0) Color(0xFFC94C4C) else Color(0xFFE9ECEF), isDark = totalFines > 0)
                    StatBox(label = "PRÊTS ACTIFS", value = activeCount.toString(), icon = Icons.Default.LibraryBooks, modifier = Modifier.weight(1f), color = Color(0xFF2E678E), isDark = true)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Menu Items adaptatifs
            SectionHeader(if (isLibrarian) "Gestion & Administration" else "Ma Bibliothèque")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 1.dp
            ) {
                Column {
                    if (isLibrarian) {
                        ProfileMenuItem("Gestion du Stock", "Ajouter ou modifier des livres", Icons.Default.Inventory, onClick = {})
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFF1F3F5))
                        ProfileMenuItem("Importation Masse", "Fichiers Excel/CSV", Icons.Default.Description, onClick = onNavigateToImport)
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFF1F3F5))
                        ProfileMenuItem("Statistiques", "Rapports et analyses", Icons.Default.BarChart)
                    } else {
                        ProfileMenuItem("Ma Liste de Souhaits", "Vos lectures prévues", Icons.Default.FavoriteBorder, onClick = onNavigateToWishlist)
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFF1F3F5))
                        ProfileMenuItem("Ma Carte Digitale", "Scanner pour accès", Icons.Default.QrCode, onClick = { onNavigateToDigitalCard("BIB-992034") })
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFF1F3F5))
                        ProfileMenuItem("Historique des prêts", "Livres déjà rendus", Icons.Default.History)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            
            SectionHeader("Sécurité")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 1.dp
            ) {
                Column {
                    ProfileMenuItem("Changer le mot de passe", "Modifier votre accès", Icons.Default.Lock, onClick = { showPasswordDialog = true })
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFF1F3F5))
                    ProfileMenuItem("Confidentialité", "Gestion des données", Icons.Default.Security)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Bouton Déconnexion
            Button(
                onClick = {
                    isLoading = true
                    scope.launch {
                        try { RetrofitClient.api.logout() } catch (e: Exception) {}
                        RetrofitClient.clearToken()
                        isLoading = false
                        onLogout()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC94C4C).copy(alpha = 0.1f))
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color(0xFFC94C4C), modifier = Modifier.size(24.dp))
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Color(0xFFC94C4C))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Déconnexion", fontWeight = FontWeight.Bold, color = Color(0xFFC94C4C))
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun ChangePasswordDialog(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var oldPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Changer le mot de passe", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = oldPass, onValueChange = { oldPass = it }, label = { Text("Ancien mot de passe") }, shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = newPass, onValueChange = { newPass = it }, label = { Text("Nouveau mot de passe") }, shape = RoundedCornerShape(12.dp))
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(oldPass, newPass) }) { Text("Confirmer", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}

@Composable
fun StatBox(label: String, value: String, icon: ImageVector, modifier: Modifier, color: Color = Color(0xFFE9ECEF), isDark: Boolean = false) {
    Surface(
        modifier = modifier.height(100.dp),
        color = color,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(icon, contentDescription = null, tint = if (isDark) Color.White.copy(alpha = 0.7f) else Color.Gray, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.weight(1f))
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = if (isDark) Color.White else Color.Black)
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color.White.copy(alpha = 0.8f) else Color.Gray)
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF004D73),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 12.dp)
    )
}

@Composable
fun ProfileMenuItem(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(color = Color(0xFFF1F3F5), shape = RoundedCornerShape(10.dp), modifier = Modifier.size(40.dp)) {
            Icon(icon, contentDescription = null, tint = Color(0xFF004D73), modifier = Modifier.padding(10.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(subtitle, fontSize = 12.sp, color = Color.Gray)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
    }
}

private fun uriToFile(context: android.content.Context, uri: Uri): File {
    val inputStream = context.contentResolver.openInputStream(uri)
    val file = File(context.cacheDir, "temp_profile_${System.currentTimeMillis()}.jpg")
    val outputStream = FileOutputStream(file)
    inputStream?.copyTo(outputStream)
    inputStream?.close()
    outputStream.close()
    return file
}
