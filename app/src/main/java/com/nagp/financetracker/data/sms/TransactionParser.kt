package com.nagp.financetracker.data.sms

/**
 * Parses an Indian banking SMS body to extract structured transaction data.
 *
 * Only the extracted fields (amount, merchant, last4, flag) are retained.
 * The raw SMS body is never stored anywhere after parsing.
 */
object TransactionParser {

    data class ParsedTransaction(
        val amount: Double,
        val isDebit: Boolean,
        val merchant: String,
        val last4Digits: String
    )

    // ── Debit/Credit detection ───────────────────────────────────────────────

    private val DEBIT_PATTERNS = listOf(
        Regex("""(?i)\bdebited\b"""),
        Regex("""(?i)\bdebit\b"""),
        Regex("""(?i)\bpaid\b"""),
        Regex("""(?i)\bwithdrawn\b"""),
        Regex("""(?i)\bspent\b"""),
        Regex("""(?i)\bpurchase\b"""),
        Regex("""(?i)\bcharged\b"""),
        Regex("""(?i)\bsent\b"""),
        Regex("""(?i)payment\s+(?:of|for|done|made|successful)"""),
    )

    private val CREDIT_PATTERNS = listOf(
        Regex("""(?i)\bcredited\b"""),
        Regex("""(?i)\bcredit\b"""),
        Regex("""(?i)\breceived\b"""),
        Regex("""(?i)\bdeposited\b"""),
        Regex("""(?i)\brefund\b"""),
        Regex("""(?i)\breversed\b"""),
        Regex("""(?i)money\s+added"""),
        Regex("""(?i)amount\s+(?:added|received)"""),
    )

    // ── Amount extraction ────────────────────────────────────────────────────

    // Ordered: most-specific first to avoid partial matches on balance lines
    private val AMOUNT_PATTERNS = listOf(
        // "INR 1,23,456.78" or "INR1234.56"
        Regex("""(?:INR|Rs\.?)\s*([\d,]+(?:\.\d{1,2})?)""", RegexOption.IGNORE_CASE),
        // "Rs 1234" at start of sentence
        Regex("""^Rs\.?\s*([\d,]+(?:\.\d{1,2})?)""", RegexOption.IGNORE_CASE),
        // Amount before INR: "500.00 INR"
        Regex("""([\d,]+(?:\.\d{1,2})?)\s*(?:INR|Rs\.?)""", RegexOption.IGNORE_CASE),
    )

    // ── Account last-4 extraction ────────────────────────────────────────────

    private val ACCOUNT_PATTERNS = listOf(
        // "A/c **XXXX1234", "Acct XX1234", "account ending 1234"
        Regex("""(?:A/c|Acct?\.?|account)\s*(?:[Xx*]+)?(\d{4})""", RegexOption.IGNORE_CASE),
        // "card no. ending 1234" / "card XX1234"
        Regex("""card\s*(?:no\.?\s*)?(?:ending\s*)?(?:[Xx*]+)?(\d{4})""", RegexOption.IGNORE_CASE),
        // UPI ref or wallet ending XXXX
        Regex("""(?:wallet|VPA)\s*(?:[Xx*]+)?(\d{4})""", RegexOption.IGNORE_CASE),
        // Generic "XXXX1234" pattern
        Regex("""[Xx*]{2,}(\d{4})\b"""),
    )

    // ── Merchant extraction ──────────────────────────────────────────────────

    private val MERCHANT_PATTERNS = listOf(
        // "at MERCHANT NAME" / "to MERCHANT NAME"
        Regex("""(?:at|to)\s+([A-Za-z0-9][A-Za-z0-9 &._\-]{1,35})(?:\.|,|${'$'}|\bon\b)""", RegexOption.IGNORE_CASE),
        // "Merchant: NAME"
        Regex("""[Mm]erchant\s*[:\-]\s*([A-Za-z0-9][A-Za-z0-9 &._\-]{1,35})"""),
        // "Info: UPI/name@bank"
        Regex("""[Ii]nfo\s*[:\-]\s*(?:UPI/)?([A-Za-z0-9][A-Za-z0-9._@\-]{1,35})"""),
        // "trf to NAME" / "transfer to NAME"
        Regex("""(?:trf|transfer)\s+to\s+([A-Za-z0-9][A-Za-z0-9 &._\-]{1,35})""", RegexOption.IGNORE_CASE),
        // UPI handle: name@upi
        Regex("""([A-Za-z0-9._\-]{3,20}@[A-Za-z0-9]{3,15})"""),
    )

    // ── Balance extraction (used for context, not stored) ───────────────────

    private val BALANCE_PATTERN =
        Regex("""(?:Avbl?\.?\s*Bal\.?|Available\s+Bal(?:ance)?|balance\s+is)\s*[:\-]?\s*(?:INR|Rs\.?)?\s*([\d,]+(?:\.\d{1,2})?)""", RegexOption.IGNORE_CASE)

    // ── Public API ───────────────────────────────────────────────────────────

    /**
     * Returns null if the message is not a recognisable banking transaction.
     * The raw [body] is NOT stored anywhere; only the extracted fields are returned.
     */
    fun parse(body: String, sender: String): ParsedTransaction? {
        val isDebit = DEBIT_PATTERNS.any { it.containsMatchIn(body) }
        val isCredit = CREDIT_PATTERNS.any { it.containsMatchIn(body) }

        if (!isDebit && !isCredit) return null
        // If both flags triggered (e.g. "refund credited after debit"), treat as credit
        val transactionIsDebit = isDebit && !isCredit

        val amount = extractAmount(body) ?: return null
        // Reject suspiciously small values that are probably balance cents, not transactions
        if (amount < 1.0) return null

        val last4 = extractLast4(body) ?: "????"
        val merchant = extractMerchant(body) ?: cleanSender(sender)

        return ParsedTransaction(
            amount = amount,
            isDebit = transactionIsDebit,
            merchant = merchant.trim().take(60),
            last4Digits = last4
        )
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private fun extractAmount(body: String): Double? {
        // Try to avoid matching the available balance line
        val bodyWithoutBalance = BALANCE_PATTERN.replace(body, " ")

        for (pattern in AMOUNT_PATTERNS) {
            val match = pattern.find(bodyWithoutBalance) ?: continue
            val raw = match.groupValues[1].replace(",", "")
            val value = raw.toDoubleOrNull() ?: continue
            if (value > 0) return value
        }
        // Fallback: try with the balance still present, take the first match
        for (pattern in AMOUNT_PATTERNS) {
            val match = pattern.find(body) ?: continue
            val raw = match.groupValues[1].replace(",", "")
            val value = raw.toDoubleOrNull() ?: continue
            if (value > 0) return value
        }
        return null
    }

    private fun extractLast4(body: String): String? {
        for (pattern in ACCOUNT_PATTERNS) {
            val match = pattern.find(body) ?: continue
            val digits = match.groupValues[1]
            if (digits.length == 4) return digits
        }
        return null
    }

    private fun extractMerchant(body: String): String? {
        for (pattern in MERCHANT_PATTERNS) {
            val match = pattern.find(body) ?: continue
            val candidate = match.groupValues[1].trim()
            if (candidate.length >= 2) return candidate
        }
        return null
    }

    /**
     * Strips common alpha-sender prefixes (e.g. "AD-HDFCBK" → "HDFC Bank").
     */
    private fun cleanSender(sender: String): String {
        val stripped = sender.replace(Regex("""^[A-Z]{2}-"""), "").uppercase()
        return SENDER_DISPLAY_NAMES[stripped] ?: stripped
    }

    private val SENDER_DISPLAY_NAMES = mapOf(
        "HDFCBK" to "HDFC Bank",
        "ICICIB" to "ICICI Bank",
        "SBIINB" to "SBI",
        "AXISBK" to "Axis Bank",
        "KOTAKB" to "Kotak Bank",
        "YESBNK" to "Yes Bank",
        "INDUSB" to "IndusInd Bank",
        "IDFCBK" to "IDFC First Bank",
        "PAYTMB" to "Paytm Bank",
        "BOIIND" to "Bank of India",
        "PNBSMS" to "Punjab National Bank",
        "CANBNK" to "Canara Bank",
        "UNIONB" to "Union Bank",
        "BARODM" to "Bank of Baroda",
        "BAJAJF" to "Bajaj Finance",
    )
}
