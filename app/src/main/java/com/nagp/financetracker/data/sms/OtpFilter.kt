package com.nagp.financetracker.data.sms

/**
 * Detects OTP / authentication messages and discards them completely.
 *
 * Security guarantee: if [isOtpMessage] returns true, the message body is
 * immediately dropped by the caller and is NEVER stored in the database.
 * The filter is intentionally over-inclusive (false positives are safe).
 */
object OtpFilter {

    private val OTP_PATTERNS: List<Regex> = listOf(
        // Explicit OTP keyword
        Regex("""(?i)\bOTP\b"""),
        Regex("""(?i)one[\s-]?time[\s-]?pass(?:word|code)?"""),
        Regex("""(?i)\bpasscode\b"""),

        // Verification / authentication language
        Regex("""(?i)verif(?:y|ication)[\s-]?(?:code|pin|number)"""),
        Regex("""(?i)authentication[\s-]?code"""),
        Regex("""(?i)security[\s-]?code"""),
        Regex("""(?i)login[\s-]?(?:code|pin|otp)"""),
        Regex("""(?i)access[\s-]?code"""),
        Regex("""(?i)confirmation[\s-]?code"""),
        Regex("""(?i)transaction[\s-]?pin\b"""),
        Regex("""(?i)\b(?:TPIN|MPIN|IPIN)\b"""),

        // "Do not share" warnings typical of OTP messages
        Regex("""(?i)do\s+not\s+share\b"""),
        Regex("""(?i)never\s+share\b"""),
        Regex("""(?i)not\s+share\s+(?:this|your)"""),

        // Pattern: digit-block used as code / pin / password
        Regex("""(?i)\b\d{4,8}\b\s+is\s+(?:your|the)\s+(?:otp|code|pin|password|passcode)"""),
        Regex("""(?i)(?:use|enter|submit|provide)\s+\b\d{4,8}\b\s+(?:as|for|to|at)"""),
        Regex("""(?i)your\s+(?:otp|code|pin)\s+(?:is|:)\s*\b\d{4,8}\b"""),

        // Common Indian bank OTP sender suffixes (e.g. VM-HDFCBK, BP-ICICIB)
        // Handled at sender level by isBankingOtpSender()
    )

    /**
     * Returns true if the message body looks like an OTP / auth message.
     * Call this before any parsing. If true → discard the entire message.
     */
    fun isOtpMessage(body: String): Boolean =
        OTP_PATTERNS.any { it.containsMatchIn(body) }

    /**
     * Some bank senders use distinct alpha-codes for OTP vs transactional SMS.
     * This is an additional signal, not the sole filter.
     */
    fun isOtpSender(address: String): Boolean {
        val upper = address.uppercase()
        // Common patterns: VM-HDFCBK, BP-SBIINB (VM = verification message)
        return upper.startsWith("VM-") || upper.startsWith("VM ")
    }

    fun shouldDiscard(address: String, body: String): Boolean =
        isOtpSender(address) || isOtpMessage(body)
}
