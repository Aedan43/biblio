package com.espa.mybiblio

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.espa.mybiblio.data.remote.BookRemoteModel
import com.espa.mybiblio.data.remote.LoanRemoteModel
import com.espa.mybiblio.data.remote.RetrofitClient
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    onMenuClick: () -> Unit,
    onBookClick: (String) -> Unit,
    onNavigateToCatalog: (String?) -> Unit,
    onNavigateToLoans: () -> Unit,
    onScanClick: () -> Unit
) {
    val scrollState = rememberScrollState()
    var loans by remember { mutableStateOf<List<LoanRemoteModel>>(emptyList()) }
    var books by remember { mutableStateOf<List<BookRemoteModel>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        // Charger les prêts
        try {
            loans = RetrofitClient.api.getLoans()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Charger les livres (Indépendant des prêts)
        try {
            val response = RetrofitClient.api.getBooks(perPage = 10)
            books = response.data
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoading = false
        }
    }

    val activeLoans = loans.filter { it.status == "active" }
    val overdueCount = activeLoans.count {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val loanDate = sdf.parse(it.loan_date)
            val calendar = Calendar.getInstance()
            calendar.time = loanDate
            calendar.add(Calendar.DAY_OF_YEAR, 14)
            calendar.time.before(Date())
        } catch (e: Exception) {
            false
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onScanClick,
                containerColor = Color(0xFF004D73),
                contentColor = Color.White,
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8F9FA))
                .verticalScroll(scrollState)
                .padding(bottom = 16.dp)
        ) {
            DashboardHeader(onMenuClick)

            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF004D73))
                }
            } else {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "Bonjour, Bibliophile !",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF212529)
                    )
                    Text(
                        text = "Que voulez-vous lire aujourd'hui ?",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DashboardStatCard(
                            title = "En cours",
                            value = activeLoans.size.toString(),
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            backgroundColor = Color(0xFF004D73),
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToLoans
                        )
                        DashboardStatCard(
                            title = "En retard",
                            value = overdueCount.toString(),
                            icon = Icons.Default.Warning,
                            backgroundColor = if (overdueCount > 0) Color(0xFFE63946) else Color(0xFFADB5BD),
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToLoans
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    SectionHeader(title = "Catégories", onSeeAll = { onNavigateToCatalog(null) })
                    CategoryRow(onCategoryClick = { onNavigateToCatalog(it) })

                    Spacer(modifier = Modifier.height(32.dp))

                    if (activeLoans.isNotEmpty()) {
                        SectionHeader(title = "Continuer la lecture", onSeeAll = onNavigateToLoans)
                        ContinueReadingRow(loans = activeLoans, onBookClick = onBookClick)
                        Spacer(modifier = Modifier.height(32.dp))
                    }

                    // Suggestions basées sur l'historique (Même catégorie que les prêts)
                    val favoriteCategory = loans.mapNotNull { it.book.category?.name }.groupBy { it }.maxByOrNull { it.value.size }?.key
                    val suggestions = if (favoriteCategory != null) {
                        books.filter { it.category?.name == favoriteCategory }.take(5)
                    } else {
                        books.shuffled().take(5)
                    }

                    if (suggestions.isNotEmpty()) {
                        SectionHeader(title = "Suggestions pour vous", onSeeAll = { onNavigateToCatalog(null) })
                        NewArrivalsRow(books = suggestions, onBookClick = onBookClick)
                        Spacer(modifier = Modifier.height(32.dp))
                    }

                    SectionHeader(title = "Nouveautés", onSeeAll = { onNavigateToCatalog(null) })
                    NewArrivalsRow(books = books, onBookClick = onBookClick)
                }
            }
        }
    }
}

@Composable
fun DashboardHeader(onMenuClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onMenuClick) {
            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color(0xFF495057))
        }
        IconButton(onClick = { }, modifier = Modifier.clip(CircleShape).background(Color.White)) {
            Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = Color(0xFF495057))
        }
    }
}

@Composable
fun DashboardStatCard(title: String, value: String, icon: ImageVector, backgroundColor: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.clickable { onClick() },
        color = backgroundColor,
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(value, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text(title, fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
        }
    }
}

@Composable
fun SectionHeader(title: String, onSeeAll: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212529))
        Text("Voir tout", fontSize = 14.sp, color = Color(0xFF004D73), fontWeight = FontWeight.Medium, modifier = Modifier.clickable { onSeeAll() })
    }
}

@Composable
fun CategoryRow(onCategoryClick: (String) -> Unit) {
    val categories = listOf(
        "Fiction" to Icons.Default.AutoStories,
        "Science" to Icons.Default.Science,
        "Histoire" to Icons.Default.History,
        "Art" to Icons.Default.Palette
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(categories) { (name, icon) ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onCategoryClick(name) }
            ) {
                Surface(
                    modifier = Modifier.size(60.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    shadowElevation = 1.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = Color(0xFF004D73))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(name, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun ContinueReadingRow(loans: List<LoanRemoteModel>, onBookClick: (String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(end = 16.dp)) {
        items(loans, key = { it.id }) { loan ->
            Card(
                modifier = Modifier.width(280.dp).clickable { onBookClick(loan.book.id.toString()) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(modifier = Modifier.padding(12.dp)) {
                    AsyncImage(
                        model = loan.book.cover,
                        contentDescription = null,
                        modifier = Modifier.size(width = 70.dp, height = 100.dp).clip(RoundedCornerShape(8.dp)).background(Color.LightGray),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(loan.book.title, fontWeight = FontWeight.Bold, maxLines = 1, fontSize = 14.sp)
                        Text(loan.book.author?.name ?: "Auteur", color = Color.Gray, fontSize = 12.sp)
                        Spacer(modifier = Modifier.weight(1f))
                        LinearProgressIndicator(
                            progress = { 0.4f }, // Valeur par défaut
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                            color = Color(0xFF004D73),
                            trackColor = Color(0xFFE9ECEF)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Dû le ${loan.loan_date}", fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun NewArrivalsRow(books: List<BookRemoteModel>, onBookClick: (String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(end = 16.dp)) {
        items(books, key = { it.id }) { book ->
            Column(modifier = Modifier.width(120.dp).clickable { onBookClick(book.id.toString()) }) {
                AsyncImage(
                    model = book.cover,
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(12.dp)).background(Color.LightGray),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(book.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                Text(book.author?.name ?: "Auteur", color = Color.Gray, fontSize = 11.sp, maxLines = 1)
            }
        }
    }
}
