package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DpsBrand
import com.example.data.model.DpsCoverageTown
import com.example.data.model.DpsCoverageTowns
import com.example.data.model.DpsPaymentMethods
import com.example.data.model.DpsServiceItem
import com.example.data.model.SavedRig
import com.example.data.model.ServiceRequest
import com.example.ui.DpsUiState
import com.example.ui.components.DpsSkullMainLogo
import com.example.ui.components.FeeNoticeBanner
import com.example.ui.theme.EmergencyCrimson
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.util.buildDispatchSmsMessage
import com.example.ui.util.dialPhoneNumber
import com.example.ui.util.formatTimestamp
import com.example.ui.util.sendSmsDispatch
import com.example.ui.util.shareDispatchTicket

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RequestScreen(
    uiState: DpsUiState,
    onToggleService: (DpsServiceItem) -> Unit,
    onSelectTown: (DpsCoverageTown) -> Unit,
    onSubmitRequest: (ServiceRequest) -> Unit,
    onAddRigClick: () -> Unit,
    onEditRig: (SavedRig) -> Unit,
    onDeleteRig: (String) -> Unit,
    onDeleteRequest: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var sectionIndex by remember { mutableIntStateOf(0) }

    var driverName by remember { mutableStateOf(uiState.preferences.defaultDriverName) }
    var callbackPhone by remember { mutableStateOf(uiState.preferences.defaultDriverPhone) }
    var companyName by remember { mutableStateOf(uiState.preferences.defaultCompanyName) }
    var vehicleSummary by remember { mutableStateOf("") }
    var unitOrPlate by remember { mutableStateOf("") }
    var trailerInfo by remember { mutableStateOf("") }
    var highwayLocation by remember { mutableStateOf("") }
    var emergencyStop by remember { mutableStateOf(true) }
    var trailerLoaded by remember { mutableStateOf(true) }
    var preferredPayment by remember { mutableStateOf(DpsPaymentMethods.first().name) }
    var notes by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.preferences.defaultDriverName, uiState.preferences.defaultDriverPhone, uiState.preferences.defaultCompanyName) {
        if (driverName.isBlank() && uiState.preferences.defaultDriverName.isNotBlank()) {
            driverName = uiState.preferences.defaultDriverName
        }
        if (callbackPhone.isBlank() && uiState.preferences.defaultDriverPhone.isNotBlank()) {
            callbackPhone = uiState.preferences.defaultDriverPhone
        }
        if (companyName.isBlank() && uiState.preferences.defaultCompanyName.isNotBlank()) {
            companyName = uiState.preferences.defaultCompanyName
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("24HR Breakdown Request", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "Submit details to call or text Diezzel Power Service LLC.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = sectionIndex == 0,
                        onClick = { sectionIndex = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                        modifier = Modifier.testTag("req_tab_new"),
                    ) {
                        Text("New Request")
                    }
                    SegmentedButton(
                        selected = sectionIndex == 1,
                        onClick = { sectionIndex = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                        modifier = Modifier.testTag("req_tab_rigs"),
                    ) {
                        Text("My Rigs (${uiState.savedRigs.size})")
                    }
                    SegmentedButton(
                        selected = sectionIndex == 2,
                        onClick = { sectionIndex = 2 },
                        shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                        modifier = Modifier.testTag("req_tab_history"),
                    ) {
                        Text("History (${uiState.serviceRequests.size})")
                    }
                }
            }

            when (sectionIndex) {
                0 -> {
                    item {
                        FeeNoticeBanner()
                    }

                    if (uiState.savedRigs.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("Quick Fill from My Rigs", style = MaterialTheme.typography.titleSmall)
                                    OutlinedButton(onClick = onAddRigClick) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(stringResource(R.string.action_add_rig))
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    uiState.savedRigs.forEach { rig ->
                                        FilterChip(
                                            selected = vehicleSummary == rig.yearMakeModel && unitOrPlate == rig.unitLabel,
                                            onClick = {
                                                vehicleSummary = rig.yearMakeModel
                                                unitOrPlate = buildString {
                                                    append(rig.unitLabel)
                                                    if (rig.plateOrVin.isNotBlank()) append(" / ${rig.plateOrVin}")
                                                }
                                                trailerInfo = rig.trailerInfo
                                                if (rig.tireSize.isNotBlank() && !notes.contains(rig.tireSize)) {
                                                    notes = listOf(notes, "Tire Size: ${rig.tireSize}")
                                                        .filter { it.isNotBlank() }
                                                        .joinToString(" | ")
                                                }
                                                showError = false
                                            },
                                            label = { Text("${rig.unitLabel} · ${rig.yearMakeModel}") },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text("1. Select Needed Service(s)", style = MaterialTheme.typography.titleMedium)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    DpsServiceItem.entries.forEach { item ->
                                        FilterChip(
                                            selected = uiState.selectedServices.contains(item),
                                            onClick = { onToggleService(item) },
                                            label = { Text(item.label) },
                                        )
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                Text("2. Nearest Coverage Town & Exact Location", style = MaterialTheme.typography.titleMedium)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    DpsCoverageTowns.forEach { town ->
                                        FilterChip(
                                            selected = uiState.selectedTown.name == town.name,
                                            onClick = { onSelectTown(town) },
                                            label = { Text(town.name) },
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = highwayLocation,
                                    onValueChange = { highwayLocation = it; showError = false },
                                    label = { Text("Highway / Mile Marker / Cross Street *") },
                                    placeholder = { Text("e.g. I-35 Southbound MM 78 or Truck Stop") },
                                    singleLine = true,
                                    isError = showError && highwayLocation.isBlank(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("req_location_input"),
                                )

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                Text("3. Driver & Truck Info", style = MaterialTheme.typography.titleMedium)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    OutlinedTextField(
                                        value = driverName,
                                        onValueChange = { driverName = it; showError = false },
                                        label = { Text("Driver Name *") },
                                        singleLine = true,
                                        isError = showError && driverName.isBlank(),
                                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("req_driver_input"),
                                    )
                                    OutlinedTextField(
                                        value = callbackPhone,
                                        onValueChange = { callbackPhone = it; showError = false },
                                        label = { Text("Callback Phone *") },
                                        singleLine = true,
                                        isError = showError && callbackPhone.isBlank(),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("req_phone_input"),
                                    )
                                }

                                OutlinedTextField(
                                    value = vehicleSummary,
                                    onValueChange = { vehicleSummary = it; showError = false },
                                    label = { Text("Truck Year / Make / Model *") },
                                    placeholder = { Text("e.g. 2020 Freightliner Cascadia") },
                                    singleLine = true,
                                    isError = showError && vehicleSummary.isBlank(),
                                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("req_vehicle_input"),
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    OutlinedTextField(
                                        value = unitOrPlate,
                                        onValueChange = { unitOrPlate = it.uppercase() },
                                        label = { Text("Unit # / Plate") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                    )
                                    OutlinedTextField(
                                        value = trailerInfo,
                                        onValueChange = { trailerInfo = it },
                                        label = { Text("Trailer Type") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                    )
                                }

                                OutlinedTextField(
                                    value = companyName,
                                    onValueChange = { companyName = it },
                                    label = { Text("Carrier / Fleet Company (Optional)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text("Shut Down / Stranded on Shoulder", style = MaterialTheme.typography.titleSmall)
                                        Text("Toggle off if rig can limp to safe pullout", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Switch(checked = emergencyStop, onCheckedChange = { emergencyStop = it })
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text("Trailer Loaded", style = MaterialTheme.typography.titleSmall)
                                        Text("Helps tech prepare jacks & blocking", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Switch(checked = trailerLoaded, onCheckedChange = { trailerLoaded = it })
                                }

                                Text("Preferred Payment Method", style = MaterialTheme.typography.titleSmall)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    DpsPaymentMethods.forEach { method ->
                                        FilterChip(
                                            selected = preferredPayment == method.name,
                                            onClick = { preferredPayment = method.name },
                                            label = { Text(method.name) },
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = notes,
                                    onValueChange = { notes = it },
                                    label = { Text("Symptom / Tire Position / Fault Codes") },
                                    minLines = 2,
                                    maxLines = 4,
                                    modifier = Modifier.fillMaxWidth(),
                                )

                                if (showError) {
                                    Text(
                                        text = "Please fill in driver name, callback phone, truck info, and exact highway/location.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }

                                Button(
                                    onClick = {
                                        if (driverName.isBlank() || callbackPhone.isBlank() || vehicleSummary.isBlank() || highwayLocation.isBlank()) {
                                            showError = true
                                            return@Button
                                        }
                                        val servicesCsv = uiState.selectedServices.joinToString(", ") { it.label }
                                        onSubmitRequest(
                                            ServiceRequest(
                                                ticketCode = "",
                                                driverName = driverName.trim(),
                                                callbackPhone = callbackPhone.trim(),
                                                companyName = companyName.trim(),
                                                vehicleSummary = vehicleSummary.trim(),
                                                unitOrPlate = unitOrPlate.trim(),
                                                trailerInfo = trailerInfo.trim(),
                                                selectedServicesCsv = servicesCsv,
                                                coverageTown = uiState.selectedTown.name,
                                                highwayLocation = highwayLocation.trim(),
                                                trailerLoaded = trailerLoaded,
                                                emergencyStop = emergencyStop,
                                                preferredPayment = preferredPayment,
                                                notes = notes.trim(),
                                            )
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("submit_request_button"),
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Create Breakdown Ticket & Dispatch")
                                }
                            }
                        }
                    }
                }

                1 -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Saved Tractor & Trailer Profiles", style = MaterialTheme.typography.titleMedium)
                            Button(
                                onClick = onAddRigClick,
                                modifier = Modifier.testTag("rigs_add_button"),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.action_add_rig))
                            }
                        }
                    }

                    if (uiState.savedRigs.isEmpty()) {
                        item {
                            EmptyDpsSection(
                                title = "No Saved Rigs Yet",
                                subtitle = "Save your truck year/make/model, VIN, and tire size once so breakdown calls take seconds.",
                                actionLabel = stringResource(R.string.action_add_rig),
                                onActionClick = onAddRigClick,
                            )
                        }
                    } else {
                        items(uiState.savedRigs, key = { it.id }) { rig ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            Column {
                                                Text(rig.unitLabel, style = MaterialTheme.typography.titleMedium)
                                                Text(rig.yearMakeModel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        Row {
                                            IconButton(onClick = { onEditRig(rig) }) {
                                                Icon(Icons.Rounded.Edit, contentDescription = "Edit Rig")
                                            }
                                            IconButton(onClick = { onDeleteRig(rig.id) }) {
                                                Icon(Icons.Rounded.Delete, contentDescription = "Delete Rig", tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                    val specs = listOfNotNull(
                                        rig.engineOrAxle.takeIf { it.isNotBlank() },
                                        rig.tireSize.takeIf { it.isNotBlank() }?.let { "Tires: $it" },
                                        rig.plateOrVin.takeIf { it.isNotBlank() },
                                        rig.trailerInfo.takeIf { it.isNotBlank() },
                                    ).joinToString("  •  ")
                                    if (specs.isNotBlank()) {
                                        Text(specs, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            vehicleSummary = rig.yearMakeModel
                                            unitOrPlate = buildString {
                                                append(rig.unitLabel)
                                                if (rig.plateOrVin.isNotBlank()) append(" / ${rig.plateOrVin}")
                                            }
                                            trailerInfo = rig.trailerInfo
                                            sectionIndex = 0
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text("Use for New Breakdown Request")
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    if (uiState.serviceRequests.isEmpty()) {
                        item {
                            EmptyDpsSection(
                                title = "No Breakdown Tickets Yet",
                                subtitle = "Your submitted 24HR road service requests are stored here for quick callback or re-dispatch.",
                                actionLabel = "Start Request",
                                onActionClick = { sectionIndex = 0 },
                            )
                        }
                    } else {
                        items(uiState.serviceRequests, key = { it.id }) { req ->
                            val msg = remember(req) { buildDispatchSmsMessage(req) }
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "#${req.ticketCode}",
                                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = formatTimestamp(req.displayTimestampMillis()),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            IconButton(onClick = { onDeleteRequest(req.id) }) {
                                                Icon(Icons.Rounded.Delete, contentDescription = "Delete Request", tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                    Text(req.selectedServicesCsv, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${req.coverageTown} · ${req.highwayLocation}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "${req.vehicleSummary}${if (req.unitOrPlate.isNotBlank()) " (${req.unitOrPlate})" else ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Button(
                                            onClick = { sendSmsDispatch(context, DpsBrand.PHONE_DIAL, msg) },
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Text")
                                        }
                                        Button(
                                            onClick = { dialPhoneNumber(context, DpsBrand.PHONE_DIAL) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = EmergencyCrimson,
                                                contentColor = Color.White,
                                            ),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Call")
                                        }
                                        OutlinedButton(
                                            onClick = { shareDispatchTicket(context, "DPS Ticket #${req.ticketCode}", msg) },
                                        ) {
                                            Icon(Icons.Rounded.Share, contentDescription = "Share", modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyDpsSection(
    title: String,
    subtitle: String,
    actionLabel: String,
    onActionClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        DpsSkullMainLogo(size = 112.dp)
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.widthIn(max = 340.dp),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Button(onClick = onActionClick) {
            Text(actionLabel)
        }
    }
}
