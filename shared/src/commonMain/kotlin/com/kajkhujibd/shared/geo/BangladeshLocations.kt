package com.kajkhujibd.shared.geo

import kotlinx.serialization.Serializable

@Serializable
data class ThanaInfo(
    val slug: String,
    val nameEn: String,
    val nameBn: String
)

@Serializable
data class DistrictInfo(
    val slug: String,
    val nameEn: String,
    val nameBn: String,
    val divisionSlug: String,
    val thanas: List<ThanaInfo> = emptyList()
)

@Serializable
data class DivisionInfo(
    val slug: String,
    val nameEn: String,
    val nameBn: String
)

object BangladeshLocations {
    val divisions: List<DivisionInfo> = listOf(
        DivisionInfo("dhaka", "Dhaka", "ঢাকা"),
        DivisionInfo("chattogram", "Chattogram", "চট্টগ্রাম"),
        DivisionInfo("rajshahi", "Rajshahi", "রাজশাহী"),
        DivisionInfo("khulna", "Khulna", "খুলনা"),
        DivisionInfo("barishal", "Barishal", "বরিশাল"),
        DivisionInfo("sylhet", "Sylhet", "সিলেট"),
        DivisionInfo("rangpur", "Rangpur", "রংপুর"),
        DivisionInfo("mymensingh", "Mymensingh", "ময়মনসিংহ")
    )

    private val dhakaThanas = listOf(
        ThanaInfo("sutrapur", "Sutrapur", "সূত্রাপুর"),
        ThanaInfo("motijheel", "Motijheel", "মতিঝিল"),
        ThanaInfo("mirpur", "Mirpur", "মিরপুর"),
        ThanaInfo("uttara", "Uttara", "উত্তরা"),
        ThanaInfo("gulshan", "Gulshan", "গুলশান"),
        ThanaInfo("banani", "Banani", "বনানী"),
        ThanaInfo("dhanmondi", "Dhanmondi", "ধানমন্ডি"),
        ThanaInfo("mohammadpur", "Mohammadpur", "মোহাম্মদপুর"),
        ThanaInfo("badda", "Badda", "বাড্ডা"),
        ThanaInfo("tejgaon", "Tejgaon", "তেজগাঁও"),
        ThanaInfo("jatrabari", "Jatrabari", "যাত্রাবাড়ী"),
        ThanaInfo("rampura", "Rampura", "রামপুরা"),
        ThanaInfo("khilgaon", "Khilgaon", "খিলগাঁও"),
        ThanaInfo("paltan", "Paltan", "পল্টন"),
        ThanaInfo("shahbagh", "Shahbagh", "শাহবাগ"),
        ThanaInfo("lalbagh", "Lalbagh", "লালবাগ"),
        ThanaInfo("savar", "Savar", "সাভার"),
        ThanaInfo("keraniganj", "Keraniganj", "কেরানীগঞ্জ"),
        ThanaInfo("ashulia", "Ashulia", "আশুলিয়া")
    )

    private val gazipurThanas = listOf(
        ThanaInfo("gazipur-sadar", "Gazipur Sadar", "গাজীপুর সদর"),
        ThanaInfo("tongi", "Tongi", "টঙ্গী"),
        ThanaInfo("kaliakoir", "Kaliakoir", "কালিয়াকৈর"),
        ThanaInfo("sreepur", "Sreepur", "শ্রীপুর")
    )

    private val narayanganjThanas = listOf(
        ThanaInfo("narayanganj-sadar", "Narayanganj Sadar", "নারায়ণগঞ্জ সদর"),
        ThanaInfo("fatullah", "Fatullah", "ফতুল্লা"),
        ThanaInfo("siddhirganj", "Siddhirganj", "সিদ্ধিরগঞ্জ"),
        ThanaInfo("rupganj", "Rupganj", "রূপগঞ্জ")
    )

    private val chattogramThanas = listOf(
        ThanaInfo("agrabad", "Agrabad", "আগ্রাবাদ"),
        ThanaInfo("nasirabad", "Nasirabad", "নাসিরাবাদ"),
        ThanaInfo("panchlaish", "Panchlaish", "পাঁচলাইশ"),
        ThanaInfo("kotwali-ctg", "Kotwali", "কোতোয়ালী"),
        ThanaInfo("halishahar", "Halishahar", "হালিশহর"),
        ThanaInfo("patenga", "Patenga", "পতেঙ্গা")
    )

    private fun defaultDistrictThanas(slug: String, nameEn: String, nameBn: String): List<ThanaInfo> =
        listOf(
            ThanaInfo("$slug-sadar", "$nameEn Sadar", "$nameBn সদর"),
            ThanaInfo("$slug-town", "$nameEn Town", "$nameBn শহর")
        )

    // Complete 64 Districts of Bangladesh across all 8 Divisions
    val districts: List<DistrictInfo> = listOf(
        // Dhaka Division (13)
        DistrictInfo("dhaka", "Dhaka", "ঢাকা", "dhaka", dhakaThanas),
        DistrictInfo("gazipur", "Gazipur", "গাজীপুর", "dhaka", gazipurThanas),
        DistrictInfo("narayanganj", "Narayanganj", "নারায়ণগঞ্জ", "dhaka", narayanganjThanas),
        DistrictInfo("tangail", "Tangail", "টাঙ্গাইল", "dhaka", defaultDistrictThanas("tangail", "Tangail", "টাঙ্গাইল")),
        DistrictInfo("narsingdi", "Narsingdi", "নরসিংদী", "dhaka", defaultDistrictThanas("narsingdi", "Narsingdi", "নরসিংদী")),
        DistrictInfo("munshiganj", "Munshiganj", "মুন্সীগঞ্জ", "dhaka", defaultDistrictThanas("munshiganj", "Munshiganj", "মুন্সীগঞ্জ")),
        DistrictInfo("manikganj", "Manikganj", "মানিকগঞ্জ", "dhaka", defaultDistrictThanas("manikganj", "Manikganj", "মানিকগঞ্জ")),
        DistrictInfo("kishoreganj", "Kishoreganj", "কিশোরগঞ্জ", "dhaka", defaultDistrictThanas("kishoreganj", "Kishoreganj", "কিশোরগঞ্জ")),
        DistrictInfo("faridpur", "Faridpur", "ফরিদপুর", "dhaka", defaultDistrictThanas("faridpur", "Faridpur", "ফরিদপুর")),
        DistrictInfo("gopalganj", "Gopalganj", "গোপালগঞ্জ", "dhaka", defaultDistrictThanas("gopalganj", "Gopalganj", "গোপালগঞ্জ")),
        DistrictInfo("madaripur", "Madaripur", "মাদারীপুর", "dhaka", defaultDistrictThanas("madaripur", "Madaripur", "মাদারীপুর")),
        DistrictInfo("rajbari", "Rajbari", "রাজবাড়ী", "dhaka", defaultDistrictThanas("rajbari", "Rajbari", "রাজবাড়ী")),
        DistrictInfo("shariatpur", "Shariatpur", "শরীয়তপুর", "dhaka", defaultDistrictThanas("shariatpur", "Shariatpur", "শরীয়তপুর")),

        // Chattogram Division (11)
        DistrictInfo("chattogram", "Chattogram", "চট্টগ্রাম", "chattogram", chattogramThanas),
        DistrictInfo("coxs-bazar", "Cox's Bazar", "কক্সবাজার", "chattogram", defaultDistrictThanas("coxs-bazar", "Cox's Bazar", "কক্সবাজার")),
        DistrictInfo("cumilla", "Cumilla", "কুমিল্লা", "chattogram", defaultDistrictThanas("cumilla", "Cumilla", "কুমিল্লা")),
        DistrictInfo("noakhali", "Noakhali", "নোয়াখালী", "chattogram", defaultDistrictThanas("noakhali", "Noakhali", "নোয়াখালী")),
        DistrictInfo("feni", "Feni", "ফেনী", "chattogram", defaultDistrictThanas("feni", "Feni", "ফেনী")),
        DistrictInfo("brahmanbaria", "Brahmanbaria", "ব্রাহ্মণবাড়িয়া", "chattogram", defaultDistrictThanas("brahmanbaria", "Brahmanbaria", "ব্রাহ্মণবাড়িয়া")),
        DistrictInfo("chandpur", "Chandpur", "চাঁদপুর", "chattogram", defaultDistrictThanas("chandpur", "Chandpur", "চাঁদপুর")),
        DistrictInfo("lakshmipur", "Lakshmipur", "লক্ষ্মীপুর", "chattogram", defaultDistrictThanas("lakshmipur", "Lakshmipur", "লক্ষ্মীপুর")),
        DistrictInfo("rangamati", "Rangamati", "রাঙ্গামাটি", "chattogram", defaultDistrictThanas("rangamati", "Rangamati", "রাঙ্গামাটি")),
        DistrictInfo("bandarban", "Bandarban", "বান্দরবান", "chattogram", defaultDistrictThanas("bandarban", "Bandarban", "বান্দরবান")),
        DistrictInfo("khagrachhari", "Khagrachhari", "খাগড়াছড়ি", "chattogram", defaultDistrictThanas("khagrachhari", "Khagrachhari", "খাগড়াছড়ি")),

        // Rajshahi Division (8)
        DistrictInfo("rajshahi", "Rajshahi", "রাজশাহী", "rajshahi", defaultDistrictThanas("rajshahi", "Rajshahi", "রাজশাহী")),
        DistrictInfo("bogura", "Bogura", "বগুড়া", "rajshahi", defaultDistrictThanas("bogura", "Bogura", "বগুড়া")),
        DistrictInfo("pabna", "Pabna", "পাবনা", "rajshahi", defaultDistrictThanas("pabna", "Pabna", "পাবনা")),
        DistrictInfo("sirajganj", "Sirajganj", "সিরাজগঞ্জ", "rajshahi", defaultDistrictThanas("sirajganj", "Sirajganj", "সিরাজগঞ্জ")),
        DistrictInfo("naogaon", "Naogaon", "নওগাঁ", "rajshahi", defaultDistrictThanas("naogaon", "Naogaon", "নওগাঁ")),
        DistrictInfo("natore", "Natore", "নাটোর", "rajshahi", defaultDistrictThanas("natore", "Natore", "নাটোর")),
        DistrictInfo("chapainawabganj", "Chapainawabganj", "চাঁপাইনবাবগঞ্জ", "rajshahi", defaultDistrictThanas("chapainawabganj", "Chapainawabganj", "চাঁপাইনবাবগঞ্জ")),
        DistrictInfo("joypurhat", "Joypurhat", "জয়পুরহাট", "rajshahi", defaultDistrictThanas("joypurhat", "Joypurhat", "জয়পুরহাট")),

        // Khulna Division (10)
        DistrictInfo("khulna", "Khulna", "খুলনা", "khulna", defaultDistrictThanas("khulna", "Khulna", "খুলনা")),
        DistrictInfo("jashore", "Jashore", "যশোর", "khulna", defaultDistrictThanas("jashore", "Jashore", "যশোর")),
        DistrictInfo("kushtia", "Kushtia", "কুষ্টিয়া", "khulna", defaultDistrictThanas("kushtia", "Kushtia", "কুষ্টিয়া")),
        DistrictInfo("satkhira", "Satkhira", "সাতক্ষীরা", "khulna", defaultDistrictThanas("satkhira", "Satkhira", "সাতক্ষীরা")),
        DistrictInfo("bagerhat", "Bagerhat", "বাগেরহাট", "khulna", defaultDistrictThanas("bagerhat", "Bagerhat", "বাগেরহাট")),
        DistrictInfo("jhenaidah", "Jhenaidah", "ঝিনাইদহ", "khulna", defaultDistrictThanas("jhenaidah", "Jhenaidah", "ঝিনাইদহ")),
        DistrictInfo("magura", "Magura", "মাগুরা", "khulna", defaultDistrictThanas("magura", "Magura", "মাগুরা")),
        DistrictInfo("meherpur", "Meherpur", "মেহেরপুর", "khulna", defaultDistrictThanas("meherpur", "Meherpur", "মেহেরপুর")),
        DistrictInfo("chuadanga", "Chuadanga", "চুয়াডাঙ্গা", "khulna", defaultDistrictThanas("chuadanga", "Chuadanga", "চুয়াডাঙ্গা")),
        DistrictInfo("narail", "Narail", "নড়াইল", "khulna", defaultDistrictThanas("narail", "Narail", "নড়াইল")),

        // Barishal Division (6)
        DistrictInfo("barishal", "Barishal", "বরিশাল", "barishal", defaultDistrictThanas("barishal", "Barishal", "বরিশাল")),
        DistrictInfo("patuakhali", "Patuakhali", "পটুয়াখালী", "barishal", defaultDistrictThanas("patuakhali", "Patuakhali", "পটুয়াখালী")),
        DistrictInfo("bhola", "Bhola", "ভোলা", "barishal", defaultDistrictThanas("bhola", "Bhola", "ভোলা")),
        DistrictInfo("pirojpur", "Pirojpur", "পিরোজপুর", "barishal", defaultDistrictThanas("pirojpur", "Pirojpur", "পিরোজপুর")),
        DistrictInfo("jhalokati", "Jhalokati", "ঝালকাঠি", "barishal", defaultDistrictThanas("jhalokati", "Jhalokati", "ঝালকাঠি")),
        DistrictInfo("barguna", "Barguna", "বরগুনা", "barishal", defaultDistrictThanas("barguna", "Barguna", "বরগুনা")),

        // Sylhet Division (4)
        DistrictInfo("sylhet", "Sylhet", "সিলেট", "sylhet", defaultDistrictThanas("sylhet", "Sylhet", "সিলেট")),
        DistrictInfo("moulvibazar", "Moulvibazar", "মৌলভীবাজার", "sylhet", defaultDistrictThanas("moulvibazar", "Moulvibazar", "মৌলভীবাজার")),
        DistrictInfo("habiganj", "Habiganj", "হবিগঞ্জ", "sylhet", defaultDistrictThanas("habiganj", "Habiganj", "হবিগঞ্জ")),
        DistrictInfo("sunamganj", "Sunamganj", "সুনামগঞ্জ", "sylhet", defaultDistrictThanas("sunamganj", "Sunamganj", "সুনামগঞ্জ")),

        // Rangpur Division (8)
        DistrictInfo("rangpur", "Rangpur", "রংপুর", "rangpur", defaultDistrictThanas("rangpur", "Rangpur", "রংপুর")),
        DistrictInfo("dinajpur", "Dinajpur", "দিনাজপুর", "rangpur", defaultDistrictThanas("dinajpur", "Dinajpur", "দিনাজপুর")),
        DistrictInfo("kurigram", "Kurigram", "কুড়িগ্রাম", "rangpur", defaultDistrictThanas("kurigram", "Kurigram", "কুড়িগ্রাম")),
        DistrictInfo("gaibandha", "Gaibandha", "গাইবান্ধা", "rangpur", defaultDistrictThanas("gaibandha", "Gaibandha", "গাইবান্ধা")),
        DistrictInfo("nilphamari", "Nilphamari", "নীলফামারী", "rangpur", defaultDistrictThanas("nilphamari", "Nilphamari", "নীলফামারী")),
        DistrictInfo("lalmonirhat", "Lalmonirhat", "লালমনিরহাট", "rangpur", defaultDistrictThanas("lalmonirhat", "Lalmonirhat", "লালমনিরহাট")),
        DistrictInfo("thakurgaon", "Thakurgaon", "ঠাকুরগাঁও", "rangpur", defaultDistrictThanas("thakurgaon", "Thakurgaon", "ঠাকুরগাঁও")),
        DistrictInfo("panchagarh", "Panchagarh", "পঞ্চগড়", "rangpur", defaultDistrictThanas("panchagarh", "Panchagarh", "পঞ্চগড়")),

        // Mymensingh Division (4)
        DistrictInfo("mymensingh", "Mymensingh", "ময়মনসিংহ", "mymensingh", defaultDistrictThanas("mymensingh", "Mymensingh", "ময়মনসিংহ")),
        DistrictInfo("jamalpur", "Jamalpur", "জামালপুর", "mymensingh", defaultDistrictThanas("jamalpur", "Jamalpur", "জামালপুর")),
        DistrictInfo("netrokona", "Netrokona", "নেত্রকোণা", "mymensingh", defaultDistrictThanas("netrokona", "Netrokona", "নেত্রকোণা")),
        DistrictInfo("sherpur", "Sherpur", "শেরপুর", "mymensingh", defaultDistrictThanas("sherpur", "Sherpur", "শেরপুর"))
    )

    fun districtsForDivision(divisionSlug: String): List<DistrictInfo> =
        districts.filter { it.divisionSlug.equals(divisionSlug, ignoreCase = true) }

    fun thanasForDistrict(districtSlug: String): List<ThanaInfo> =
        districts.firstOrNull { it.slug.equals(districtSlug, ignoreCase = true) }?.thanas ?: emptyList()

    fun findDistrict(nameOrSlug: String): DistrictInfo? =
        districts.firstOrNull {
            it.slug.equals(nameOrSlug, ignoreCase = true) ||
                it.nameEn.equals(nameOrSlug, ignoreCase = true) ||
                it.nameBn == nameOrSlug
        }
}
