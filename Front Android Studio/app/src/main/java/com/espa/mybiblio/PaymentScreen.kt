package com.espa.mybiblio

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(onMenuClick: () -> Unit = {}) {
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Paiements", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8F9FA))
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
// ...
        // Carte Solde Actuel
        Surface(
            color = Color(0xFF004D73),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Solde actuel à payer", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                Text("15 000 Ar", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Échéance : 05 Novembre 2024", color = Color.White, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFE169)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Payments, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Payer maintenant", color = Color.Black, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Télécharger le relevé")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Mode de Paiement
        SectionTitle("Mode de paiement")
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            shadowElevation = 1.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = Color(0xFFF1F3F5), shape = RoundedCornerShape(4.dp), modifier = Modifier.size(40.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("M", fontWeight = FontWeight.Black, color = Color(0xFF004D73))
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Mvola / Orange Money", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Par défaut", color = Color.Gray, fontSize = 12.sp)
                    }
                }
                TextButton(onClick = { }, contentPadding = PaddingValues(0.dp)) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Modifier la méthode", fontSize = 13.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Info Prochain prélèvement
        Surface(
            color = Color(0xFFFFF9E6),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(12.dp)) {
                Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFFFFE169), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Prochain prélèvement", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Automatique le 01 Nov 2024 (15 000 Ar)", fontSize = 12.sp, color = Color.DarkGray)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Historique
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            SectionTitle("Historique des transactions")
            Text("Voir tout", color = Color(0xFF004D73), fontSize = 12.sp, modifier = Modifier.clickable { })
        }
        
        Surface(color = Color.White, shape = RoundedCornerShape(12.dp), shadowElevation = 1.dp) {
            Column {
                TransactionHeader()
                TransactionItem("15 Oct 2024", "Cotisation Adulte", "15 000 Ar", Icons.Default.Description)
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFF1F3F5))
                TransactionItem("02 Oct 2024", "Amende de retard", "2 000 Ar", Icons.Default.Warning, isAlert = true, bookTitle = "Le Petit Prince")
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFF1F3F5))
                TransactionItem("15 Sep 2024", "Cotisation Adulte", "15 000 Ar", Icons.Default.Description)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Promo Premium
        Surface(
            color = Color(0xFFFFE169),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Icon(Icons.Default.StarBorder, contentDescription = null, tint = Color.DarkGray)
                Spacer(modifier = Modifier.height(12.dp))
                Text("Passez au Premium", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Accès illimité aux ouvrages spécialisés et aide à la recherche pour seulement 20 000 Ar.", fontSize = 13.sp, color = Color.DarkGray)
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF605E1C)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("EN SAVOIR PLUS", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}
}

@Composable
fun SectionTitle(text: String) {
    Text(text, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF004D73), modifier = Modifier.padding(vertical = 12.dp))
}

@Composable
fun TransactionHeader() {
    Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFF8F9FA)).padding(16.dp)) {
        Text("DATE", modifier = Modifier.weight(1f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        Text("TYPE", modifier = Modifier.weight(2f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        Text("MONTANT", modifier = Modifier.align(Alignment.CenterVertically), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
    }
}

@Composable
fun TransactionItem(date: String, type: String, amount: String, icon: ImageVector, isAlert: Boolean = false, bookTitle: String? = null) {
    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(date, modifier = Modifier.weight(1f), fontSize = 12.sp, color = Color.DarkGray)
        Row(modifier = Modifier.weight(2f), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = if (isAlert) Color(0xFFC94C4C) else Color(0xFF2E678E), modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(type, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                if (bookTitle != null) Text(bookTitle, fontSize = 10.sp, color = Color.Gray)
            }
        }
        Text(amount, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}
