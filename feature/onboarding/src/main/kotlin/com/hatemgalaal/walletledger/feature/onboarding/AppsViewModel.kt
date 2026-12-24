package com.hatemgalaal.walletledger.feature.onboarding

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Build
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hatemgalaal.walletledger.core.domain.sample.CaptureSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.text.Collator
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Immutable
internal data class InstalledApp(
    val packageName: String,
    val label: String,
    val icon: ImageBitmap?,
    val suggested: Boolean,
)

internal data class AppsUiState(
    val loading: Boolean = true,
    val apps: List<InstalledApp> = emptyList(),
    val selected: Set<String> = emptySet(),
    val saved: Boolean = false,
)

@HiltViewModel
internal class AppsViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val settings: CaptureSettings,
) : ViewModel() {
    private val mutableState = MutableStateFlow(AppsUiState())
    val state: StateFlow<AppsUiState> = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            val apps = withContext(Dispatchers.IO) { loadLauncherApps() }
            // Suggestions are used only until the user saves a list once; after that their own choice wins.
            val selected = if (settings.appsConfirmed.first()) {
                settings.selectedApps.first()
            } else {
                apps.filter { it.suggested }.map { it.packageName }.toSet()
            }
            mutableState.value = AppsUiState(loading = false, apps = apps, selected = selected)
        }
    }

    fun toggle(packageName: String) = mutableState.update {
        val selected = if (packageName in it.selected) it.selected - packageName else it.selected + packageName
        it.copy(selected = selected)
    }

    fun save() {
        viewModelScope.launch {
            settings.setSelectedApps(mutableState.value.selected)
            mutableState.update { it.copy(saved = true) }
        }
    }

    private fun loadLauncherApps(): List<InstalledApp> {
        val pm = context.packageManager
        val collator = Collator.getInstance()
        return queryLauncher(pm)
            .map { it.activityInfo.applicationInfo }
            .distinctBy { it.packageName }
            .filter { it.packageName != context.packageName }
            .map { info ->
                val label = pm.getApplicationLabel(info).toString()
                InstalledApp(
                    packageName = info.packageName,
                    label = label,
                    icon = runCatching { pm.getApplicationIcon(info).toBitmap(ICON_PX, ICON_PX).asImageBitmap() }
                        .getOrNull(),
                    suggested = FinancialAppHints.isLikelyFinancial(info.packageName, label),
                )
            }
            .sortedWith(compareBy<InstalledApp> { !it.suggested }.thenBy(collator) { it.label })
    }

    private fun queryLauncher(pm: PackageManager): List<ResolveInfo> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }
    }

    private companion object {
        const val ICON_PX = 96
    }
}
