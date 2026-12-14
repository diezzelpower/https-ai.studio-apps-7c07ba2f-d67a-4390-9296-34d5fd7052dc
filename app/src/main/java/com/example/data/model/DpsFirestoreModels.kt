package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val userId: String = "",
    val darkModeEnabled: Boolean = true,
    val defaultDriverName: String = "",
    val defaultDriverPhone: String = "",
    val defaultCompanyName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SavedRig(
    @DocumentId val id: String = "",
    val userId: String = "",
    val unitLabel: String = "",
    val yearMakeModel: String = "",
    val engineOrAxle: String = "",
    val plateOrVin: String = "",
    val tireSize: String = "",
    val trailerInfo: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ServiceRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val ticketCode: String = "",
    val driverName: String = "",
    val callbackPhone: String = "",
    val companyName: String = "",
    val vehicleSummary: String = "",
    val unitOrPlate: String = "",
    val trailerInfo: String = "",
    val selectedServicesCsv: String = "",
    val coverageTown: String = "",
    val highwayLocation: String = "",
    val trailerLoaded: Boolean = false,
    val emergencyStop: Boolean = true,
    val preferredPayment: String = "Visa",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun displayTimestampMillis(): Long =
        (updatedAt ?: createdAt)?.toDate()?.time ?: System.currentTimeMillis()
}
