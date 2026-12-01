package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.AppPreferencesRepository
import com.example.domain.model.NovaPermissionChecker
import com.example.domain.model.NovaPermissionItem
import com.example.ui.theme.NovaThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainUiState(
    val isLoading: Boolean = true,
    val preferences: AppPreferences = AppPreferences(),
    val permissions: List<NovaPermissionItem> = emptyList()
) {
    val grantedCount: Int get() = permissions.count { it.isGranted }
    val totalCount: Int get() = permissions.size
    val readinessFraction: Float
        get() = if (totalCount == 0) 0f else grantedCount.toFloat() / totalCount.toFloat()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = AppPreferencesRepository(application.applicationContext)
    private val permissionsFlow = MutableStateFlow(
        NovaPermissionChecker.loadAllPermissions(application.applicationContext)
    )

    val uiState: StateFlow<MainUiState> = combine(
        preferencesRepository.preferencesFlow,
        permissionsFlow
    ) { prefs, perms ->
        MainUiState(
            isLoading = false,
            preferences = prefs,
            permissions = perms
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState()
    )

    fun refreshPermissions() {
        permissionsFlow.value = NovaPermissionChecker.loadAllPermissions(
            getApplication<Application>().applicationContext
        )
    }

    fun setThemeMode(mode: NovaThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDynamicColorEnabled(enabled)
        }
    }

    fun setHapticFeedbackEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setHapticFeedbackEnabled(enabled)
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            preferencesRepository.setOnboardingCompleted(true)
        }
    }

    fun reopenOnboarding() {
        viewModelScope.launch {
            preferencesRepository.setOnboardingCompleted(false)
        }
    }
}
