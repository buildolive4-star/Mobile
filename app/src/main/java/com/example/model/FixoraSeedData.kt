package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SoftPink
import com.example.ui.theme.VibrantOrange

/**
 * Static app-level configuration presets only (UI filter shortcuts, scanner hotspot definitions,
 * payment gateways, FAQs, schedule slots).
 * ALL business catalogs (services, brands, models, offers, technicians) and customer orders
 * come live from ARU Admin via Cloud Firestore.
 */
object FixoraSeedData {

    // Service areas come live from ARU Admin (`app_settings/storefront`)
    val locations = emptyList<String>()

    val quickActions = listOf(
        QuickActionItem("qa_1", QuickActionKind.LAPTOP_REPAIR, "Laptop Repair", "Hardware fix", ElectricBlue, NeonCyan, "SCREEN"),
        QuickActionItem("qa_2", QuickActionKind.COMPUTER_REPAIR, "Board Repair", "Logic & IC", PurpleAccent, ElectricBlue, "MOTHERBOARD"),
        QuickActionItem("qa_3", QuickActionKind.SOFTWARE_INSTALL, "OS & Software", "OS & Drivers", NeonCyan, EmeraldSuccess, "WINDOWS_INSTALL"),
        QuickActionItem("qa_4", QuickActionKind.DATA_RECOVERY, "SSD & Data", "NVMe & Backup", VibrantOrange, SoftPink, "SSD_UPGRADE"),
        QuickActionItem("qa_5", QuickActionKind.VIRUS_REMOVAL, "Cleanup & Care", "Deep clean", SoftPink, PurpleAccent, "CLEANING"),
        QuickActionItem("qa_6", QuickActionKind.PERFORMANCE_BOOST, "RAM & Speed", "RAM & Tune", EmeraldSuccess, NeonCyan, "RAM_UPGRADE")
    )

    val defaultFinishes = listOf(
        LaptopFinish("Silver Frost", Color(0xFFCBD5E1), Color(0xFFE2E8F0), ElectricBlue),
        LaptopFinish("Space Titanium", Color(0xFF475569), Color(0xFF64748B), NeonCyan),
        LaptopFinish("Cobalt Night", Color(0xFF1E3A8A), Color(0xFF2563EB), PurpleAccent),
        LaptopFinish("Quartz Rose", Color(0xFFBE185D), Color(0xFFEC4899), VibrantOrange)
    )

    private val accentPalettes = listOf(
        ElectricBlue to NeonCyan,
        PurpleAccent to SoftPink,
        EmeraldSuccess to NeonCyan,
        VibrantOrange to SoftPink,
        Color(0xFF1D4ED8) to PurpleAccent,
        NeonCyan to ElectricBlue
    )

    fun paletteForIndex(index: Int): Pair<Color, Color> =
        accentPalettes[index.mod(accentPalettes.size)]

    // Prices are resolved dynamically from live ARU Admin services (0 = request quote)
    val laptopProblems = listOf(
        LaptopProblemInfo(LaptopProblemKind.BROKEN_SCREEN, "Cracked / Flickering Display", "Lines, dead pixels, shattered glass, or blank backlight panel.", 0, "60 min", "HIGH", ElectricBlue, listOf("OEM IPS/OLED display swap", "Hinge cable & eDP check", "Dead-pixel & color sweep"), LaptopServiceKind.SCREEN),
        LaptopProblemInfo(LaptopProblemKind.KEYBOARD, "Keyboard Keys Dead / Typing", "Unresponsive keys, sticky switches, or ghost keypresses.", 0, "45 min", "MEDIUM", PurpleAccent, listOf("Full keyboard matrix swap", "Ribbon connector clean", "Backlight intensity verify"), LaptopServiceKind.KEYBOARD),
        LaptopProblemInfo(LaptopProblemKind.BATTERY, "Battery Not Charging / Drain", "Drops to 0% fast, swollen deck, or stuck on AC power.", 0, "35 min", "HIGH", EmeraldSuccess, listOf("0-cycle certified battery", "BMS charging IC check", "Thermal calibration cycle"), LaptopServiceKind.BATTERY),
        LaptopProblemInfo(LaptopProblemKind.NOT_STARTING, "Laptop Dead / Not Powering On", "No LED glow, silent fans, or short-circuit adapter cut.", 0, "90 min", "CRITICAL", VibrantOrange, listOf("DC power rail thermal scan", "BIOS flash & CMOS reset", "Power IC micro-solder"), LaptopServiceKind.MOTHERBOARD),
        LaptopProblemInfo(LaptopProblemKind.HEATING, "Severe Heating & Fan Roar", "Deck hot to touch, thermal throttling, sudden shutoffs.", 0, "45 min", "MEDIUM", VibrantOrange, listOf("Thermal repaste & clean", "Heatsink dust blow-out", "Fan bearing & RPM tune"), LaptopServiceKind.OVERHEATING),
        LaptopProblemInfo(LaptopProblemKind.SLOW, "Slow Boot & Lagging Apps", "Long startup time, freezing tabs, high disk usage.", 0, "40 min", "UPGRADE", NeonCyan, listOf("NVMe SSD & RAM upgrade", "Startup bloat purge", "Zero-data-loss OS clone"), LaptopServiceKind.SSD_UPGRADE),
        LaptopProblemInfo(LaptopProblemKind.BLUE_SCREEN, "Blue Screen / Crash Loop", "BSOD errors, driver conflicts, corrupted Windows boot.", 0, "40 min", "SOFTWARE", ElectricBlue, listOf("Kernel dump diagnostics", "Clean Windows & drivers", "Data backup protected"), LaptopServiceKind.WINDOWS_INSTALL),
        LaptopProblemInfo(LaptopProblemKind.WIFI, "Wi-Fi Dropping / No Bluetooth", "Weak range, missing adapter, or frequent disconnects.", 0, "30 min", "NETWORK", NeonCyan, listOf("Antenna coax reseat", "Wi-Fi card replacement", "Network stack reset"), LaptopServiceKind.MOTHERBOARD),
        LaptopProblemInfo(LaptopProblemKind.SOUND, "No Sound / Crackling Speakers", "Distorted bass, muted left channel, or mic static.", 0, "35 min", "AUDIO", SoftPink, listOf("Dual speaker cone swap", "Audio codec driver sync", "Jack & mic array check"), LaptopServiceKind.CLEANING),
        LaptopProblemInfo(LaptopProblemKind.MOTHERBOARD, "Motherboard Liquid / Chip Fault", "Spill corrosion, GPU artifact, or burnt SMD capacitor.", 0, "2 hrs", "CRITICAL", SoftPink, listOf("Ultrasonic board bath", "BGA chip-level reball", "Multi-point stress test"), LaptopServiceKind.MOTHERBOARD)
    )

    val paymentOptions = listOf(
        PaymentOption("pay_upi", "UPI Instant", "Enter any @upi handle • Zero fee", "FASTEST", ElectricBlue),
        PaymentOption("pay_gpay", "Google Pay", "Tap to approve in GPay app", "POPULAR", NeonCyan),
        PaymentOption("pay_phonepe", "PhonePe", "Secure UPI / Wallet checkout", null, PurpleAccent),
        PaymentOption("pay_paytm", "Paytm UPI & Wallet", "Instant cashback eligible", "OFFER", Color(0xFF0284C7)),
        PaymentOption("pay_card", "Credit / Debit Card", "Visa, Mastercard, RuPay", null, VibrantOrange),
        PaymentOption("pay_net", "Net Banking", "HDFC, ICICI, SBI, Axis & more", null, EmeraldSuccess),
        PaymentOption("pay_cash", "Cash After Repair", "Pay engineer post inspection", null, SoftPink)
    )

    val faqs = listOf(
        SupportFaq("fq_1", "Do you wipe data during SSD or Windows repair?", "Never. Our engineers clone your exact OS & files with zero data loss and ask before touching any partition."),
        SupportFaq("fq_2", "How long does doorstep laptop repair take?", "Screen, keyboard, battery, RAM & SSD fixes complete right at your desk once an engineer is assigned."),
        SupportFaq("fq_3", "Are replacement parts genuine OEM grade?", "Every Admin-listed repair specifies genuine part coverage and digital service warranty."),
        SupportFaq("fq_4", "What if my laptop cannot be repaired?", "Zero repair fee — you only confirm work after full doorstep inspection.")
    )

    val bookingDates: List<Pair<String, String>>
        get() {
            val cal = java.util.Calendar.getInstance()
            val dayFmt = java.text.SimpleDateFormat("EEE", java.util.Locale.ENGLISH)
            val dateFmt = java.text.SimpleDateFormat("d", java.util.Locale.ENGLISH)
            return (0 until 7).map { offset ->
                val c = (cal.clone() as java.util.Calendar).apply {
                    add(java.util.Calendar.DAY_OF_YEAR, offset)
                }
                val label = if (offset == 0) "Today" else dayFmt.format(c.time)
                label to dateFmt.format(c.time)
            }
        }

    fun formatBookingDateLabel(index: Int): String {
        val cal = java.util.Calendar.getInstance().apply {
            add(java.util.Calendar.DAY_OF_YEAR, index.coerceIn(0, 6))
        }
        val dayFmt = java.text.SimpleDateFormat("EEE", java.util.Locale.ENGLISH)
        val fullFmt = java.text.SimpleDateFormat("d MMM", java.util.Locale.ENGLISH)
        return if (index == 0) "Today, ${fullFmt.format(cal.time)}"
        else "${dayFmt.format(cal.time)}, ${fullFmt.format(cal.time)}"
    }

    val bookingSlots: List<String> = listOf(
        "09:00 AM", "09:30 AM", "10:00 AM",
        "10:30 AM", "11:00 AM", "11:30 AM",
        "12:00 PM", "12:30 PM", "01:00 PM",
        "01:30 PM", "02:00 PM", "02:30 PM",
        "03:00 PM", "03:30 PM", "04:00 PM",
        "04:30 PM", "05:00 PM", "05:30 PM",
        "06:00 PM", "06:30 PM", "07:00 PM",
        "07:30 PM"
    )
}
