package com.nagp.financetracker.domain.model

data class Category(
    val id: Long = 0,
    val name: String,
    val keywords: List<String>,
    val colorHex: String,
    val iconName: String,
    val isDefault: Boolean = false
)

object DefaultCategories {
    val all = listOf(
        Category(
            name = "Food & Dining",
            keywords = listOf(
                "swiggy", "zomato", "dominos", "pizza", "mcdonalds", "mcdonald",
                "burger", "kfc", "subway", "cafe", "restaurant", "hotel", "dhaba",
                "biryani", "food", "eat", "dine", "barbeque", "bbnation", "haldiram"
            ),
            colorHex = "#FF7043",
            iconName = "restaurant",
            isDefault = true
        ),
        Category(
            name = "Shopping",
            keywords = listOf(
                "amazon", "flipkart", "myntra", "ajio", "nykaa", "meesho", "snapdeal",
                "shopsy", "bigbasket", "grofers", "blinkit", "instamart", "dmart",
                "reliance", "tatacliq", "croma", "vijaysales", "shopping", "mart", "bazaar"
            ),
            colorHex = "#42A5F5",
            iconName = "shopping_bag",
            isDefault = true
        ),
        Category(
            name = "Fuel",
            keywords = listOf(
                "iocl", "bpcl", "hpcl", "petrol", "diesel", "fuel", "gas station",
                "indian oil", "bharat petroleum", "hindustan petroleum", "shell",
                "essar", "reliance petroleum", "cng", "lpg"
            ),
            colorHex = "#FFA726",
            iconName = "local_gas_station",
            isDefault = true
        ),
        Category(
            name = "Utilities",
            keywords = listOf(
                "electricity", "bescom", "tata power", "adani electricity", "bses",
                "msedcl", "water", "gas", "broadband", "wifi", "internet", "jio",
                "airtel", "vodafone", "vi", "bsnl", "postpaid", "prepaid", "recharge",
                "dth", "tatasky", "dish tv", "sun direct", "d2h"
            ),
            colorHex = "#AB47BC",
            iconName = "bolt",
            isDefault = true
        ),
        Category(
            name = "Travel",
            keywords = listOf(
                "ola", "uber", "rapido", "metro", "railway", "irctc", "train", "bus",
                "makemytrip", "goibibo", "cleartrip", "yatra", "ixigo", "indigo",
                "spicejet", "airindia", "vistara", "akasa", "flight", "taxi", "cab",
                "auto", "rickshaw", "bmtc", "ksrtc", "msrtc"
            ),
            colorHex = "#26C6DA",
            iconName = "directions_car",
            isDefault = true
        ),
        Category(
            name = "Health",
            keywords = listOf(
                "pharmacy", "medical", "hospital", "clinic", "doctor", "apollo",
                "1mg", "pharmeasy", "netmeds", "practo", "medicover", "health",
                "diagnostic", "lab", "pathology", "chemist", "medicine"
            ),
            colorHex = "#66BB6A",
            iconName = "local_hospital",
            isDefault = true
        ),
        Category(
            name = "Entertainment",
            keywords = listOf(
                "netflix", "hotstar", "amazon prime", "prime video", "disney",
                "spotify", "youtube", "zee5", "sonyliv", "voot", "mxplayer",
                "bookmyshow", "pvr", "inox", "cinepolis", "movie", "cinema", "game"
            ),
            colorHex = "#EC407A",
            iconName = "movie",
            isDefault = true
        ),
        Category(
            name = "Salary",
            keywords = listOf("salary", "sal credit", "payroll", "neft cr", "wage"),
            colorHex = "#26A69A",
            iconName = "account_balance_wallet",
            isDefault = true
        ),
        Category(
            name = "Transfers",
            keywords = listOf(
                "upi", "neft", "rtgs", "imps", "transfer", "sent to", "paid to",
                "received from", "phonepay", "gpay", "google pay", "paytm", "bhim"
            ),
            colorHex = "#78909C",
            iconName = "swap_horiz",
            isDefault = true
        ),
        Category(
            name = "Others",
            keywords = emptyList(),
            colorHex = "#8D6E63",
            iconName = "category",
            isDefault = true
        )
    )
}
