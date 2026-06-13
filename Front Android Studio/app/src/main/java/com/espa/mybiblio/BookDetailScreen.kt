package com.espa.mybiblio

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.espa.mybiblio.data.remote.BookRemoteModel
import com.espa.mybiblio.data.remote.RetrofitClient
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailScreen(bookId: String?, onBack: () -> Unit) {
    var remoteBook by remember { mutableStateOf<BookRemoteModel?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    // Fallback sur mockBooks si non trouvé sur API
    val book = mockBooks.find { it.id == bookId } ?: mockBooks[0]

    val numericId = remember(bookId) { bookId?.toIntOrNull() }

    LaunchedEffect(bookId) {
        if (numericId != null) {
            try {
                remoteBook = RetrofitClient.api.getBook(numericId)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        } else if (bookId != null) {
            Toast.makeText(context, "ID de livre invalide : $bookId", Toast.LENGTH_SHORT).show()
            isLoading = false
        }
    }

    // On considère le livre disponible par défaut s'il n'est pas encore chargé
    val isAvailable = remoteBook?.available ?: true
    var isFavorite by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Détails du livre", fontWeight = FontWeight.Bold, color = Color(0xFF004D73)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color(0xFF004D73))
                    }
                },
                actions = {
                    IconButton(onClick = { 
                        isFavorite = !isFavorite
                        Toast.makeText(context, if(isFavorite) "Ajouté aux favoris" else "Retiré des favoris", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Wishlist",
                            tint = if (isFavorite) Color.Red else Color(0xFF004D73)
                        )
                    }
                    IconButton(onClick = { 
                        val sendIntent: android.content.Intent = android.content.Intent().apply {
                            action = android.content.Intent.ACTION_SEND
                            putExtra(android.content.Intent.EXTRA_TEXT, "Regarde ce livre sur MyBiblio : ${remoteBook?.title ?: "Un super livre"}")
                            type = "text/plain"
                        }
                        val shareIntent = android.content.Intent.createChooser(sendIntent, null)
                        context.startActivity(shareIntent)
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Export", tint = Color(0xFF004D73))
                    }
                }
            )
        },
        bottomBar = {
            Surface(modifier = Modifier.fillMaxWidth(), shadowElevation = 16.dp) {
                Row(
                    modifier = Modifier.padding(16.dp).navigationBarsPadding(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // On affiche le bouton Emprunter ou Réserver
                    val buttonColor = if (isAvailable) Color(0xFF004D73) else Color(0xFFB08900)
                    val buttonText = if (isAvailable) "Emprunter" else "Réserver"
                    val buttonIcon = if (isAvailable) Icons.Default.MenuBook else Icons.Default.Bookmark

                    Button(
                        onClick = {
                            if (numericId == null) {
                                Toast.makeText(context, "ID invalide", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            scope.launch {
                                try {
                                    val response = if (isAvailable) {
                                        RetrofitClient.api.borrowBook(mapOf("book_id" to numericId))
                                    } else {
                                        RetrofitClient.api.reserveBook(mapOf("book_id" to numericId))
                                    }

                                    if (response.isSuccessful) {
                                        Toast.makeText(context, "Succès !", Toast.LENGTH_SHORT).show()
                                        onBack()
                                    } else {
                                        // On affiche le code d'erreur du serveur
                                        Toast.makeText(context, "Erreur serveur : ${response.code()}", Toast.LENGTH_SHORT).show()
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Erreur réseau : ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = buttonColor)
                    ) {
                        Icon(buttonIcon, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(buttonText, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding).verticalScroll(rememberScrollState()).padding(16.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(320.dp).clip(RoundedCornerShape(12.dp))) {
                AsyncImage(
                    model = remoteBook?.cover ?: book.coverUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Surface(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                    color = Color.White,
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val color = if (isAvailable) Color(0xFF2D6A4F) else Color(0xFFC94C4C)
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isAvailable) "Disponible" else "Indisponible", color = color, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = remoteBook?.title ?: book.title,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 34.sp
            )
            Text(
                text = remoteBook?.author?.name ?: book.author,
                fontSize = 18.sp,
                color = Color(0xFFB08900),
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoCard(label = "CATÉGORIE", value = remoteBook?.category?.name ?: book.genre, icon = Icons.Default.Category, modifier = Modifier.weight(1f))
                InfoCard(label = "ANNÉE", value = (remoteBook?.year ?: book.year).toString(), icon = Icons.Default.CalendarToday, modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Avis des lecteurs
            Text("Avis des lecteurs", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(16.dp))

            val reviews = remoteBook?.reviews ?: emptyList()
            if (reviews.isEmpty()) {
                Text("Aucun avis pour le moment.", color = Color.Gray, fontSize = 14.sp)
            } else {
                reviews.forEach { review ->
                    ReviewItem(review)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Ajouter un avis
            var rating by remember { mutableStateOf(5) }
            var comment by remember { mutableStateOf("") }
            
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shape = RoundedCornerShape(12.dp),
                shadowElevation = 1.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Donnez votre avis", fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.padding(vertical = 8.dp)) {
                        repeat(5) { index ->
                            IconButton(onClick = { rating = index + 1 }) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    tint = if (index < rating) Color(0xFFFFE169) else Color.LightGray
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        placeholder = { Text("Votre commentaire...") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (numericId == null) return@Button
                            scope.launch {
                                try {
                                    val response = RetrofitClient.api.addReview(
                                        numericId,
                                        mapOf("rating" to rating, "comment" to comment)
                                    )
                                    if (response.isSuccessful) {
                                        Toast.makeText(context, "Avis envoyé !", Toast.LENGTH_SHORT).show()
                                        // Recharger le livre pour voir l'avis
                                        remoteBook = RetrofitClient.api.getBook(numericId)
                                        comment = ""
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Erreur lors de l'envoi", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.align(Alignment.End),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF004D73))
                    ) {
                        Text("Publier")
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun ReviewItem(review: com.espa.mybiblio.data.remote.ReviewRemoteModel) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFFF8F9FA),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(review.user?.name ?: "Utilisateur", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.weight(1f))
                Row {
                    repeat(review.rating) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFE169), modifier = Modifier.size(14.dp))
                    }
                }
            }
            if (!review.comment.isNullOrEmpty()) {
                Text(review.comment, fontSize = 13.sp, color = Color.DarkGray, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
fun InfoCard(label: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = Color(0xFFF1F3F5),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp), tint = Color(0xFF004D73))
            Spacer(modifier = Modifier.height(8.dp))
            Text(label, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
            Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, color = Color.DarkGray)
        }
    }
}
