package com.example.dailyquotes

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private enum class AppTab(val label: String) {
    FEED("Feed"),
    CATEGORIES("Categories"),
    REELS("Reels"),
    FAVORITES("Favorites")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuotesApp() {
    val context = LocalContext.current

    var currentTab by remember { mutableStateOf(AppTab.FEED) }
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var favoriteIds by remember { mutableStateOf(FavoritesStore.load(context)) }
    var customBgIndex by remember { mutableStateOf(emptyMap<Int, Int>()) }

    val toggleFavorite: (Int) -> Unit = { id ->
        val updated = if (id in favoriteIds) favoriteIds - id else favoriteIds + id
        favoriteIds = updated
        FavoritesStore.save(context, updated)
    }

    val swapBackground: (Int) -> Unit = { id ->
        val next = ((customBgIndex[id] ?: 0) + 1) % scenicGradients.size
        customBgIndex = customBgIndex + (id to next)
    }

    Scaffold(
        topBar = {
            if (currentTab != AppTab.REELS) {
                TopAppBar(
                    title = {
                        Text(
                            text = when (currentTab) {
                                AppTab.FEED -> "Daily Quotes"
                                AppTab.CATEGORIES -> "Categories"
                                AppTab.FAVORITES -> "Saved Favorites"
                                AppTab.REELS -> ""
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
            }
        },
        bottomBar = {
            NavigationBar {
                val items = listOf(
                    AppTab.FEED to Icons.Default.Home,
                    AppTab.CATEGORIES to Icons.Default.Menu,
                    AppTab.REELS to Icons.Default.PlayArrow,
                    AppTab.FAVORITES to Icons.Default.Favorite
                )
                items.forEach { (tab, icon) ->
                    NavigationBarItem(
                        selected = currentTab == tab,
                        onClick = { currentTab = tab },
                        icon = { Icon(icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (currentTab) {
                AppTab.FEED -> FeedScreen(
                    selectedCategory = selectedCategory,
                    onCategorySelect = { selectedCategory = it },
                    searchQuery = searchQuery,
                    onSearchChange = { searchQuery = it },
                    favoriteIds = favoriteIds,
                    customBgIndex = customBgIndex,
                    onToggleFavorite = toggleFavorite,
                    onSwapBackground = swapBackground,
                    onCopy = { copyQuote(context, it) },
                    onShare = { shareQuote(context, it) }
                )

                AppTab.CATEGORIES -> CategoriesScreen(
                    onPickCategory = { name ->
                        selectedCategory = name
                        currentTab = AppTab.FEED
                    }
                )

                AppTab.REELS -> ReelsScreen(
                    quotes = starterQuotes,
                    favoriteIds = favoriteIds,
                    customBgIndex = customBgIndex,
                    onToggleFavorite = toggleFavorite,
                    onSwapBackground = swapBackground,
                    onCopy = { copyQuote(context, it) },
                    onShare = { shareQuote(context, it) }
                )

                AppTab.FAVORITES -> FavoritesScreen(
                    favorites = starterQuotes.filter { it.id in favoriteIds },
                    favoriteIds = favoriteIds,
                    customBgIndex = customBgIndex,
                    onToggleFavorite = toggleFavorite,
                    onSwapBackground = swapBackground,
                    onCopy = { copyQuote(context, it) },
                    onShare = { shareQuote(context, it) }
                )
            }
        }
    }
}

@Composable
private fun FeedScreen(
    selectedCategory: String,
    onCategorySelect: (String) -> Unit,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    favoriteIds: Set<Int>,
    customBgIndex: Map<Int, Int>,
    onToggleFavorite: (Int) -> Unit,
    onSwapBackground: (Int) -> Unit,
    onCopy: (Quote) -> Unit,
    onShare: (Quote) -> Unit
) {
    val chipLabels = listOf("All") + quoteCategories.map { it.name }
    val filtered = remember(selectedCategory, searchQuery) {
        starterQuotes.filter { quote ->
            val matchesCat = selectedCategory == "All" || quote.category == selectedCategory
            val query = searchQuery.trim().lowercase()
            val matchesSearch = query.isEmpty() ||
                quote.text.lowercase().contains(query) ||
                quote.author.lowercase().contains(query) ||
                quote.category.lowercase().contains(query)
            matchesCat && matchesSearch
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            placeholder = { Text("Search quotes or authors...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(chipLabels) { label ->
                FilterChip(
                    selected = selectedCategory == label,
                    onClick = { onCategorySelect(label) },
                    label = { Text(label) }
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No matching quotes found.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filtered, key = { it.id }) { quote ->
                    QuoteImageCard(
                        quote = quote,
                        isFavorite = quote.id in favoriteIds,
                        overrideBgIndex = customBgIndex[quote.id],
                        onToggleFavorite = { onToggleFavorite(quote.id) },
                        onSwapBackground = { onSwapBackground(quote.id) },
                        onCopy = { onCopy(quote) },
                        onShare = { onShare(quote) }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuoteImageCard(
    quote: Quote,
    isFavorite: Boolean,
    overrideBgIndex: Int?,
    onToggleFavorite: () -> Unit,
    onSwapBackground: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    val gradient = gradientFor(quote, overrideBgIndex)
    val imageRes = quote.imageRes

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(270.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (imageRes != null && overrideBgIndex == null) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = quote.category,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(gradient))
                )
            }

            // Dark scrim keeps white quote text readable over any photo
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.22f),
                                Color.Black.copy(alpha = 0.65f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = quote.category,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    IconButton(onClick = onSwapBackground) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Change background",
                            tint = Color.White
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "“${quote.text}”",
                        color = Color.White,
                        fontFamily = FontFamily.Serif,
                        fontSize = 20.sp,
                        lineHeight = 28.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "— ${quote.author}",
                        color = Color.White.copy(alpha = 0.85f),
                        fontStyle = FontStyle.Italic,
                        fontSize = 14.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onCopy,
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                    ) {
                        Text("Copy")
                    }
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) Color(0xFFFF6B81) else Color.White
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoriesScreen(onPickCategory: (String) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(quoteCategories) { category ->
            val count = starterQuotes.count { it.category == category.name }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clickable { onPickCategory(category.name) },
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(category.backdrop))
                        .padding(16.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Column {
                        Text(
                            text = category.name,
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$count quotes",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ReelsScreen(
    quotes: List<Quote>,
    favoriteIds: Set<Int>,
    customBgIndex: Map<Int, Int>,
    onToggleFavorite: (Int) -> Unit,
    onSwapBackground: (Int) -> Unit,
    onCopy: (Quote) -> Unit,
    onShare: (Quote) -> Unit
) {
    if (quotes.isEmpty()) return
    val pagerState = rememberPagerState(pageCount = { quotes.size })

    VerticalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize()
    ) { page ->
        val quote = quotes[page]
        val overrideBg = customBgIndex[quote.id]
        val imageRes = quote.imageRes
        val isFavorite = quote.id in favoriteIds

        Box(modifier = Modifier.fillMaxSize()) {
            if (imageRes != null && overrideBg == null) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = quote.category,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(gradientFor(quote, overrideBg)))
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.25f),
                                Color.Black.copy(alpha = 0.65f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = quote.category,
                        color = Color.White,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "“${quote.text}”",
                    color = Color.White,
                    fontFamily = FontFamily.Serif,
                    fontSize = 26.sp,
                    lineHeight = 36.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "— ${quote.author}",
                    color = Color.White.copy(alpha = 0.85f),
                    fontStyle = FontStyle.Italic,
                    fontSize = 16.sp
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 12.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconButton(onClick = { onToggleFavorite(quote.id) }) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) Color(0xFFFF6B81) else Color.White
                    )
                }
                IconButton(onClick = { onShare(quote) }) {
                    Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White)
                }
                IconButton(onClick = { onSwapBackground(quote.id) }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Change backdrop", tint = Color.White)
                }
                TextButton(
                    onClick = { onCopy(quote) },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                ) {
                    Text("Copy")
                }
            }

            if (page == 0) {
                Text(
                    text = "Swipe up for next quote",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 14.dp)
                )
            }
        }
    }
}

@Composable
private fun FavoritesScreen(
    favorites: List<Quote>,
    favoriteIds: Set<Int>,
    customBgIndex: Map<Int, Int>,
    onToggleFavorite: (Int) -> Unit,
    onSwapBackground: (Int) -> Unit,
    onCopy: (Quote) -> Unit,
    onShare: (Quote) -> Unit
) {
    if (favorites.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No favorites saved yet. Tap the heart icon on any quote to keep it here.",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(favorites, key = { it.id }) { quote ->
                QuoteImageCard(
                    quote = quote,
                    isFavorite = quote.id in favoriteIds,
                    overrideBgIndex = customBgIndex[quote.id],
                    onToggleFavorite = { onToggleFavorite(quote.id) },
                    onSwapBackground = { onSwapBackground(quote.id) },
                    onCopy = { onCopy(quote) },
                    onShare = { onShare(quote) }
                )
            }
        }
    }
}

private fun gradientFor(quote: Quote, overrideIndex: Int?): List<Color> {
    if (overrideIndex != null) {
        return scenicGradients[overrideIndex % scenicGradients.size]
    }
    return quoteCategories.find { it.name == quote.category }?.backdrop
        ?: scenicGradients.first()
}

private fun copyQuote(context: Context, quote: Quote) {
    val text = "“${quote.text}” — ${quote.author}"
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Quote", text))
    Toast.makeText(context, "Quote copied", Toast.LENGTH_SHORT).show()
}

private fun shareQuote(context: Context, quote: Quote) {
    val text = "“${quote.text}” — ${quote.author}"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share quote"))
}
