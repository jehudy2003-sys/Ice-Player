package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "shared_songs")
data class SharedSong(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val artist: String,
    val sharedBy: String,  // Name of friend or "Moi"
    val dedication: String, // Message attached to the shared song
    val timestamp: Long = System.currentTimeMillis(),
    val likes: Int = 0,
    val playCount: Int = 0,
    val genre: String = "Lofi",
    val duration: String = "3:15",
    val isLiked: Boolean = false,
    val trackImageIndex: Int = 0 // Determines which visual placeholder avatar to use
)

@Entity(tableName = "friends")
data class Friend(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val streak: Int = 0,
    val avatarColorHex: String = "#00E5FF",
    val statusMessage: String = "En ligne",
    val currentListeningTitle: String? = null,
    val currentListeningArtist: String? = null
)

@Entity(tableName = "song_comments")
data class SongComment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val songId: Int,
    val author: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "direct_messages")
data class DirectMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val friendId: Int,
    val sender: String, // "Moi" or friend's name
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface MusicDao {
    @Query("SELECT * FROM shared_songs ORDER BY timestamp DESC")
    fun getAllSharedSongs(): Flow<List<SharedSong>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSong(song: SharedSong): Long

    @Update
    suspend fun updateSong(song: SharedSong)

    @Query("SELECT * FROM friends ORDER BY streak DESC")
    fun getAllFriends(): Flow<List<Friend>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFriend(friend: Friend)

    @Query("SELECT * FROM song_comments WHERE songId = :songId ORDER BY timestamp ASC")
    fun getCommentsForSong(songId: Int): Flow<List<SongComment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: SongComment)

    @Query("SELECT * FROM direct_messages WHERE friendId = :friendId ORDER BY timestamp ASC")
    fun getDirectMessages(friendId: Int): Flow<List<DirectMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDirectMessage(message: DirectMessage)

    @Query("SELECT COUNT(*) FROM shared_songs")
    suspend fun getSongCount(): Int
}

@Database(entities = [SharedSong::class, Friend::class, SongComment::class, DirectMessage::class], version = 1, exportSchema = false)
abstract class MusicDatabase : RoomDatabase() {
    abstract fun musicDao(): MusicDao
}
