package com.espa.mybiblio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MembershipScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Adhésion & Tarifs", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Choisissez votre formule",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF004D73)
            )
            Text(
                text = "Accédez à des milliers d'ouvrages et profitez de services exclusifs.",
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            MembershipCard(
                title = "Étudiant / Scolaire",
                price = "5€ / an",
                features = listOf("Emprunt de 3 livres", "Accès médiathèque", "Wifi gratuit"),
                color = Color(0xFFFFE169)
            )

            Spacer(modifier = Modifier.height(16.dp))

            MembershipCard(
                title = "Standard",
                price = "15€ / an",
                features = listOf("Emprunt de 5 livres", "Accès médiathèque", "Réservation en ligne", "Wifi gratuit"),
                color = Color(0xFF004D73),
                isDark = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            MembershipCard(
                title = "Famille",
                price = "25€ / an",
                features = listOf("Emprunt de 10 livres", "4 membres inclus", "Tous services inclus"),
                color = Color(0xFFDEE2E6)
            )

            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF004D73))
            ) {
                Text("Retour à l'inscription", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun MembershipCard(title: String, price: String, features: List<String>, color: Color, isDark: Boolean = false) {
    Surface(
        color = color,
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = if (isDark) Color.White else Color.Black)
                Text(price, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = if (isDark) Color.White else Color.Black)
            }
            Spacer(modifier = Modifier.height(16.dp))
            features.forEach { feature ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = if (isDark) Color.White.copy(alpha = 0.7f) else Color.DarkGray, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(feature, fontSize = 14.sp, color = if (isDark) Color.White.copy(alpha = 0.9f) else Color.DarkGray)
                }
            }
        }
    }
}
