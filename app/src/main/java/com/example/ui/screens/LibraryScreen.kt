package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LibraryBook

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    books: List<LibraryBook>,
    onAddBook: (String, String, String, String) -> Unit,
    onDeleteBook: (Int) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedBook by remember { mutableStateOf<LibraryBook?>(null) }
    var isNewBookDialogOpen by remember { mutableStateOf(false) }

    val filteredBooks = books.filter {
        it.title.contains(searchQuery, ignoreCase = true) ||
                it.author.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { isNewBookDialogOpen = true },
                containerColor = Color(0xFF0F6841),
                contentColor = Color.White,
                icon = { Icon(Icons.Default.Add, contentDescription = "Kitap Ekle") },
                text = { Text("Kitap Ekle", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("add_book_fab")
            )
        },
        modifier = Modifier.fillMaxSize().testTag("library_screen_scaffold")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF8FAFC)) //slate-50
        ) {
            // Header Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF0F6841), Color(0xFF0C5334))
                        )
                    )
                    .padding(horizontal = 24.dp, vertical = 24.dp)
            ) {
                Column {
                    Text(
                        text = "İslamî Kütüphane 📚",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Telif hakkı bulunmayan tefsir, hadis ve temel eserleri okuyun veya kendi kitaplarınızı ekleyin.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // Search and Statistics Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Kitap adı veya yazar ara...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Ara") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Temizle")
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF0F6841),
                        focusedLabelColor = Color(0xFF0F6841),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("library_search_input"),
                    shape = RoundedCornerShape(16.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kütüphanenizde ${books.size} kitap var",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF64748B)
                    )
                }
            }

            // Books List
            if (filteredBooks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = "No Books",
                            tint = Color(0xFFCBD5E1),
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "Aradığınız kriterde kitap bulunamadı",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Arama kriterini değiştirebilir veya aşağıdan kendi kitabınızı ekleyebilirsiniz.",
                            fontSize = 12.sp,
                            color = Color(0xFF94A3B8),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 4.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredBooks) { book ->
                        Card(
                            onClick = { selectedBook = book },
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 1.dp,
                                    color = Color(0xFFE2E8F0),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .testTag("book_card_${book.id}"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = book.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1E293B)
                                        )
                                        Text(
                                            text = book.author,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFF64748B),
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                    
                                    // Custom user tag or delete button
                                    if (book.isUserCreated) {
                                        IconButton(
                                            onClick = { onDeleteBook(book.id) },
                                            modifier = Modifier.size(32.dp).testTag("delete_book_${book.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Kitabı Sil",
                                                tint = Color(0xFFEF4444),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    } else {
                                        SuggestionChip(
                                            onClick = {},
                                            label = { Text("Resmî / Ücretsiz", fontSize = 10.sp) },
                                            colors = SuggestionChipDefaults.suggestionChipColors(
                                                labelColor = Color(0xFF0F6841),
                                                containerColor = Color(0xFFE6F4EA)
                                            ),
                                            border = SuggestionChipDefaults.suggestionChipBorder(
                                                borderColor = Color.Transparent,
                                                enabled = true
                                            )
                                        )
                                    }
                                }

                                Spacer(Modifier.height(8.dp))
                                
                                Text(
                                    text = book.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF475569),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Kitabı Oku",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F6841)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.ArrowForward,
                                        contentDescription = "Oku",
                                        tint = Color(0xFF0F6841),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- READ BOOK READER DIALOG ---
    if (selectedBook != null) {
        val book = selectedBook!!
        var fontSizeMultiplier by remember { mutableStateOf(16f) }

        AlertDialog(
            onDismissRequest = { selectedBook = null },
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 16.dp),
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = book.title, 
                            fontWeight = FontWeight.Bold, 
                            fontSize = 18.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = book.author, 
                            style = MaterialTheme.typography.bodySmall, 
                            color = Color(0xFF64748B)
                        )
                    }
                    
                    // Font adjustment actions
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = { if (fontSizeMultiplier > 12) fontSizeMultiplier -= 2 },
                            modifier = Modifier.size(32.dp).testTag("font_dec")
                        ) {
                            Icon(Icons.Default.TextFormat, contentDescription = "Küçült", modifier = Modifier.size(16.dp))
                        }
                        Text("${fontSizeMultiplier.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        IconButton(
                            onClick = { if (fontSizeMultiplier < 28) fontSizeMultiplier += 2 },
                            modifier = Modifier.size(32.dp).testTag("font_inc")
                        ) {
                            Icon(Icons.Default.TextFields, contentDescription = "Büyüt", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFFDF9)) // book warm cream tint
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = book.content,
                            fontSize = fontSizeMultiplier.sp,
                            lineHeight = (fontSizeMultiplier * 1.5).sp,
                            color = Color(0xFF1E293B),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(32.dp))
                        Text(
                            text = "--- Metnin Sonu ---",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { selectedBook = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F6841))
                ) {
                    Text("Okumayı Bitir")
                }
            }
        )
    }

    // --- ADD CUSTOM NEW BOOK DIALOG ---
    if (isNewBookDialogOpen) {
        var bookTitle by remember { mutableStateOf("") }
        var bookAuthor by remember { mutableStateOf("") }
        var bookDesc by remember { mutableStateOf("") }
        var bookContent by remember { mutableStateOf("") }
        var errorText by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { isNewBookDialogOpen = false },
            title = { Text("Kütüphaneye Kitap/Metin Ekle ✍️", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Sevdiğiniz duaları, dînî makaleleri ya da telifsiz eserleri başlık ve yazar ekleyerek kütüphanenize kalıcı olarak kaydedin.",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )

                    OutlinedTextField(
                        value = bookTitle,
                        onValueChange = { bookTitle = it },
                        label = { Text("Kitap Adı / Başlık") },
                        modifier = Modifier.fillMaxWidth().testTag("add_book_title"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF0F6841))
                    )

                    OutlinedTextField(
                        value = bookAuthor,
                        onValueChange = { bookAuthor = it },
                        label = { Text("Yazar") },
                        modifier = Modifier.fillMaxWidth().testTag("add_book_author"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF0F6841))
                    )

                    OutlinedTextField(
                        value = bookDesc,
                        onValueChange = { bookDesc = it },
                        label = { Text("Kısa Özet / Açıklama") },
                        modifier = Modifier.fillMaxWidth().testTag("add_book_desc"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF0F6841))
                    )

                    OutlinedTextField(
                        value = bookContent,
                        onValueChange = { bookContent = it },
                        label = { Text("Metin İçeriği") },
                        placeholder = { Text("Buraya kitabı veya hadis/tefsir metnini yapıştırın veya yazın...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .testTag("add_book_content"),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF0F6841))
                    )

                    if (errorText != null) {
                        Text(
                            text = errorText!!,
                            color = Color.Red,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (bookTitle.isBlank() || bookAuthor.isBlank() || bookContent.isBlank()) {
                            errorText = "Lütfen başlık, yazar ve metin içeriği alanlarını doldurunuz."
                        } else {
                            onAddBook(
                                bookTitle,
                                bookAuthor,
                                bookDesc.ifBlank { "Kullanıcı tarafından eklenen özel derleme metin." },
                                bookContent
                            )
                            isNewBookDialogOpen = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F6841))
                ) {
                    Text("Kütüphaneye Ekle")
                }
            },
            dismissButton = {
                TextButton(onClick = { isNewBookDialogOpen = false }) {
                    Text("İptal")
                }
            }
        )
    }
}
