package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SoftPink
import com.example.ui.theme.VibrantOrange

object FixoraSeedData {

    val locations = listOf(
        "Indiranagar, Bengaluru",
        "Koramangala 4th Block",
        "HSR Layout Sector 2",
        "Connaught Place, Delhi",
        "Bandra West, Mumbai"
    )

    val quickActions = listOf(
        QuickActionItem("qa_1", QuickActionKind.LAPTOP_REPAIR, "Laptop Repair", "Hardware fix", ElectricBlue, NeonCyan, "srv_screen"),
        QuickActionItem("qa_2", QuickActionKind.COMPUTER_REPAIR, "Computer Repair", "Desktop & AIO", PurpleAccent, ElectricBlue, "srv_mobo"),
        QuickActionItem("qa_3", QuickActionKind.SOFTWARE_INSTALL, "Software Install", "OS & Drivers", NeonCyan, EmeraldSuccess, "srv_win"),
        QuickActionItem("qa_4", QuickActionKind.DATA_RECOVERY, "Data Recovery", "SSD & HDD", VibrantOrange, SoftPink, "srv_ssd"),
        QuickActionItem("qa_5", QuickActionKind.VIRUS_REMOVAL, "Virus Removal", "Deep clean", SoftPink, PurpleAccent, "srv_win"),
        QuickActionItem("qa_6", QuickActionKind.PERFORMANCE_BOOST, "Speed Boost", "RAM & Tune", EmeraldSuccess, NeonCyan, "srv_ram")
    )

    val services = listOf(
        LaptopService("srv_screen", LaptopServiceKind.SCREEN, "Screen Replacement", "Display", "FHD / 2K / Retina IPS & OLED panel swap with color calibration.", 3499, 4499, "60 min", "12 Mo", ElectricBlue, NeonCyan, isPopular = true, isRecommended = true),
        LaptopService("srv_keyboard", LaptopServiceKind.KEYBOARD, "Keyboard Replacement", "Input", "Backlit chiclet keyboard swap with crisp key travel test.", 1499, 1999, "45 min", "6 Mo", PurpleAccent, SoftPink, isPopular = true),
        LaptopService("srv_battery", LaptopServiceKind.BATTERY, "Battery Replacement", "Power", "Zero-cycle high-capacity battery with thermal health verify.", 1999, 2699, "35 min", "12 Mo", EmeraldSuccess, NeonCyan, isPopular = true, isRecommended = true),
        LaptopService("srv_mobo", LaptopServiceKind.MOTHERBOARD, "Motherboard Repair", "Board Lab", "Chip-level BGA micro-soldering, power rail & dead-board fix.", 2999, 4200, "2 hrs", "6 Mo", VibrantOrange, PurpleAccent, isPopular = true),
        LaptopService("srv_port", LaptopServiceKind.CHARGING_PORT, "Charging Port Repair", "Power", "DC jack / USB-C Thunderbolt PD port micro-replacement.", 999, 1399, "40 min", "6 Mo", ElectricBlue, PurpleAccent),
        LaptopService("srv_ram", LaptopServiceKind.RAM_UPGRADE, "RAM Upgrade", "Upgrades", "High-speed DDR4 / DDR5 dual-channel memory expansion.", 1799, 2299, "25 min", "24 Mo", PurpleAccent, ElectricBlue, isPopular = true, isRecommended = true),
        LaptopService("srv_ssd", LaptopServiceKind.SSD_UPGRADE, "SSD Upgrade", "Upgrades", "Blazing NVMe Gen4 SSD install with zero-loss OS cloning.", 2499, 3299, "45 min", "24 Mo", NeonCyan, ElectricBlue, isPopular = true, isRecommended = true),
        LaptopService("srv_win", LaptopServiceKind.WINDOWS_INSTALL, "Windows Installation", "Software", "Fresh Windows 11 / macOS setup, drivers & antivirus shield.", 599, 899, "35 min", "3 Mo", ElectricBlue, NeonCyan),
        LaptopService("srv_clean", LaptopServiceKind.CLEANING, "Laptop Cleaning", "Care", "Dust blower purge, chassis sanitize & keyboard detailing.", 499, 799, "30 min", "3 Mo", EmeraldSuccess, ElectricBlue),
        LaptopService("srv_hinge", LaptopServiceKind.HINGE, "Hinge Repair", "Body", "Metal hinge fabrication, lid bezel align & body weld.", 1299, 1899, "55 min", "6 Mo", SoftPink, VibrantOrange),
        LaptopService("srv_fan", LaptopServiceKind.FAN, "Fan Replacement", "Cooling", "Silent high-RPM cooling fan swap for noise-free thermals.", 1199, 1699, "40 min", "6 Mo", NeonCyan, PurpleAccent),
        LaptopService("srv_heat", LaptopServiceKind.OVERHEATING, "Overheating Repair", "Cooling", "Thermal Grizzly paste repaste, copper pipe clean & fan curve.", 899, 1299, "45 min", "6 Mo", VibrantOrange, SoftPink, isPopular = true)
    )

    val brands = listOf(
        LaptopBrand("hp", "HP", "hp", "Pavilion • Envy • Omen", ElectricBlue, NeonCyan, 3),
        LaptopBrand("dell", "Dell", "D", "XPS • Inspiron • Alienware", Color(0xFF1D4ED8), PurpleAccent, 3),
        LaptopBrand("lenovo", "Lenovo", "L", "ThinkPad • IdeaPad • Legion", SoftPink, VibrantOrange, 3),
        LaptopBrand("apple", "Apple MacBook", "", "MacBook Air M3 • Pro M4", Color(0xFF334155), ElectricBlue, 3),
        LaptopBrand("asus", "ASUS", "A", "ROG • Zenbook • Vivobook", PurpleAccent, NeonCyan, 2),
        LaptopBrand("acer", "Acer", "Ac", "Nitro • Swift • Predator", EmeraldSuccess, NeonCyan, 2),
        LaptopBrand("msi", "MSI", "M", "Stealth • Katana • Raider", VibrantOrange, SoftPink, 2),
        LaptopBrand("samsung", "Samsung", "S", "Galaxy Book4 Pro • Ultra", ElectricBlue, PurpleAccent, 2)
    )

    private val silver = LaptopFinish("Silver Frost", Color(0xFFCBD5E1), Color(0xFFE2E8F0), ElectricBlue)
    private val spaceGray = LaptopFinish("Space Titanium", Color(0xFF475569), Color(0xFF64748B), NeonCyan)
    private val midnightBlue = LaptopFinish("Cobalt Night", Color(0xFF1E3A8A), Color(0xFF2563EB), PurpleAccent)
    private val sunsetPink = LaptopFinish("Quartz Rose", Color(0xFFBE185D), Color(0xFFEC4899), VibrantOrange)

    val models = listOf(
        LaptopModel("mdl_mac_m3", "apple", "Apple MacBook", "MacBook Air 15\" M3", "Apple M3 8-Core", "16 GB Unified", "512 GB SSD", "15.3\" Liquid Retina", 4499, listOf(silver, spaceGray, midnightBlue), true),
        LaptopModel("mdl_mac_p14", "apple", "Apple MacBook", "MacBook Pro 14\" M4", "Apple M4 Pro", "24 GB Unified", "1 TB SSD", "14.2\" XDR 120Hz", 5999, listOf(spaceGray, silver), true),
        LaptopModel("mdl_mac_a13", "apple", "Apple MacBook", "MacBook Air 13\" M2", "Apple M2 8-Core", "8 GB Unified", "256 GB SSD", "13.6\" Retina", 3899, listOf(midnightBlue, silver, spaceGray)),

        LaptopModel("mdl_hp_pav", "hp", "HP", "HP Pavilion 15", "Intel Core i5 13th", "16 GB DDR4", "512 GB NVMe", "15.6\" FHD IPS", 1499, listOf(silver, spaceGray, midnightBlue), true),
        LaptopModel("mdl_hp_omen", "hp", "HP", "HP Omen 16 Gaming", "Ryzen 7 7840HS", "16 GB DDR5", "1 TB NVMe", "16.1\" QHD 165Hz", 2299, listOf(spaceGray, midnightBlue)),
        LaptopModel("mdl_hp_envy", "hp", "HP", "HP Envy x360", "Intel Core Ultra 7", "16 GB LPDDR5", "512 GB SSD", "14\" OLED Touch", 2499, listOf(silver, sunsetPink)),

        LaptopModel("mdl_dell_xps", "dell", "Dell", "Dell XPS 15 OLED", "Intel Core Ultra 7", "32 GB DDR5", "1 TB SSD", "15.6\" 3.5K OLED", 3299, listOf(silver, spaceGray), true),
        LaptopModel("mdl_dell_ins", "dell", "Dell", "Dell Inspiron 14", "Intel Core i5 13th", "16 GB DDR4", "512 GB SSD", "14\" FHD+ IPS", 1399, listOf(silver, midnightBlue)),
        LaptopModel("mdl_dell_aw", "dell", "Dell", "Alienware m16 R2", "Intel Core Ultra 9", "32 GB DDR5", "1 TB NVMe", "16\" QHD+ 240Hz", 3699, listOf(spaceGray, midnightBlue)),

        LaptopModel("mdl_len_tp", "lenovo", "Lenovo", "ThinkPad X1 Carbon", "Intel Core Ultra 7", "16 GB LPDDR5", "1 TB SSD", "14\" 2.8K OLED", 2899, listOf(spaceGray, silver), true),
        LaptopModel("mdl_len_leg", "lenovo", "Lenovo", "Legion Pro 5i", "Intel Core i7 14th", "16 GB DDR5", "1 TB NVMe", "16\" WQXGA 240Hz", 2499, listOf(spaceGray, midnightBlue)),
        LaptopModel("mdl_len_ip", "lenovo", "Lenovo", "IdeaPad Slim 5", "Ryzen 5 7530U", "16 GB DDR4", "512 GB SSD", "14\" FHD IPS", 1299, listOf(silver, sunsetPink)),

        LaptopModel("mdl_asus_rog", "asus", "ASUS", "ROG Zephyrus G14", "Ryzen 9 8945HS", "16 GB LPDDR5X", "1 TB NVMe", "14\" 3K OLED 120Hz", 2999, listOf(silver, spaceGray), true),
        LaptopModel("mdl_asus_zb", "asus", "ASUS", "Zenbook 14 OLED", "Intel Core Ultra 5", "16 GB LPDDR5", "512 GB SSD", "14\" 2.8K OLED", 2199, listOf(midnightBlue, silver)),

        LaptopModel("mdl_acer_nit", "acer", "Acer", "Nitro V 15 Gaming", "Intel Core i5 13th", "16 GB DDR5", "512 GB NVMe", "15.6\" FHD 144Hz", 1699, listOf(spaceGray, midnightBlue)),
        LaptopModel("mdl_acer_sw", "acer", "Acer", "Swift Go 14", "Intel Core Ultra 5", "16 GB LPDDR5", "512 GB SSD", "14\" OLED", 1799, listOf(silver, sunsetPink)),

        LaptopModel("mdl_msi_kat", "msi", "MSI", "Katana 15 RTX", "Intel Core i7 13th", "16 GB DDR5", "1 TB NVMe", "15.6\" FHD 144Hz", 2299, listOf(spaceGray, sunsetPink)),
        LaptopModel("mdl_msi_st", "msi", "MSI", "Stealth 16 AI Studio", "Intel Core Ultra 7", "32 GB DDR5", "1 TB SSD", "16\" QHD+ 240Hz", 3199, listOf(midnightBlue, silver)),

        LaptopModel("mdl_sam_gb4", "samsung", "Samsung", "Galaxy Book4 Pro", "Intel Core Ultra 7", "16 GB LPDDR5", "512 GB SSD", "14\" AMOLED 2X", 2699, listOf(spaceGray, silver), true),
        LaptopModel("mdl_sam_gb3", "samsung", "Samsung", "Galaxy Book3 360", "Intel Core i5 13th", "16 GB LPDDR4", "512 GB SSD", "13.3\" Super AMOLED", 2199, listOf(silver, midnightBlue))
    )

    val laptopProblems = listOf(
        LaptopProblemInfo(LaptopProblemKind.BROKEN_SCREEN, "Cracked / Flickering Display", "Lines, dead pixels, shattered glass, or blank backlight panel.", 3499, "60 min", "HIGH", ElectricBlue, listOf("OEM IPS/OLED display swap", "Hinge cable & eDP check", "Dead-pixel & color sweep"), "srv_screen"),
        LaptopProblemInfo(LaptopProblemKind.KEYBOARD, "Keyboard Keys Dead / Typing", "Unresponsive keys, sticky switches, or ghost keypresses.", 1499, "45 min", "MEDIUM", PurpleAccent, listOf("Full keyboard matrix swap", "Ribbon connector clean", "Backlight intensity verify"), "srv_keyboard"),
        LaptopProblemInfo(LaptopProblemKind.BATTERY, "Battery Not Charging / Drain", "Drops to 0% fast, swollen deck, or stuck on AC power.", 1999, "35 min", "HIGH", EmeraldSuccess, listOf("0-cycle certified battery", "BMS charging IC check", "Thermal calibration cycle"), "srv_battery"),
        LaptopProblemInfo(LaptopProblemKind.NOT_STARTING, "Laptop Dead / Not Powering On", "No LED glow, silent fans, or short-circuit adapter cut.", 2499, "90 min", "CRITICAL", VibrantOrange, listOf("DC power rail thermal scan", "BIOS flash & CMOS reset", "Power IC micro-solder"), "srv_mobo"),
        LaptopProblemInfo(LaptopProblemKind.HEATING, "Severe Heating & Fan Roar", "Deck hot to touch, thermal throttling, sudden shutoffs.", 899, "45 min", "MEDIUM", VibrantOrange, listOf("Premium thermal repaste", "Heatsink dust blow-out", "Fan bearing & RPM tune"), "srv_heat"),
        LaptopProblemInfo(LaptopProblemKind.SLOW, "Slow Boot & Lagging Apps", "Long startup time, freezing tabs, high disk usage.", 1799, "40 min", "UPGRADE", NeonCyan, listOf("NVMe SSD & RAM upgrade", "Startup bloat purge", "Zero-data-loss OS clone"), "srv_ssd"),
        LaptopProblemInfo(LaptopProblemKind.BLUE_SCREEN, "Blue Screen / Crash Loop", "BSOD errors, driver conflicts, corrupted Windows boot.", 699, "40 min", "SOFTWARE", ElectricBlue, listOf("Kernel dump diagnostics", "Clean Windows & drivers", "Data backup protected"), "srv_win"),
        LaptopProblemInfo(LaptopProblemKind.WIFI, "Wi-Fi Dropping / No Bluetooth", "Weak range, missing adapter, or frequent disconnects.", 799, "30 min", "NETWORK", NeonCyan, listOf("Antenna coax reseat", "Wi-Fi 6E card swap", "Network stack reset"), "srv_mobo"),
        LaptopProblemInfo(LaptopProblemKind.SOUND, "No Sound / Crackling Speakers", "Distorted bass, muted left channel, or mic static.", 899, "35 min", "AUDIO", SoftPink, listOf("Dual speaker cone swap", "Audio codec driver sync", "Jack & mic array check"), "srv_clean"),
        LaptopProblemInfo(LaptopProblemKind.MOTHERBOARD, "Motherboard Liquid / Chip Fault", "Spill corrosion, GPU artifact, or burnt SMD capacitor.", 2999, "2 hrs", "CRITICAL", SoftPink, listOf("Ultrasonic board bath", "BGA chip-level reball", "Multi-point stress test"), "srv_mobo")
    )

    val technicians = listOf(
        Technician("tech_rohan", "Rohan Deshmukh", "Senior MacBook & BGA Specialist", 9, 4.97, 3420, true, "1.8 km • ETA 18 min", 299, "+919820112233", listOf("Logic Board", "MacBook M-Series", "OLED Calib", "NVMe Cloning"), ElectricBlue, PurpleAccent, mapX = 0.56f, mapY = 0.34f, lat = 12.9719, lng = 77.6412, areaName = "Indiranagar 100ft Rd"),
        Technician("tech_ananya", "Ananya Iyer", "Thermal & Gaming Laptop Architect", 7, 4.95, 2180, true, "2.4 km • ETA 28 min", 249, "+919845001122", listOf("ROG / Legion", "Liquid Metal", "BIOS Flash", "Hinge Repair"), PurpleAccent, SoftPink, mapX = 0.24f, mapY = 0.29f, lat = 12.9756, lng = 77.6066, areaName = "MG Road Hub"),
        Technician("tech_kabir", "Kabir Sharma", "Doorstep Upgrades & OS Engineer", 6, 4.92, 1890, true, "3.1 km • ETA 35 min", 199, "+919811445566", listOf("RAM / SSD", "Data Recovery", "Win 11 Pro", "Wi-Fi 6E"), NeonCyan, ElectricBlue, mapX = 0.42f, mapY = 0.72f, lat = 12.9116, lng = 77.6389, areaName = "HSR Sector 2"),
        Technician("tech_meera", "Meera Nair", "Chip-Level Diagnostics Lead", 8, 4.96, 2650, false, "Next slot • 3:00 PM", 299, "+919876543210", listOf("Dead Board", "Liquid Bath", "DC Port", "Power IC"), VibrantOrange, SoftPink, mapX = 0.80f, mapY = 0.45f, lat = 12.9698, lng = 77.7499, areaName = "Whitefield Lab")
    )

    val initialBookings = listOf(
        LaptopBooking(
            "FXL-2026-4918", "Screen Replacement • Retina", LaptopServiceKind.SCREEN,
            "MacBook Air 15\" M3", "Apple MacBook", "tech_rohan",
            4499, 500, BookingStatus.ACTIVE, "Calibrating New Panel", "18 min left", 0.72f,
            "Today • 11:30 AM", "Paid via UPI",
            listOf(
                TrackingMilestone("Booking Confirmed", "OEM display locked in stock", "10:40 AM", true, false),
                TrackingMilestone("Engineer Dispatched", "Rohan en route with ESD kit", "10:58 AM", true, false),
                TrackingMilestone("36-Pt Diagnostics", "Battery & hinges verified OK", "11:25 AM", true, false),
                TrackingMilestone("Panel Mounting & Color Sync", "Fitting new True Tone display", "11:44 AM", false, true),
                TrackingMilestone("Warranty Certificate", "12-mo digital seal issued", "Est. 12:02 PM", false, false)
            ),
            destX = 0.70f, destY = 0.25f, destLat = 12.9784, destLng = 77.6408, addressArea = "CMH Rd, Indiranagar"
        ),
        LaptopBooking(
            "FXL-2026-5012", "SSD Upgrade • 1TB NVMe", LaptopServiceKind.SSD_UPGRADE,
            "HP Pavilion 15", "HP", "tech_kabir",
            2499, 300, BookingStatus.PENDING, "Awaiting Slot Confirmation", "Today 4:00 PM", 0.2f,
            "Today • 4:00 PM", "Pay After Service",
            listOf(
                TrackingMilestone("Request Received", "1TB Gen4 SSD reserved", "12:05 PM", true, false),
                TrackingMilestone("Engineer Assigned", "Confirming Kabir Sharma", "Pending", false, true),
                TrackingMilestone("Doorstep Cloning", "Zero-loss Windows migration", "Upcoming", false, false)
            ),
            destX = 0.64f, destY = 0.62f, destLat = 12.9352, destLng = 77.6245, addressArea = "Koramangala 4th Blk"
        ),
        LaptopBooking(
            "FXL-2026-3104", "Thermal Repaste & Cleaning", LaptopServiceKind.OVERHEATING,
            "ROG Zephyrus G14", "ASUS", "tech_ananya",
            899, 150, BookingStatus.COMPLETED, "Completed • Verified", "Delivered", 1f,
            "Dec 12, 2026", "Paid via Google Pay",
            listOf(
                TrackingMilestone("Intake & Temp Test", "Peak CPU 96°C recorded", "02:00 PM", true, false),
                TrackingMilestone("Repaste & Fan Clean", "Temps dropped to 72°C", "02:35 PM", true, false),
                TrackingMilestone("Completed & Sealed", "6-month warranty active", "02:48 PM", true, false)
            ),
            destX = 0.38f, destY = 0.36f, destLat = 12.9610, destLng = 77.6387, addressArea = "Domlur Layout"
        ),
        LaptopBooking(
            "FXL-2026-2880", "Keyboard Replacement", LaptopServiceKind.KEYBOARD,
            "Dell Inspiron 14", "Dell", "tech_meera",
            1499, 0, BookingStatus.CANCELLED, "Cancelled by User", "Refunded", 0f,
            "Dec 04, 2026", "No charge",
            listOf(
                TrackingMilestone("Booking Created", "Slot booked", "11:00 AM", true, false),
                TrackingMilestone("Cancelled", "Full refund confirmed", "11:18 AM", true, false)
            ),
            destX = 0.78f, destY = 0.42f, destLat = 12.9698, destLng = 77.7499, addressArea = "Whitefield Main Rd"
        )
    )

    val offers = listOf(
        OfferItem("off_1", "FIRST500", "FLAT ₹500 OFF", "First Repair Discount", "Instant drop on any laptop screen, battery or board repair.", 500, 1200, "First Order", ElectricBlue, PurpleAccent),
        OfferItem("off_2", "FREEDIAG", "FREE CHECKUP", "Free Laptop Diagnosis", "Zero-fee 36-point thermal, SSD & battery health scan at home.", 299, 499, "Diagnosis", NeonCyan, ElectricBlue),
        OfferItem("off_3", "STUDENT25", "25% OFF", "Special Student Offer", "Verify college email for flat discount on upgrades & cleanings.", 400, 999, "Student", SoftPink, VibrantOrange),
        OfferItem("off_4", "AMC1999", "YEARLY CARE", "Annual Maintenance Plan", "4 cleanings, priority dispatch & 20% off spare parts all year.", 600, 1999, "AMC Plan", PurpleAccent, SoftPink),
        OfferItem("off_5", "BOOST350", "SAVE ₹350", "RAM + SSD Speed Bundle", "Upgrade both together with free Windows cloning & tune-up.", 350, 1800, "Bundle", EmeraldSuccess, NeonCyan)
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

    val savedLaptops = listOf(
        SavedLaptop("sl_1", "mdl_mac_m3", "MacBook Air 15\" M3", "16 GB • 512 GB SSD • Liquid Retina", "Care+ Active", 96),
        SavedLaptop("sl_2", "mdl_hp_pav", "HP Pavilion 15", "Core i5 • 16 GB • 512 GB NVMe", "12-Mo Seal", 91)
    )

    val savedAddresses = listOf(
        SavedAddress("ad_1", "Home Studio", "100 Feet Road, Indiranagar, Bengaluru 560038"),
        SavedAddress("ad_2", "Tech Office", "4th Floor, Prestige Tech Park, Koramangala")
    )

    val warranties = listOf(
        WarrantyCertificate("wc_1", "MacBook Air 15\" M3", "Retina Display Swap", "FXW-MAC-902", "Dec 19, 2027", 0.96f),
        WarrantyCertificate("wc_2", "ROG Zephyrus G14", "Thermal Repaste & Clean", "FXW-ROG-411", "Jun 12, 2027", 0.78f)
    )

    val faqs = listOf(
        SupportFaq("fq_1", "Do you wipe data during SSD or Windows repair?", "Never. Our engineers clone your exact OS & files with zero data loss and ask before touching any partition."),
        SupportFaq("fq_2", "How long does doorstep laptop repair take?", "Screen, keyboard, battery, RAM & SSD fixes complete in 30–60 minutes right at your desk."),
        SupportFaq("fq_3", "Are replacement parts genuine OEM grade?", "Yes, every screen, battery, and SSD carries a scannable serial code & up to 24-month warranty."),
        SupportFaq("fq_4", "What if my laptop cannot be repaired?", "Zero repair fee! You only pay a waived/minimal visit inspection charge if you decline service.")
    )

    val initialComplaints = listOf(
        SupportComplaint("CMP-441", "Hinge tension re-check requested", "In Review • ETA 2 hrs", "3h ago"),
        SupportComplaint("CMP-398", "Invoice GST number update", "Resolved", "2d ago")
    )

    val initialChats = listOf(
        SupportChatMessage("c1", "Hi! I'm Aria from ARU Tech Care. Need help with a laptop issue, booking, or warranty?", false, "Now")
    )

    val notifications = listOf(
        AppNotification("nt_1", "Rohan is calibrating your MacBook", "Booking FXL-2026-4918 is 72% complete • 18 min left.", "3m ago", true),
        AppNotification("nt_2", "Student Drop: 25% Off Upgrades", "Apply STUDENT25 on RAM, SSD or thermal care bundles.", "1h ago", true),
        AppNotification("nt_3", "AMC Plan Active Reminder", "Schedule your free seasonal dust cleaning anytime.", "1d ago", false)
    )

    val bookingDates = listOf("Today" to "19 Dec", "Tmrw" to "20 Dec", "Mon" to "21 Dec", "Tue" to "22 Dec", "Wed" to "23 Dec")
    val bookingSlots = listOf("09:30 AM", "11:30 AM", "02:00 PM", "04:15 PM", "06:30 PM")

    val initialActivityLogs = listOf(
        AdminActivityLog("log_1", "New pending order FXL-2026-5012 • HP Pavilion 15 SSD", "12:05 PM", isAlert = true),
        AdminActivityLog("log_2", "Rohan arrived at CMH Rd for MacBook panel swap", "11:25 AM"),
        AdminActivityLog("log_3", "Warranty seal FXW-ROG-411 synced to user vault", "Yesterday")
    )

    val weeklyRevenuePoints = listOf(
        "Mon" to 14200,
        "Tue" to 18900,
        "Wed" to 16400,
        "Thu" to 22800,
        "Fri" to 27400,
        "Sat" to 31600,
        "Sun" to 24500
    )
}
