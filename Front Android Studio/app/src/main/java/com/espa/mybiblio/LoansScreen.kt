package com.espa.mybiblio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.espa.mybiblio.data.remote.LoanRemoteModel
import com.espa.mybiblio.data.remote.RetrofitClient
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun LoansScreen(onMenuClick: () -> Unit, onScanClick: () -> Unit) {
    var loans by remember { mutableStateOf<List<LoanRemoteModel>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        try {
            loans = RetrofitClient.api.getLoans()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoading = false
        }
    }

    val activeLoans = loans.filter { it.status == "active" }
    val overdueLoans = activeLoans.filter {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val loanDate = sdf.parse(it.loan_date)
            if (loanDate != null) {
                val calendar = Calendar.getInstance()
                calendar.time = loanDate
                calendar.add(Calendar.DAY_OF_YEAR, 14) // 14 jours de prêt
                calendar.time.before(Date())
            } else false
        } catch (e: Exception) {
            false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
            .padding(horizontal = 16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onMenuClick) {
                Icon(Icons.Default.Menu, contentDescription = null)
            }
            Text(
                text = "Mes Emprunts",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF004D73)
            )
            IconButton(onClick = { }) {
                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.clip(CircleShape).background(Color(0xFFDEE2E6)))
            }
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF004D73))
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StatCard(label = "Prêts actifs", value = activeLoans.size.toString(), color = Color(0xFF004D73), modifier = Modifier.weight(1f))
                StatCard(label = "En retard", value = overdueLoans.size.toString(), color = if (overdueLoans.isNotEmpty()) Color(0xFFC94C4C) else Color(0xFFDEE2E6), textColor = if (overdueLoans.isNotEmpty()) Color.White else Color.Gray, modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(24.dp))

            Box(modifier = Modifier.weight(1f)) {
                if (loans.isEmpty()) {
                    EmptyLoansView()
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(loans, key = { it.id }) { loan ->
                            LoanItem(loan)
                        }
                    }
                }

                FloatingActionButton(
                    onClick = onScanClick,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                    containerColor = Color(0xFF004D73),
                    contentColor = Color.White,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.QrCodeScanner, contentDescription = "Scan")
                }
            }
        }
    }
}

@Composable
fun EmptyLoansView() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Aucun emprunt pour le moment", color = Color.Gray)
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { /* Aller au catalogue */ },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF004D73))
        ) {
            Text("Parcourir le catalogue")
        }
    }
}

@Composable
fun StatCard(label: String, value: String, color: Color, textColor: Color = Color.White, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = color,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, color = textColor.copy(alpha = 0.7f), fontSize = 12.sp)
            Text(value, color = textColor, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun LoanItem(loan: LoanRemoteModel) {
    val isOverdue = try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val loanDate = sdf.parse(loan.loan_date)
        if (loanDate != null) {
            val calendar = Calendar.getInstance()
            calendar.time = loanDate
            calendar.add(Calendar.DAY_OF_YEAR, 14)
            calendar.time.before(Date()) && loan.status == "active"
        } else false
    } catch (e: Exception) {
        false
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            AsyncImage(
                model = loan.book.cover,
                contentDescription = null,
                modifier = Modifier.size(width = 60.dp, height = 90.dp).clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(loan.book.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1)
                    val statusText = if (loan.status == "returned") "RETOURNÉ" else if (isOverdue) "EN RETARD" else "EN COURS"
                    val statusColor = if (loan.status == "returned") Color(0xFF2D6A4F) else if (isOverdue) Color(0xFFC94C4C) else Color(0xFFFFE169)
                    Surface(color = statusColor, shape = RoundedCornerShape(4.dp)) {
                        Text(statusText, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp), color = if (statusColor == Color(0xFFFFE169)) Color.Black else Color.White)
                    }
                }
                Text("Emprunté le : ${loan.loan_date}", color = Color.Gray, fontSize = 11.sp)
                
                if (loan.status == "active") {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        if (isOverdue) "Retard critique !" else "À retourner bientôt", 
                        color = if (isOverdue) Color(0xFFC94C4C) else Color.DarkGray, 
                        fontSize = 11.sp,
                        fontWeight = if (isOverdue) FontWeight.Bold else FontWeight.Normal
                    )
                } else {
                    Text("Retourné le : ${loan.return_date}", color = Color(0xFF2D6A4F), fontSize = 11.sp)
                }

                if (loan.late_fee > 0) {
                    Text("Amende : ${loan.late_fee}€", color = Color(0xFFC94C4C), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
