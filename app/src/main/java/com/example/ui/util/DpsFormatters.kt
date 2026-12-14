package com.example.ui.util

import com.example.data.model.DpsBrand
import com.example.data.model.ServiceRequest
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatCurrency(amount: Double): String =
    NumberFormat.getCurrencyInstance(Locale.US).format(amount)

fun formatTimestamp(millis: Long): String =
    SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(millis))

fun estimateMileageFee(oneWayMiles: Int): Double =
    oneWayMiles.coerceAtLeast(0) * 2 * DpsBrand.ESTIMATED_PER_MILE_RATE

fun buildDispatchSmsMessage(request: ServiceRequest): String = buildString {
    appendLine("24HR ROAD SERVICE REQUEST #${request.ticketCode}")
    appendLine("${DpsBrand.COMPANY_NAME} (${DpsBrand.PHONE_DISPLAY})")
    appendLine("Driver: ${request.driverName} (${request.callbackPhone})")
    if (request.companyName.isNotBlank()) appendLine("Carrier/Co: ${request.companyName}")
    appendLine("Rig: ${request.vehicleSummary}")
    if (request.unitOrPlate.isNotBlank()) appendLine("Unit/Plate: ${request.unitOrPlate}")
    if (request.trailerInfo.isNotBlank()) appendLine("Trailer: ${request.trailerInfo}")
    appendLine("Town: ${request.coverageTown}")
    appendLine("Exact Location: ${request.highwayLocation}")
    appendLine("Services Needed: ${request.selectedServicesCsv}")
    appendLine("Status: ${if (request.emergencyStop) "Shut Down / Stranded" else "Limping / Mobile"} | ${if (request.trailerLoaded) "Loaded" else "Empty"}")
    appendLine("Preferred Pay: ${request.preferredPayment}")
    if (request.notes.isNotBlank()) appendLine("Notes: ${request.notes}")
}
