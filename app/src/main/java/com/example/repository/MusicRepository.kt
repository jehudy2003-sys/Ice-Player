package com.example.repository

import com.example.data.MusicDao
import com.example.data.SharedSong
import com.example.data.Friend
import com.example.data.SongComment
import com.example.data.DirectMessage
import kotlinx.coroutines.flow.Flow

class MusicRepository(private val musicDao: MusicDao) {

    val allSharedSongs: Flow<List<SharedSong>> = musicDao.getAllSharedSongs()
    val allFriends: Flow<List<Friend>> = musicDao.getAllFriends()

    fun getCommentsForSong(songId: Int): Flow<List<SongComment>> = musicDao.getCommentsForSong(songId)

    suspend fun insertSong(song: SharedSong) = musicDao.insertSong(song)

    suspend fun updateSong(song: SharedSong) = musicDao.updateSong(song)

    suspend fun insertComment(comment: SongComment) = musicDao.insertComment(comment)

    suspend fun insertFriend(friend: Friend) = musicDao.insertFriend(friend)

    fun getDirectMessages(friendId: Int): Flow<List<DirectMessage>> = musicDao.getDirectMessages(friendId)

    suspend fun insertDirectMessage(message: DirectMessage) = musicDao.insertDirectMessage(message)

    suspend fun getSongCount(): Int = musicDao.getSongCount()
}
