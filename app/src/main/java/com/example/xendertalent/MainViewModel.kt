package com.example.xendertalent

import androidx.lifecycle.ViewModel
import com.example.xendertalent.domain.model.ThemeMode
import com.example.xendertalent.domain.repository.SessionManager
import com.example.xendertalent.domain.repository.SettingsRepository
import com.example.xendertalent.ui.navigation.LoginDestination
import com.example.xendertalent.ui.navigation.MainDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    sessionManager: SessionManager,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    /** Opens Home directly when a saved session exists, including after the app is closed and reopened. */
    val startDestination: Any = if (sessionManager.isLoggedIn) MainDestination else LoginDestination

    val themeMode: StateFlow<ThemeMode> = settingsRepository.themeMode
}
