package com.example.kavyakanaja4.viewmodel

import android.annotation.SuppressLint
import android.app.Application
import android.media.MediaPlayer
import android.os.Build
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kavyakanaja4.data.AppPreferences
import com.example.kavyakanaja4.data.PoemRepository
import com.example.kavyakanaja4.model.AudioState
import com.example.kavyakanaja4.model.AuthFormState
import com.example.kavyakanaja4.model.Poem
import com.example.kavyakanaja4.model.Poet
import com.example.kavyakanaja4.model.UserSession
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Calendar
import java.util.TimeZone

data class KavyaUiState(
    val poems: List<Poem> = emptyList(),
    val poets: List<Poet> = emptyList(),
    val favoritePoemIds: Set<String> = emptySet(),
    val searchQuery: String = "",
    val darkMode: Boolean = false,
    val session: UserSession = UserSession(),
    val authForm: AuthFormState = AuthFormState(),
    val audioState: AudioState = AudioState(),
    val selectedMeaning: Pair<String, String>? = null,
    val poemOfTheDayPreviewDayOfYear: Int? = null
) {
    val poemOfTheDay: Poem? = poems.takeIf { it.isNotEmpty() }?.let { poemList ->
        val dayOfYear = poemOfTheDayPreviewDayOfYear ?: currentLocalDayOfYear()
        poemList[dayOfYear % poemList.size]
    }
    val favoritePoems: List<Poem> = poems.filter { it.id in favoritePoemIds }
    val filteredPoems: List<Poem> = if (searchQuery.isBlank()) {
        poems
    } else {
        val query = searchQuery.trim()
        poems.filter { poem ->
            poem.title.contains(query, ignoreCase = true) ||
                poem.poetName.contains(query, ignoreCase = true) ||
                poem.preview.contains(query, ignoreCase = true) ||
                poem.fullPoem.contains(query, ignoreCase = true) ||
                poem.bhavartha.contains(query, ignoreCase = true) ||
                poem.tags.any { it.contains(query, ignoreCase = true) }
        }
    }
}

class KavyaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PoemRepository(application)
    private val preferences = AppPreferences(application)
    private val _uiState = MutableStateFlow(KavyaUiState())
    val uiState: StateFlow<KavyaUiState> = _uiState

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    init {
        val poems = runCatching { repository.loadPoems() }.getOrDefault(emptyList())
        _uiState.value = KavyaUiState(poems = poems, poets = runCatching { repository.loadPoets(poems) }.getOrDefault(emptyList()))
        viewModelScope.launch {
            preferences.session.collect { session ->
                _uiState.update {
                    it.copy(
                        session = session,
                        favoritePoemIds = session.favoritePoemIds,
                        darkMode = session.darkMode
                    )
                }
            }
        }
    }

    fun updateSearchQuery(query: String) = _uiState.update { it.copy(searchQuery = query) }
    fun previewPoemOfTheDayForDate(dateMillis: Long) = _uiState.update {
        it.copy(poemOfTheDayPreviewDayOfYear = datePickerDayOfYear(dateMillis))
    }
    fun resetPoemOfTheDayPreview() = _uiState.update { it.copy(poemOfTheDayPreviewDayOfYear = null) }
    fun updateAuthName(name: String) = _uiState.update { it.copy(authForm = it.authForm.copy(name = name, errorMessage = null)) }
    fun updateAuthEmail(email: String) = _uiState.update { it.copy(authForm = it.authForm.copy(email = email, errorMessage = null)) }
    fun updateAuthPassword(password: String) = _uiState.update { it.copy(authForm = it.authForm.copy(password = password, errorMessage = null)) }
    fun togglePasswordVisibility() = _uiState.update { it.copy(authForm = it.authForm.copy(passwordVisible = !it.authForm.passwordVisible)) }
    fun clearAuthForm() = _uiState.update { it.copy(authForm = AuthFormState()) }

    fun createAccount() {
        val form = _uiState.value.authForm
        val error = validateAuth(form.email, form.password, form.name)
        if (error != null) {
            _uiState.update { it.copy(authForm = form.copy(errorMessage = error)) }
            return
        }
        viewModelScope.launch {
            preferences.createAccount(form.name, form.email, form.password)
            clearAuthForm()
        }
    }

    fun login() {
        val form = _uiState.value.authForm
        val error = validateAuth(form.email, form.password)
        if (error != null) {
            _uiState.update { it.copy(authForm = form.copy(errorMessage = error)) }
            return
        }
        viewModelScope.launch {
            if (preferences.login(form.email, form.password)) {
                clearAuthForm()
            } else {
                _uiState.update { it.copy(authForm = form.copy(errorMessage = "Email or password is incorrect")) }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            stopAudio()
            preferences.logout()
        }
    }

    fun toggleFavorite(poemId: String) {
        val favorites = if (poemId in _uiState.value.favoritePoemIds) {
            _uiState.value.favoritePoemIds - poemId
        } else {
            _uiState.value.favoritePoemIds + poemId
        }
        _uiState.update { it.copy(favoritePoemIds = favorites) }
        viewModelScope.launch { preferences.saveFavorites(favorites) }
    }

    fun toggleDarkMode(enabled: Boolean) {
        _uiState.update { it.copy(darkMode = enabled) }
        viewModelScope.launch { preferences.saveDarkMode(enabled) }
    }

    fun selectMeaning(word: String, meaning: String) {
        val safeWord = word.ifBlank { "Word" }
        val safeMeaning = meaning.ifBlank { "Meaning not available" }
        _uiState.update { it.copy(selectedMeaning = safeWord to safeMeaning) }
    }

    fun clearMeaning() = _uiState.update { it.copy(selectedMeaning = null) }

    fun playPoem(poem: Poem) {
        if (_uiState.value.audioState.poemId == poem.id && mediaPlayer != null) {
            try {
                mediaPlayer?.start()
                if (mediaPlayer?.isPlaying == true) {
                    _uiState.update { it.copy(audioState = it.audioState.copy(isPlaying = true, errorMessage = null)) }
                    startProgressUpdates()
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(audioState = it.audioState.copy(isPlaying = false, errorMessage = e.message ?: "Unable to play audio")) }
            }
            return
        }

        releasePlayer()
        try {
            val context = getApplication<Application>()
            val resId = safeAudioResourceId(context, poem.audio)
            if (resId == 0) {
                _uiState.update { it.copy(audioState = AudioState()) }
                return
            }

            val player = try {
                MediaPlayer.create(context, resId)
            } catch (e: Exception) {
                null
            } ?: run {
                _uiState.update { it.copy(audioState = AudioState()) }
                return
            }
            mediaPlayer = player.apply {
                setOnCompletionListener { completed ->
                    val duration = runCatching { completed.duration }.getOrDefault(0)
                    _uiState.update { it.copy(audioState = it.audioState.copy(isPlaying = false, progressMs = duration)) }
                    progressJob?.cancel()
                }
            }
            try {
                player.start()
            } catch (e: Exception) {
                releasePlayer()
                _uiState.update { it.copy(audioState = AudioState()) }
                return
            }
            _uiState.update {
                it.copy(
                    audioState = AudioState(
                        poemId = poem.id,
                        isPlaying = runCatching { player.isPlaying }.getOrDefault(false),
                        progressMs = runCatching { player.currentPosition }.getOrDefault(0),
                        durationMs = runCatching { player.duration }.getOrDefault(0),
                        errorMessage = null
                    )
                )
            }
            startProgressUpdates()
        } catch (e: Exception) {
            releasePlayer()
            _uiState.update { it.copy(audioState = AudioState()) }
        }
    }

    fun pauseAudio() {
        runCatching { mediaPlayer?.pause() }
        _uiState.update { it.copy(audioState = it.audioState.copy(isPlaying = false)) }
        progressJob?.cancel()
    }

    fun seekAudio(positionMs: Int) {
        val player = mediaPlayer ?: return
        runCatching {
            player.seekTo(positionMs.coerceIn(0, player.duration))
            _uiState.update { it.copy(audioState = it.audioState.copy(progressMs = player.currentPosition)) }
        }
    }

    fun skipAudio(deltaMs: Int) {
        val player = mediaPlayer ?: return
        runCatching { seekAudio(player.currentPosition + deltaMs) }
    }

    private fun stopAudio() {
        releasePlayer()
        _uiState.update { it.copy(audioState = AudioState()) }
    }

    private fun startProgressUpdates() {
        progressJob?.cancel()
        progressJob = viewModelScope.launch {
            while (runCatching { mediaPlayer?.isPlaying == true }.getOrDefault(false)) {
                val player = mediaPlayer ?: break
                try {
                    _uiState.update {
                        it.copy(
                            audioState = it.audioState.copy(
                                progressMs = player.currentPosition,
                                durationMs = player.duration,
                                isPlaying = player.isPlaying
                            )
                        )
                    }
                } catch (e: Exception) {
                    break
                }
                delay(500)
            }
        }
    }

    private fun releasePlayer() {
        progressJob?.cancel()
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
    }

    private fun validateAuth(email: String, password: String, name: String? = null): String? {
        return when {
            name != null && name.trim().length < 2 -> "Enter your name"
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Enter a valid email"
            password.length < 6 -> "Password must be at least 6 characters"
            else -> null
        }
    }

    override fun onCleared() {
        releasePlayer()
        super.onCleared()
    }

    private fun safeAudioResourceId(context: Application, audio: String?): Int {
        return try {
            val audioName = audio
                ?.substringBeforeLast(".")
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                ?: return 0
            context.resources.getIdentifier(audioName, "raw", context.packageName)
        } catch (e: Exception) {
            0
        }
    }
}

@SuppressLint("NewApi")
private fun currentLocalDayOfYear(): Int {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            LocalDate.now().dayOfYear
        } else {
            localDayOfYear(System.currentTimeMillis())
        }
    } catch (e: Exception) {
        localDayOfYear(System.currentTimeMillis())
    }
}

private fun localDayOfYear(dateMillis: Long): Int {
    return try {
        Calendar.getInstance().apply { timeInMillis = dateMillis }.get(Calendar.DAY_OF_YEAR)
    } catch (e: Exception) {
        Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    }
}

private fun datePickerDayOfYear(dateMillis: Long): Int {
    return try {
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = dateMillis }.get(Calendar.DAY_OF_YEAR)
    } catch (e: Exception) {
        currentLocalDayOfYear()
    }
}
