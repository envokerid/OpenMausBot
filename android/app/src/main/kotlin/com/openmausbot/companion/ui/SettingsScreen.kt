package com.openmausbot.companion.ui

import androidx.compose.ui.res.stringResource

import android.content.ClipData
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openmausbot.companion.ui.kit.AlertDialog
import com.openmausbot.companion.ui.kit.CircularProgressIndicator
import com.openmausbot.companion.ui.kit.OutlinedTextField
import com.openmausbot.companion.ui.kit.RadioButton
import com.openmausbot.companion.ui.kit.TextButton
import com.openmausbot.companion.R
import com.openmausbot.companion.core.ActivityDetail
import com.openmausbot.companion.core.Connection
import com.openmausbot.companion.core.RosterDensity
import com.openmausbot.companion.core.Session
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import com.openmausbot.companion.ui.kit.GroupNote
import com.openmausbot.companion.ui.kit.GroupTitle
import com.openmausbot.companion.ui.kit.RowGroup
import com.openmausbot.companion.ui.kit.SettingRow
import com.openmausbot.companion.ui.kit.Switch
import com.openmausbot.companion.ui.kit.rowGround

/**
 * What little the phone gets to configure — the port of
 * `ios/App/SettingsView.swift`.
 *
 * Almost nothing, on purpose: Phone settings, API keys and pairing all live
 * on the computer, because losing the phone must not mean losing the ability to
 * lock it out (§13). This is a status page with an unpair button.
 *
 * It is also the screen the unpaired home reaches, which is why both actions are
 * optional. `SettingsView(onConnect:)` in `ios/App/SettingsView.swift` does the
 * same thing: someone who answered "Not now" can still get to notifications
 * without first entering the connection flow they just declined, and the parts
 * that need a pairing — routines, unpairing, the address — are simply not there
 * to be pressed.
 */
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenRoutines: (() -> Unit)? = null,
    onOpenConnectedApps: (() -> Unit)? = null,
    /** Offered instead of the computer's details when there is no pairing. */
    onConnect: (() -> Unit)? = null,
) {
    val environment = LocalCompanion.current
    val session = environment.session
    val connection by session.connection.collectAsState()
    val connections by session.connections.collectAsState()
    val status by session.status.collectAsState()
    val notifications by environment.notifications.access.collectAsState()
    val activityDetail by environment.chatPreferences.activityDetail.collectAsState()
    val appearanceSkin by environment.chatPreferences.appearanceSkin.collectAsState()
    val rosterDensity by environment.chatPreferences.rosterDensity.collectAsState()
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboard.current
    val haptics = rememberHaptics()

    var editingAddress by remember { mutableStateOf(false) }
    var addressText by remember { mutableStateOf("") }
    var addressError by remember { mutableStateOf<String?>(null) }
    val invalidAddressMessage = stringResource(R.string.mobile_settings_invalid_address)
    var showingFullAddress by remember { mutableStateOf(false) }
    var addressCopied by remember { mutableStateOf(false) }
    var reconnecting by remember { mutableStateOf(false) }
    var confirmingUnpair by remember { mutableStateOf(false) }
    var pendingComputerRemoval by remember { mutableStateOf<Connection?>(null) }
    var choosingActivity by remember { mutableStateOf(false) }
    var choosingAppearance by remember { mutableStateOf(false) }
    var choosingDensity by remember { mutableStateOf(false) }
    var editingQuickReplies by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HeaderBackButton(onBack)
            Text(stringResource(R.string.mobile_settings_c7f73bb5), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        }

        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            RowGroup(stringResource(R.string.mobile_computer_924645b3)) {
                val bound = connection
                if (bound != null) {
                    val address = SettingsPolicy.addressText(bound)
                    SettingRow(stringResource(R.string.mobile_settings_name), value = bound.name)
                    AddressRow(
                        address = address,
                        expanded = showingFullAddress,
                        copied = addressCopied,
                        onToggle = { showingFullAddress = !showingFullAddress },
                        onCopy = {
                            scope.launch {
                                clipboard.setClipEntry(
                                    ClipEntry(ClipData.newPlainText(ADDRESS_CLIP_LABEL, address)),
                                )
                                addressCopied = true
                                delay(COPIED_LABEL_MILLIS)
                                addressCopied = false
                            }
                        },
                    )
                    // The stored address can simply go stale. Editing it here
                    // keeps the pairing and its token (§7).
                    SettingRow(
                        title = stringResource(R.string.mobile_edit_address_31fe67f4),
                        opens = true,
                        onClick = {
                            addressText = address
                            addressError = null
                            editingAddress = true
                        },
                    )
                } else if (onConnect != null) {
                    SettingRow(
                        title = stringResource(R.string.mobile_settings_connect_computer),
                        opens = true,
                        onClick = onConnect,
                    )
                }
                SettingRow(
                    title = stringResource(R.string.mobile_settings_connection_label),
                    value = localizedConnectionStatus(status),
                )
                if (bound != null) {
                    SettingRow(
                        title = stringResource(R.string.mobile_settings_connect_another_computer),
                        opens = true,
                        onClick = {
                            haptics.play(TactileAction.CONNECT_ANOTHER_COMPUTER)
                            session.beginPairing()
                        },
                    )
                }
            }

            val otherComputers = connections.filter { it.id != connection?.id }
            if (otherComputers.isNotEmpty()) {
                RowGroup(
                    title = stringResource(R.string.mobile_settings_other_computers),
                    note = stringResource(R.string.mobile_settings_computers_paired_separately),
                ) {
                    otherComputers.forEach { computer ->
                        SettingRow(
                            title = stringResource(R.string.mobile_settings_use_computer, computer.name),
                            opens = true,
                            onClick = {
                                haptics.play(TactileAction.SWITCH_COMPUTER)
                                session.switchComputer(computer.id)
                            },
                        )
                        SettingRow(
                            title = stringResource(R.string.mobile_settings_remove_computer, computer.name),
                            destructive = true,
                            onClick = { pendingComputerRemoval = computer },
                        )
                    }
                }
            }

            if (connection != null) {
                RowGroup(
                    title = stringResource(R.string.mobile_settings_troubleshooting),
                    note = localizedTroubleshootingText(status),
                ) {
                    SettingRow(
                        title = stringResource(R.string.mobile_settings_try_reconnecting),
                        enabled = !reconnecting,
                        trailing = {
                            if (reconnecting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                )
                            }
                        },
                        onClick = {
                            scope.launch {
                                reconnecting = true
                                // Waits until the stream leaves connecting (or 10s),
                                // so the spinner means what it appears to mean.
                                session.refresh()
                                reconnecting = false
                            }
                        },
                    )
                }
            }

            RowGroup(
                title = stringResource(R.string.mobile_settings_notifications_section),
                note = stringResource(R.string.mobile_settings_notifications_footer),
            ) {
                SettingRow(
                    title = stringResource(R.string.mobile_settings_status_label),
                    value = localizedNotificationStatus(notifications),
                )
                val actionable = NotificationPermissionController.buttonEnabled(notifications)
                SettingRow(
                    title = localizedNotificationButton(notifications),
                    enabled = actionable,
                    opens = actionable,
                    onClick = environment.notifications::act,
                )
            }

            val alwaysOnEnabled by environment.alwaysOnEnabled.collectAsState()
            RowGroup(
                title = stringResource(R.string.mobile_settings_background_connection),
                note = stringResource(
                    if (alwaysOnEnabled) R.string.mobile_settings_background_on_description
                    else R.string.mobile_settings_background_off_description,
                ),
            ) {
                val action = stringResource(
                    if (alwaysOnEnabled) R.string.mobile_settings_turn_off else R.string.mobile_settings_turn_on,
                )
                SettingRow(
                    title = stringResource(
                        if (alwaysOnEnabled) R.string.mobile_settings_always_on
                        else R.string.mobile_settings_only_while_open,
                    ),
                    trailing = { Switch(checked = alwaysOnEnabled, onCheckedChange = null) },
                    modifier = Modifier.toggleable(
                        value = alwaysOnEnabled,
                        role = Role.Switch,
                        onValueChange = { environment.onToggleAlwaysOn() },
                    ).semantics { onClick(label = action, action = null) },
                )
            }

            RowGroup(
                title = stringResource(R.string.mobile_settings_chat_section),
                note = localizedActivityCaption(activityDetail),
            ) {
                SettingRow(
                    title = stringResource(R.string.mobile_settings_activity_label),
                    value = localizedActivityLabel(activityDetail),
                    opens = true,
                    onClickLabel = stringResource(R.string.mobile_settings_change_activity_detail),
                    onClick = { choosingActivity = true },
                )
                SettingRow(
                    title = stringResource(R.string.mobile_quick_replies_c14223c4),
                    opens = true,
                    onClick = { editingQuickReplies = true },
                )
            }

            // Per device, like the desktop's sidebar density: a phone and a
            // laptop have different room for a list.
            RowGroup(title = localizedMobileCopy("Threads list"), note = localizedMobileCopy(rosterDensity.caption)) {
                SettingRow(
                    title = localizedMobileCopy("List density"),
                    value = localizedMobileCopy(rosterDensity.label),
                    opens = true,
                    onClickLabel = localizedMobileCopy("Change list density"),
                    onClick = { choosingDensity = true },
                )
            }

            RowGroup(stringResource(R.string.mobile_settings_appearance)) {
                SettingRow(
                    title = stringResource(R.string.mobile_settings_skin),
                    value = appearanceSkin.label,
                    opens = true,
                    onClickLabel = stringResource(R.string.mobile_settings_choose_skin),
                    onClick = { choosingAppearance = true },
                )
            }

            // Routine schedules live on the computer this phone is bound to.
            // With no binding there is nothing to schedule against, so the row
            // is absent rather than present and dead.
            if (onOpenRoutines != null || onOpenConnectedApps != null) {
                RowGroup(
                    title = stringResource(R.string.mobile_settings_workspace_section),
                    note = stringResource(R.string.mobile_settings_workspace_footer),
                ) {
                    onOpenRoutines?.let { openRoutines ->
                        SettingRow(
                            title = stringResource(R.string.mobile_threads_routines_65d7efcd),
                            icon = painterResource(R.drawable.ic_schedule),
                            opens = true,
                            onClick = openRoutines,
                        )
                    }
                    onOpenConnectedApps?.let { openConnectedApps ->
                        SettingRow(
                            title = stringResource(R.string.mobile_connected_apps_8ab72a8e),
                            icon = painterResource(R.drawable.ic_hub),
                            opens = true,
                            onClick = openConnectedApps,
                        )
                    }
                }
            }

            if (connection != null) {
                RowGroup(title = null, note = stringResource(R.string.mobile_settings_unpair_footer)) {
                    SettingRow(
                        title = stringResource(if (connections.size > 1) R.string.mobile_settings_remove_this_computer else R.string.mobile_settings_unpair_this_phone),
                        destructive = true,
                        onClick = { confirmingUnpair = true },
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GroupTitle(stringResource(R.string.mobile_settings_not_here), Modifier.padding(horizontal = 16.dp))
                GroupNote(stringResource(R.string.mobile_settings_not_here_body))
            }
        }
    }

    if (editingAddress) {
        AlertDialog(
            onDismissRequest = { editingAddress = false },
            title = { Text(stringResource(R.string.mobile_edit_address_31fe67f4)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.mobile_settings_edit_address_message), fontSize = 14.sp)
                    OutlinedTextField(
                        value = addressText,
                        onValueChange = {
                            addressText = it
                            addressError = null
                        },
                        placeholder = { Text(stringResource(R.string.mobile_https_mac_example_or_192_168_1_42__e277eb2d)) },
                        singleLine = true,
                        isError = addressError != null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    addressError?.let {
                        Text(it, fontSize = 13.sp, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Session re-parses, re-dials and persists; the walk and
                        // promote semantics stay its job. The form only refuses
                        // what it can already tell is not an address.
                        if (session.updateAddress(addressText)) {
                            editingAddress = false
                        } else {
                            addressError = invalidAddressMessage
                        }
                    },
                ) { Text(stringResource(R.string.mobile_save_efc007a3)) }
            },
            dismissButton = {
                TextButton(onClick = { editingAddress = false }) { Text(stringResource(R.string.mobile_cancel_77dfd213)) }
            },
        )
    }

    if (confirmingUnpair) {
        AlertDialog(
            onDismissRequest = { confirmingUnpair = false },
            title = { Text(if (connections.size > 1) stringResource(R.string.mobile_remove_connection_name_e686927b, connection?.name.orEmpty()) else stringResource(R.string.mobile_settings_unpair_confirm_title)) },
            text = {
                Text(
                    if (connections.size > 1) {
                        stringResource(R.string.mobile_this_removes_the_saved_connection__45c7d71e)
                    } else {
                        stringResource(R.string.mobile_settings_unpair_confirm_message)
                    },
                )
            },
            confirmButton = {
                TextButton(
                    destructive = true,
                    onClick = {
                        confirmingUnpair = false
                        // Local token and connection only. Revoking the device
                        // itself is Settings → Phone on the computer (§6).
                        session.signOut()
                    },
                ) {
                    // With another computer saved this removes one of them; the
                    // phone stays paired, so "Unpair" would be the wrong promise.
                    Text(stringResource(if (connections.size > 1) R.string.mobile_remove_e963907d else R.string.mobile_unpair_9c293ad4))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmingUnpair = false }) { Text(stringResource(R.string.mobile_cancel_77dfd213)) }
            },
        )
    }

    pendingComputerRemoval?.let { computer ->
        AlertDialog(
            onDismissRequest = { pendingComputerRemoval = null },
            title = { Text(stringResource(R.string.mobile_remove_computer_name_272e4835, computer.name)) },
            text = { Text(stringResource(R.string.mobile_this_removes_the_saved_connection__54db6818)) },
            confirmButton = {
                TextButton(
                    destructive = true,
                    onClick = {
                        pendingComputerRemoval = null
                        session.forgetConnection(computer.id)
                    },
                ) { Text(stringResource(R.string.mobile_remove_e963907d)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingComputerRemoval = null }) { Text(stringResource(R.string.mobile_cancel_77dfd213)) }
            },
        )
    }

    if (choosingActivity) {
        ChoiceDialog(
            title = "Activity detail",
            options = ActivityDetail.entries,
            selected = activityDetail,
            label = { it.label },
            caption = { it.caption },
            onChoose = environment.chatPreferences::setActivityDetail,
            onDismiss = { choosingActivity = false },
        )
    }

    if (choosingDensity) {
        ChoiceDialog(
            title = "List density",
            options = RosterDensity.entries,
            selected = rosterDensity,
            label = { it.label },
            caption = { it.caption },
            onChoose = environment.chatPreferences::setRosterDensity,
            onDismiss = { choosingDensity = false },
        )
    }

    if (choosingAppearance) {
        AlertDialog(
            onDismissRequest = { choosingAppearance = false },
            title = { Text(stringResource(R.string.mobile_settings_choose_skin)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AppearanceSkin.entries.forEach { skin ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = MIN_TOUCH_TARGET)
                                .selectable(
                                    selected = skin == appearanceSkin,
                                    role = Role.RadioButton,
                                    onClick = {
                                        environment.chatPreferences.setAppearanceSkin(skin)
                                        choosingAppearance = false
                                    },
                                )
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SkinSwatch(skin)
                            Text(
                                skin.label,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            RadioButton(selected = skin == appearanceSkin, onClick = null)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { choosingAppearance = false }) { Text(stringResource(R.string.mobile_cancel_77dfd213)) } },
        )
    }

    if (editingQuickReplies) {
        QuickRepliesEditor(
            preferences = environment.chatPreferences,
            onDismiss = { editingQuickReplies = false },
        )
    }
}

/**
 * One choice from a short list, each with the line that explains it. iOS draws
 * a Picker (SettingsView.swift:67-78), which marks the choice already in
 * force; three plain buttons do not, so these are radio rows.
 */
@Composable
private fun <T> ChoiceDialog(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    caption: (T) -> String,
    onChoose: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(localizedMobileCopy(title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                options.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = MIN_TOUCH_TARGET)
                            .selectable(
                                selected = option == selected,
                                role = Role.RadioButton,
                                onClick = {
                                    onChoose(option)
                                    onDismiss()
                                },
                            )
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                localizedMobileCopy(label(option)),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Start,
                            )
                            Text(localizedMobileCopy(caption(option)), fontSize = 13.sp, color = secondaryTint)
                        }
                        RadioButton(selected = option == selected, onClick = null)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.mobile_cancel_77dfd213)) } },
    )
}

@Composable
private fun SkinSwatch(skin: AppearanceSkin) {
    fun color(hex: String) = Color(cssHexToArgb(hex))
    Box(
        modifier = Modifier
            .size(width = 40.dp, height = 28.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(color(skin.colors.app))
            .border(1.dp, skinTokens.hairline, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .size(width = 26.dp, height = 14.dp)
                .background(color(skin.colors.control), RoundedCornerShape(4.dp))
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(6.dp).background(color(skin.colors.ink), CircleShape))
            Box(Modifier.size(6.dp).background(color(skin.colors.accent), CircleShape))
        }
    }
}

/**
 * The address, short enough to read at a glance and long enough to copy — the
 * port of the connection details in `ios/App/SettingsView.swift:346-371`.
 */
@Composable
private fun AddressRow(
    address: String,
    expanded: Boolean,
    copied: Boolean,
    onToggle: () -> Unit,
    onCopy: () -> Unit,
) {
    Column(
        modifier = Modifier.rowGround().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(stringResource(R.string.mobile_address_d70f93df), fontSize = 15.sp)
        if (expanded) {
            // Selectable, because the reason to show it in full is to take it away.
            SelectionContainer {
                Text(
                    text = address,
                    fontSize = 13.sp,
                    fontFamily = GeistMono,
                    color = secondaryTint,
                )
            }
        } else {
            Text(
                text = shortenedAddress(address),
                fontSize = 13.sp,
                fontFamily = GeistMono,
                color = secondaryTint,
                maxLines = 1,
                overflow = TextOverflow.MiddleEllipsis,
            )
        }
        Row(modifier = Modifier.offset(x = (-14).dp)) {
            TextButton(onClick = onToggle) {
                Text(if (expanded) stringResource(R.string.mobile_hide_full_address_63c5e519) else stringResource(R.string.mobile_show_full_address_889be5c7))
            }
            TextButton(onClick = onCopy) {
                Text(if (copied) stringResource(R.string.mobile_copied_8e3df45a) else stringResource(R.string.mobile_copy_af74f7c5))
            }
        }
    }
}

@Composable
private fun localizedConnectionStatus(status: Session.Status): String = when (status) {
    Session.Status.Live -> stringResource(R.string.mobile_settings_connected_status)
    Session.Status.Connecting -> stringResource(R.string.mobile_settings_connecting_status)
    Session.Status.Unpaired -> stringResource(R.string.mobile_settings_not_paired_status)
    Session.Status.Unauthorized -> stringResource(R.string.mobile_settings_unpaired_on_computer_status)
    is Session.Status.Offline -> status.message
}

@Composable
private fun localizedTroubleshootingText(status: Session.Status): String = when (status) {
    Session.Status.Live -> stringResource(R.string.mobile_settings_troubleshooting_live)
    Session.Status.Connecting -> stringResource(R.string.mobile_settings_troubleshooting_connecting)
    Session.Status.Unauthorized -> stringResource(R.string.mobile_settings_troubleshooting_unpaired)
    Session.Status.Unpaired -> stringResource(R.string.mobile_settings_troubleshooting_not_paired)
    is Session.Status.Offline -> status.message
}

@Composable
private fun localizedNotificationStatus(access: NotificationAccess): String = when (access) {
    NotificationAccess.GRANTED -> stringResource(R.string.mobile_settings_notifications_allowed)
    NotificationAccess.ASKABLE -> stringResource(R.string.mobile_settings_notifications_not_allowed)
    NotificationAccess.BLOCKED -> stringResource(R.string.mobile_settings_notifications_disabled)
}

@Composable
private fun localizedNotificationButton(access: NotificationAccess): String = when (access) {
    NotificationAccess.GRANTED -> stringResource(R.string.mobile_settings_notifications_on)
    NotificationAccess.ASKABLE -> stringResource(R.string.mobile_settings_enable_notifications)
    NotificationAccess.BLOCKED -> stringResource(R.string.mobile_settings_open_notification_settings)
}

@Composable
private fun localizedActivityLabel(detail: ActivityDetail): String = when (detail) {
    ActivityDetail.FULL -> stringResource(R.string.mobile_activity_full)
    ActivityDetail.REDUCED -> stringResource(R.string.mobile_activity_reduced)
    ActivityDetail.HIDDEN -> stringResource(R.string.mobile_activity_hidden)
}

@Composable
private fun localizedActivityCaption(detail: ActivityDetail): String = when (detail) {
    ActivityDetail.FULL -> stringResource(R.string.mobile_activity_full_caption)
    ActivityDetail.REDUCED -> stringResource(R.string.mobile_activity_reduced_caption)
    ActivityDetail.HIDDEN -> stringResource(R.string.mobile_activity_hidden_caption)
}

private const val ADDRESS_CLIP_LABEL = "OpenMausMobile computer address"

/** Long enough for "Copied" to be read, short enough not to linger (iOS `:363-367`). */
private const val COPIED_LABEL_MILLIS = 2_000L

/**
 * What the Troubleshooting section says before offering to reconnect — the port
 * of `ConnectionSecurityView.troubleshootingText` (`ios/App/SettingsView.swift:445-458`).
 */
internal fun troubleshootingText(status: Session.Status): String = when (status) {
    Session.Status.Live -> "This computer is connected and responding normally."
    Session.Status.Connecting -> "OpenMausBot is trying the saved connection automatically."
    Session.Status.Unauthorized -> "This phone was removed from the computer. Pair it again to reconnect."
    Session.Status.Unpaired -> "This phone is not paired with a computer."
    is Session.Status.Offline -> status.message
}

/**
 * The address with its middle taken out, so a long tailnet name still shows the
 * host and the port it ends in — `shortened` in `ios/App/SettingsView.swift:460-464`.
 */
internal fun shortenedAddress(address: String): String {
    if (address.length <= 14) return address
    val leading = minOf(20, maxOf(8, address.length - 8))
    return address.take(leading) + "…" + address.takeLast(6)
}
