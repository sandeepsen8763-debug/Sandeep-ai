package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MusicPlaybackEngine
import com.example.audio.PlaybackState
import com.example.data.AiJobMatch
import com.example.data.AiMusicRecommendation
import com.example.data.AiRepository
import com.example.data.AiResult
import com.example.data.AppDatabase
import com.example.data.CreatorContentEntity
import com.example.data.JobApplicationEntity
import com.example.data.JobEntity
import com.example.data.ManagedUserEntity
import com.example.data.NotificationEntity
import com.example.data.PlaceholderAiRepository
import com.example.data.PlaylistEntity
import com.example.data.ReferralEntity
import com.example.data.SuperAppRepository
import com.example.data.TrackEntity
import com.example.data.UserProfileEntity
import com.example.data.WalletTransactionEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AiMusicUiState(
    val isLoading: Boolean = false,
    val recommendations: List<AiMusicRecommendation> = emptyList(),
    val notice: String? = null,
    val error: String? = null
)

data class AiJobUiState(
    val isLoading: Boolean = false,
    val matches: List<AiJobMatch> = emptyList(),
    val notice: String? = null,
    val error: String? = null
)

data class AiStudioUiState(
    val isLoading: Boolean = false,
    val brief: String? = null,
    val notice: String? = null,
    val error: String? = null
)

class SuperAppViewModel @JvmOverloads constructor(
    application: Application,
    private val aiRepository: AiRepository = PlaceholderAiRepository()
) : AndroidViewModel(application) {

    private val repository = SuperAppRepository(AppDatabase.getInstance(application).appDao())
    private val musicEngine = MusicPlaybackEngine(application.applicationContext)

    val profile: StateFlow<UserProfileEntity?> = repository.profile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val tracks: StateFlow<List<TrackEntity>> = repository.tracks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlists: StateFlow<List<PlaylistEntity>> = repository.playlists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val jobs: StateFlow<List<JobEntity>> = repository.jobs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val applications: StateFlow<List<JobApplicationEntity>> = repository.applications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val creatorContent: StateFlow<List<CreatorContentEntity>> = repository.creatorContent
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<WalletTransactionEntity>> = repository.transactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val referrals: StateFlow<List<ReferralEntity>> = repository.referrals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val managedUsers: StateFlow<List<ManagedUserEntity>> = repository.managedUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = repository.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playbackState: StateFlow<PlaybackState> = musicEngine.state

    private val _aiMusicState = MutableStateFlow(AiMusicUiState())
    val aiMusicState: StateFlow<AiMusicUiState> = _aiMusicState.asStateFlow()

    private val _aiJobState = MutableStateFlow(AiJobUiState())
    val aiJobState: StateFlow<AiJobUiState> = _aiJobState.asStateFlow()

    private val _aiStudioState = MutableStateFlow(AiStudioUiState())
    val aiStudioState: StateFlow<AiStudioUiState> = _aiStudioState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        musicEngine.onTrackFinished = {
            skipNext()
        }
    }

    // Music Actions
    fun playTrack(track: TrackEntity) {
        musicEngine.playTrack(track)
        viewModelScope.launch { repository.incrementPlayCount(track) }
    }

    fun togglePlayPause() {
        val current = playbackState.value.currentTrack
        if (current == null) {
            tracks.value.firstOrNull()?.let { playTrack(it) }
        } else {
            musicEngine.togglePlayPause()
        }
    }

    fun seekTo(seconds: Int) = musicEngine.seekTo(seconds)
    fun toggleShuffle() = musicEngine.toggleShuffle()
    fun toggleRepeat() = musicEngine.toggleRepeat()

    fun skipNext() {
        val list = tracks.value
        if (list.isEmpty()) return
        val current = playbackState.value.currentTrack
        val next = if (playbackState.value.shuffleEnabled && list.size > 1) {
            list.filter { it.id != current?.id }.random()
        } else {
            val idx = list.indexOfFirst { it.id == current?.id }
            list[(idx + 1) % list.size]
        }
        playTrack(next)
    }

    fun skipPrevious() {
        val list = tracks.value
        if (list.isEmpty()) return
        val current = playbackState.value.currentTrack
        val idx = list.indexOfFirst { it.id == current?.id }
        val prevIdx = if (idx <= 0) list.lastIndex else idx - 1
        playTrack(list[prevIdx])
    }

    fun toggleFavorite(track: TrackEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(track)
            _messages.tryEmit(if (!track.isFavorite) "Added to Favorites" else "Removed from Favorites")
        }
    }

    fun uploadTrack(title: String, artist: String, album: String, genre: String, audioUri: String?) {
        if (title.isBlank()) {
            _messages.tryEmit("Please enter a track title.")
            return
        }
        viewModelScope.launch {
            repository.addUploadedTrack(title, artist, album, genre, audioUri)
            _messages.tryEmit("Track uploaded to your library!")
        }
    }

    fun createPlaylist(name: String, description: String, trackIds: List<Int>) {
        if (name.isBlank()) {
            _messages.tryEmit("Enter a playlist name.")
            return
        }
        viewModelScope.launch {
            repository.createPlaylist(name, description, trackIds)
            _messages.tryEmit("Playlist '$name' created.")
        }
    }

    fun discoverMusicWithAi(mood: String) {
        viewModelScope.launch {
            _aiMusicState.value = AiMusicUiState(isLoading = true)
            val genres = tracks.value.map { it.genre }.distinct()
            when (val result = aiRepository.discoverMusic(mood, genres)) {
                is AiResult.Success -> {
                    _aiMusicState.value = AiMusicUiState(
                        isLoading = false,
                        recommendations = result.data,
                        notice = result.notice
                    )
                }
                is AiResult.Error -> {
                    _aiMusicState.value = AiMusicUiState(isLoading = false, error = result.message)
                }
            }
        }
    }

    // Jobs Actions
    fun postJob(
        title: String,
        company: String,
        region: String,
        budgetText: String,
        category: String,
        workType: String,
        description: String
    ) {
        val budget = budgetText.toDoubleOrNull()
        if (title.isBlank() || company.isBlank() || budget == null || budget <= 0.0) {
            _messages.tryEmit("Fill in job title, company, and a valid budget.")
            return
        }
        viewModelScope.launch {
            repository.postJob(title, company, region, budget, category, workType, description)
            _messages.tryEmit("Job posted to the marketplace.")
        }
    }

    fun applyForJob(job: JobEntity, proposal: String) {
        if (proposal.isBlank()) {
            _messages.tryEmit("Add a short proposal before applying.")
            return
        }
        val applicant = profile.value?.displayName ?: "Member"
        viewModelScope.launch {
            repository.applyForJob(job, applicant, proposal)
            _messages.tryEmit("Application sent to ${job.company}.")
        }
    }

    fun submitWork(app: JobApplicationEntity, note: String) {
        if (note.isBlank()) {
            _messages.tryEmit("Include your deliverable link or summary.")
            return
        }
        viewModelScope.launch {
            repository.submitWork(app, note)
            _messages.tryEmit("Work submitted for review.")
        }
    }

    fun approveApplication(app: JobApplicationEntity) {
        viewModelScope.launch {
            repository.approveApplicationAndPay(app)
            _messages.tryEmit("Approved! \$${String.format("%.2f", app.payoutAmount)} credited to Wallet.")
        }
    }

    fun matchJobsWithAi(skills: String) {
        viewModelScope.launch {
            _aiJobState.value = AiJobUiState(isLoading = true)
            when (val result = aiRepository.matchJobs(skills, jobs.value)) {
                is AiResult.Success -> {
                    _aiJobState.value = AiJobUiState(
                        isLoading = false,
                        matches = result.data,
                        notice = result.notice
                    )
                }
                is AiResult.Error -> {
                    _aiJobState.value = AiJobUiState(isLoading = false, error = result.message)
                }
            }
        }
    }

    // Creator Studio Actions
    fun uploadCreatorContent(title: String, contentType: String, description: String, mediaUri: String?) {
        if (title.isBlank()) {
            _messages.tryEmit("Enter a title for your upload.")
            return
        }
        val creator = profile.value?.displayName ?: "Creator"
        viewModelScope.launch {
            repository.uploadCreatorContent(title, creator, contentType, description, mediaUri)
            _messages.tryEmit("$contentType uploaded to Creator Studio.")
        }
    }

    fun likeContent(content: CreatorContentEntity) {
        viewModelScope.launch { repository.likeContent(content) }
    }

    fun generateCreatorBrief(topic: String, contentType: String) {
        viewModelScope.launch {
            _aiStudioState.value = AiStudioUiState(isLoading = true)
            when (val result = aiRepository.generateCreatorBrief(topic, contentType)) {
                is AiResult.Success -> {
                    _aiStudioState.value = AiStudioUiState(
                        isLoading = false,
                        brief = result.data,
                        notice = result.notice
                    )
                }
                is AiResult.Error -> {
                    _aiStudioState.value = AiStudioUiState(isLoading = false, error = result.message)
                }
            }
        }
    }

    // Wallet & Referrals
    fun requestWithdrawal(amountText: String, gateway: String) {
        val amount = amountText.toDoubleOrNull()
        if (amount == null || amount <= 0.0) {
            _messages.tryEmit("Enter a valid withdrawal amount.")
            return
        }
        viewModelScope.launch {
            val result = repository.requestWithdrawal(amount, gateway)
            result.onSuccess {
                _messages.tryEmit("Withdrawal of \$${String.format("%.2f", amount)} queued via $gateway.")
            }.onFailure { err ->
                _messages.tryEmit(err.message ?: "Withdrawal failed.")
            }
        }
    }

    fun simulateReferralPartner(name: String, region: String, revenueText: String) {
        val revenue = revenueText.toDoubleOrNull() ?: 100.0
        if (revenue <= 0.0) {
            _messages.tryEmit("Enter a positive partner revenue amount.")
            return
        }
        viewModelScope.launch {
            repository.simulateReferralBonus(name, region, revenue)
            _messages.tryEmit("50% referral share (\$${String.format("%.2f", revenue * 0.5)}) credited!")
        }
    }

    // Profile & Settings
    fun updatePersonalPhoto(uri: String?) {
        viewModelScope.launch {
            repository.updatePersonalPhoto(uri)
            _messages.tryEmit(if (uri != null) "Personal photo updated across Hero & Profile!" else "Reset to default artwork.")
        }
    }

    fun updateProfile(updated: UserProfileEntity) {
        viewModelScope.launch {
            repository.updateProfile(updated)
            _messages.tryEmit("Profile saved.")
        }
    }

    fun notifyMessage(message: String) {
        _messages.tryEmit(message)
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
            _messages.tryEmit("All notifications marked as read.")
        }
    }

    // Admin Controls
    fun adminToggleUserStatus(user: ManagedUserEntity) {
        viewModelScope.launch {
            repository.toggleUserStatus(user)
            _messages.tryEmit("${user.name} status updated.")
        }
    }

    fun adminCycleUserRole(user: ManagedUserEntity) {
        viewModelScope.launch {
            repository.cycleUserRole(user)
            _messages.tryEmit("Updated role for ${user.name}.")
        }
    }

    fun adminSetContentStatus(content: CreatorContentEntity, status: String) {
        viewModelScope.launch {
            repository.updateContentStatus(content, status)
            _messages.tryEmit("Content marked $status.")
        }
    }

    fun adminDeleteContent(id: Int) {
        viewModelScope.launch {
            repository.deleteContent(id)
            _messages.tryEmit("Content removed.")
        }
    }

    fun adminSetTrackStatus(track: TrackEntity, status: String) {
        viewModelScope.launch {
            repository.setTrackStatus(track, status)
            _messages.tryEmit("Track licensing updated to $status.")
        }
    }

    fun adminDeleteTrack(id: Int) {
        viewModelScope.launch {
            repository.deleteTrack(id)
            _messages.tryEmit("Track deleted.")
        }
    }

    fun adminUpdateJobStatus(job: JobEntity, status: String) {
        viewModelScope.launch {
            repository.updateJobStatus(job, status)
            _messages.tryEmit("Job status set to $status.")
        }
    }

    fun adminDeleteJob(id: Int) {
        viewModelScope.launch {
            repository.deleteJob(id)
            _messages.tryEmit("Job deleted.")
        }
    }

    fun adminResolveWithdrawal(tx: WalletTransactionEntity, approve: Boolean) {
        viewModelScope.launch {
            repository.resolveWithdrawal(tx, approve)
            _messages.tryEmit(if (approve) "Withdrawal approved." else "Withdrawal rejected & refunded.")
        }
    }

    override fun onCleared() {
        super.onCleared()
        musicEngine.release()
    }
}
