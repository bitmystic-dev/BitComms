package com.sosauce.cinnamon.settings

import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.ContactsContract
import android.widget.Toast
import android.provider.Settings
import android.telephony.PhoneNumberUtils
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.core.datastore.rememberCallLogSwipeLeft
import com.sosauce.cinnamon.core.datastore.rememberCallLogSwipeRight
import com.sosauce.cinnamon.core.datastore.rememberEnableT9Dialing
import com.sosauce.cinnamon.core.datastore.rememberEmergencyRingEnabled
import com.sosauce.cinnamon.core.datastore.rememberEmergencyRingContacts
import com.sosauce.cinnamon.core.datastore.rememberGroupSubsequentCalls
import com.sosauce.cinnamon.core.datastore.rememberProximitySensorInCall
import com.sosauce.cinnamon.core.utils.SwipeAction
import com.sosauce.cinnamon.settings.components.AskEveryTimeSelector
import com.sosauce.cinnamon.settings.components.CallConfirmationSetting
import com.sosauce.cinnamon.settings.components.PhoneAccountHandleSelector
import com.sosauce.cinnamon.settings.components.NoSwipeAction
import com.sosauce.cinnamon.settings.components.SpeedDialDialog
import com.sosauce.cinnamon.settings.components.SwipeActionOption
import com.sosauce.cinnamon.settings.components.SwipeActionsSettings
import com.sosauce.nekobites.components.settings.SettingsClickable
import com.sosauce.nekobites.components.settings.SettingsEmptyState
import com.sosauce.nekobites.components.settings.SettingsGroup
import com.sosauce.nekobites.components.settings.SettingsPicker
import com.sosauce.nekobites.components.settings.SettingsSwitch
import kotlinx.coroutines.flow.map
import org.koin.androidx.compose.koinViewModel

@Composable
fun SettingsPhone() {

    val context = LocalContext.current
    val notificationManager = context.getSystemService(NotificationManager::class.java)
    var groupSubCalls by rememberGroupSubsequentCalls()
    var t9Dialing by rememberEnableT9Dialing()
    var proximitySensor by rememberProximitySensorInCall()
    var swipeRight by rememberCallLogSwipeRight()
    var swipeLeft by rememberCallLogSwipeLeft()
    var emergencyRingEnabled by rememberEmergencyRingEnabled()
    var emergencyRingContacts by rememberEmergencyRingContacts()
    var showSpeedDial by remember { mutableStateOf(false) }

    val contactPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = result.data?.data ?: return@rememberLauncherForActivityResult
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )
        context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val numberIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                if (numberIndex >= 0) {
                    val number = cursor.getString(numberIndex)
                    val normalized = PhoneNumberUtils.normalizeNumber(number)
                        .ifBlank { number.filter(Char::isDigit) }
                    if (normalized.isNotBlank()) {
                        emergencyRingContacts = emergencyRingContacts + normalized
                    }
                }
            }
        }
    }
    val simsViewModel = koinViewModel<SimsViewModel>()
    val allHandles = remember(simsViewModel) {
        try {
            simsViewModel.fetchPhoneHandles()
        } catch (_: Exception) {
            emptyMap()
        }
    }
    // wrapped in a list so "not loaded yet" (null) and "Ask every time" (null handle) aren't the same
    val defaultPhoneHandleState by remember(simsViewModel) {
        simsViewModel.fetchLatestDefaultPhoneHandle().map { listOf(it) }
    }.collectAsStateWithLifecycle(null)
    val defaultPhoneHandle = defaultPhoneHandleState?.firstOrNull()

    SettingsGroup(title = stringResource(R.string.sim_card)) {
        if (allHandles.isEmpty()) {
            SettingsEmptyState(
                icon = R.drawable.sim_card,
                text = stringResource(R.string.no_sim_phone_permission)
            )
        } else {
            SettingsPicker(
                title = stringResource(R.string.default_sim),
                description = stringResource(R.string.default_sim_phone)
            ) {
                items(
                    items = allHandles.keys.toList(),
                    key = { it.accountHandle },
                    contentType = { "account" }
                ) { account ->
                    val handle = allHandles[account] ?: return@items
                    PhoneAccountHandleSelector(
                        account = account,
                        isDefaultHandle = handle == defaultPhoneHandle,
                        onClick = { simsViewModel.saveDefaultPhoneHandle(handle) }
                    )
                }
                if (allHandles.size > 1) {
                    item(key = "ask_every_time") {
                        AskEveryTimeSelector(
                            isSelected = defaultPhoneHandleState != null && defaultPhoneHandle == null,
                            onClick = simsViewModel::saveAskEveryTimePhoneHandle
                        )
                    }
                }
            }
        }
    }

    if (showSpeedDial) {
        SpeedDialDialog(onDismissRequest = { showSpeedDial = false })
    }

    SettingsGroup(title = stringResource(R.string.phone)) {
        CallConfirmationSetting()
        SettingsSwitch(
            title = stringResource(R.string.emergency_ring_bypass),
            description = stringResource(R.string.emergency_ring_bypass_desc),
            checked = emergencyRingEnabled,
            onCheckedChange = { enabled ->
                if (enabled && !notificationManager.isNotificationPolicyAccessGranted) {
                    emergencyRingEnabled = false
                    context.startActivity(
                        Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).addFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK
                        )
                    )
                } else {
                    emergencyRingEnabled = enabled
                }
            }
        )
        SettingsClickable(
            title = stringResource(R.string.emergency_ring_contacts),
            description = if (emergencyRingContacts.isEmpty()) {
                stringResource(R.string.emergency_ring_contacts_empty)
            } else {
                context.resources.getQuantityString(
                    R.plurals.emergency_ring_contact_count,
                    emergencyRingContacts.size,
                    emergencyRingContacts.size
                )
            },
            icon = R.drawable.contacts,
            onClick = {
                val primaryIntent = Intent(Intent.ACTION_PICK).apply {
                    type = ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE
                }
                val fallbackIntent = Intent(
                    Intent.ACTION_PICK,
                    ContactsContract.Contacts.CONTENT_URI
                )
                try {
                    contactPicker.launch(primaryIntent)
                } catch (_: ActivityNotFoundException) {
                    try {
                        contactPicker.launch(fallbackIntent)
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(
                            context,
                            R.string.no_contacts_app_available,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        )
        if (emergencyRingContacts.isNotEmpty()) {
            SettingsClickable(
                title = stringResource(R.string.clear_emergency_ring_contacts),
                icon = R.drawable.delete,
                onClick = { emergencyRingContacts = emptySet() }
            )
        }
        SettingsClickable(
            title = stringResource(R.string.speed_dial),
            description = stringResource(R.string.speed_dial_desc),
            icon = R.drawable.dialpad,
            onClick = { showSpeedDial = true }
        )
        SettingsSwitch(
            title = stringResource(R.string.enable_t9_dialing),
            checked = t9Dialing,
            onCheckedChange = { t9Dialing = !t9Dialing }
        )
        SettingsSwitch(
            title = stringResource(R.string.group_sub_calls),
            checked = groupSubCalls,
            onCheckedChange = { groupSubCalls = !groupSubCalls }
        )
        SettingsSwitch(
            title = stringResource(R.string.proximity_sensor),
            description = stringResource(R.string.proximity_sensor_desc),
            checked = proximitySensor,
            onCheckedChange = { proximitySensor = !proximitySensor }
        )
    }

    SwipeActionsSettings(
        options = listOf(
            NoSwipeAction,
            SwipeActionOption(SwipeAction.DELETE, R.drawable.delete_filled, R.string.delete),
            SwipeActionOption(SwipeAction.CALL, R.drawable.phone_filled, R.string.call),
            SwipeActionOption(SwipeAction.MESSAGE, R.drawable.messages_filled, R.string.message),
            SwipeActionOption(SwipeAction.BLOCK, R.drawable.block, R.string.block),
            SwipeActionOption(SwipeAction.COPY_NUMBER, R.drawable.copy_filled, R.string.copy)
        ),
        swipeRight = swipeRight,
        swipeLeft = swipeLeft,
        onSwipeRightChange = { swipeRight = it },
        onSwipeLeftChange = { swipeLeft = it }
    )
}
