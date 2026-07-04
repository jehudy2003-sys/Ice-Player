package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.Friend
import com.example.data.SharedSong
import com.example.data.SongComment
import com.example.data.DirectMessage
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.MusicViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: MusicViewModel = viewModel()
                MusicShareApp(viewModel)
            }
        }
    }
}

@Composable
fun MusicShareApp(viewModel: MusicViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val currentPlayingSong by viewModel.currentPlayingSong.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()

    var showFullPlayer by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Column {
                // Mini Player Overlay
                AnimatedVisibility(
                    visible = currentPlayingSong != null,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    MiniPlayerBar(
                        song = currentPlayingSong,
                        isPlaying = isPlaying,
                        onTogglePlay = { viewModel.togglePlayback() },
                        onClick = { showFullPlayer = true }
                    )
                }

                // Global Navigation Bar
                MusicBottomNavigationBar(
                    selectedTab = currentTab,
                    onTabSelected = { viewModel.selectTab(it) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                "feed" -> SharedSongsFeedScreen(viewModel = viewModel)
                "share" -> ShareSongScreen(viewModel = viewModel)
                "friends" -> FriendsScreen(viewModel = viewModel)
                "profile" -> ProfileScreen(viewModel = viewModel)
            }
        }
    }

    // Full Screen Player Dialog
    if (showFullPlayer && currentPlayingSong != null) {
        FullPlayerDialog(
            song = currentPlayingSong!!,
            viewModel = viewModel,
            onDismiss = { showFullPlayer = false }
        )
    }
}

@Composable
fun MusicBottomNavigationBar(
    selectedTab: String,
    onTabSelected: (String) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        NavigationBarItem(
            selected = selectedTab == "feed",
            onClick = { onTabSelected("feed") },
            icon = { Icon(if (selectedTab == "feed") Icons.Filled.Audiotrack else Icons.Outlined.Audiotrack, contentDescription = "Flux") },
            label = { Text("Fil d'actu", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.testTag("nav_tab_feed")
        )
        NavigationBarItem(
            selected = selectedTab == "share",
            onClick = { onTabSelected("share") },
            icon = { Icon(if (selectedTab == "share") Icons.Filled.AddCircle else Icons.Outlined.AddCircle, contentDescription = "Partager") },
            label = { Text("Partager", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.testTag("nav_tab_share")
        )
        NavigationBarItem(
            selected = selectedTab == "friends",
            onClick = { onTabSelected("friends") },
            icon = { Icon(if (selectedTab == "friends") Icons.Filled.PeopleAlt else Icons.Outlined.People, contentDescription = "Amis") },
            label = { Text("Amis", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.testTag("nav_tab_friends")
        )
        NavigationBarItem(
            selected = selectedTab == "profile",
            onClick = { onTabSelected("profile") },
            icon = { Icon(if (selectedTab == "profile") Icons.Filled.Person else Icons.Outlined.Person, contentDescription = "Profil") },
            label = { Text("Profil", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.testTag("nav_tab_profile")
        )
    }
}

// ---------------- FIL D'ACTU (SHARED SONGS FEED) SCREEN ----------------

@Composable
fun SharedSongsFeedScreen(viewModel: MusicViewModel) {
    val songs by viewModel.sharedSongs.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var selectedSongForComments by remember { mutableStateOf<SharedSong?>(null) }
    var activeCommentsDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredSongs = remember(songs, searchQuery) {
        if (searchQuery.trim().isEmpty()) {
            songs
        } else {
            val query = searchQuery.trim().lowercase()
            songs.filter { song ->
                song.title.lowercase().contains(query) || song.artist.lowercase().contains(query)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // App Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Spinning notes logo
                var rotateLogo by remember { mutableStateOf(0f) }
                val animatedRotation by animateFloatAsState(
                    targetValue = rotateLogo,
                    animationSpec = infiniteRepeatable(
                        animation = tween(4000, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "LogoRotation"
                )
                LaunchedEffect(Unit) {
                    rotateLogo = 360f
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFFFF9E00), Color(0xFFFF5252))
                            )
                        )
                        .rotate(animatedRotation),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.MusicNote,
                        contentDescription = "Logo",
                        tint = Color.Black,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Music Share",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "Activités de ton cercle d'amis",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Quick Simulate Button to inject awesome activity
            IconButton(
                onClick = {
                    scope.launch {
                        val mockArtists = listOf("Daft Punk", "Tame Impala", "Kavinsky", "Lofi Girl", "Stromae", "Angèle")
                        val mockSongs = listOf("Get Lucky", "Borderline", "Nightcall", "Kyoto Rain", "Alors On Danse", "Bruxelles je t'aime")
                        val mockUsers = listOf("Sarah", "Alex", "Chloé", "Thomas")
                        val mockDedication = listOf(
                            "Le matin au réveil, de l'énergie à 100% ! 🚀☀️",
                            "Idéal pour coder en fin d'après-midi 💻☕",
                            "Ce morceau me fait penser à notre dernière soirée !",
                            "J'écoute ça en boucle depuis trois heures, aidez-moi... 😂🕺"
                        )
                        val index = (mockArtists.indices).random()
                        viewModel.shareNewSong(
                            title = mockSongs[index],
                            artist = mockArtists[index],
                            genre = listOf("Electro", "Indie Rock", "Synthwave", "Lofi Chill", "Dance", "Pop").random(),
                            dedication = mockDedication.random(),
                            sharedWithFriendId = null
                        )
                    }
                },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(
                    imageVector = Icons.Filled.ElectricBolt,
                    contentDescription = "Simuler une écoute",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Divider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)

        // Real-time Search Input at the top of the feed (shown if database has songs)
        if (songs.isNotEmpty()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Rechercher un morceau, un artiste...", fontSize = 14.sp, color = Color.Gray) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Rechercher",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Effacer la recherche",
                                tint = Color.Gray,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("feed_search_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = MaterialTheme.colorScheme.primary,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color(0xFF2E333F)
                ),
                shape = RoundedCornerShape(12.dp)
            )
        }

        if (songs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.QueueMusic,
                        contentDescription = "Aucun partage",
                        tint = Color.Gray,
                        modifier = Modifier
                            .size(72.dp)
                            .padding(bottom = 16.dp)
                    )
                    Text(
                        text = "Aucun morceau partagé pour l'instant",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Ajoute des sons ou clique sur l'éclair en haut à gauche pour simuler l'activité de tes amis !",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else if (filteredSongs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SearchOff,
                        contentDescription = "Aucun résultat",
                        tint = Color.Gray,
                        modifier = Modifier
                            .size(64.dp)
                            .padding(bottom = 16.dp)
                    )
                    Text(
                        text = "Aucun résultat trouvé",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Aucun morceau ou artiste ne correspond à « $searchQuery »",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("shares_feed_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredSongs, key = { it.id }) { song ->
                    SharedSongCard(
                        song = song,
                        onPlayClick = { viewModel.selectAndPlaySong(song) },
                        onLikeClick = { viewModel.toggleLikeSong(song) },
                        onCommentClick = {
                            selectedSongForComments = song
                            activeCommentsDialog = true
                        }
                    )
                }
            }
        }
    }

    if (activeCommentsDialog && selectedSongForComments != null) {
        CommentsDialog(
            song = selectedSongForComments!!,
            viewModel = viewModel,
            onDismiss = { activeCommentsDialog = false }
        )
    }
}

@Composable
fun SharedSongCard(
    song: SharedSong,
    onPlayClick: () -> Unit,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("song_card_${song.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFF2E333F))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Friend metadata & Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(getAvatarBrush(song.sharedBy)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = song.sharedBy.take(1).uppercase(),
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (song.sharedBy == "Moi") "Moi" else song.sharedBy,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = formatTimeAgo(song.timestamp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                }

                // Genre Tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF2E333F))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = song.genre,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Dedication Message from the sender
            Text(
                text = song.dedication,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(vertical = 12.dp)
            )

            // Music Detail Overlay Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF13141A))
                    .border(1.dp, Color(0xFF23252E), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Album artwork generator helper
                AlbumArtBox(
                    index = song.trackImageIndex,
                    modifier = Modifier.size(52.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = song.artist,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Play Action Circle
                IconButton(
                    onClick = onPlayClick,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    colors = IconButtonDefaults.iconButtonColors(contentColor = Color.Black)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Écouter",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action counts (Likes & comments)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onLikeClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (song.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Aimer",
                            tint = if (song.isLiked) Color(0xFFFF5252) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "${song.likes} J'aime",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    IconButton(
                        onClick = onCommentClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = "Discuter",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "Commentaires",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Play Counter label
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Headphones,
                        contentDescription = "Lectures",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${song.playCount}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

// ---------------- PARTAGER (SHARE SONG) SCREEN ----------------

@Composable
fun ShareSongScreen(viewModel: MusicViewModel) {
    val friends by viewModel.friends.collectAsStateWithLifecycle()
    var songName by remember { mutableStateOf("") }
    var artistName by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var songGenre by remember { mutableStateOf("Pop") }
    var selectedFriendId by remember { mutableStateOf<Int?>(null) }

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Pre-curated high quality track library selection
    val trackBank = listOf(
        Triple("Snowfall Chill", "Koresha", "Lofi Chill"),
        Triple("Sunset Drive", "Tokyo Retrowave", "Synthwave"),
        Triple("Kind of Blue", "Midnight Quintet", "Jazz Jazz"),
        Triple("Genesis", "Electro Static", "Electronic"),
        Triple("Over the Clouds", "Indie Rain", "Indie Pop")
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent
    ) { paddingVals ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingVals)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Text(
                text = "Partager une pépite",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Fais découvrir ta musique préférée à tes proches live",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            // Dynamic bank selector
            Text(
                text = "Sélection rapide (Bibliothèque)",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                trackBank.forEach { (title, artist, genre) ->
                    val isSelected = songName == title && artistName == artist
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFF2E333F),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                songName = title
                                artistName = artist
                                songGenre = genre
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(artist, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    }
                }
            }

            // Input Fields
            OutlinedTextField(
                value = songName,
                onValueChange = { songName = it },
                label = { Text("Morceau *") },
                placeholder = { Text("Ex: Get Lucky") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .testTag("input_song_title"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            OutlinedTextField(
                value = artistName,
                onValueChange = { artistName = it },
                label = { Text("Artiste *") },
                placeholder = { Text("Ex: Daft Punk") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .testTag("input_song_artist"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            // Select Genre
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val genres = listOf("Pop", "Synthwave", "Lofi Chill", "Electro", "Hip-hop", "Jazz", "Rock", "Acoustic")
                genres.forEach { genre ->
                    val selected = songGenre == genre
                    FilterChip(
                        selected = selected,
                        onClick = { songGenre = genre },
                        label = { Text(genre) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.Black
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("Message de partage") },
                placeholder = { Text("Pourquoi aimes-tu ce morceau ? 🎧") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .padding(bottom = 16.dp)
                    .testTag("input_song_dedication"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            // Choose target friend to share directly to increase streak!
            Text(
                text = "Envoyer à un ami spécifique (Démarre une série ! 🔥)",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Public Stream Option
                val isPublicSelected = selectedFriendId == null
                Column(
                    modifier = Modifier
                        .size(width = 94.dp, height = 76.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isPublicSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant)
                        .border(
                            width = 1.dp,
                            color = if (isPublicSelected) MaterialTheme.colorScheme.primary else Color(0xFF2E333F),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { selectedFriendId = null }
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Public,
                        contentDescription = "Tout le monde",
                        tint = if (isPublicSelected) MaterialTheme.colorScheme.primary else Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Public",
                        fontSize = 12.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Individual friends
                friends.forEach { friend ->
                    val isSelected = selectedFriendId == friend.id
                    Column(
                        modifier = Modifier
                            .size(width = 94.dp, height = 76.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFF2E333F),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedFriendId = friend.id }
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(getAvatarBrush(friend.name)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(friend.name.take(1), size = 11.sp, color = Color.Black, fontWeight = FontWeight.Black)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = friend.name,
                            fontSize = 11.sp,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Submit Button
            Button(
                onClick = {
                    if (songName.trim().isEmpty() || artistName.trim().isEmpty()) {
                        scope.launch {
                            snackbarHostState.showSnackbar("Veuillez renseigner le morceau et l'artiste.")
                        }
                    } else {
                        viewModel.shareNewSong(
                            title = songName,
                            artist = artistName,
                            genre = songGenre,
                            dedication = noteText,
                            sharedWithFriendId = selectedFriendId
                        )
                        scope.launch {
                            snackbarHostState.showSnackbar("Musique partagée avec succès ! 🎉")
                        }
                        // Reset forms
                        songName = ""
                        artistName = ""
                        noteText = ""
                        selectedFriendId = null
                        // Auto traverse back to feed list
                        viewModel.selectTab("feed")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("button_share_music"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = null,
                    tint = Color.Black
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Lancer le partage",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

// ---------------- AMIS (FRIENDS LIST) SCREEN ----------------

@Composable
fun FriendsScreen(viewModel: MusicViewModel) {
    val friends by viewModel.friends.collectAsStateWithLifecycle()
    var selectedFriendForChat by remember { mutableStateOf<Friend?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp)
    ) {
        Text(
            text = "Mes Amis",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = "Partage quotidiennement pour entretenir tes flammes (clique pour discuter) !",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(friends, key = { it.id }) { friend ->
                FriendRowCard(
                    friend = friend,
                    onCardClick = { selectedFriendForChat = friend },
                    onShareQuickClick = {
                        // Navigate to share screen and auto-select this friend
                        viewModel.selectTab("share")
                    }
                )
            }
        }
    }

    if (selectedFriendForChat != null) {
        DirectChatDialog(
            friend = selectedFriendForChat!!,
            viewModel = viewModel,
            onDismiss = { selectedFriendForChat = null }
        )
    }
}

@Composable
fun FriendRowCard(
    friend: Friend,
    onCardClick: () -> Unit,
    onShareQuickClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("friend_card_${friend.id}")
            .clickable(onClick = onCardClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFF2E333F))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Profile & online status indicator
                Box {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(getAvatarBrush(friend.name)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = friend.name.take(1).uppercase(),
                            color = Color.Black,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                    }

                    // Green dot indicating en ligne active
                    if (friend.streak > 5) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF2ECC71))
                                .border(2.dp, Color(0xFF181A20), CircleShape)
                                .align(Alignment.BottomEnd)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = friend.name,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        // Streak fire counter
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF321E14))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = "Série",
                                tint = Color(0xFFFF5252),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${friend.streak}",
                                color = Color(0xFFFF9E00),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Listening statuses
                    if (friend.currentListeningTitle != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            // Pulsing play wave emulation
                            Icon(
                                imageVector = Icons.Filled.VolumeUp,
                                contentDescription = "En ce moment",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Écoute: ${friend.currentListeningTitle} - ${friend.currentListeningArtist}",
                                color = MaterialTheme.colorScheme.secondary,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Text(
                            text = friend.statusMessage,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            // Quick send action
            IconButton(
                onClick = onShareQuickClick,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.size(38.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Partager de la musique",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// ---------------- PROFIL & DECK STATS SCREEN ----------------

@Composable
fun ProfileScreen(viewModel: MusicViewModel) {
    val songs by viewModel.sharedSongs.collectAsStateWithLifecycle()
    val friends by viewModel.friends.collectAsStateWithLifecycle()

    var userName by remember { mutableStateOf("Mélomane Pro") }
    var userStreak = friends.maxOfOrNull { it.streak } ?: 0
    var totalUserSharedCount = songs.count { it.sharedBy == "Moi" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Upper banner layout avatar
        Box(
            modifier = Modifier
                .padding(top = 12.dp)
                .size(90.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF00E5FF), Color(0xFFFF9E00))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = userName.take(1).uppercase(),
                color = Color.Black,
                fontWeight = FontWeight.Black,
                fontSize = 32.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = userName,
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Code d'ami: #SHR982",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Grid Stats Rows
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ProfileStatCard(
                value = "$totalUserSharedCount",
                label = "Partages",
                icon = Icons.Filled.Audiotrack,
                modifier = Modifier.weight(1f)
            )
            ProfileStatCard(
                value = "$userStreak",
                label = "Série Max 🔥",
                icon = Icons.Filled.LocalFireDepartment,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ProfileStatCard(
                value = "Synthwave",
                label = "Style Favori",
                icon = Icons.Filled.GraphicEq,
                modifier = Modifier.weight(1f)
            )
            ProfileStatCard(
                value = "${friends.size}",
                label = "Amis actifs",
                icon = Icons.Filled.People,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Profile Configuration Cards
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFF2E333F))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Paramètres de Profil",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = userName,
                    onValueChange = { if (it.length <= 15) userName = it },
                    label = { Text("Modifier mon pseudo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("profile_username_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
        
        Text(
            text = "Version 1.0.0 - Fait en direct avec l'intelligence artificielle",
            fontSize = 11.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ProfileStatCard(
    value: String,
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFF2E333F))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ---------------- MINI PLAYER LAYOUT COMPONENT ----------------

@Composable
fun MiniPlayerBar(
    song: SharedSong?,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
    onClick: () -> Unit
) {
    if (song == null) return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(Color(0xFF13141A))
            .border(1.dp, Color(0xFF20232B))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Rotating album disk in player bar
        var rotationAngle by remember { mutableStateOf(0f) }
        val animatedRotation by animateFloatAsState(
            targetValue = if (isPlaying) 360f else rotationAngle,
            animationSpec = if (isPlaying) {
                infiniteRepeatable(
                    animation = tween(6000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                )
            } else {
                tween(0)
            },
            label = "DiskRotationMini"
        )

        Box(
            modifier = Modifier
                .size(42.dp)
                .rotate(animatedRotation)
                .clip(CircleShape)
        ) {
            AlbumArtBox(index = song.trackImageIndex, modifier = Modifier.fillMaxSize())
            // Vinyl pin center hole
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(Color.Black)
                    .align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = song.artist,
                color = MaterialTheme.colorScheme.secondary,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Live Equalizer wave bars
        if (isPlaying) {
            MiniEqualizerAnim()
            Spacer(modifier = Modifier.width(12.dp))
        }

        IconButton(
            onClick = onTogglePlay,
            modifier = Modifier
                .clip(CircleShape)
                .background(Color(0xFF20232B))
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun MiniEqualizerAnim() {
    Row(
        modifier = Modifier.width(20.dp).height(16.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        val transition = rememberInfiniteTransition(label = "eqTransit")
        
        listOf(300, 450, 200, 350).forEachIndexed { index, duration ->
            val heightPercent by transition.animateFloat(
                initialValue = 0.2f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(duration, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "eqBar$index"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(heightPercent)
                    .clip(RoundedCornerShape(1.dp))
                    .background(MaterialTheme.colorScheme.secondary)
            )
        }
    }
}

// ---------------- FULLSCREEN PLAYER DIALOG ----------------

@Composable
fun FullPlayerDialog(
    song: SharedSong,
    viewModel: MusicViewModel,
    onDismiss: () -> Unit
) {
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val progress by viewModel.playbackProgress.collectAsStateWithLifecycle()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Scaffold(
            containerColor = Color(0xFF0A0B0E),
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Filled.KeyboardArrowDown, contentDescription = "Fermer Le Lecteur", tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "PARTAGÉ PAR",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = if (song.sharedBy == "Moi") "Moi" else song.sharedBy,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = { viewModel.toggleLikeSong(song) }) {
                        Icon(
                            imageVector = if (song.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Aimer",
                            tint = if (song.isLiked) Color(0xFFFF5252) else Color.White
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceAround
            ) {
                // Spinning Vinyl Disk Illustration
                var currentAngle by remember { mutableStateOf(0f) }
                val targetAngle = if (isPlaying) 360f else currentAngle
                val animatedRotation by animateFloatAsState(
                    targetValue = targetAngle,
                    animationSpec = if (isPlaying) {
                        infiniteRepeatable(
                            animation = tween(8000, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        )
                    } else {
                        tween(0)
                    },
                    label = "FullDiskRotation"
                )

                Box(
                    modifier = Modifier
                        .size(260.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF14151B))
                        .border(6.dp, Color(0xFF222530), CircleShape)
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Visual record lines
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .border(width = 1.dp, color = Color(0xFF1F222B), shape = CircleShape)
                            .padding(16.dp)
                            .border(width = 1.dp, color = Color(0xFF2A2E3B), shape = CircleShape)
                            .padding(16.dp)
                            .border(width = 1.dp, color = Color(0xFF323646), shape = CircleShape)
                    )

                    // Album Art
                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .rotate(animatedRotation)
                            .clip(CircleShape)
                    ) {
                        AlbumArtBox(index = song.trackImageIndex, modifier = Modifier.fillMaxSize())
                        // Spindle track design
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color.Black)
                                .border(2.dp, Color.DarkGray, CircleShape)
                                .align(Alignment.Center)
                        )
                    }
                }

                // Song Title & Artists
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = song.title,
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = song.artist,
                        color = MaterialTheme.colorScheme.secondary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }

                // Wave dedication visual card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF171922)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FormatQuote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.rotate(180f).size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = song.dedication,
                            color = Color.LightGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )
                    }
                }

                // Scrubber Progress Slider
                Column(modifier = Modifier.fillMaxWidth()) {
                    Slider(
                        value = progress,
                        onValueChange = { viewModel.scrubPlayback(it) },
                        colors = SliderDefaults.colors(
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = Color(0xFF222530),
                            thumbColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatTime(progress, song.duration),
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                        Text(
                            text = song.duration,
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                    }
                }

                // Player Buttons Layout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Backward
                    IconButton(
                        onClick = { viewModel.seekBackward() },
                        modifier = Modifier.size(56.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.FastRewind, contentDescription = "Précédent", tint = Color.White, modifier = Modifier.size(36.dp))
                    }

                    // Main Play Pause Container Circle
                    IconButton(
                        onClick = { viewModel.togglePlayback() },
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        colors = IconButtonDefaults.iconButtonColors(contentColor = Color.Black)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            modifier = Modifier.size(46.dp),
                            tint = Color.Black
                        )
                    }

                    // Forward
                    IconButton(
                        onClick = { viewModel.seekForward() },
                        modifier = Modifier.size(56.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.FastForward, contentDescription = "Suivant", tint = Color.White, modifier = Modifier.size(36.dp))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

// ---------------- COMMENTS SECTION SLIDE DIALOG ----------------

@Composable
fun CommentsDialog(
    song: SharedSong,
    viewModel: MusicViewModel,
    onDismiss: () -> Unit
) {
    val commentsFlow = remember(song.id) { viewModel.getCommentsForSong(song.id) }
    val comments by commentsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    var commentText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.7f),
            color = Color(0xFF13141B),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            border = BorderStroke(1.dp, Color(0xFF23252F))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 8.dp)
            ) {
                // Dialogue handle indicator block
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.DarkGray)
                        .align(Alignment.CenterHorizontally)
                )

                // Header info
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 12.dp, start = 20.dp, end = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Salon de discussion",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "${song.title} - ${song.artist}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Filled.Close, contentDescription = "Fermer", tint = Color.Gray)
                    }
                }

                Divider(color = Color(0xFF2E333F), thickness = 1.dp)

                // Conversation Box Scroll list
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (comments.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Sois le premier à commenter ce partage ! 🎶",
                                    color = Color.Gray,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        items(comments) { comment ->
                            CommentRowLayout(comment = comment)
                        }
                    }
                }

                Divider(color = Color(0xFF2E333F), thickness = 1.dp)

                // Bottom Send area
                Row(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .fillMaxWidth()
                        .background(Color(0xFF0C0C10))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        placeholder = { Text("Écris ton message...", fontSize = 13.sp) },
                        maxLines = 3,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("comment_input_box"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (commentText.trim().isNotEmpty()) {
                                viewModel.postComment(song.id, "Moi", commentText)
                                commentText = ""
                                // Auto scroll to latest reply
                                coroutineScope.launch {
                                    delay(200)
                                    if (comments.isNotEmpty()) {
                                        listState.animateScrollToItem(comments.size - 1)
                                    }
                                }
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier.size(46.dp).testTag("comment_send_button")
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = "Poster", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun CommentRowLayout(comment: SongComment) {
    val isMe = comment.author == "Moi"
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 2.dp)
        ) {
            if (!isMe) {
                Text(
                    text = comment.author,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = formatTimeAgo(comment.timestamp),
                color = Color.Gray,
                fontSize = 9.sp
            )
        }
        
        Box(
            modifier = Modifier
                .clip(
                    RoundedCornerShape(
                        topStart = 12.dp,
                        topEnd = 12.dp,
                        bottomStart = if (isMe) 12.dp else 0.dp,
                        bottomEnd = if (isMe) 0.dp else 12.dp
                    )
                )
                .background(if (isMe) MaterialTheme.colorScheme.primary else Color(0xFF22252E))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = comment.text,
                color = if (isMe) Color.Black else Color.White,
                fontSize = 13.sp
            )
        }
    }
}

// ---------------- ALUM ART CARD DESIGN RENDERER ----------------

@Composable
fun AlbumArtBox(index: Int, modifier: Modifier = Modifier) {
    val gradientBrushes = remember {
        listOf(
            Brush.linearGradient(colors = listOf(Color(0xFFFF5252), Color(0xFFFF9E00))),
            Brush.linearGradient(colors = listOf(Color(0xFF00E5FF), Color(0xFF2ECC71))),
            Brush.linearGradient(colors = listOf(Color(0xFF8E44AD), Color(0xFF3498DB))),
            Brush.linearGradient(colors = listOf(Color(0xFFFF4081), Color(0xFF7C4DFF))),
            Brush.linearGradient(colors = listOf(Color(0xFF1ABC9C), Color(0xFF16A085))),
            Brush.linearGradient(colors = listOf(Color(0xFFF39C12), Color(0xFFD35400)))
        )
    }

    val overlayIcons = remember {
        listOf(
            Icons.Filled.Album,
            Icons.Filled.Audiotrack,
            Icons.Filled.Hearing,
            Icons.Filled.LibraryMusic,
            Icons.Filled.Radio,
            Icons.Filled.VolumeUp
        )
    }

    val styleBrush = gradientBrushes.getOrElse(index % gradientBrushes.size) { gradientBrushes.first() }
    val overlayIcon = overlayIcons.getOrElse(index % overlayIcons.size) { overlayIcons.first() }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(styleBrush),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = overlayIcon,
            contentDescription = null,
            tint = Color.Black.copy(alpha = 0.85f),
            modifier = Modifier.fillMaxSize(0.55f)
        )
    }
}

// ---------------- TIME FORMATING UTILS ----------------

fun formatTimeAgo(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    if (diff < 60000) return "À l'instant"
    val mins = diff / 60000
    if (mins < 60) return "Il y a ${mins}m"
    val hours = mins / 60
    if (hours < 24) return "Il y a ${hours}h"
    return "Hier"
}

fun formatTime(progress: Float, durationStr: String): String {
    // Splits duration and returns formatted timing text
    val parts = durationStr.split(":")
    if (parts.size != 2) return "0:00"
    val min = parts[0].toIntOrNull() ?: 0
    val sec = parts[1].toIntOrNull() ?: 0
    val totalSeconds = (min * 60 + sec) * progress
    val currentMins = (totalSeconds / 60).toInt()
    val currentSecs = (totalSeconds % 60).toInt()
    return String.format("%d:%02d", currentMins, currentSecs)
}

fun getAvatarBrush(name: String): Brush {
    val hash = name.hashCode()
    val colors = when (kotlin.math.abs(hash) % 4) {
        0 -> listOf(Color(0xFFFF9E00), Color(0xFFFFCC00))
        1 -> listOf(Color(0xFF00E5FF), Color(0xFF80DEEA))
        2 -> listOf(Color(0xFFFF5252), Color(0xFFFF8A80))
        else -> listOf(Color(0xFF2ECC71), Color(0xFFA5D6A7))
    }
    return Brush.linearGradient(colors = colors)
}

// Inline constraint support
@Composable
fun Text(text: String, size: androidx.compose.ui.unit.TextUnit, color: Color, fontWeight: FontWeight) {
    Text(text = text, fontSize = size, color = color, fontWeight = fontWeight)
}

// ---------------- OPTION D'ECHANGE PAR MESSAGE (DIRECT CHAT DIALOG) ----------------

@Composable
fun DirectChatDialog(
    friend: Friend,
    viewModel: MusicViewModel,
    onDismiss: () -> Unit
) {
    val messagesFlow = remember(friend.id) { viewModel.getDirectMessages(friend.id) }
    val messages by messagesFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    var messageText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Auto-scroll to bottom of conversation upon entrance or updates
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            delay(100)
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f),
            color = Color(0xFF0F1015),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            border = BorderStroke(1.dp, Color(0xFF23252F))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 10.dp)
            ) {
                // Drag handle indication line
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.DarkGray)
                        .align(Alignment.CenterHorizontally)
                )

                // Friend profile messaging header info
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(getAvatarBrush(friend.name)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = friend.name.take(1).uppercase(),
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = friend.name,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF2ECC71))
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "En ligne",
                                    color = Color(0xFF2ECC71),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFF1E212B))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Fermer le dialogue",
                            tint = Color.LightGray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Divider(color = Color(0xFF20232B), thickness = 1.dp)

                // Conversation body list
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (messages.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 60.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Outlined.Chat,
                                        contentDescription = null,
                                        tint = Color.Gray,
                                        modifier = Modifier.size(56.dp)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "Aucun message privé avec ${friend.name}",
                                        color = Color.LightGray,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Discute de musique, demande des reco live ! 😉",
                                        color = Color.Gray,
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        items(messages) { msg ->
                            val isMe = msg.sender == "Moi"
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(bottom = 3.dp)
                                ) {
                                    if (!isMe) {
                                        Text(
                                            text = msg.sender,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontSize = 11.sp
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(
                                        text = formatTimeAgo(msg.timestamp),
                                        color = Color.Gray,
                                        fontSize = 9.sp
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(
                                            RoundedCornerShape(
                                                topStart = 14.dp,
                                                topEnd = 14.dp,
                                                bottomStart = if (isMe) 14.dp else 0.dp,
                                                bottomEnd = if (isMe) 0.dp else 14.dp
                                            )
                                        )
                                        .background(if (isMe) MaterialTheme.colorScheme.primary else Color(0xFF222530))
                                        .border(
                                            width = 1.dp,
                                            color = if (isMe) Color.Transparent else Color(0xFF2E3345),
                                            shape = RoundedCornerShape(
                                                topStart = 14.dp,
                                                topEnd = 14.dp,
                                                bottomStart = if (isMe) 14.dp else 0.dp,
                                                bottomEnd = if (isMe) 0.dp else 14.dp
                                            )
                                        )
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = msg.text,
                                        color = if (isMe) Color.Black else Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }

                Divider(color = Color(0xFF20232B), thickness = 1.dp)

                // Input box message send controller
                Row(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .fillMaxWidth()
                        .background(Color(0xFF090A0E))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        placeholder = { Text("Écris ton message à ${friend.name}...", fontSize = 13.sp) },
                        maxLines = 4,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("direct_message_input_box"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = MaterialTheme.colorScheme.primary,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color(0xFF333845)
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    IconButton(
                        onClick = {
                            if (messageText.trim().isNotEmpty()) {
                                viewModel.sendDirectMessage(friend.id, messageText)
                                messageText = ""
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier
                            .size(46.dp)
                            .testTag("direct_message_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Envoyer le message direct",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

