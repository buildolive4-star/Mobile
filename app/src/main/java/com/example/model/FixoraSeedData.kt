package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PurpleAccent

object FixoraSeedData {

    val availableLocations = listOf(
        "Downtown Tech Hub, SF",
        "SoMa Loft District, SF",
        "Palo Alto University Ave",
        "Mountain View Castro St",
        "San Jose Santana Row"
    )

    val services = listOf(
        ServiceCategory(
            id = "srv_display",
            kind = ServiceKind.DISPLAY,
            name = "Display Repair",
            shortTag = "OLED / LTPO",
            description = "OEM-grade glass & ProMotion OLED calibration with True Tone restore.",
            startingPrice = 129,
            turnaroundMinutes = "45 min",
            warrantyMonths = 12,
            accentHex = NeonCyan,
            secondaryHex = ElectricBlue,
            highlights = listOf("Zero dead-pixel guarantee", "Oleophobic coat", "True Tone coded")
        ),
        ServiceCategory(
            id = "srv_battery",
            kind = ServiceKind.BATTERY,
            name = "Battery Replacement",
            shortTag = "100% HEALTH",
            description = "High-density zero-cycle lithium cell with thermal seal replacement.",
            startingPrice = 69,
            turnaroundMinutes = "30 min",
            warrantyMonths = 12,
            accentHex = EmeraldSuccess,
            secondaryHex = NeonCyan,
            highlights = listOf("0-cycle verified cell", "Peak voltage test", "Water-resistant seal")
        ),
        ServiceCategory(
            id = "srv_charging",
            kind = ServiceKind.CHARGING,
            name = "Charging Repair",
            shortTag = "USB-C / MAG",
            description = "Precision port flex swap, fast-charge IC tune-up & lint ultrasonic clean.",
            startingPrice = 59,
            turnaroundMinutes = "35 min",
            warrantyMonths = 6,
            accentHex = ElectricBlue,
            secondaryHex = PurpleAccent,
            highlights = listOf("PD fast-charge verified", "MagSafe coil check", "Micro-solder pins")
        ),
        ServiceCategory(
            id = "srv_camera",
            kind = ServiceKind.CAMERA,
            name = "Camera Repair",
            shortTag = "OPTICS LAB",
            description = "Sapphire lens restoration, OIS stabilizer fix & sensor dust purge.",
            startingPrice = 99,
            turnaroundMinutes = "50 min",
            warrantyMonths = 12,
            accentHex = PurpleAccent,
            secondaryHex = NeonCyan,
            highlights = listOf("Laser focus calibration", "Sapphire glass shield", "Raw color check")
        ),
        ServiceCategory(
            id = "srv_speaker",
            kind = ServiceKind.SPEAKER,
            name = "Speaker Repair",
            shortTag = "SPATIAL AUDIO",
            description = "Dual-channel acoustic mesh overhaul, earpiece clarity & mic array fix.",
            startingPrice = 49,
            turnaroundMinutes = "30 min",
            warrantyMonths = 6,
            accentHex = NeonCyan,
            secondaryHex = PurpleAccent,
            highlights = listOf("Acoustic sweep tested", "Bass resonance restored", "Mic noise filter")
        ),
        ServiceCategory(
            id = "srv_water",
            kind = ServiceKind.WATER_DAMAGE,
            name = "Water Damage",
            shortTag = "ULTRASONIC",
            description = "Rapid isopropyl ultrasonic bath, corrosion purge & multi-rail diagnostics.",
            startingPrice = 89,
            turnaroundMinutes = "90 min",
            warrantyMonths = 6,
            accentHex = ElectricBlue,
            secondaryHex = NeonCyan,
            highlights = listOf("Board dehydration", "Corrosion neutralize", "Short-circuit probe")
        ),
        ServiceCategory(
            id = "srv_motherboard",
            kind = ServiceKind.MOTHERBOARD,
            name = "Motherboard Repair",
            shortTag = "MICRO-SOLDER",
            description = "BGA chip reballing, power IC replacement & thermal camera fault tracing.",
            startingPrice = 149,
            turnaroundMinutes = "2 hrs",
            warrantyMonths = 12,
            accentHex = AmberHighlight,
            secondaryHex = ElectricBlue,
            highlights = listOf("Thermal IR scan", "Data preservation", "Cleanroom bench")
        ),
        ServiceCategory(
            id = "srv_software",
            kind = ServiceKind.SOFTWARE,
            name = "Software Repair",
            shortTag = "OS / FIRMWARE",
            description = "Boot-loop recovery, firmware flash, security tuning & zero-loss backup.",
            startingPrice = 39,
            turnaroundMinutes = "25 min",
            warrantyMonths = 3,
            accentHex = PurpleAccent,
            secondaryHex = EmeraldSuccess,
            highlights = listOf("Zero data loss focus", "Boot loop rescue", "Thermal optimization")
        )
    )

    val brands = listOf(
        PhoneBrand("apple", "Apple", "", "iPhone Titanium Series", Color(0xFF9EC5FF), 4),
        PhoneBrand("samsung", "Samsung", "S", "Galaxy Ultra & Flip", Color(0xFF287BFF), 4),
        PhoneBrand("oneplus", "OnePlus", "1+", "Flagship Oxygen Series", Color(0xFFFF5C7C), 3),
        PhoneBrand("xiaomi", "Xiaomi", "Mi", "Leica Imaging Series", Color(0xFFFF9A47), 3),
        PhoneBrand("vivo", "Vivo", "V", "Zeiss Pro Series", Color(0xFF5398FF), 2),
        PhoneBrand("oppo", "Oppo", "O", "Find X & Reno", Color(0xFF1CE89B), 2),
        PhoneBrand("realme", "Realme", "R", "GT Speed Series", Color(0xFFFFC947), 2),
        PhoneBrand("motorola", "Motorola", "M", "Edge & Razr", Color(0xFF00D9FF), 2),
        PhoneBrand("pixel", "Google Pixel", "G", "Tensor AI Flagships", Color(0xFF8057FF), 3),
        PhoneBrand("nothing", "Nothing", "N", "Glyph Transparent OS", Color(0xFFE1E8FF), 2)
    )

    private val titaniumBlack = DeviceColorOption("Obsidian Black", Color(0xFF1D2230), Color(0xFF4F5D7A))
    private val naturalTitanium = DeviceColorOption("Natural Titanium", Color(0xFF6B7385), Color(0xFFAAB4CA))
    private val desertGold = DeviceColorOption("Desert Titanium", Color(0xFF8C735B), Color(0xFFD1B696))
    private val electricBlueColor = DeviceColorOption("Cyber Blue", Color(0xFF1A438A), Color(0xFF4D94FF))
    private val auroraCyan = DeviceColorOption("Glacier Cyan", Color(0xFF1A5A6E), Color(0xFF39D9FF))
    private val violetMist = DeviceColorOption("Nebula Violet", Color(0xFF413075), Color(0xFF9B7BFF))
    private val silverFrost = DeviceColorOption("Silver Frost", Color(0xFF94A1BA), Color(0xFFE5ECFF))

    val models = listOf(
        PhoneModel("mdl_ip16pm", "apple", "Apple", "iPhone 16 Pro Max", "2024", "6.9\" LTPO OLED 120Hz", "A18 Pro 3nm", "4,685 mAh", "48MP Fusion Triple", 189, listOf(desertGold, naturalTitanium, titaniumBlack, silverFrost), listOf("256 GB", "512 GB", "1 TB"), true),
        PhoneModel("mdl_ip16p", "apple", "Apple", "iPhone 16 Pro", "2024", "6.3\" LTPO OLED 120Hz", "A18 Pro 3nm", "3,582 mAh", "48MP Triple Pro", 169, listOf(naturalTitanium, titaniumBlack, desertGold, silverFrost), listOf("128 GB", "256 GB", "512 GB"), true),
        PhoneModel("mdl_ip15pm", "apple", "Apple", "iPhone 15 Pro Max", "2023", "6.7\" OLED 120Hz", "A17 Pro 3nm", "4,441 mAh", "48MP 5x Tetraprism", 159, listOf(electricBlueColor, naturalTitanium, titaniumBlack), listOf("256 GB", "512 GB", "1 TB")),
        PhoneModel("mdl_ip15", "apple", "Apple", "iPhone 15", "2023", "6.1\" Super Retina", "A16 Bionic", "3,349 mAh", "48MP Dual", 129, listOf(auroraCyan, titaniumBlack, violetMist), listOf("128 GB", "256 GB")),

        PhoneModel("mdl_s25u", "samsung", "Samsung", "Galaxy S25 Ultra", "2025", "6.9\" QHD+ AMOLED 2X", "Snapdragon 8 Elite", "5,000 mAh", "200MP Quad Tele", 179, listOf(electricBlueColor, naturalTitanium, titaniumBlack, silverFrost), listOf("256 GB", "512 GB", "1 TB"), true),
        PhoneModel("mdl_s24u", "samsung", "Samsung", "Galaxy S24 Ultra", "2024", "6.8\" QHD+ AMOLED 2X", "Snapdragon 8 Gen 3", "5,000 mAh", "200MP Periscope", 159, listOf(violetMist, naturalTitanium, titaniumBlack), listOf("256 GB", "512 GB")),
        PhoneModel("mdl_zf6", "samsung", "Samsung", "Galaxy Z Fold 6", "2024", "7.6\" Foldable OLED", "Snapdragon 8 Gen 3", "4,400 mAh", "50MP Triple", 249, listOf(silverFrost, electricBlueColor, titaniumBlack), listOf("256 GB", "512 GB", "1 TB")),
        PhoneModel("mdl_s24", "samsung", "Samsung", "Galaxy S24+", "2024", "6.7\" AMOLED 120Hz", "Exynos / SD 8 Gen 3", "4,900 mAh", "50MP Triple", 129, listOf(violetMist, auroraCyan, titaniumBlack), listOf("256 GB", "512 GB")),

        PhoneModel("mdl_op13", "oneplus", "OnePlus", "OnePlus 13", "2025", "6.82\" 2K LTPO BOE", "Snapdragon 8 Elite", "6,000 mAh", "50MP Hasselblad", 139, listOf(electricBlueColor, titaniumBlack, silverFrost), listOf("256 GB", "512 GB"), true),
        PhoneModel("mdl_op12", "oneplus", "OnePlus", "OnePlus 12", "2024", "6.82\" ProXDR OLED", "Snapdragon 8 Gen 3", "5,400 mAh", "50MP Triple", 119, listOf(auroraCyan, titaniumBlack), listOf("256 GB", "512 GB")),
        PhoneModel("mdl_opo", "oneplus", "OnePlus", "OnePlus Open", "2024", "7.82\" Flexi-fluid", "Snapdragon 8 Gen 2", "4,805 mAh", "48MP Hasselblad", 219, listOf(titaniumBlack, auroraCyan), listOf("512 GB")),

        PhoneModel("mdl_xi14u", "xiaomi", "Xiaomi", "Xiaomi 14 Ultra", "2024", "6.73\" WQHD+ AMOLED", "Snapdragon 8 Gen 3", "5,000 mAh", "50MP Leica Quad", 149, listOf(titaniumBlack, silverFrost), listOf("512 GB")),
        PhoneModel("mdl_xi14", "xiaomi", "Xiaomi", "Xiaomi 14", "2024", "6.36\" 1.5K LTPO", "Snapdragon 8 Gen 3", "4,610 mAh", "50MP Leica", 119, listOf(auroraCyan, titaniumBlack, silverFrost), listOf("256 GB", "512 GB")),
        PhoneModel("mdl_xi13t", "xiaomi", "Xiaomi", "Xiaomi 13T Pro", "2023", "6.67\" CrystalRes 144Hz", "Dimensity 9200+", "5,000 mAh", "50MP Leica", 99, listOf(electricBlueColor, titaniumBlack), listOf("256 GB", "512 GB")),

        PhoneModel("mdl_vx100", "vivo", "Vivo", "Vivo X100 Pro", "2024", "6.78\" LTPO Curved", "Dimensity 9300", "5,400 mAh", "50MP Zeiss APO", 129, listOf(electricBlueColor, titaniumBlack), listOf("256 GB", "512 GB")),
        PhoneModel("mdl_vv40", "vivo", "Vivo", "Vivo V40 Pro", "2024", "6.78\" 120Hz AMOLED", "Dimensity 9200+", "5,500 mAh", "50MP Zeiss Aura", 99, listOf(auroraCyan, silverFrost), listOf("256 GB")),

        PhoneModel("mdl_ofx7", "oppo", "Oppo", "Find X7 Ultra", "2024", "6.82\" QHD+ LTPO", "Snapdragon 8 Gen 3", "5,000 mAh", "50MP Dual Periscope", 139, listOf(electricBlueColor, desertGold, titaniumBlack), listOf("256 GB", "512 GB")),
        PhoneModel("mdl_or12", "oppo", "Oppo", "Reno 12 Pro", "2024", "6.7\" 120Hz AMOLED", "Dimensity 7300", "5,000 mAh", "50MP AI Portrait", 89, listOf(silverFrost, violetMist), listOf("256 GB")),

        PhoneModel("mdl_rmgt6", "realme", "Realme", "Realme GT 6", "2024", "6.78\" 6000-nit LTPO", "Snapdragon 8s Gen 3", "5,500 mAh", "50MP Sony LYT-808", 95, listOf(silverFrost, auroraCyan), listOf("256 GB", "512 GB")),
        PhoneModel("mdl_rm13p", "realme", "Realme", "Realme 13 Pro+", "2024", "6.7\" OLED 120Hz", "Snapdragon 7s Gen 2", "5,200 mAh", "50MP Periscope", 79, listOf(desertGold, electricBlueColor), listOf("256 GB")),

        PhoneModel("mdl_mrz50", "motorola", "Motorola", "Razr 50 Ultra", "2024", "6.9\" pOLED 165Hz", "Snapdragon 8s Gen 3", "4,000 mAh", "50MP Dual Flip", 169, listOf(electricBlueColor, auroraCyan, violetMist), listOf("256 GB", "512 GB")),
        PhoneModel("mdl_me50", "motorola", "Motorola", "Edge 50 Ultra", "2024", "6.7\" pOLED 144Hz", "Snapdragon 8s Gen 3", "4,500 mAh", "50MP Pantone", 109, listOf(desertGold, titaniumBlack), listOf("512 GB")),

        PhoneModel("mdl_px9p", "pixel", "Google Pixel", "Pixel 9 Pro XL", "2024", "6.8\" Super Actua", "Google Tensor G4", "5,060 mAh", "50MP Triple Pro", 159, listOf(silverFrost, titaniumBlack, auroraCyan), listOf("256 GB", "512 GB"), true),
        PhoneModel("mdl_px9", "pixel", "Google Pixel", "Pixel 9", "2024", "6.3\" Actua OLED", "Google Tensor G4", "4,700 mAh", "50MP Dual", 129, listOf(violetMist, titaniumBlack, silverFrost), listOf("128 GB", "256 GB")),
        PhoneModel("mdl_px8p", "pixel", "Google Pixel", "Pixel 8 Pro", "2023", "6.7\" LTPO 120Hz", "Google Tensor G3", "5,050 mAh", "50MP Triple", 119, listOf(electricBlueColor, titaniumBlack), listOf("128 GB", "256 GB")),

        PhoneModel("mdl_np2", "nothing", "Nothing", "Phone (2)", "2023", "6.7\" Glyph LTPO", "Snapdragon 8+ Gen 1", "4,700 mAh", "50MP Dual", 109, listOf(silverFrost, titaniumBlack), listOf("256 GB", "512 GB"), true),
        PhoneModel("mdl_np2a", "nothing", "Nothing", "Phone (2a) Plus", "2024", "6.7\" AMOLED 120Hz", "Dimensity 7350 Pro", "5,000 mAh", "50MP Dual", 89, listOf(naturalTitanium, titaniumBlack), listOf("256 GB"))
    )

    val diagnosisParts = listOf(
        DiagnosisPart(
            area = DiagnosisArea.DISPLAY,
            title = "OLED Display & Digitizer Assembly",
            problemDescription = "Surface cracks, dead touch zones, green vertical lines, or flickering brightness under low light.",
            estimatedCost = 149,
            estimatedTime = "45 min",
            severityLabel = "HIGH IMPACT",
            recommendations = listOf(
                "Full OEM LTPO panel swap with oleophobic coating",
                "True Tone & ambient color sensor recalibration",
                "Install complimentary sapphire tempered shield"
            ),
            linkedServiceId = "srv_display"
        ),
        DiagnosisPart(
            area = DiagnosisArea.CAMERA,
            title = "Pro Optics & OIS Sensor Module",
            problemDescription = "Hazy photos, rattling stabilizer, cracked sapphire ring, or autofocus hunting in video mode.",
            estimatedCost = 109,
            estimatedTime = "50 min",
            severityLabel = "PRECISION",
            recommendations = listOf(
                "Optical laser bench focus alignment",
                "Replace outer sapphire ring or full camera module",
                "Sensor cavity cleanroom dust purge"
            ),
            linkedServiceId = "srv_camera"
        ),
        DiagnosisPart(
            area = DiagnosisArea.BATTERY,
            title = "High-Density Lithium Cell",
            problemDescription = "Rapid drain below 30%, unexpected shutdowns, device running warm, or health under 82%.",
            estimatedCost = 79,
            estimatedTime = "30 min",
            severityLabel = "ESSENTIAL",
            recommendations = listOf(
                "Zero-cycle OEM-spec battery cell installation",
                "Thermal graphite pad & IP68 adhesive renewal",
                "Fast-charge thermal curve diagnostic test"
            ),
            linkedServiceId = "srv_battery"
        ),
        DiagnosisPart(
            area = DiagnosisArea.CHARGING_PORT,
            title = "USB-C / Lightning Charging Assembly",
            problemDescription = "Loose cable connection, intermittent charging, slow wattage delivery, or moisture warning.",
            estimatedCost = 65,
            estimatedTime = "35 min",
            severityLabel = "MODERATE",
            recommendations = listOf(
                "Ultrasonic debris & oxidation micro-cleaning",
                "Replace dock flex assembly with PD controller check",
                "Verify peak wattage & data transfer lanes"
            ),
            linkedServiceId = "srv_charging"
        ),
        DiagnosisPart(
            area = DiagnosisArea.SPEAKER,
            title = "Spatial Stereo Acoustic Array",
            problemDescription = "Muffled calls, crackling bass at high volume, low ringtone output, or voice echo.",
            estimatedCost = 55,
            estimatedTime = "30 min",
            severityLabel = "MODERATE",
            recommendations = listOf(
                "Acoustic chamber swap with fresh dust mesh",
                "Dual-mic noise-canceling sweep calibration",
                "Stereo balance verification at 85 dB"
            ),
            linkedServiceId = "srv_speaker"
        ),
        DiagnosisPart(
            area = DiagnosisArea.BACK_PANEL,
            title = "Ceramic Shield Rear Glass & Frame",
            problemDescription = "Shattered rear glass, exposed MagSafe charging coil, or hairline fractures around camera bezel.",
            estimatedCost = 99,
            estimatedTime = "55 min",
            severityLabel = "COSMETIC+",
            recommendations = listOf(
                "Laser-assisted adhesive removal (zero frame scars)",
                "Precision color-matched matte glass installation",
                "Wireless coil & NFC alignment verification"
            ),
            linkedServiceId = "srv_display"
        )
    )

    val technicians = listOf(
        Technician(
            id = "tech_arjun",
            name = "Arjun Mehta",
            role = "Lead Micro-Solder & OLED Architect",
            experienceYears = 8,
            rating = 4.98,
            completedRepairs = 2840,
            isAvailableNow = true,
            distanceText = "1.4 km away • ETA 18 min",
            phoneNumber = "+14155550192",
            bio = "Certified Level-4 board specialist trained in Apple, Samsung & Pixel optical calibrations. Known for 99.6% first-visit precision.",
            skills = listOf("LTPO OLED", "BGA Micro-Solder", "True Tone", "Water Recovery", "Foldables"),
            badgeColor = NeonCyan
        ),
        Technician(
            id = "tech_elena",
            name = "Elena Rostova",
            role = "Senior Optics & Display Engineer",
            experienceYears = 6,
            rating = 4.95,
            completedRepairs = 1920,
            isAvailableNow = true,
            distanceText = "2.1 km away • ETA 24 min",
            phoneNumber = "+14155550148",
            bio = "Specializes in flagship periscope camera stabilization, laser rear-glass replacement, and cleanroom battery restoration.",
            skills = listOf("Sapphire Optics", "Laser Back Glass", "Face ID Safe", "Battery Lab"),
            badgeColor = PurpleAccent
        ),
        Technician(
            id = "tech_marcus",
            name = "Marcus Chen",
            role = "Doorstep Diagnostics Specialist",
            experienceYears = 5,
            rating = 4.92,
            completedRepairs = 1480,
            isAvailableNow = false,
            distanceText = "Next slot • 2:30 PM",
            phoneNumber = "+14155550174",
            bio = "Rapid-response mobile van engineer focused on on-site charging ports, speakers, firmware recovery, and zero-loss backups.",
            skills = listOf("Firmware Flash", "USB-C PD Lab", "Spatial Audio", "Express Doorstep"),
            badgeColor = ElectricBlue
        )
    )

    val initialBookings = listOf(
        RepairBooking(
            bookingId = "FXR-2026-8419",
            serviceName = "Display Repair • ProMotion OLED",
            serviceKind = ServiceKind.DISPLAY,
            modelName = "iPhone 16 Pro Max",
            brandName = "Apple",
            fulfillment = RepairFulfillment.DOORSTEP,
            statusLabel = "Precision Calibration In Progress",
            progressFraction = 0.68f,
            etaText = "22 mins left",
            technicianId = "tech_arjun",
            totalAmount = 189,
            discountAmount = 30,
            paymentStatus = "Paid • Apple Pay",
            paymentMethod = "Apple Pay •••• 4821",
            scheduledLabel = "Today • 11:30 AM",
            isActive = true,
            timeline = listOf(
                BookingTimelineStep("Booking Confirmed", "Order locked & OEM part reserved", "10:42 AM", true, false),
                BookingTimelineStep("Technician Assigned", "Arjun Mehta dispatched in Van #04", "10:55 AM", true, false),
                BookingTimelineStep("36-Point Diagnostics", "Sensors, Face ID & battery scanned", "11:34 AM", true, false),
                BookingTimelineStep("Laser OLED Calibration", "Mounting fresh LTPO panel & seal", "11:48 AM", false, true),
                BookingTimelineStep("Quality & True Tone Check", "Color accuracy & touch latency sweep", "Est. 12:04 PM", false, false),
                BookingTimelineStep("Vault Handover", "12-month digital warranty activated", "Est. 12:10 PM", false, false)
            )
        ),
        RepairBooking(
            bookingId = "FXR-2026-7102",
            serviceName = "Battery Replacement • Zero-Cycle",
            serviceKind = ServiceKind.BATTERY,
            modelName = "Galaxy S24 Ultra",
            brandName = "Samsung",
            fulfillment = RepairFulfillment.SERVICE_CENTRE,
            statusLabel = "Completed & Warranty Active",
            progressFraction = 1f,
            etaText = "Delivered",
            technicianId = "tech_elena",
            totalAmount = 89,
            discountAmount = 15,
            paymentStatus = "Paid • Visa",
            paymentMethod = "Visa •••• 9012",
            scheduledLabel = "Nov 18, 2026",
            isActive = false,
            timeline = listOf(
                BookingTimelineStep("Booking Confirmed", "Zero-cycle cell reserved", "09:10 AM", true, false),
                BookingTimelineStep("Cleanroom Intake", "Checked at Flagship Lab SF", "10:05 AM", true, false),
                BookingTimelineStep("Battery Swapped", "Peak capacity verified 100%", "10:32 AM", true, false),
                BookingTimelineStep("Vault Handover", "Picked up with 12-mo seal", "10:48 AM", true, false)
            )
        )
    )

    val coupons = listOf(
        OfferCoupon(
            id = "cpn_1",
            code = "FIXORA30",
            badge = "FLAT $30 OFF",
            title = "First Flagship Screen Care",
            subtitle = "Valid on OLED display & rear ceramic repairs above $120.",
            discountAmount = 30,
            minSpend = 120,
            validUntil = "Valid till Jan 31",
            accentStart = ElectricBlue,
            accentEnd = NeonCyan
        ),
        OfferCoupon(
            id = "cpn_2",
            code = "CYBER20",
            badge = "SAVE $20",
            title = "Doorstep Express Bonus",
            subtitle = "Zero travel fee + $20 instant drop on any battery or port repair.",
            discountAmount = 20,
            minSpend = 50,
            validUntil = "Limited drop",
            accentStart = PurpleAccent,
            accentEnd = ElectricBlue
        ),
        OfferCoupon(
            id = "cpn_3",
            code = "OPTICS15",
            badge = "$15 CREDIT",
            title = "Camera & Audio Tune-Up",
            subtitle = "Includes complimentary ultrasonic speaker mesh cleaning.",
            discountAmount = 15,
            minSpend = 45,
            validUntil = "Members only",
            accentStart = EmeraldSuccess,
            accentEnd = NeonCyan
        )
    )

    val savedDevices = listOf(
        SavedDevice("sd_1", "mdl_ip16pm", "iPhone 16 Pro Max", "Apple", "256 GB", "Desert Titanium", 96, "FIXORA Care+ Active"),
        SavedDevice("sd_2", "mdl_s24u", "Galaxy S24 Ultra", "Samsung", "512 GB", "Natural Titanium", 100, "12-Mo Repair Warranty")
    )

    val savedAddresses = listOf(
        SavedAddress("addr_1", "Home Loft", "418 Mission Street, Apt 12B, San Francisco", true),
        SavedAddress("addr_2", "Studio Office", "890 Bryant Street, Suite 400, San Francisco", false)
    )

    val paymentMethods = listOf(
        PaymentMethodItem("pm_1", "Apple Pay / GPay", "Instant encrypted checkout", true),
        PaymentMethodItem("pm_2", "Visa Infinite", "•••• •••• •••• 9012", false),
        PaymentMethodItem("pm_3", "FIXORA Credits", "$45.00 reward balance available", false)
    )

    val warranties = listOf(
        WarrantyCard("wr_1", "iPhone 16 Pro Max", "OLED Display & True Tone", "FXW-9811-A", "Dec 19, 2027", 0.96f),
        WarrantyCard("wr_2", "Galaxy S24 Ultra", "Zero-Cycle Battery Pack", "FXW-7102-S", "Nov 18, 2027", 0.88f)
    )

    val notifications = listOf(
        AppNotification("n_1", "Arjun is calibrating your OLED", "Booking FXR-2026-8419 is 68% complete • ETA 22 min.", "2m ago", true),
        AppNotification("n_2", "Prime Drop: $30 Screen Voucher", "Use code FIXORA30 before Jan 31 on flagship screens.", "1h ago", true),
        AppNotification("n_3", "Battery Health Report Ready", "Your Galaxy S24 Ultra passed 100% thermal verification.", "2d ago", false)
    )

    val issueQuickTags = listOf(
        "Cracked glass",
        "Touch unresponsive",
        "Fast battery drain",
        "Not charging",
        "Blurry camera",
        "No sound",
        "Water spill",
        "Overheating"
    )

    val bookingDates = listOf(
        "Today" to "Dec 19",
        "Tomorrow" to "Dec 20",
        "Mon" to "Dec 21",
        "Tue" to "Dec 22",
        "Wed" to "Dec 23"
    )

    val bookingTimeSlots = listOf(
        "09:30 AM", "11:30 AM", "02:00 PM", "04:15 PM", "06:30 PM"
    )
}
