package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.Friend
import com.example.data.MusicDatabase
import com.example.data.SharedSong
import com.example.data.SongComment
import com.example.data.DirectMessage
import com.example.repository.MusicRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        MusicDatabase::class.java,
        "music_share_db"
    ).fallbackToDestructiveMigration().build()

    private val repository = MusicRepository(db.musicDao())

    val sharedSongs: StateFlow<List<SharedSong>> = repository.allSharedSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val friends: StateFlow<List<Friend>> = repository.allFriends
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Tracks currently playing song
    private val _currentPlayingSong = MutableStateFlow<SharedSong?>(null)
    val currentPlayingSong: StateFlow<SharedSong?> = _currentPlayingSong.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _playbackProgress = MutableStateFlow(0f)
    val playbackProgress: StateFlow<Float> = _playbackProgress.asStateFlow()

    // Screen navigation state
    private val _currentTab = MutableStateFlow("feed")
    val currentTab: StateFlow<String> = _currentTab.asStateFlow()

    // Song search or submission form state
    val searchInput = MutableStateFlow("")

    private var playbackJob: Job? = null

    init {
        // Pre-populate DB if empty
        viewModelScope.launch {
            if (repository.getSongCount() == 0) {
                prepopulateDatabase()
            }
        }
        observePlayback()
    }

    private fun observePlayback() {
        playbackJobsLauncher()
    }

    private fun playbackJobsLauncher() {
        viewModelScope.launch {
            _isPlaying.collectLatest { playing ->
                playbackJob?.cancel()
                if (playing && _currentPlayingSong.value != null) {
                    playbackJob = launch {
                        while (true) {
                            delay(100)
                            val current = _playbackProgress.value
                            if (current >= 1.0f) {
                                _playbackProgress.value = 0f
                                // Loop playback
                            } else {
                                _playbackProgress.value = current + 0.005f
                            }
                        }
                    }
                } else {
                    playbackJob?.cancel()
                }
            }
        }
    }

    fun selectTab(tab: String) {
        _currentTab.value = tab
    }

    fun selectAndPlaySong(song: SharedSong) {
        _currentPlayingSong.value = song
        _playbackProgress.value = 0f
        _isPlaying.value = true
        
        // Save play count
        viewModelScope.launch {
            repository.updateSong(song.copy(playCount = song.playCount + 1))
        }
    }

    fun togglePlayback() {
        if (_currentPlayingSong.value == null && sharedSongs.value.isNotEmpty()) {
            _currentPlayingSong.value = sharedSongs.value.first()
        }
        _isPlaying.value = !_isPlaying.value
    }

    fun scrubPlayback(progress: Float) {
        _playbackProgress.value = progress.coerceIn(0f, 1f)
    }

    fun seekForward() {
        val nextProgress = (_playbackProgress.value + 0.05f).coerceIn(0f, 1f)
        _playbackProgress.value = nextProgress
    }

    fun seekBackward() {
        val prevProgress = (_playbackProgress.value - 0.05f).coerceIn(0f, 1f)
        _playbackProgress.value = prevProgress
    }

    fun toggleLikeSong(song: SharedSong) {
        viewModelScope.launch {
            val updatedSong = song.copy(
                isLiked = !song.isLiked,
                likes = if (song.isLiked) song.likes - 1 else song.likes + 1
            )
            repository.updateSong(updatedSong)
            
            // Sync active play if it's the liked song
            if (_currentPlayingSong.value?.id == song.id) {
                _currentPlayingSong.value = updatedSong
            }
        }
    }

    fun shareNewSong(title: String, artist: String, genre: String, dedication: String, sharedWithFriendId: Int?) {
        viewModelScope.launch {
            val randomImageIndex = (0..5).random()
            val song = SharedSong(
                title = title.trim(),
                artist = artist.trim(),
                sharedBy = "Moi",
                dedication = dedication.trim().ifEmpty { "Écoutez ça, c'est une pépite ! 🔥" },
                likes = 0,
                genre = genre,
                trackImageIndex = randomImageIndex,
                duration = "${(2..4).random()}:${(10..59).random()}"
            )
            val songId = repository.insertSong(song)

            // If shared with a specific friend, let's update their streak!
            if (sharedWithFriendId != null) {
                friends.value.find { it.id == sharedWithFriendId }?.let { targetFriend ->
                    repository.insertFriend(
                        targetFriend.copy(
                            streak = targetFriend.streak + 1,
                            statusMessage = "Vient de recevoir ta musique !"
                        )
                    )
                    
                    // Insert a nice auto-reply from that friend after a short delay!
                    launch {
                        delay(2500)
                        repository.insertComment(
                            SongComment(
                                songId = songId.toInt(),
                                author = targetFriend.name,
                                text = "Oh wow, j'adore cette chanson ! Merci pour le partage 🙌"
                            )
                        )
                    }
                }
            }
        }
    }

    fun postComment(songId: Int, author: String, text: String) {
        if (text.trim().isEmpty()) return
        viewModelScope.launch {
            repository.insertComment(
                SongComment(
                    songId = songId,
                    author = author,
                    text = text.trim()
                )
            )
        }
    }

    fun getCommentsForSong(songId: Int): Flow<List<SongComment>> {
        return repository.getCommentsForSong(songId)
    }

    fun getDirectMessages(friendId: Int): Flow<List<DirectMessage>> {
        return repository.getDirectMessages(friendId)
    }

    fun sendDirectMessage(friendId: Int, text: String) {
        if (text.trim().isEmpty()) return
        viewModelScope.launch {
            repository.insertDirectMessage(
                DirectMessage(friendId = friendId, sender = "Moi", text = text.trim())
            )

            // Simulate responses based on friend's character
            launch {
                delay(1500)
                val responseMsg = getSimulatedReplyForFriend(friendId, text)
                if (responseMsg != null) {
                    val friend = friends.value.find { it.id == friendId }
                    repository.insertDirectMessage(
                        DirectMessage(
                            friendId = friendId,
                            sender = friend?.name ?: "Ami",
                            text = responseMsg
                        )
                    )
                }
            }
        }
    }

    private fun getSimulatedReplyForFriend(friendId: Int, userMsg: String): String? {
        val friend2 = friends.value.find { it.id == friendId } ?: return null
        val lower = userMsg.lowercase()
        return when (friend2.name) {
            "Sarah" -> {
                when {
                    "salut" in lower || "hey" in lower || "bonjour" in lower || "cv" in lower -> "Coucou ! Tu as écouté de bons sons aujourd'hui ? 🎶"
                    "musique" in lower || "chanson" in lower || "écoute" in lower -> "Ah grave ! En ce moment je suis à fond sur les basses lourdes style Synthwave ou Pop de nuit !"
                    "aime" in lower || "cool" in lower -> "Grave ! On devrait s'échanger encore plus de pépites."
                    else -> "Carrément ! Je t'envoie une petite pépite bientôt ! ✨"
                }
            }
            "Chloé" -> {
                when {
                    "salut" in lower || "hey" in lower || "bonjour" in lower || "cv" in lower -> "Hey ! Content d'avoir de tes nouvelles. Je bosse sur un set Lofi là ☕"
                    "musique" in lower || "chanson" in lower || "écoute" in lower -> "Oui ! Le dernier album de Lofi Vibes est d'un calme relaxant parfait."
                    "aime" in lower || "cool" in lower -> "Contente que ça te plaise ! C'est ma passion !"
                    else -> "Je note ! Je me mets ça de côté pour ma prochaine session tranquille 📚💤"
                }
            }
            "Alex" -> {
                when {
                    "salut" in lower || "hey" in lower || "bonjour" in lower || "cv" in lower -> "Yo ! Quoi de neuf dans tes écouteurs ? 🎧"
                    "musique" in lower || "chanson" in lower || "écoute" in lower -> "Je suis sur de la Dream Pop rétro ces temps-ci. Planant de fou !"
                    "aime" in lower || "cool" in lower -> "Yes, ça fait plaisir ! Let's go pour d'autres partages."
                    else -> "Ahah trop cool ! Je repasse après, je suis en train de faire de la guitare 🎸"
                }
            }
            "Thomas" -> {
                when {
                    "salut" in lower || "hey" in lower || "bonjour" in lower || "cv" in lower -> "Hey l'ami ! Prêt à écouter des gros riffs de guitare rock ? ⚡"
                    "musique" in lower || "chanson" in lower || "écoute" in lower -> "Tame Impala, c'est vraiment le boss de la prod moderne !"
                    "aime" in lower || "cool" in lower -> "C'est validé à 100% mec !"
                    else -> "Pas bête du tout ! Je vais l'ajouter à mes favoris du mois !"
                }
            }
            else -> "Super intéressant ! Je vais jeter une oreille dès que possible 😊"
        }
    }

    private suspend fun prepopulateDatabase() {
        // Add default awesome friends
        val defaultFriends = listOf(
            Friend(name = "Sarah", streak = 12, avatarColorHex = "#FF5252", statusMessage = "En train d'écouter", currentListeningTitle = "Midnight City", currentListeningArtist = "M83"),
            Friend(name = "Alex", streak = 7, avatarColorHex = "#00E5FF", statusMessage = "Hors ligne", currentListeningTitle = null),
            Friend(name = "Chloé", streak = 19, avatarColorHex = "#FF9E00", statusMessage = "En studio lofi ☕", currentListeningTitle = "Snowing in Kyoto", currentListeningArtist = "Lofi Vibes"),
            Friend(name = "Thomas", streak = 4, avatarColorHex = "#2ECC71", statusMessage = "Recommande du rock", currentListeningTitle = "The Less I Know The Better", currentListeningArtist = "Tame Impala")
        )

        for (friend in defaultFriends) {
            repository.insertFriend(friend)
        }

        // Add default amazing track shares
        val prepopulatedSongs = listOf(
            SharedSong(
                title = "Starboy",
                artist = "The Weeknd",
                sharedBy = "Sarah",
                dedication = "Le rythme de cette basse est parfait pour rouler la nuit 🌃✨",
                likes = 4,
                playCount = 18,
                genre = "Synthpop",
                duration = "3:50",
                trackImageIndex = 0
            ),
            SharedSong(
                title = "Weightless",
                artist = "Marconi Union",
                sharedBy = "Chloé",
                dedication = "Pour déstresser après les examens. À écouter au casque ! 🧘‍♀️🌬",
                likes = 6,
                playCount = 34,
                genre = "Ambient",
                duration = "8:00",
                trackImageIndex = 1
            ),
            SharedSong(
                title = "Intro",
                artist = "The xx",
                sharedBy = "Alex",
                dedication = "Un classique intemporel. Me donne des frissons à chaque fois 🎛️⚡",
                likes = 3,
                playCount = 12,
                genre = "Dream Pop",
                duration = "2:08",
                trackImageIndex = 2
            ),
            SharedSong(
                title = "After Hours",
                artist = "The Weeknd",
                sharedBy = "Thomas",
                dedication = "La transition de ce morceau est magique, écoutez jusqu'à la fin !",
                likes = 9,
                playCount = 28,
                genre = "R&B / Soul",
                duration = "6:01",
                trackImageIndex = 3
            )
        )

        for (song in prepopulatedSongs) {
            val songId = repository.insertSong(song)
            
            // Insert some realistic conversations on comments
            if (song.title == "Starboy") {
                repository.insertComment(SongComment(songId = songId.toInt(), author = "Alex", text = "Gros classique, toujours dans ma playlist ! 🔥"))
                repository.insertComment(SongComment(songId = songId.toInt(), author = "Chloé", text = "Le clip vidéo était tellement fou aussi."))
            } else if (song.title == "Weightless") {
                repository.insertComment(SongComment(songId = songId.toInt(), author = "Thomas", text = "C'est scientifiquement prouvé que ça calme le coeur ! hyper efficace"))
            }
        }
    }
}
