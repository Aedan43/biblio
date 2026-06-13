package com.espa.mybiblio

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AssignmentReturn
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.espa.mybiblio.data.remote.RetrofitClient
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibrarianDashboardScreen(
    onMenuClick: () -> Unit,
    onNavigateToAddBook: () -> Unit,
    onNavigateToScan: (String) -> Unit,
    onNavigateToImport: () -> Unit,
    onLogout: () -> Unit
) {
    val scrollState = rememberScrollState()
    var stats by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    LaunchedEffect(Unit) {
        try {
            stats = RetrofitClient.api.getLibrarianStats()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onMenuClick) {
                Icon(Icons.Default.Menu, contentDescription = null, tint = Color(0xFF004D73))
            }
            Text("Bibliothèque", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF004D73))
            Box {
                Icon(Icons.Default.NotificationsNone, contentDescription = null, tint = Color(0xFF004D73))
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color.Red).align(Alignment.TopEnd))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("Tableau de Bord", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        
        Spacer(modifier = Modifier.height(24.dp))

        LibrarianStatCard("Total des Emprunts", stats["total_loans"] ?: "...", Icons.AutoMirrored.Filled.LibraryBooks, Color(0xFF004D73), badge = stats["loans_trend"])
        Spacer(modifier = Modifier.height(12.dp))
        LibrarianStatCard("Livres en retard", stats["overdue_books"] ?: "...", Icons.Default.Warning, Color(0xFFF8D7DA), contentColor = Color(0xFF721C24))
        
        Spacer(modifier = Modifier.height(32.dp))
        Text("Actions Rapides", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        
        QuickActionRow("Valider un emprunt", Icons.Default.CheckCircle, Color(0xFF004D73), { onNavigateToScan("loan") })
        QuickActionRow("Enregistrer un retour", Icons.AutoMirrored.Filled.AssignmentReturn, Color(0xFFFFE169), { onNavigateToScan("return") }, Color.Black)
        QuickActionRow("Ajouter un livre", Icons.Default.AddBox, Color(0xFFE9ECEF), onNavigateToAddBook, Color.Black)

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth().height(180.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Box {
                AsyncImage(
                    model = "https://images.unsplash.com/photo-1507842217343-583bb7270b66?auto=format&fit=crop&q=80&w=1000",
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)).padding(20.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Text("Médiathèque Numérique", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun LibrarianStatCard(title: String, value: String, icon: ImageVector, backgroundColor: Color, contentColor: Color = Color.White, badge: String? = null) {
    Surface(modifier = Modifier.fillMaxWidth(), color = backgroundColor, shape = RoundedCornerShape(16.dp), shadowElevation = 2.dp) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Icon(icon, contentDescription = null, tint = contentColor.copy(alpha = 0.7f), modifier = Modifier.size(28.dp))
                if (badge != null) {
                    Surface(color = Color.White.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp)) {
                        Text(badge, color = contentColor, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(title, color = contentColor.copy(alpha = 0.8f), fontSize = 15.sp)
            Text(value, color = contentColor, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
fun QuickActionRow(title: String, icon: ImageVector, bgColor: Color, onClick: () -> Unit, textColor: Color = Color.White) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { onClick() },
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 1.dp
    ) {
        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = textColor, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(title, color = textColor, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), fontSize = 16.sp)
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = textColor)
        }
    }
}
