package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.BuildCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.SettingsSuggest
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TireRepair
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DpsBrand
import com.example.data.model.DpsServiceItem
import com.example.data.model.SavedRig
import com.example.data.model.ServiceRequest
import com.example.ui.theme.EmergencyCrimson
import com.example.ui.theme.SafetyYellow
import com.example.ui.util.buildDispatchSmsMessage
import com.example.ui.util.dialPhoneNumber
import com.example.ui.util.sendSmsDispatch
import com.example.ui.util.shareDispatchTicket

fun serviceItemIcon(item: DpsServiceItem): ImageVector = when (item) {
    DpsServiceItem.TIRE_SERVICE -> Icons.Rounded.TireRepair
    DpsServiceItem.COOLANT_LEAKS -> Icons.Rounded.WaterDrop
    DpsServiceItem.AIR_LEAKS -> Icons.Rounded.Air
    DpsServiceItem.TURBOS -> Icons.Rounded.Speed
    DpsServiceItem.LIGHTS -> Icons.Rounded.Lightbulb
    DpsServiceItem.DIAGNOSTICS -> Icons.Rounded.BuildCircle
    DpsServiceItem.PREVENTIVE_MAINTENANCE -> Icons.Rounded.Handyman
    DpsServiceItem.GREASE_BRAKES -> Icons.Rounded.SettingsSuggest
    DpsServiceItem.ROADSIDE_ASSISTANCE -> Icons.Rounded.DirectionsCar
}

@Composable
fun DpsSkullMainLogo(
    size: Dp = 148.dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        SafetyYellow.copy(alpha = 0.24f),
                        EmergencyCrimson.copy(alpha = 0.12f),
                        Color.Transparent,
                    )
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_dps_skull_logo),
            contentDescription = stringResource(R.string.cd_dps_skull_logo),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(size * 0.94f)
                .padding(2.dp),
        )
    }
}

@Composable
fun FeeNoticeBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = null,
                tint = SafetyYellow,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = DpsBrand.FEE_NOTICE,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedRigEditorSheet(
    existingRig: SavedRig?,
    onDismiss: () -> Unit,
    onSave: (SavedRig) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var unitLabel by remember { mutableStateOf(existingRig?.unitLabel ?: "") }
    var yearMakeModel by remember { mutableStateOf(existingRig?.yearMakeModel ?: "") }
    var engineOrAxle by remember { mutableStateOf(existingRig?.engineOrAxle ?: "") }
    var plateOrVin by remember { mutableStateOf(existingRig?.plateOrVin ?: "") }
    var tireSize by remember { mutableStateOf(existingRig?.tireSize ?: "") }
    var trailerInfo by remember { mutableStateOf(existingRig?.trailerInfo ?: "") }
    var showError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (existingRig == null) "Save Truck / Rig" else "Edit ${existingRig.unitLabel}",
                    style = MaterialTheme.typography.titleLarge,
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_cancel))
                }
            }

            OutlinedTextField(
                value = unitLabel,
                onValueChange = { unitLabel = it; showError = false },
                label = { Text("Unit # or Nickname (e.g. Unit 402) *") },
                singleLine = true,
                isError = showError && unitLabel.isBlank(),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rig_unit_input"),
            )

            OutlinedTextField(
                value = yearMakeModel,
                onValueChange = { yearMakeModel = it; showError = false },
                label = { Text("Tractor Year / Make / Model *") },
                singleLine = true,
                isError = showError && yearMakeModel.isBlank(),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rig_model_input"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = engineOrAxle,
                    onValueChange = { engineOrAxle = it },
                    label = { Text("Engine (e.g. X15 / DD15)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = tireSize,
                    onValueChange = { tireSize = it.uppercase() },
                    label = { Text("Tire Size (e.g. 11R22.5)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = plateOrVin,
                    onValueChange = { plateOrVin = it.uppercase() },
                    label = { Text("Plate or Last 6 VIN") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = trailerInfo,
                    onValueChange = { trailerInfo = it },
                    label = { Text("Trailer (e.g. 53' Reefer)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }

            if (showError) {
                Text(
                    text = "Please enter a unit nickname and truck year/make/model.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.action_cancel))
                }
                Button(
                    onClick = {
                        if (unitLabel.isBlank() || yearMakeModel.isBlank()) {
                            showError = true
                            return@Button
                        }
                        onSave(
                            (existingRig ?: SavedRig()).copy(
                                unitLabel = unitLabel.trim(),
                                yearMakeModel = yearMakeModel.trim(),
                                engineOrAxle = engineOrAxle.trim(),
                                plateOrVin = plateOrVin.trim(),
                                tireSize = tireSize.trim(),
                                trailerInfo = trailerInfo.trim(),
                            )
                        )
                    },
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("save_rig_button"),
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }
        }
    }
}

@Composable
fun TicketSubmittedDialog(
    request: ServiceRequest,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val smsText = remember(request) { buildDispatchSmsMessage(request) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DpsSkullMainLogo(size = 44.dp)
                Column {
                    Text("Ticket #${request.ticketCode} Saved", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Send now to 24HR Dispatch",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Your breakdown details are synced to your account. Tap below to call or text Diezzel Power Service LLC. immediately:",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(request.selectedServicesCsv, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Text("${request.coverageTown} · ${request.highwayLocation}", style = MaterialTheme.typography.bodySmall)
                        Text(request.vehicleSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Button(
                    onClick = { sendSmsDispatch(context, DpsBrand.PHONE_DIAL, smsText) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_text_dispatch_button"),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Text Dispatch ${DpsBrand.PHONE_DISPLAY}")
                }
                Button(
                    onClick = { dialPhoneNumber(context, DpsBrand.PHONE_DIAL) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_call_dispatch_button"),
                ) {
                    Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Call ${DpsBrand.PHONE_DISPLAY}")
                }
                OutlinedButton(
                    onClick = { shareDispatchTicket(context, "Breakdown #${request.ticketCode}", smsText) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.action_share_ticket))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        },
    )
}
