package com.example.ui.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

fun dialPhoneNumber(context: Context, phoneNumber: String) {
    val cleaned = phoneNumber.trim()
    if (cleaned.isEmpty()) {
        Toast.makeText(context, "No phone number provided", Toast.LENGTH_SHORT).show()
        return
    }
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(cleaned)}"))
    runCatching { context.startActivity(intent) }
        .onFailure {
            Toast.makeText(context, "No phone dialer available", Toast.LENGTH_SHORT).show()
        }
}

fun sendSmsDispatch(context: Context, phoneNumber: String, messageBody: String) {
    val cleaned = phoneNumber.trim()
    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(cleaned)}")).apply {
        putExtra("sms_body", messageBody)
    }
    runCatching { context.startActivity(intent) }
        .onFailure {
            Toast.makeText(context, "No SMS app available", Toast.LENGTH_SHORT).show()
        }
}

fun openLocationInMaps(context: Context, address: String) {
    val cleaned = address.trim()
    if (cleaned.isEmpty()) {
        Toast.makeText(context, "No location entered", Toast.LENGTH_SHORT).show()
        return
    }
    val geoUri = Uri.parse("geo:0,0?q=${Uri.encode(cleaned)}")
    val intent = Intent(Intent.ACTION_VIEW, geoUri)
    runCatching { context.startActivity(intent) }
        .onFailure {
            val webUri = Uri.parse("https://maps.google.com/?q=${Uri.encode(cleaned)}")
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }
                .onFailure {
                    Toast.makeText(context, "No maps app available", Toast.LENGTH_SHORT).show()
                }
        }
}

fun shareDispatchTicket(context: Context, subject: String, body: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
    }
    runCatching { context.startActivity(Intent.createChooser(intent, "Share Breakdown Ticket")) }
        .onFailure {
            Toast.makeText(context, "No sharing app available", Toast.LENGTH_SHORT).show()
        }
}
