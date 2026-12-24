package com.example

import android.graphics.Color
import org.json.JSONArray
import org.json.JSONObject

data class WidgetDebitItem(
    val cardName: String,
    val dateLabel: String,
    val amount: Long
)

data class FinbooWidgetSnapshot(
    val hasData: Boolean = false,
    val year: Int = 0,
    val month: Int = 0,
    val income: Long = 0,
    val expense: Long = 0,
    val netBalance: Long = 0,
    val budgetLimit: Long = 0,
    val debitTotal: Long = 0,
    val nextDebitDate: String = "",
    val bankTotalBalance: Long? = null,
    val bankStatus: String = "none", // "ok" | "short" | "unset" | "none"
    val debitItems: List<WidgetDebitItem> = emptyList(),
    val updatedAtLabel: String = "",
    val appTheme: String = "mono",   // "mono" | "nothing" | "paytent"
    val isDark: Boolean = false
) {
    fun toJsonString(): String {
        val itemsArr = JSONArray()
        for (item in debitItems) {
            itemsArr.put(
                JSONObject()
                    .put("cardName", item.cardName)
                    .put("dateLabel", item.dateLabel)
                    .put("amount", item.amount)
            )
        }
        return JSONObject()
            .put("hasData", hasData)
            .put("year", year)
            .put("month", month)
            .put("income", income)
            .put("expense", expense)
            .put("netBalance", netBalance)
            .put("budgetLimit", budgetLimit)
            .put("debitTotal", debitTotal)
            .put("nextDebitDate", nextDebitDate)
            .put("bankTotalBalance", bankTotalBalance ?: JSONObject.NULL)
            .put("bankStatus", bankStatus)
            .put("debitItems", itemsArr)
            .put("updatedAtLabel", updatedAtLabel)
            .put("appTheme", appTheme)
            .put("isDark", isDark)
            .toString()
    }

    companion object {
        fun fromJsonString(raw: String?): FinbooWidgetSnapshot? {
            if (raw.isNullOrBlank()) return null
            return try {
                val obj = JSONObject(raw)
                val itemsList = mutableListOf<WidgetDebitItem>()
                val arr = obj.optJSONArray("debitItems")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val item = arr.optJSONObject(i) ?: continue
                        val name = item.optString("cardName").trim()
                        if (name.isNotEmpty()) {
                            itemsList.add(
                                WidgetDebitItem(
                                    cardName = name,
                                    dateLabel = item.optString("dateLabel").trim(),
                                    amount = item.optLong("amount", 0L)
                                )
                            )
                        }
                    }
                }
                val bankBal: Long? = if (obj.has("bankTotalBalance") && !obj.isNull("bankTotalBalance")) {
                    obj.optLong("bankTotalBalance")
                } else {
                    null
                }
                FinbooWidgetSnapshot(
                    hasData = obj.optBoolean("hasData", false),
                    year = obj.optInt("year", 0),
                    month = obj.optInt("month", 0),
                    income = obj.optLong("income", 0L),
                    expense = obj.optLong("expense", 0L),
                    netBalance = obj.optLong("netBalance", 0L),
                    budgetLimit = obj.optLong("budgetLimit", 0L),
                    debitTotal = obj.optLong("debitTotal", 0L),
                    nextDebitDate = obj.optString("nextDebitDate", ""),
                    bankTotalBalance = bankBal,
                    bankStatus = obj.optString("bankStatus", "none"),
                    debitItems = itemsList,
                    updatedAtLabel = obj.optString("updatedAtLabel", ""),
                    appTheme = obj.optString("appTheme", "mono"),
                    isDark = obj.optBoolean("isDark", false)
                )
            } catch (_: Exception) {
                null
            }
        }
    }
}

enum class WidgetVisualStyle(val id: String) {
    HEALTH("health"),
    MONO("mono"),
    NOTHING("nothing"),
    PAYTENT("paytent");

    companion object {
        fun resolve(widgetThemeMode: String, appTheme: String): WidgetVisualStyle {
            return when (widgetThemeMode.lowercase()) {
                "health" -> HEALTH
                "mono" -> MONO
                "nothing" -> NOTHING
                "paytent" -> PAYTENT
                "sync" -> when (appTheme.lowercase()) {
                    "nothing" -> NOTHING
                    "paytent" -> PAYTENT
                    else -> MONO
                }
                else -> HEALTH
            }
        }
    }
}

data class WidgetPalette(
    val style: WidgetVisualStyle,
    val isDark: Boolean,
    val bgStart: Int,
    val bgEnd: Int,
    val surface: Int,
    val surfaceSoft: Int,
    val border: Int,
    val textPrimary: Int,
    val textSecondary: Int,
    val textMuted: Int,
    val accentPrimary: Int,
    val accentSoft: Int,
    val incomeColor: Int,
    val incomeSoft: Int,
    val expenseColor: Int,
    val expenseSoft: Int,
    val debitColor: Int,
    val debitSoft: Int,
    val okColor: Int,
    val okSoft: Int,
    val warnColor: Int,
    val warnSoft: Int,
    val ringTrack: Int,
    val cornerDp: Float,
    val innerCornerDp: Float,
    val borderDp: Float,
    val dotPatternColor: Int? = null,
    val useMonospaceNumerals: Boolean = false,
    val useSegmentedRing: Boolean = false,
    val pillBackground: Int = accentPrimary,
    val pillText: Int = Color.WHITE
)

object WidgetPalettes {
    fun get(style: WidgetVisualStyle, isDark: Boolean): WidgetPalette {
        return when (style) {
            WidgetVisualStyle.HEALTH -> if (isDark) healthDark() else healthLight()
            WidgetVisualStyle.MONO -> if (isDark) monoDark() else monoLight()
            WidgetVisualStyle.NOTHING -> if (isDark) nothingDark() else nothingLight()
            WidgetVisualStyle.PAYTENT -> if (isDark) paytentDark() else paytentLight()
        }
    }

    // Default: Google Health / Fitbit-inspired serene mint, teal, sky, and coral
    private fun healthLight() = WidgetPalette(
        style = WidgetVisualStyle.HEALTH,
        isDark = false,
        bgStart = Color.parseColor("#F5FAF8"),
        bgEnd = Color.parseColor("#EAF4F1"),
        surface = Color.parseColor("#FFFFFF"),
        surfaceSoft = Color.parseColor("#EDF6F3"),
        border = Color.parseColor("#D4E6E0"),
        textPrimary = Color.parseColor("#18302B"),
        textSecondary = Color.parseColor("#47625B"),
        textMuted = Color.parseColor("#738C86"),
        accentPrimary = Color.parseColor("#00897B"),
        accentSoft = Color.parseColor("#DDF2EE"),
        incomeColor = Color.parseColor("#1A73E8"),
        incomeSoft = Color.parseColor("#E3EEFD"),
        expenseColor = Color.parseColor("#D9534F"),
        expenseSoft = Color.parseColor("#FBEAEA"),
        debitColor = Color.parseColor("#5468B5"),
        debitSoft = Color.parseColor("#EAEDFA"),
        okColor = Color.parseColor("#137333"),
        okSoft = Color.parseColor("#E2F3E8"),
        warnColor = Color.parseColor("#C5221F"),
        warnSoft = Color.parseColor("#FCE8E6"),
        ringTrack = Color.parseColor("#DCECE7"),
        cornerDp = 26f,
        innerCornerDp = 16f,
        borderDp = 1f,
        pillBackground = Color.parseColor("#00897B"),
        pillText = Color.WHITE
    )

    private fun healthDark() = WidgetPalette(
        style = WidgetVisualStyle.HEALTH,
        isDark = true,
        bgStart = Color.parseColor("#0E1A16"),
        bgEnd = Color.parseColor("#12241F"),
        surface = Color.parseColor("#182A24"),
        surfaceSoft = Color.parseColor("#1F352E"),
        border = Color.parseColor("#2A443B"),
        textPrimary = Color.parseColor("#EDF6F3"),
        textSecondary = Color.parseColor("#A7C2BA"),
        textMuted = Color.parseColor("#739188"),
        accentPrimary = Color.parseColor("#5CD6B8"),
        accentSoft = Color.parseColor("#1A3F36"),
        incomeColor = Color.parseColor("#7AB3F0"),
        incomeSoft = Color.parseColor("#1B2E46"),
        expenseColor = Color.parseColor("#FF8F87"),
        expenseSoft = Color.parseColor("#3B2120"),
        debitColor = Color.parseColor("#9DB0F5"),
        debitSoft = Color.parseColor("#232B47"),
        okColor = Color.parseColor("#6DD58C"),
        okSoft = Color.parseColor("#173624"),
        warnColor = Color.parseColor("#FF8A80"),
        warnSoft = Color.parseColor("#3F1D1B"),
        ringTrack = Color.parseColor("#243B33"),
        cornerDp = 26f,
        innerCornerDp = 16f,
        borderDp = 1f,
        pillBackground = Color.parseColor("#265347"),
        pillText = Color.parseColor("#C7F5E9")
    )

    // Finboo Mono (みんなの銀行ライク)
    private fun monoLight() = WidgetPalette(
        style = WidgetVisualStyle.MONO,
        isDark = false,
        bgStart = Color.parseColor("#FFFFFF"),
        bgEnd = Color.parseColor("#F6F6F6"),
        surface = Color.parseColor("#FFFFFF"),
        surfaceSoft = Color.parseColor("#F2F2F2"),
        border = Color.parseColor("#111111"),
        textPrimary = Color.parseColor("#111111"),
        textSecondary = Color.parseColor("#4D4D4D"),
        textMuted = Color.parseColor("#888888"),
        accentPrimary = Color.parseColor("#111111"),
        accentSoft = Color.parseColor("#ECECEC"),
        incomeColor = Color.parseColor("#1D7A4A"),
        incomeSoft = Color.parseColor("#E9F3ED"),
        expenseColor = Color.parseColor("#C8372D"),
        expenseSoft = Color.parseColor("#F8E9E7"),
        debitColor = Color.parseColor("#111111"),
        debitSoft = Color.parseColor("#ECECEC"),
        okColor = Color.parseColor("#1D7A4A"),
        okSoft = Color.parseColor("#E9F3ED"),
        warnColor = Color.parseColor("#C8372D"),
        warnSoft = Color.parseColor("#F8E9E7"),
        ringTrack = Color.parseColor("#E2E2E2"),
        cornerDp = 12f,
        innerCornerDp = 8f,
        borderDp = 1.25f,
        pillBackground = Color.parseColor("#111111"),
        pillText = Color.WHITE
    )

    private fun monoDark() = WidgetPalette(
        style = WidgetVisualStyle.MONO,
        isDark = true,
        bgStart = Color.parseColor("#111111"),
        bgEnd = Color.parseColor("#0B0B0B"),
        surface = Color.parseColor("#161616"),
        surfaceSoft = Color.parseColor("#202020"),
        border = Color.parseColor("#D9D9D9"),
        textPrimary = Color.parseColor("#F5F5F5"),
        textSecondary = Color.parseColor("#B0B0B0"),
        textMuted = Color.parseColor("#757575"),
        accentPrimary = Color.parseColor("#F5F5F5"),
        accentSoft = Color.parseColor("#262626"),
        incomeColor = Color.parseColor("#5CCF93"),
        incomeSoft = Color.parseColor("#14231B"),
        expenseColor = Color.parseColor("#FF7B70"),
        expenseSoft = Color.parseColor("#2A1614"),
        debitColor = Color.parseColor("#E5E5E5"),
        debitSoft = Color.parseColor("#242424"),
        okColor = Color.parseColor("#5CCF93"),
        okSoft = Color.parseColor("#14231B"),
        warnColor = Color.parseColor("#FF7B70"),
        warnSoft = Color.parseColor("#2A1614"),
        ringTrack = Color.parseColor("#2A2A2A"),
        cornerDp = 12f,
        innerCornerDp = 8f,
        borderDp = 1.2f,
        pillBackground = Color.parseColor("#F5F5F5"),
        pillText = Color.parseColor("#111111")
    )

    // Nothing OS ライク
    private fun nothingLight() = WidgetPalette(
        style = WidgetVisualStyle.NOTHING,
        isDark = false,
        bgStart = Color.parseColor("#EFEFEC"),
        bgEnd = Color.parseColor("#E7E7E2"),
        surface = Color.parseColor("#FFFFFF"),
        surfaceSoft = Color.parseColor("#E5E5E0"),
        border = Color.parseColor("#222220"),
        textPrimary = Color.parseColor("#0D0D0D"),
        textSecondary = Color.parseColor("#4B4B48"),
        textMuted = Color.parseColor("#7A7A74"),
        accentPrimary = Color.parseColor("#D71921"),
        accentSoft = Color.parseColor("#FDE8E9"),
        incomeColor = Color.parseColor("#16803C"),
        incomeSoft = Color.parseColor("#E5F5EB"),
        expenseColor = Color.parseColor("#D71921"),
        expenseSoft = Color.parseColor("#FDE8E9"),
        debitColor = Color.parseColor("#0D0D0D"),
        debitSoft = Color.parseColor("#E2E2DC"),
        okColor = Color.parseColor("#16803C"),
        okSoft = Color.parseColor("#E5F5EB"),
        warnColor = Color.parseColor("#D71921"),
        warnSoft = Color.parseColor("#FDE8E9"),
        ringTrack = Color.parseColor("#D2D2CC"),
        cornerDp = 22f,
        innerCornerDp = 14f,
        borderDp = 1.1f,
        dotPatternColor = Color.argb(30, 14, 14, 14),
        useMonospaceNumerals = true,
        useSegmentedRing = true,
        pillBackground = Color.parseColor("#D71921"),
        pillText = Color.WHITE
    )

    private fun nothingDark() = WidgetPalette(
        style = WidgetVisualStyle.NOTHING,
        isDark = true,
        bgStart = Color.parseColor("#0B0B0D"),
        bgEnd = Color.parseColor("#111114"),
        surface = Color.parseColor("#16161A"),
        surfaceSoft = Color.parseColor("#1E1E24"),
        border = Color.parseColor("#383840"),
        textPrimary = Color.parseColor("#F5F5F3"),
        textSecondary = Color.parseColor("#A7A7AC"),
        textMuted = Color.parseColor("#74747A"),
        accentPrimary = Color.parseColor("#FF2A32"),
        accentSoft = Color.parseColor("#2D1215"),
        incomeColor = Color.parseColor("#5CCF93"),
        incomeSoft = Color.parseColor("#162A1F"),
        expenseColor = Color.parseColor("#FF3B42"),
        expenseSoft = Color.parseColor("#2D1215"),
        debitColor = Color.parseColor("#F5F5F3"),
        debitSoft = Color.parseColor("#25252B"),
        okColor = Color.parseColor("#5CCF93"),
        okSoft = Color.parseColor("#162A1F"),
        warnColor = Color.parseColor("#FF3B42"),
        warnSoft = Color.parseColor("#2D1215"),
        ringTrack = Color.parseColor("#2B2B32"),
        cornerDp = 22f,
        innerCornerDp = 14f,
        borderDp = 1.1f,
        dotPatternColor = Color.argb(26, 255, 255, 255),
        useMonospaceNumerals = true,
        useSegmentedRing = true,
        pillBackground = Color.parseColor("#D71921"),
        pillText = Color.WHITE
    )

    // Paytent ライク
    private fun paytentLight() = WidgetPalette(
        style = WidgetVisualStyle.PAYTENT,
        isDark = false,
        bgStart = Color.parseColor("#FFFFFF"),
        bgEnd = Color.parseColor("#F6F6F3"),
        surface = Color.parseColor("#FFFFFF"),
        surfaceSoft = Color.parseColor("#F2F2EF"),
        border = Color.parseColor("#E6E6E2"),
        textPrimary = Color.parseColor("#111111"),
        textSecondary = Color.parseColor("#656560"),
        textMuted = Color.parseColor("#8A8A85"),
        accentPrimary = Color.parseColor("#FC4C02"),
        accentSoft = Color.parseColor("#FDEEE6"),
        incomeColor = Color.parseColor("#22A55B"),
        incomeSoft = Color.parseColor("#E6F6EC"),
        expenseColor = Color.parseColor("#FC4C02"),
        expenseSoft = Color.parseColor("#FDEEE6"),
        debitColor = Color.parseColor("#111111"),
        debitSoft = Color.parseColor("#EEEEEC"),
        okColor = Color.parseColor("#22A55B"),
        okSoft = Color.parseColor("#E6F6EC"),
        warnColor = Color.parseColor("#E5484D"),
        warnSoft = Color.parseColor("#FCEBEC"),
        ringTrack = Color.parseColor("#ECECE8"),
        cornerDp = 28f,
        innerCornerDp = 18f,
        borderDp = 1f,
        pillBackground = Color.parseColor("#111111"),
        pillText = Color.WHITE
    )

    private fun paytentDark() = WidgetPalette(
        style = WidgetVisualStyle.PAYTENT,
        isDark = true,
        bgStart = Color.parseColor("#171717"),
        bgEnd = Color.parseColor("#0F0F0F"),
        surface = Color.parseColor("#1E1E1D"),
        surfaceSoft = Color.parseColor("#272725"),
        border = Color.parseColor("#31312E"),
        textPrimary = Color.parseColor("#F5F5F3"),
        textSecondary = Color.parseColor("#A4A49F"),
        textMuted = Color.parseColor("#757570"),
        accentPrimary = Color.parseColor("#FF6826"),
        accentSoft = Color.parseColor("#331D12"),
        incomeColor = Color.parseColor("#47C77C"),
        incomeSoft = Color.parseColor("#14291D"),
        expenseColor = Color.parseColor("#FF6826"),
        expenseSoft = Color.parseColor("#331D12"),
        debitColor = Color.parseColor("#F5F5F3"),
        debitSoft = Color.parseColor("#2C2C2A"),
        okColor = Color.parseColor("#47C77C"),
        okSoft = Color.parseColor("#14291D"),
        warnColor = Color.parseColor("#FF6D72"),
        warnSoft = Color.parseColor("#35191B"),
        ringTrack = Color.parseColor("#2E2E2B"),
        cornerDp = 28f,
        innerCornerDp = 18f,
        borderDp = 1f,
        pillBackground = Color.parseColor("#F5F5F3"),
        pillText = Color.parseColor("#111111")
    )
}
