package com.example.cursofirebaselite.presentation.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cursofirebaselite.domain.CanAccessToApp
import com.example.cursofirebaselite.presentation.model.Artist
import com.example.cursofirebaselite.presentation.model.Player
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class HomeViewmodel : ViewModel() {

    private val canAccessToApp = CanAccessToApp()

    private val database = Firebase.database
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()

    private val _artist = MutableStateFlow<List<Artist>>(emptyList())
    val artists: StateFlow<List<Artist>> = _artist

    private val _player = MutableStateFlow<Player?>(null)
    val player: StateFlow<Player?> = _player

    private val _blockVersion = MutableStateFlow(false)
    val blockVersion: StateFlow<Boolean> = _blockVersion

    init {
        checkUserVersion()   // 🔥 AQUÍ FALTABAN LOS PARÉNTESIS
        getArtists()
        getPlayer()
    }

    fun checkUserVersion() {
        if (_blockVersion.value) return
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                canAccessToApp()
            }
            _blockVersion.value = !result
        }
    }


    private fun getPlayer() {
        viewModelScope.launch {
            collectPlayer().collect {
                val player = it.getValue(Player::class.java)
                _player.value = player
            }
        }
    }

    private fun getArtists() {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                getAllArtists()
            }
            _artist.value = result
        }
    }

    private suspend fun getAllArtists(): List<Artist> {
        return try {
            db.collection("artists")
                .get()
                .await()
                .documents
                .mapNotNull { it.toObject(Artist::class.java) }
        } catch (e: Exception) {
            Log.i("HomeViewModel", e.toString())
            emptyList()
        }
    }

    private fun collectPlayer(): Flow<DataSnapshot> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot).isSuccess
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }

        val ref = database.reference.child("player")
        ref.addValueEventListener(listener)

        awaitClose {
            ref.removeEventListener(listener)
        }
    }

    fun onPlaySelected() {
        player.value?.let {
            val updatedPlayer = it.copy(play = !it.play!!)
            database.reference.child("player").setValue(updatedPlayer)
        }
    }

    fun onCancelSelected() {
        database.reference.child("player").setValue(null)
    }

    fun addPlayer(artist: Artist) {
        val player = Player(artist = artist, play = true)
        database.reference.child("player").setValue(player)
    }
}
