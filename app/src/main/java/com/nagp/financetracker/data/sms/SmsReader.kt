package com.nagp.financetracker.data.sms

import android.content.Context
import android.net.Uri
import android.provider.Telephony
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

data class RawSms(
    val id: Long,
    val address: String,
    val body: String,
    val timestampMs: Long
)

@Singleton
class SmsReader @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val SMS_URI: Uri = Uri.parse("content://sms/inbox")

    private val PROJECTION = arrayOf(
        Telephony.Sms._ID,
        Telephony.Sms.ADDRESS,
        Telephony.Sms.BODY,
        Telephony.Sms.DATE
    )

    /**
     * Known Indian bank sender substrings. The SMS address field typically contains
     * alpha-numeric sender IDs like "AD-HDFCBK", "VK-ICICIB", "BP-SBIINB".
     * We match on the core identifier portion (after stripping 2-letter prefix).
     */
    private val BANKING_SENDER_IDENTIFIERS = setOf(
        "HDFC", "ICICI", "SBIINB", "AXIS", "KOTAK", "YESBNK",
        "INDUS", "IDFCBK", "PAYTMB", "BOI", "PNB", "CANBNK",
        "UNION", "BARODA", "BAJAJF", "TATACARD", "AMEX", "SCBNK",
        "CITIBK", "HSBCIN", "RBLBNK", "AUBANK", "DCBBNK",
        // Wallet senders
        "PAYTM", "PHONEPE", "AMAZON", "FREECHARGE",
    )

    /**
     * Reads banking SMS from the system inbox.
     *
     * @param sinceTimestampMs  Only return messages newer than this epoch millis.
     *                          Pass 0 to read all SMS (first sync).
     * @return list of raw SMS objects from banking senders, OTPs already excluded.
     */
    fun readBankingSms(sinceTimestampMs: Long = 0L): List<RawSms> {
        val selection = if (sinceTimestampMs > 0) "${Telephony.Sms.DATE} > ?" else null
        val selectionArgs = if (sinceTimestampMs > 0) arrayOf(sinceTimestampMs.toString()) else null

        val results = mutableListOf<RawSms>()

        val cursor = context.contentResolver.query(
            SMS_URI,
            PROJECTION,
            selection,
            selectionArgs,
            "${Telephony.Sms.DATE} DESC"
        ) ?: return emptyList()

        cursor.use {
            val idIdx = it.getColumnIndexOrThrow(Telephony.Sms._ID)
            val addressIdx = it.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
            val bodyIdx = it.getColumnIndexOrThrow(Telephony.Sms.BODY)
            val dateIdx = it.getColumnIndexOrThrow(Telephony.Sms.DATE)

            while (it.moveToNext()) {
                val address = it.getString(addressIdx) ?: continue
                val body = it.getString(bodyIdx) ?: continue

                // Gate 1: only banking senders
                if (!isBankingSender(address)) continue

                // Gate 2: discard OTPs immediately — body is not persisted after this check
                if (OtpFilter.shouldDiscard(address, body)) continue

                results.add(
                    RawSms(
                        id = it.getLong(idIdx),
                        address = address,
                        body = body,
                        timestampMs = it.getLong(dateIdx)
                    )
                )
            }
        }

        return results
    }

    private fun isBankingSender(address: String): Boolean {
        // Strip common 2-char prefix (AD-, VK-, BP-, TA-, etc.)
        val stripped = address.replace(Regex("""^[A-Z]{2}-"""), "").uppercase()
        return BANKING_SENDER_IDENTIFIERS.any { stripped.contains(it) }
    }
}
