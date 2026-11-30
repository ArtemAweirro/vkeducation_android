package com.practicum.vkeducation.presentation.appdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.practicum.vkeducation.domain.appdetails.AppSummary
import com.practicum.vkeducation.domain.appdetails.Category
import com.practicum.vkeducation.domain.appdetails.SimilarApp
import com.practicum.vkeducation.domain.repository.AppDetailsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class AppDetailsViewModel @Inject constructor(
    private val appDetailsRepository: AppDetailsRepository,
) : ViewModel() {

    private val appId = "fa2e31b8-1234-4cf7-9914-108a170a1b01"

    private val _state = MutableStateFlow<AppDetailsState>(AppDetailsState.Loading)
    val state: StateFlow<AppDetailsState> = _state.asStateFlow()

    private var installJob: Job? = null

    init {
        fetchAppDetails()
        observeAppDetails()
    }

    private fun fetchAppDetails() {
        viewModelScope.launch {
            try {
                appDetailsRepository.fetchAppDetails(appId)
            } catch (_: Exception) {
                // Managed by flow catch
            }
        }
    }

    private fun observeAppDetails() {
        viewModelScope.launch {
            appDetailsRepository.observeAppDetails(appId)
                .catch { _state.value = AppDetailsState.Error }
                .collect { appDetails ->
                    val currentContent = _state.value as? AppDetailsState.Content
                    val currentInstallState = currentContent?.installState ?: InstallState.NotInstalled
                    val similarApps = currentContent?.similarApps?.ifEmpty { getMockSimilarApps() } ?: getMockSimilarApps()
                    val showcaseApps = currentContent?.showcaseApps?.ifEmpty { getMockShowcaseApps() } ?: getMockShowcaseApps()

                    _state.value = AppDetailsState.Content(
                        appDetails = appDetails,
                        similarApps = similarApps,
                        showcaseApps = showcaseApps,
                        descriptionCollapsed = false,
                        installState = currentInstallState,
                    )
                }
        }
    }

    fun toggleWishlist() {
        viewModelScope.launch {
            appDetailsRepository.toggleWishlist(appId)
        }
    }

    fun onInstallClick() {
        val current = _state.value
        if (current !is AppDetailsState.Content) return

        if (current.installState is InstallState.Installing) {
            installJob?.cancel()
            installJob = null
            _state.update { state ->
                if (state is AppDetailsState.Content) {
                    state.copy(installState = InstallState.NotInstalled)
                } else state
            }
        } else {
            installJob?.cancel()
            installJob = viewModelScope.launch {
                emulateInstall()
            }
        }
    }

    private suspend fun emulateInstall() {
        for (progress in 0..100 step 5) {
            _state.update { state ->
                if (state is AppDetailsState.Content) {
                    state.copy(installState = InstallState.Installing(progress))
                } else state
            }
            delay(150.milliseconds)
        }
        _state.update { state ->
            if (state is AppDetailsState.Content) {
                state.copy(installState = InstallState.Installed)
            } else state
        }
    }

    private fun getMockSimilarApps(): List<SimilarApp> {
        return List(15) { index ->
            SimilarApp(
                id = "similar-app-$index",
                name = "Гильдия Героев: Экшен ММО РПГ: $index",
                iconUrl = "https://static.rustore.ru/imgproxy/APsbtHxkVa4MZ0DXjnIkSwFQ_KVIcqHK9o3gHY6pvOQ/preset:web_app_icon_62/plain/https://static.rustore.ru/apk/393868735/content/ICON/3f605e3e-f5b3-434c-af4d-77bc5f38820e.png@webp",
            )
        }
    }

    private fun getMockShowcaseApps(): List<AppSummary> {
        return listOf(
            AppSummary(
                id = "showcase-1",
                name = "VK Мессенджер",
                description = "Общение с друзьями и близкими",
                iconUrl = "https://static.rustore.ru/imgproxy/APsbtHxkVa4MZ0DXjnIkSwFQ_KVIcqHK9o3gHY6pvOQ/preset:web_app_icon_62/plain/https://static.rustore.ru/apk/393868735/content/ICON/3f605e3e-f5b3-434c-af4d-77bc5f38820e.png@webp",
                category = Category.SOCIAL
            ),
            AppSummary(
                id = "showcase-2",
                name = "VK Музыка",
                description = "Любимые треки без интернета",
                iconUrl = "https://static.rustore.ru/imgproxy/APsbtHxkVa4MZ0DXjnIkSwFQ_KVIcqHK9o3gHY6pvOQ/plain/https://static.rustore.ru/apk/393868735/content/ICON/3f605e3e-f5b3-434c-af4d-77bc5f38820e.png@webp",
                category = Category.MUSIC
            ),
            AppSummary(
                id = "showcase-3",
                name = "VK Видео",
                description = "Фильмы, сериалы и шоу",
                iconUrl = "https://static.rustore.ru/imgproxy/APsbtHxkVa4MZ0DXjnIkSwFQ_KVIcqHK9o3gHY6pvOQ/plain/https://static.rustore.ru/apk/393868735/content/ICON/3f605e3e-f5b3-434c-af4d-77bc5f38820e.png@webp",
                category = Category.VIDEO
            )
        )
    }
}
