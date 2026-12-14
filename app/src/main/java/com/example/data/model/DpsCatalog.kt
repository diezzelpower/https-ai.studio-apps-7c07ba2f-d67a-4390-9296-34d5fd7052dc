package com.example.data.model

import androidx.compose.ui.graphics.Color

object DpsBrand {
    const val COMPANY_NAME = "Diezzel Power Service LLC."
    const val SHORT_NAME = "DPS"
    const val TAGLINE = "We are the one who won't let you down"
    const val PHONE_DISPLAY = "(830) 350-2462"
    const val PHONE_DIAL = "8303502462"
    const val HOURS_BADGE = "24HR ROAD SERVICE"
    const val FEE_NOTICE = "ALL CALLS ARE SUBJECT TO ROAD CALL AND MILEAGE FEE."
    const val BASE_ROAD_CALL_FEE = 125.0
    const val ESTIMATED_PER_MILE_RATE = 1.80
    const val HOME_BASE = "Eagle Pass, TX"
}

enum class DpsServiceItem(
    val label: String,
    val shortLabel: String,
    val summary: String,
) {
    TIRE_SERVICE(
        label = "Tire Service & Repair",
        shortLabel = "Tires",
        summary = "Steer, drive & trailer tires, blowouts, patches, mounting & wheel ends",
    ),
    COOLANT_LEAKS(
        label = "Coolant Leaks",
        shortLabel = "Coolant",
        summary = "Radiator hoses, clamps, water pumps, EGR coolers & overflow tanks",
    ),
    AIR_LEAKS(
        label = "Air Leaks",
        shortLabel = "Air Leaks",
        summary = "Glad hands, air lines, brake chambers, leveling valves & fittings",
    ),
    TURBOS(
        label = "Turbos",
        shortLabel = "Turbos",
        summary = "Boost leaks, charge air coolers, clamps, oil lines & turbo actuators",
    ),
    LIGHTS(
        label = "Lights",
        shortLabel = "Lights",
        summary = "DOT marker lights, trailer 7-way pigtails, wiring shorts & relays",
    ),
    DIAGNOSTICS(
        label = "Diagnostics",
        shortLabel = "Diagnostics",
        summary = "Heavy-duty ECM fault codes, DPF/DEF regen & check-engine scans",
    ),
    PREVENTIVE_MAINTENANCE(
        label = "PM (Preventive Maintenance)",
        shortLabel = "PM Service",
        summary = "Oil & fuel filter changes, fluid top-offs, belts & DOT safety checks",
    ),
    GREASE_BRAKES(
        label = "Grease & Brakes",
        shortLabel = "Grease & Brakes",
        summary = "Chassis lubrication, slack adjusters, brake shoes, drums & chambers",
    ),
    ROADSIDE_ASSISTANCE(
        label = "Roadside Assistance",
        shortLabel = "Roadside",
        summary = "24/7 emergency highway rescue, jump starts, fuel prime & lockouts",
    );

    companion object {
        fun fromLabel(label: String): DpsServiceItem? =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) || it.name == label }
    }
}

data class DpsCoverageTown(
    val name: String,
    val highwayCorridor: String,
    val approxMilesFromCorridor: Int,
)

val DpsCoverageTowns: List<DpsCoverageTown> = listOf(
    DpsCoverageTown("Eagle Pass TX", "Home Base · US-57 & US-277", 0),
    DpsCoverageTown("El Indio TX", "FM 1021 Corridor", 18),
    DpsCoverageTown("Quemado TX", "US-277 Corridor", 20),
    DpsCoverageTown("La Pryor TX", "US-57 & US-83", 45),
    DpsCoverageTown("Carrizo Springs TX", "US-277 & US-83", 45),
    DpsCoverageTown("Crystal City TX", "US-83 & FM 1433", 48),
    DpsCoverageTown("Asherton TX", "US-83 & FM 190", 54),
    DpsCoverageTown("Catarina TX", "US-83 & FM 133", 62),
    DpsCoverageTown("Cotulla TX", "I-35 & FM 468", 82),
    DpsCoverageTown("Artesia Wells TX", "I-35 & FM 133", 84),
    DpsCoverageTown("Dilley TX", "I-35 & TX-85", 88),
)

data class DpsPaymentMethod(
    val name: String,
    val badgeTag: String,
    val accentColor: Color,
    val category: String,
)

val DpsPaymentMethods: List<DpsPaymentMethod> = listOf(
    DpsPaymentMethod("Visa", "VISA", Color(0xFF1A4FDB), "Credit / Debit"),
    DpsPaymentMethod("Mastercard", "MC", Color(0xFFEB001B), "Credit / Debit"),
    DpsPaymentMethod("Google Pay", "G Pay", Color(0xFF4285F4), "Digital Wallet"),
    DpsPaymentMethod("Apple Pay", "Apple Pay", Color(0xFF94A3B8), "Digital Wallet"),
    DpsPaymentMethod("Cash App", "$ Cash App", Color(0xFF00D632), "Instant Transfer"),
    DpsPaymentMethod("American Express", "AMEX", Color(0xFF006FCF), "Credit Card"),
    DpsPaymentMethod("Discover", "DISCOVER", Color(0xFFFF6000), "Credit Card"),
    DpsPaymentMethod("UnionPay", "UnionPay", Color(0xFF007B84), "Global Card"),
    DpsPaymentMethod("JCB", "JCB", Color(0xFF0E4C96), "Global Card"),
)
