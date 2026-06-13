package com.espa.mybiblio

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.espa.mybiblio.data.remote.BookRemoteModel
import com.espa.mybiblio.data.remote.RetrofitClient
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProcessLoanScreen(
    bookId: String?,
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    var memberId by remember { mutableStateOf("") }
    var bookInfo by remember { mutableStateOf<BookRemoteModel?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isProcessing by remember { mutableStateOf(false) }
    var isScanningMember by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    if (isScanningMember) {
        QRScannerScreen(
            onBack = { isScanningMember = false },
            onScanSuccess = { res ->
                memberId = res
                isScanningMember = false
            }
        )
        return
    }

    LaunchedEffect(bookId) {
        if (bookId != null) {
            try {
                val id = bookId.toIntOrNull() ?: 0
                bookInfo = RetrofitClient.api.getBook(id)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Finaliser l'Emprunt") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { paddingValues: PaddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F3F5))
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2D6A4F))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Livre identifié :", fontSize = 12.sp, color = Color.Gray)
                                Text(bookInfo?.title ?: "Livre inconnu", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text("ID: $bookId", fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        "À qui prêter ce livre ?",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = memberId,
                        onValueChange = { memberId = it },
                        label = { Text("ID du Membre") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { isScanningMember = true }) {
                                Icon(Icons.Default.QrCodeScanner, contentDescription = "Scanner")
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (memberId.isNotEmpty()) {
                                isProcessing = true
                                scope.launch {
                                    try {
                                        val bId = bookId?.toIntOrNull() ?: 0
                                        val mId = memberId.toIntOrNull() ?: 0
                                        val response = RetrofitClient.api.borrowBook(
                                            mapOf("book_id" to bId, "user_id" to mId)
                                        )
                                        if (response.isSuccessful) {
                                            Toast.makeText(context, "Emprunt validé !", Toast.LENGTH_LONG).show()
                                            onSuccess()
                                        } else {
                                            Toast.makeText(context, "Erreur : ${response.code()}", Toast.LENGTH_SHORT).show()
                                        }
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Erreur réseau", Toast.LENGTH_SHORT).show()
                                    } finally {
                                        isProcessing = false
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF004D73)),
                        enabled = !isProcessing
                    ) {
                        if (isProcessing) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        else Text("Confirmer l'emprunt", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
