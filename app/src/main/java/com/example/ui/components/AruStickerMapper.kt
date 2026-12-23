package com.example.ui.components

import androidx.annotation.DrawableRes
import com.example.R
import com.example.model.LaptopServiceKind

/**
 * Maps service/category titles and kinds to the user-supplied ARU 3D stickers
 * so every screen feels vibrant, cohesive, and custom-branded wherever Admin
 * does not upload a custom image.
 */
object AruStickerMapper {

    @DrawableRes
    fun forServiceKind(kind: LaptopServiceKind): Int = when (kind) {
        LaptopServiceKind.SCREEN -> R.drawable.sticker_screen_replacement
        LaptopServiceKind.KEYBOARD -> R.drawable.sticker_hardware_repair
        LaptopServiceKind.BATTERY -> R.drawable.sticker_laptop_repair
        LaptopServiceKind.MOTHERBOARD -> R.drawable.sticker_motherboard_repair
        LaptopServiceKind.CHARGING_PORT -> R.drawable.sticker_hardware_repair
        LaptopServiceKind.RAM_UPGRADE -> R.drawable.sticker_ram_upgrade
        LaptopServiceKind.SSD_UPGRADE -> R.drawable.sticker_ssd_upgrade
        LaptopServiceKind.WINDOWS_INSTALL -> R.drawable.sticker_software_install
        LaptopServiceKind.CLEANING -> R.drawable.sticker_diagnostic_check
        LaptopServiceKind.HINGE -> R.drawable.sticker_hardware_repair
        LaptopServiceKind.FAN -> R.drawable.sticker_gaming_laptop
        LaptopServiceKind.OVERHEATING -> R.drawable.sticker_diagnostic_check
    }

    @DrawableRes
    fun forKeyword(text: String): Int {
        val k = text.lowercase()
        return when {
            k.contains("screen") || k.contains("display") || k.contains("lcd") -> R.drawable.sticker_screen_replacement
            k.contains("motherboard") || k.contains("board") || k.contains("chip") || k.contains("ic") -> R.drawable.sticker_motherboard_repair
            k.contains("ram") || k.contains("memory") -> R.drawable.sticker_ram_upgrade
            k.contains("ssd") || k.contains("nvme") || k.contains("storage") || k.contains("hard") -> R.drawable.sticker_ssd_upgrade
            k.contains("data") || k.contains("recover") || k.contains("backup") -> R.drawable.sticker_data_recovery
            k.contains("virus") || k.contains("malware") || k.contains("security") || k.contains("antivirus") -> R.drawable.sticker_virus_removal
            k.contains("software") || k.contains("windows") || k.contains("os") || k.contains("install") -> R.drawable.sticker_software_install
            k.contains("gaming") || k.contains("gpu") || k.contains("thermal") || k.contains("fan") -> R.drawable.sticker_gaming_laptop
            k.contains("diagnos") || k.contains("check") || k.contains("health") -> R.drawable.sticker_diagnostic_check
            k.contains("scan") && k.contains("ai") -> R.drawable.sticker_ai_scanner
            k.contains("3d") || k.contains("scan") -> R.drawable.sticker_3d_scan
            k.contains("door") || k.contains("home") || k.contains("pickup") -> R.drawable.sticker_doorstep_repair
            k.contains("warranty") || k.contains("care") || k.contains("protect") -> R.drawable.sticker_warranty_protected
            k.contains("support") || k.contains("help") || k.contains("chat") -> R.drawable.sticker_customer_support
            k.contains("expert") || k.contains("tech") || k.contains("engineer") -> R.drawable.sticker_expert_technician
            k.contains("book") || k.contains("order") || k.contains("schedule") -> R.drawable.sticker_repair_booking
            k.contains("hardware") || k.contains("keyboard") || k.contains("hinge") || k.contains("port") -> R.drawable.sticker_hardware_repair
            else -> R.drawable.sticker_laptop_repair
        }
    }

    /** Full ordered showcase of service-related stickers for empty states or rich visual strips. */
    val defaultQuickShowcase: List<Pair<String, Int>> = listOf(
        "Laptop Repair" to R.drawable.sticker_laptop_repair,
        "Screen Fix" to R.drawable.sticker_screen_replacement,
        "Motherboard" to R.drawable.sticker_motherboard_repair,
        "SSD Upgrade" to R.drawable.sticker_ssd_upgrade,
        "RAM Upgrade" to R.drawable.sticker_ram_upgrade,
        "Data Recovery" to R.drawable.sticker_data_recovery,
        "Virus Removal" to R.drawable.sticker_virus_removal,
        "Software Setup" to R.drawable.sticker_software_install,
        "Gaming Laptop" to R.drawable.sticker_gaming_laptop,
        "Diagnostic" to R.drawable.sticker_diagnostic_check,
        "Hardware Fix" to R.drawable.sticker_hardware_repair,
        "Doorstep Care" to R.drawable.sticker_doorstep_repair
    )
}
