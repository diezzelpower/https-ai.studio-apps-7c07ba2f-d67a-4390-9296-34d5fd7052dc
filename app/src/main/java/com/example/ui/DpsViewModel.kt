package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.DpsCoverageTown
import com.example.data.model.DpsCoverageTowns
import com.example.data.model.DpsServiceItem
import com.example.data.model.SavedRig
import com.example.data.model.ServiceRequest
import com.example.data.model.UserProfile
import com.example.data.repository.DpsRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DpsUiState(
    val savedRigs: List<SavedRig> = emptyList(),
    val serviceRequests: List<ServiceRequest> = emptyList(),
    val preferences: UserProfile = UserProfile(darkModeEnabled = true),
    val selectedServices: Set<DpsServiceItem> = setOf(DpsServiceItem.ROADSIDE_ASSISTANCE),
    val selectedTown: DpsCoverageTown = DpsCoverageTowns.first(),
    val estimatorMiles: Int = 0,
    val lastSubmittedRequest: ServiceRequest? = null,
    val syncErrorMessage: String? = null,
    val isLoading: Boolean = true,
)

class DpsViewModel(
    private val repository: DpsRepository,
    private val currentUserId: String,
) : ViewModel() {

    private val selectedServices = MutableStateFlow(setOf(DpsServiceItem.ROADSIDE_ASSISTANCE))
    private val selectedTown = MutableStateFlow(DpsCoverageTowns.first())
    private val estimatorMiles = MutableStateFlow(0)
    private val lastSubmittedRequest = MutableStateFlow<ServiceRequest?>(null)
    private val actionErrorMessage = MutableStateFlow<String?>(null)

    private sealed interface StreamState<out T> {
        data object Loading : StreamState<Nothing>
        data class Ready<T>(val data: T) : StreamState<T>
        data class Failed(val message: String) : StreamState<Nothing>
    }

    private fun <T> Flow<T>.toSafeStreamState(label: String): Flow<StreamState<T>> =
        map<T, StreamState<T>> { StreamState.Ready(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(StreamState.Failed(rootError.localizedMessage ?: "Failed to sync $label"))
            }

    private val rigsFlow = repository.observeSavedRigs(currentUserId).toSafeStreamState("saved rigs")
    private val requestsFlow = repository.observeServiceRequests(currentUserId).toSafeStreamState("requests")
    private val profileFlow = repository.observeUserProfile(currentUserId).toSafeStreamState("profile")

    private val cloudDataFlow = combine(
        rigsFlow,
        requestsFlow,
        profileFlow,
    ) { rigsState, requestsState, profileState ->
        Triple(rigsState, requestsState, profileState)
    }

    private val formSelections = combine(
        selectedServices,
        selectedTown,
        estimatorMiles,
        lastSubmittedRequest,
        actionErrorMessage,
    ) { services, town, miles, submitted, actionError ->
        FormSelections(services, town, miles, submitted, actionError)
    }

    val uiState: StateFlow<DpsUiState> = combine(
        cloudDataFlow,
        formSelections,
    ) { (rigsState, requestsState, profileState), selections ->
        val rigs = (rigsState as? StreamState.Ready)?.data ?: emptyList()
        val requests = (requestsState as? StreamState.Ready)?.data ?: emptyList()
        val profile = (profileState as? StreamState.Ready)?.data ?: UserProfile(
            userId = currentUserId,
            darkModeEnabled = true,
        )
        val streamError = listOfNotNull(
            (rigsState as? StreamState.Failed)?.message,
            (requestsState as? StreamState.Failed)?.message,
            (profileState as? StreamState.Failed)?.message,
        ).firstOrNull()
        val isLoading = rigsState is StreamState.Loading &&
            requestsState is StreamState.Loading &&
            profileState is StreamState.Loading

        DpsUiState(
            savedRigs = rigs,
            serviceRequests = requests,
            preferences = profile,
            selectedServices = selections.services,
            selectedTown = selections.town,
            estimatorMiles = selections.miles,
            lastSubmittedRequest = selections.submitted,
            syncErrorMessage = selections.actionError ?: streamError,
            isLoading = isLoading,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = DpsUiState(),
    )

    fun toggleService(service: DpsServiceItem) {
        val current = selectedServices.value.toMutableSet()
        if (current.contains(service) && current.size > 1) {
            current.remove(service)
        } else {
            current.add(service)
        }
        selectedServices.value = current
    }

    fun preselectService(service: DpsServiceItem) {
        selectedServices.value = setOf(service)
    }

    fun selectTown(town: DpsCoverageTown) {
        selectedTown.value = town
        estimatorMiles.value = town.approxMilesFromCorridor.coerceAtLeast(0)
    }

    fun setEstimatorMiles(miles: Int) {
        estimatorMiles.value = miles.coerceIn(0, 150)
    }

    fun submitRequest(request: ServiceRequest) {
        viewModelScope.launch {
            actionErrorMessage.value = null
            repository.submitServiceRequest(request)
                .onSuccess { saved ->
                    lastSubmittedRequest.value = saved
                }
                .onFailure { error ->
                    actionErrorMessage.value = error.localizedMessage ?: "Failed to save breakdown ticket"
                }
        }
    }

    fun clearLastSubmitted() {
        lastSubmittedRequest.value = null
    }

    fun clearErrorMessage() {
        actionErrorMessage.value = null
    }

    fun saveRig(rig: SavedRig) {
        viewModelScope.launch {
            actionErrorMessage.value = null
            repository.saveRig(rig)
                .onFailure { error ->
                    actionErrorMessage.value = error.localizedMessage ?: "Failed to save rig"
                }
        }
    }

    fun deleteRig(rigId: String) {
        viewModelScope.launch {
            actionErrorMessage.value = null
            repository.deleteRig(rigId)
                .onFailure { error ->
                    actionErrorMessage.value = error.localizedMessage ?: "Failed to delete rig"
                }
        }
    }

    fun deleteRequest(requestId: String) {
        viewModelScope.launch {
            actionErrorMessage.value = null
            repository.deleteRequest(requestId)
                .onFailure { error ->
                    actionErrorMessage.value = error.localizedMessage ?: "Failed to delete ticket"
                }
        }
    }

    fun setDarkModeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            actionErrorMessage.value = null
            repository.setDarkModeEnabled(enabled)
                .onFailure { error ->
                    actionErrorMessage.value = error.localizedMessage ?: "Failed to update theme preference"
                }
        }
    }

    private data class FormSelections(
        val services: Set<DpsServiceItem>,
        val town: DpsCoverageTown,
        val miles: Int,
        val submitted: ServiceRequest?,
        val actionError: String?,
    )

    private companion object {
        const val TAG = "DpsViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
