package com.example

import com.example.data.model.DpsBrand
import com.example.data.model.DpsCoverageTowns
import com.example.data.model.DpsPaymentMethods
import com.example.data.model.DpsServiceItem
import com.example.data.model.ServiceRequest
import com.example.ui.util.buildDispatchSmsMessage
import com.example.ui.util.estimateMileageFee
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun `dps catalog matches all banner services towns and payments`() {
        assertEquals(9, DpsServiceItem.entries.size)
        assertEquals(11, DpsCoverageTowns.size)
        assertEquals(9, DpsPaymentMethods.size)
        assertEquals("(830) 350-2462", DpsBrand.PHONE_DISPLAY)
        assertEquals("8303502462", DpsBrand.PHONE_DIAL)

        assertEquals("Eagle Pass, TX", DpsBrand.HOME_BASE)
        assertEquals("Eagle Pass TX", DpsCoverageTowns.first().name)
        assertEquals(0, DpsCoverageTowns.first().approxMilesFromCorridor)

        val townNames = DpsCoverageTowns.map { it.name }.toSet()
        assertTrue("Dilley TX" in townNames)
        assertTrue("Eagle Pass TX" in townNames)
        assertTrue("La Pryor TX" in townNames)
    }

    @Test
    fun `mileage estimator calculates non negative round trip fee`() {
        assertEquals(0.0, estimateMileageFee(0), 0.001)
        assertEquals(0.0, estimateMileageFee(-5), 0.001)
        assertEquals(72.0, estimateMileageFee(20), 0.001)
    }

    @Test
    fun `dispatch sms builder formats full breakdown ticket`() {
        val request = ServiceRequest(
            ticketCode = "DPS-2401",
            driverName = "Carlos Garza",
            callbackPhone = "(830) 555-0142",
            companyName = "South TX Freight",
            vehicleSummary = "2021 Peterbilt 389",
            unitOrPlate = "Unit 402",
            trailerInfo = "53' Reefer",
            selectedServicesCsv = "Tire Service & Repair, Air Leaks",
            coverageTown = "Cotulla TX",
            highwayLocation = "I-35 Northbound MM 68",
            trailerLoaded = true,
            emergencyStop = true,
            preferredPayment = "Cash App",
            notes = "Blown outer rear drive tire",
        )

        val sms = buildDispatchSmsMessage(request)
        assertTrue(sms.contains("#DPS-2401"))
        assertTrue(sms.contains("Diezzel Power Service LLC."))
        assertTrue(sms.contains("Cotulla TX"))
        assertTrue(sms.contains("Tire Service & Repair, Air Leaks"))
        assertTrue(sms.contains("Cash App"))
    }
}
