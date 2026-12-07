package dreammaker.android.expensetracker.ui.group.inputgroup

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import dreammaker.android.expensetracker.R
import dreammaker.android.expensetracker.ui.model.UiDialog
import dreammaker.android.expensetracker.ui.navigation.AppDestination
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import rahulstech.android.expensetracker.domain.GroupRepository
import javax.inject.Inject


@HiltViewModel
class GroupInputViewModel @Inject constructor(
    private val savedState: SavedStateHandle,
    private val groupRepo: GroupRepository
): ViewModel() {

    companion object {
        private const val TAG = "GroupInputViewModel"
    }

    private val _uiState = MutableStateFlow(GroupInputUiState())

    val uiState: StateFlow<GroupInputUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<GroupInputUiEffect>()

    val uiEffect: Flow<GroupInputUiEffect> = _uiEffect.receiveAsFlow()

    init {
        runCatching {
            val route = savedState.toRoute<AppDestination.EditGroup>()
            loadGroup(route.groupId)
        }
    }

    fun handleUiEvent(event: GroupInputUiEvent) {
        when(event) {

            is GroupInputUiEvent.NameChange -> {
                _uiState.update {
                    it.copy(name = event.name)
                }
            }
            is GroupInputUiEvent.SaveGroup -> {
                saveGroup()
            }
            is GroupInputUiEvent.AddMoreGroup -> {
                _uiState.update {
                    it.copy(
                        id = 0, name = "",
                        nameError = null, balanceError = null,
                        showDialog = UiDialog.None
                    )
                }
            }
            is GroupInputUiEvent.DismissDialog -> {
                _uiState.update {
                    it.copy(showDialog = UiDialog.None)
                }
            }
            
            is GroupInputUiEvent.ShowHelp -> {
                _uiState.update {
                    it.copy(showHelp = true)
                }
            }
            
            is GroupInputUiEvent.DismissHelp -> {
                _uiState.update {
                    it.copy(showHelp = false)
                }
            }
        }
    }

    private fun loadGroup(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isEditing = true, isLoading = true) }

            groupRepo.getGroupById(id)
                .take(1)
                .catch { cause ->
                    _uiEffect.send(GroupInputUiEffect.ShowGroupLoadErrorAndExit(cause))
                }
                .collectLatest { loadedGroup ->
                    loadedGroup?.let { group ->
                        _uiState.update { state ->
                            state.copy(
                                id = group.id,
                                name = group.name,
                                balance = group.balance,
                                isLoading = false
                            )
                        }
                    } ?: _uiEffect.send(GroupInputUiEffect.ShowGroupNotFoundAndExit)
                }
        }
    }

    private fun saveGroup() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, showDialog = UiDialog.PendingSave) }
            val state = _uiState.value
            val name = state.name
            if (name.isBlank()) {

                _uiState.update {
                    it.copy(
                        isSaving = false,
                        nameError = R.string.error_empty_input,
                        showDialog = UiDialog.None
                    )
                }
            }
            else {
                val group = state.toGroup()
                try {
                    if (state.isEditing) {
                        groupRepo.editGroup(group)
                    }
                    else {
                        groupRepo.createGroup(group)
                    }
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            showDialog = if (it.isEditing) UiDialog.None else UiDialog.AddMore)
                    }
                    _uiEffect.send(GroupInputUiEffect.ShowGroupSaveSuccessful(state.isEditing))
                }
                catch (ex: CancellationException) {
                    throw ex
                }
                catch (cause: Exception) {
                    Log.e(TAG, "save group error ", cause)
                    _uiState.update {
                        it.copy(isSaving = false, showDialog = UiDialog.SaveError(cause))
                    }
                }
            }
        }
    }
}
