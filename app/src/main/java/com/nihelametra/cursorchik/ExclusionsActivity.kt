package com.nihelametra.cursorchik

import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.graphics.drawable.toBitmap
import com.nihelametra.cursorchik.settings.SettingsKeys
import com.nihelametra.cursorchik.settings.SettingsRepository
import com.nihelametra.cursorchik.settings.SettingsState
import com.nihelametra.cursorchik.ui.components.gradientOverlay
import com.nihelametra.cursorchik.ui.components.universalTriggerPadding
import com.nihelametra.cursorchik.ui.theme.CursorchikTheme
import java.text.Collator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ExclusionsActivity : ComponentActivity() {
    companion object {
        const val EXTRA_IS_PICKER = "extra_is_picker"
        const val EXTRA_REPO_KEY = "extra_repo_key"
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val isPicker = intent.getBooleanExtra(EXTRA_IS_PICKER, false)
        val repoKeyName = intent.getStringExtra(EXTRA_REPO_KEY) ?: ""

        setContent {
            CursorchikTheme {
                var apps by remember { mutableStateOf<List<AppItem>?>(null) }
                LaunchedEffect(Unit) {
                    apps = loadAppList(this@ExclusionsActivity, packageManager)
                }
                val loaded = apps
                if (loaded == null) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        LoadingIndicator()
                    }
                } else {
                    PackageListScreen(loaded, isPicker, repoKeyName) { finish() }
                }
            }
        }
    }
}

@Composable
private fun PackageListScreen(
    apps: List<AppItem>,
    isPicker: Boolean,
    repoKeyName: String,
    onFinish: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val target = when (repoKeyName) {
        SettingsKeys.BELOW_LEFT_PACKAGE.name -> SettingsKeys.BELOW_LEFT_PACKAGE to SettingsState.belowLeftPackage
        SettingsKeys.BELOW_RIGHT_PACKAGE.name -> SettingsKeys.BELOW_RIGHT_PACKAGE to SettingsState.belowRightPackage
        SettingsKeys.ASSISTANT_PACKAGE.name -> SettingsKeys.ASSISTANT_PACKAGE to SettingsState.assistantPackage
        SettingsKeys.ABOVE_LEFT_PACKAGE.name -> SettingsKeys.ABOVE_LEFT_PACKAGE to SettingsState.aboveLeftPackage
        SettingsKeys.ABOVE_RIGHT_PACKAGE.name -> SettingsKeys.ABOVE_RIGHT_PACKAGE to SettingsState.aboveRightPackage
        else -> null
    }
    val selected = if (isPicker) setOfNotNull(target?.second?.value) else SettingsState.excludedApps.value
    var query by rememberSaveable { mutableStateOf("") }
    var lastToggled by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val visible = remember(apps, selected, query) {
        val term = query.trim()
        apps.filter { it.name.contains(term, true) || it.packageName.contains(term, true) }
            .sortedByDescending { it.packageName in selected }
    }

    Scaffold(
        modifier = Modifier.imePadding(),
        bottomBar = {
            AppSearchBar(query) {
                query = it
                listState.requestScrollToItem(0)
            }
        }
    ) { padding ->
        if (visible.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.no_matching_apps))
            }
        } else {
            LazyColumn(
                state = listState,
                contentPadding = padding,
                modifier = Modifier.fillMaxSize().gradientOverlay(
                    topHeight = padding.calculateTopPadding() + 16.dp,
                    bottomHeight = padding.calculateBottomPadding(),
                    steepness = 0.1f
                )
            ) {
                items(visible, key = { it.packageName }) { app ->
                    AppItemRow(
                        appItem = app,
                        isPicker = isPicker,
                        isChecked = app.packageName in selected,
                        modifier = Modifier
                            .zIndex(if (app.packageName == lastToggled) 1f else 0f)
                            .animateItem(
                                fadeInSpec = null,
                                placementSpec = tween(durationMillis = 300),
                                fadeOutSpec = null
                            )
                            .background(MaterialTheme.colorScheme.background)
                    ) { checked ->
                        if (isPicker) {
                            scope.launch {
                                target?.let { (key, state) ->
                                    SettingsRepository.write(context, key, app.packageName)
                                    state.value = app.packageName
                                }
                                onFinish()
                            }
                        } else {
                            lastToggled = app.packageName
                            val current = SettingsState.excludedApps.value
                            val updated = if (checked) current + app.packageName else current - app.packageName
                            SettingsRepository.setExcludedApps(context, updated)
                            // Keep the viewport steady when the tapped row changes groups.
                            listState.requestScrollToItem(
                                listState.firstVisibleItemIndex,
                                listState.firstVisibleItemScrollOffset
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppSearchBar(query: String, onQueryChange: (String) -> Unit) {
    val focus = LocalFocusManager.current
    val color = MaterialTheme.colorScheme.surfaceContainerHigh
    Box(
        Modifier.fillMaxWidth().universalTriggerPadding().navigationBarsPadding().padding(bottom = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        TextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
            shape = CircleShape,
            singleLine = true,
            placeholder = { Text(stringResource(R.string.search_apps)) },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Rounded.Close, stringResource(R.string.translation_clear_search))
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = color,
                unfocusedContainerColor = color,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )
    }
}

data class AppItem(
    val name: String,
    val packageName: String,
    val icon: Drawable
)

@Composable
fun AppItemRow(
    appItem: AppItem,
    isPicker: Boolean,
    isChecked: Boolean,
    modifier: Modifier = Modifier,
    onCheckedChange: (Boolean) -> Unit
) {
    val selection = if (isPicker) {
        Modifier.selectable(isChecked, role = Role.RadioButton) { onCheckedChange(true) }
    } else {
        Modifier.toggleable(isChecked, role = Role.Checkbox, onValueChange = onCheckedChange)
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(selection)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            bitmap = remember(appItem.icon) { appItem.icon.toBitmap().asImageBitmap() },
            contentDescription = null,
            modifier = Modifier
                .size(50.dp)
        )
        Text(
            modifier = Modifier
                .padding(16.dp)
                .weight(1F),
            text = appItem.name,
            style = MaterialTheme.typography.bodyLarge
        )
        if (isPicker && isChecked) {
            Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.primary)
        } else if (!isPicker) {
            Checkbox(
                modifier = Modifier.padding(0.dp),
                checked = isChecked,
                onCheckedChange = null
            )
        }
    }
}

suspend fun loadAppList(
    activity: ExclusionsActivity,
    packageManager: PackageManager
): List<AppItem> = withContext(Dispatchers.IO) {
    val launcherIntent = Intent(Intent.ACTION_MAIN, null).apply {
        addCategory(Intent.CATEGORY_LAUNCHER)
    }
    val currentPackageName = activity.packageName
    val launcherApps: List<ResolveInfo> =
        packageManager.queryIntentActivities(launcherIntent, 0)
    val appItems = launcherApps.mapNotNull { resolveInfo ->
        val packageName = resolveInfo.activityInfo.packageName
        if (packageName == currentPackageName) {
            null
        } else {
            AppItem(
                name = resolveInfo.loadLabel(packageManager).toString(),
                packageName = packageName,
                icon = resolveInfo.loadIcon(packageManager)
            )
        }
    }
    val collator = Collator.getInstance()
    appItems.distinctBy { it.packageName }.sortedWith(compareBy(collator) { it.name })
}
