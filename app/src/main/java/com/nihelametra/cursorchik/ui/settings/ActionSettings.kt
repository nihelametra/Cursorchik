@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.nihelametra.cursorchik.ui.settings

import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.nihelametra.cursorchik.HowToUseActivity
import com.nihelametra.cursorchik.R
import com.nihelametra.cursorchik.actions.NO_ACTION
import com.nihelametra.cursorchik.settings.SettingsKeys
import com.nihelametra.cursorchik.settings.SettingsKeys.ABOVE_LEFT_ACTION
import com.nihelametra.cursorchik.settings.SettingsKeys.ABOVE_RIGHT_ACTION
import com.nihelametra.cursorchik.settings.SettingsKeys.BELOW_LEFT_ACTION
import com.nihelametra.cursorchik.settings.SettingsKeys.BELOW_RIGHT_ACTION
import com.nihelametra.cursorchik.settings.SettingsKeys.QUICK_ACTION_ON_BOUNDARY_CROSSING
import com.nihelametra.cursorchik.settings.SettingsState
import com.nihelametra.cursorchik.ui.components.CardPosition
import com.nihelametra.cursorchik.ui.components.SettingsCard
import com.nihelametra.cursorchik.ui.components.adaptiveContentPadding
import com.nihelametra.cursorchik.ui.components.appTonalButtonColors
import com.nihelametra.cursorchik.ui.components.settingsContentInsets

@Composable
fun ActionsSettings(scrollState: androidx.compose.foundation.ScrollState) {
    val context = LocalContext.current
    val contentInsets = settingsContentInsets()
    val topPadding = contentInsets.calculateTopPadding()
    val bottomPadding = contentInsets.calculateBottomPadding()

    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .adaptiveContentPadding(),
    ) {
        Spacer(Modifier.height(topPadding))
        AssistantSettings()
        Row(Modifier.height(IntrinsicSize.Min)) {
            key(ABOVE_LEFT_ACTION.name) {
                ActionsDialogMenu(
                    key = ABOVE_LEFT_ACTION,
                    label = stringResource(R.string.above_the_left),
                    packageKey = SettingsKeys.ABOVE_LEFT_PACKAGE.name,
                    packageName = SettingsState.aboveLeftPackage.value,
                    position = CardPosition.Top,
                    modifier = Modifier.weight(1f)
                ) {
                    SettingsState.aboveLeftAction.intValue = it
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            key(ABOVE_RIGHT_ACTION.name) {
                ActionsDialogMenu(
                    key = ABOVE_RIGHT_ACTION,
                    label = stringResource(R.string.above_the_right),
                    packageKey = SettingsKeys.ABOVE_RIGHT_PACKAGE.name,
                    packageName = SettingsState.aboveRightPackage.value,
                    position = CardPosition.Top,
                    modifier = Modifier.weight(1f)
                ) {
                    SettingsState.aboveRightAction.intValue = it
                }
            }
        }
        Row(Modifier.height(IntrinsicSize.Min)) {
            key(BELOW_LEFT_ACTION.name) {
                ActionsDialogMenu(
                    key = BELOW_LEFT_ACTION,
                    label = stringResource(R.string.below_the_left),
                    packageKey = SettingsKeys.BELOW_LEFT_PACKAGE.name,
                    packageName = SettingsState.belowLeftPackage.value,
                    position = CardPosition.Bottom,
                    modifier = Modifier.weight(1f)
                ) {
                    SettingsState.belowLeftAction.intValue = it
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            key(BELOW_RIGHT_ACTION.name) {
                ActionsDialogMenu(
                    key = BELOW_RIGHT_ACTION,
                    label = stringResource(R.string.below_the_right),
                    packageKey = SettingsKeys.BELOW_RIGHT_PACKAGE.name,
                    packageName = SettingsState.belowRightPackage.value,
                    position = CardPosition.Bottom,
                    modifier = Modifier.weight(1f)
                ) {
                    SettingsState.belowRightAction.intValue = it
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            FilledTonalButton(onClick = {
                val intent = Intent(context, HowToUseActivity::class.java).apply {
                    putExtra(HowToUseActivity.EXTRA_INITIAL_PAGE, 4)
                    putExtra(HowToUseActivity.EXTRA_LOCK_PAGE, true)
                }
                context.startActivity(intent)
            }, colors = appTonalButtonColors()) { Text(stringResource(R.string.how_it_works)) }
        }
        Spacer(Modifier.height(12.dp))
        SettingSwitch(
            default = SettingsState.quickActionOnBoundaryCrossing.value,
            key = SettingsKeys.QUICK_ACTION_ON_BOUNDARY_CROSSING,
            title = stringResource(R.string.quick_action_on_boundary_crossing),
            info = stringResource(R.string.quick_action_on_boundary_crossing_info),
            position = CardPosition.Single,
            action = {
                SettingsState.quickActionOnBoundaryCrossing.value = it
            }
        )
        Spacer(Modifier.height(bottomPadding))
    }
}

@Composable
private fun AssistantSettings() {
    val context = LocalContext.current
    val roles = remember(context) { context.getSystemService(RoleManager::class.java) }
    val role = RoleManager.ROLE_ASSISTANT
    if (!roles.isRoleAvailable(role)) return

    var expanded by rememberSaveable { mutableStateOf(false) }
    var isAssistant by remember { mutableStateOf(roles.isRoleHeld(role)) }
    LifecycleResumeEffect(roles) {
        isAssistant = roles.isRoleHeld(role)
        onPauseOrDispose {}
    }

    ActionsDialogMenu(
        key = SettingsKeys.ASSISTANT_ACTION,
        label = stringResource(R.string.assistant_gesture),
        packageKey = SettingsKeys.ASSISTANT_PACKAGE.name,
        packageName = SettingsState.assistantPackage.value,
        position = CardPosition.Top
    ) {
        SettingsState.assistantAction.intValue = it
    }
    val configured = SettingsState.assistantAction.intValue != NO_ACTION
    val status = when {
        isAssistant -> R.string.assistant_default
        configured -> R.string.assistant_inactive
        else -> R.string.assistant_not_default
    }
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, label = "Assistant details")
    SettingsCard(
        position = if (expanded) CardPosition.Middle else CardPosition.Bottom,
        onClick = { expanded = !expanded }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(status),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge,
                color = when {
                    isAssistant -> MaterialTheme.colorScheme.primary
                    configured -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            Icon(
                painter = painterResource(R.drawable.keyboard_arrow_down),
                contentDescription = stringResource(
                    if (expanded) R.string.hide_assistant_details else R.string.show_assistant_details
                ),
                modifier = Modifier.rotate(rotation)
            )
        }
    }
    AnimatedVisibility(
        visible = expanded,
        modifier = Modifier.fillMaxWidth(),
        enter = expandVertically(
            animationSpec = tween(270, easing = EaseOutCubic),
            expandFrom = Alignment.Top
        ) + fadeIn(tween(180, delayMillis = 90)),
        exit = shrinkVertically(
            animationSpec = tween(270, easing = EaseOutCubic),
            shrinkTowards = Alignment.Top
        ) + fadeOut(tween(180))
    ) {
        SettingsCard(position = CardPosition.Bottom) {
            Text(stringResource(R.string.assistant_gesture_info), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            FilledTonalButton(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                colors = appTonalButtonColors(),
                onClick = {
                    context.openAssistantSettings(
                        Intent(Settings.ACTION_VOICE_INPUT_SETTINGS),
                        Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
                    )
                }
            ) {
                Text(stringResource(if (isAssistant) R.string.change_assistant else R.string.set_assistant))
            }
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.assistant_swipe_setup), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            FilledTonalButton(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                colors = appTonalButtonColors(),
                onClick = {
                    // This Settings shortcut is available on AOSP but varies by manufacturer.
                    context.openAssistantSettings(
                        Intent("com.android.settings.NAVIGATION_MODE_SETTINGS").setPackage("com.android.settings")
                    )
                }
            ) {
                Text(stringResource(R.string.open_navigation_settings))
            }
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.assistant_limits), style = MaterialTheme.typography.bodySmall)
        }
    }
    Spacer(Modifier.height(12.dp))
}

private fun Context.openAssistantSettings(vararg screens: Intent) {
    for (screen in screens) {
        try {
            startActivity(screen)
            return
        } catch (_: ActivityNotFoundException) {
            continue
        } catch (_: SecurityException) {
            continue
        }
    }
    startActivity(Intent(Settings.ACTION_SETTINGS))
}
