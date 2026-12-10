package com.v2ray.ang.ui.vanadium

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.v2ray.ang.R
import java.util.Locale

data class CountryBadgeInfo(
    val code: String,
    val colorArgb: Long,
)

private val badgePaletteArgb = longArrayOf(
    0xFF2563EBL,
    0xFF0D9488L,
    0xFFD97706L,
    0xFF7C3AEDL,
    0xFF0284C7L,
    0xFFE11D48L,
    0xFF059669L,
    0xFFEA580CL,
)

private val nonCountryUpperTokens = setOf(
    "VIP", "TCP", "UDP", "TLS", "WS", "CDN", "PRO", "MAX", "LOW", "NEW", "OLD",
    "VPN", "DNS", "IP", "V4", "V6", "BGP", "NAT", "SSH", "GO", "NO", "IN", "AT",
    "IT", "IS", "OR", "TO", "BY", "ON", "UP", "OK", "TV", "AI", "IO", "CC", "ME",
    "CO", "AC", "DC", "VM", "HY", "WG", "SS", "NF", "GPT", "CDN", "ANY", "ALL",
)

private val iso3ToIso2 = mapOf(
    "USA" to "US", "GBR" to "GB", "DEU" to "DE", "GER" to "DE", "JPN" to "JP",
    "SGP" to "SG", "NLD" to "NL", "FRA" to "FR", "CAN" to "CA", "HKG" to "HK",
    "TWN" to "TW", "KOR" to "KR", "FIN" to "FI", "SWE" to "SE", "CHE" to "CH",
    "TUR" to "TR", "ARE" to "AE", "UAE" to "AE", "AUS" to "AU", "IND" to "IN",
    "BRA" to "BR", "RUS" to "RU", "POL" to "PL", "AUT" to "AT", "ITA" to "IT",
    "ESP" to "ES", "NOR" to "NO", "IRL" to "IE", "ROU" to "RO", "UKR" to "UA",
    "KAZ" to "KZ", "MYS" to "MY", "THA" to "TH", "VNM" to "VN", "IDN" to "ID",
    "PHL" to "PH", "ISR" to "IL", "ZAF" to "ZA", "LVA" to "LV", "EST" to "EE",
    "MDA" to "MD", "ARG" to "AR", "CHL" to "CL", "MEX" to "MX", "DNK" to "DK",
    "BEL" to "BE", "CZE" to "CZ", "PRT" to "PT", "HUN" to "HU", "GRC" to "GR",
)

private val keywordToIso2 = listOf(
    "united states" to "US",
    "america" to "US",
    "new york" to "US",
    "los angeles" to "US",
    "san jose" to "US",
    "seattle" to "US",
    "chicago" to "US",
    "dallas" to "US",
    "miami" to "US",
    "ashburn" to "US",
    "silicon valley" to "US",
    "united kingdom" to "GB",
    "britain" to "GB",
    "england" to "GB",
    "london" to "GB",
    "manchester" to "GB",
    "germany" to "DE",
    "deutschland" to "DE",
    "frankfurt" to "DE",
    "berlin" to "DE",
    "munich" to "DE",
    "falkenstein" to "DE",
    "nuremberg" to "DE",
    "japan" to "JP",
    "tokyo" to "JP",
    "osaka" to "JP",
    "singapore" to "SG",
    "netherlands" to "NL",
    "holland" to "NL",
    "amsterdam" to "NL",
    "rotterdam" to "NL",
    "france" to "FR",
    "paris" to "FR",
    "marseille" to "FR",
    "canada" to "CA",
    "toronto" to "CA",
    "montreal" to "CA",
    "vancouver" to "CA",
    "hong kong" to "HK",
    "hongkong" to "HK",
    "taiwan" to "TW",
    "taipei" to "TW",
    "korea" to "KR",
    "seoul" to "KR",
    "finland" to "FI",
    "helsinki" to "FI",
    "sweden" to "SE",
    "stockholm" to "SE",
    "switzerland" to "CH",
    "zurich" to "CH",
    "geneva" to "CH",
    "turkey" to "TR",
    "turkiye" to "TR",
    "istanbul" to "TR",
    "dubai" to "AE",
    "emirates" to "AE",
    "australia" to "AU",
    "sydney" to "AU",
    "melbourne" to "AU",
    "india" to "IN",
    "mumbai" to "IN",
    "bangalore" to "IN",
    "delhi" to "IN",
    "brazil" to "BR",
    "sao paulo" to "BR",
    "russia" to "RU",
    "moscow" to "RU",
    "petersburg" to "RU",
    "poland" to "PL",
    "warsaw" to "PL",
    "austria" to "AT",
    "vienna" to "AT",
    "italy" to "IT",
    "milan" to "IT",
    "rome" to "IT",
    "spain" to "ES",
    "madrid" to "ES",
    "norway" to "NO",
    "oslo" to "NO",
    "ireland" to "IE",
    "dublin" to "IE",
    "romania" to "RO",
    "bucharest" to "RO",
    "ukraine" to "UA",
    "kyiv" to "UA",
    "kazakhstan" to "KZ",
    "almaty" to "KZ",
    "malaysia" to "MY",
    "kuala lumpur" to "MY",
    "thailand" to "TH",
    "bangkok" to "TH",
    "vietnam" to "VN",
    "hanoi" to "VN",
    "ho chi minh" to "VN",
    "indonesia" to "ID",
    "jakarta" to "ID",
    "philippines" to "PH",
    "manila" to "PH",
    "israel" to "IL",
    "tel aviv" to "IL",
    "south africa" to "ZA",
    "johannesburg" to "ZA",
    "latvia" to "LV",
    "riga" to "LV",
    "estonia" to "EE",
    "tallinn" to "EE",
    "moldova" to "MD",
    "argentina" to "AR",
    "mexico" to "MX",
    "denmark" to "DK",
    "copenhagen" to "DK",
    "belgium" to "BE",
    "brussels" to "BE",
    "czech" to "CZ",
    "prague" to "CZ",
    "portugal" to "PT",
    "lisbon" to "PT",
    "hungary" to "HU",
    "budapest" to "HU",
    "greece" to "GR",
    "athens" to "GR",
)

private val validCcTlds = setOf(
    "us", "uk", "de", "jp", "sg", "nl", "fr", "ca", "hk", "tw", "kr",
    "fi", "se", "ch", "tr", "ae", "au", "in", "br", "ru", "pl", "at",
    "it", "es", "no", "ie", "ro", "ua", "kz", "my", "th", "vn", "id",
    "ph", "il", "za", "lv", "ee", "md", "ar", "cl", "mx", "dk", "be",
    "cz", "pt", "hu", "gr", "nz", "bg", "lt", "sk", "si", "hr", "rs",
)

private val bracketedUpperRegex = Regex("(?:\\[|\\()([A-Z]{2,3})(?:\\]|\\))")
private val separatedUpperRegex = Regex("(?:^|[\\s|\\-_/•·])([A-Z]{2,3})(?:$|[\\s|\\-_/.0-9])")

fun extractCountryBadge(remarks: String?, address: String?): CountryBadgeInfo? {
    val code = extractIsoCodeFromRemarks(remarks) ?: extractIsoCodeFromAddress(address) ?: return null
    val normalized = if (code == "UK") "GB" else code
    return CountryBadgeInfo(
        code = normalized,
        colorArgb = badgeColorArgb(normalized),
    )
}

private fun extractIsoCodeFromRemarks(remarks: String?): String? {
    if (remarks.isNullOrBlank()) return null

    extractFlagCodeFromEmoji(remarks)?.let { return it }

    val lower = remarks.lowercase(Locale.ROOT)
    for ((keyword, iso2) in keywordToIso2) {
        if (containsWordOrPhrase(lower, keyword)) {
            return iso2
        }
    }

    bracketedUpperRegex.find(remarks)?.groupValues?.getOrNull(1)?.let { token ->
        resolveUpperToken(token)?.let { return it }
    }

    for (match in separatedUpperRegex.findAll(remarks)) {
        val token = match.groupValues.getOrNull(1) ?: continue
        resolveUpperToken(token)?.let { return it }
    }

    return null
}

private fun extractFlagCodeFromEmoji(text: String): String? {
    var i = 0
    var firstLetter: Char? = null
    while (i < text.length) {
        val cp = text.codePointAt(i)
        val count = Character.charCount(cp)
        if (cp in 0x1F1E6..0x1F1FF) {
            val ch = ('A'.code + (cp - 0x1F1E6)).toChar()
            if (firstLetter != null) {
                return "$firstLetter$ch"
            }
            firstLetter = ch
        } else {
            firstLetter = null
        }
        i += count
    }
    return null
}

private fun resolveUpperToken(token: String): String? {
    if (token.length == 3) {
        return iso3ToIso2[token]
    }
    if (token.length == 2 && token !in nonCountryUpperTokens) {
        if (token == "UK") return "GB"
        return token
    }
    return null
}

private fun containsWordOrPhrase(haystack: String, needle: String): Boolean {
    val idx = haystack.indexOf(needle)
    if (idx < 0) return false
    val beforeOk = idx == 0 || !haystack[idx - 1].isLetter()
    val endIdx = idx + needle.length
    val afterOk = endIdx >= haystack.length || !haystack[endIdx].isLetter()
    return beforeOk && afterOk
}

private fun extractIsoCodeFromAddress(address: String?): String? {
    if (address.isNullOrBlank()) return null
    val trimmed = address.trim()
        .removePrefix("[")
        .substringBefore("]")
        .substringBefore(":")
        .lowercase(Locale.ROOT)
    val tld = trimmed.substringAfterLast('.', missingDelimiterValue = "")
    if (tld !in validCcTlds) return null
    return if (tld == "uk") "GB" else tld.uppercase(Locale.ROOT)
}

fun badgeColorArgb(code: String): Long {
    val hash = (code.getOrElse(0) { 'A' }.code * 31 + code.getOrElse(1) { 'A' }.code) and 0x7FFFFFFF
    return badgePaletteArgb[hash % badgePaletteArgb.size]
}

@Composable
fun CountryBadge(
    code: String?,
    colorArgb: Long,
    modifier: Modifier = Modifier,
    large: Boolean = false,
) {
    val colors = LocalVanadiumColors.current
    val width = if (large) 42.dp else 32.dp
    val height = if (large) 28.dp else 22.dp
    val radius = if (large) 8.dp else 6.dp
    val shape = RoundedCornerShape(radius)

    if (!code.isNullOrBlank()) {
        val tint = if (colorArgb != 0L) Color(colorArgb) else colors.accent
        Box(
            modifier = modifier
                .size(width = width, height = height)
                .clip(shape)
                .background(tint.copy(alpha = if (colors.isDark) 0.22f else 0.14f))
                .border(1.dp, tint.copy(alpha = if (colors.isDark) 0.42f else 0.28f), shape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = code,
                fontFamily = GeistMonoFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = if (large) 13.sp else 11.sp,
                color = if (colors.isDark) colors.fg else tint,
                maxLines = 1,
            )
        }
    } else {
        Box(
            modifier = modifier
                .size(width = width, height = height)
                .clip(shape)
                .background(colors.surfaceMuted)
                .border(1.dp, colors.borderSubtle, shape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_lucide_globe),
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(if (large) 16.dp else 13.dp),
            )
        }
    }
}
