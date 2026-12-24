package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.content.res.ResourcesCompat
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

object FinbooWidgetRenderer {

    private val yenFormat = NumberFormat.getNumberInstance(Locale.JAPAN)

    fun render(
        context: Context,
        snapshot: FinbooWidgetSnapshot,
        visualStyle: WidgetVisualStyle,
        isDark: Boolean,
        widthDp: Int,
        heightDp: Int
    ): Bitmap {
        val density = context.resources.displayMetrics.density.coerceIn(1.5f, 3.5f)
        val clampedW = widthDp.coerceIn(220, 460)
        val clampedH = heightDp.coerceIn(132, 360)

        var scale = density
        val maxPxW = 1280f
        if (clampedW * scale > maxPxW) scale = maxPxW / clampedW

        val pxW = (clampedW * scale).roundToInt().coerceAtLeast(320)
        val pxH = (clampedH * scale).roundToInt().coerceAtLeast(200)

        val dp = { value: Float -> value * scale }
        val sp = { value: Float -> value * scale }

        val palette = WidgetPalettes.get(visualStyle, isDark)
        val figtreeBase = loadTypeface(context, R.font.figtree) ?: Typeface.SANS_SERIF
        val baseFont = figtreeBase
        val mediumFont = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            Typeface.create(figtreeBase, 600, false)
        } else {
            Typeface.create(figtreeBase, Typeface.BOLD)
        }
        val boldFont = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            Typeface.create(figtreeBase, 700, false)
        } else {
            Typeface.create(figtreeBase, Typeface.BOLD)
        }
        val numFont = if (palette.useMonospaceNumerals) Typeface.create(Typeface.MONOSPACE, Typeface.BOLD) else boldFont

        val bitmap = Bitmap.createBitmap(pxW, pxH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val outerRect = RectF(dp(1f), dp(1f), pxW - dp(1f), pxH - dp(1f))
        val corner = dp(palette.cornerDp)

        // Clip outer container
        val clipPath = Path().apply { addRoundRect(outerRect, corner, corner, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(clipPath)

        // Background gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, pxW.toFloat(), pxH.toFloat(),
                palette.bgStart, palette.bgEnd, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(outerRect, bgPaint)

        // Google Health soft organic aura glow in top-right corner
        if (palette.style == WidgetVisualStyle.HEALTH) {
            val auraColor = if (palette.isDark) 0x265CD6B8 else 0x2600897B
            val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    pxW * 0.88f, pxH * 0.08f, pxW * 0.55f,
                    auraColor, 0x00000000, Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(outerRect, auraPaint)
        }

        // Nothing OS dot-matrix background texture
        palette.dotPatternColor?.let { dotColor ->
            val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = dotColor }
            val step = dp(11f)
            val radius = dp(0.9f)
            var y = step * 0.7f
            while (y < pxH) {
                var x = step * 0.7f
                while (x < pxW) {
                    canvas.drawCircle(x, y, radius, dotPaint)
                    x += step
                }
                y += step
            }
        }

        val padX = dp(14f)
        val padY = dp(11f)
        val isCompact = clampedH < 166
        val isTall = clampedH >= 208

        // ===== Header =====
        val headerH = dp(22f)
        val headerCy = padY + headerH * 0.5f

        // Small themed brand indicator
        val markPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.accentPrimary }
        canvas.drawCircle(padX + dp(4.5f), headerCy, dp(4.5f), markPaint)
        if (palette.style == WidgetVisualStyle.HEALTH) {
            val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.incomeColor
                style = Paint.Style.STROKE
                strokeWidth = dp(1.5f)
            }
            canvas.drawCircle(padX + dp(4.5f), headerCy, dp(4.5f), ringPaint)
        }

        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.textPrimary
            textSize = sp(12.5f)
            typeface = boldFont
        }
        val brandX = padX + dp(13f)
        drawCenteredText(canvas, "Finboo", brandX, headerCy, brandPaint)

        // Month badge
        val monthText = if (snapshot.year > 0 && snapshot.month > 0) {
            "${snapshot.month}月"
        } else {
            "今月"
        }
        val badgeTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.pillText
            textSize = sp(9.5f)
            typeface = mediumFont
        }
        val badgeW = badgeTextPaint.measureText(monthText) + dp(12f)
        val badgeH = dp(17f)
        val badgeX = brandX + brandPaint.measureText("Finboo") + dp(7f)
        val badgeRect = RectF(badgeX, headerCy - badgeH / 2f, badgeX + badgeW, headerCy + badgeH / 2f)
        val badgeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.pillBackground }
        canvas.drawRoundRect(badgeRect, badgeH / 2f, badgeH / 2f, badgeBg)
        drawCenteredText(
            canvas, monthText,
            badgeRect.centerX() - badgeTextPaint.measureText(monthText) / 2f,
            headerCy, badgeTextPaint
        )

        // Right header: updated time + crisp refresh vector icon
        val refreshCx = pxW - padX - dp(7f)
        drawRefreshIcon(canvas, refreshCx, headerCy, dp(5.8f), palette.textMuted, dp(1.45f))

        if (snapshot.updatedAtLabel.isNotBlank()) {
            val timePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.textMuted
                textSize = sp(9.5f)
                typeface = baseFont
                textAlign = Paint.Align.RIGHT
            }
            drawCenteredText(canvas, snapshot.updatedAtLabel, refreshCx - dp(12f), headerCy, timePaint)
        }

        // ===== Content bounds =====
        val bodyTop = padY + headerH + dp(if (isCompact) 6f else 8f)
        val bodyBottom = pxH - padY
        val bodyH = (bodyBottom - bodyTop).coerceAtLeast(dp(80f))

        // Split proportionally: ~56% Balance card, ~44% Bank withdrawal card (balanced even when tall)
        val gap = dp(if (isCompact) 6f else 8f)
        val debitCardH = when {
            isTall -> (bodyH * 0.48f).coerceIn(dp(86f), dp(148f))
            isCompact -> (bodyH * 0.41f).coerceIn(dp(44f), dp(58f))
            else -> (bodyH * 0.43f).coerceIn(dp(56f), dp(78f))
        }
        val balanceCardRect = RectF(padX, bodyTop, pxW - padX, bodyBottom - debitCardH - gap)
        val debitCardRect = RectF(padX, balanceCardRect.bottom + gap, pxW - padX, bodyBottom)

        // Draw inner surface cards
        val surfacePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.surface }
        val innerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (palette.style == WidgetVisualStyle.MONO && !palette.isDark) 0x22000000 else palette.border
            style = Paint.Style.STROKE
            strokeWidth = dp(0.75f)
        }
        val innerRadius = dp(palette.innerCornerDp)

        canvas.drawRoundRect(balanceCardRect, innerRadius, innerRadius, surfacePaint)
        canvas.drawRoundRect(balanceCardRect, innerRadius, innerRadius, innerBorderPaint)

        val debitCardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.surfaceSoft }
        canvas.drawRoundRect(debitCardRect, innerRadius, innerRadius, debitCardPaint)
        canvas.drawRoundRect(debitCardRect, innerRadius, innerRadius, innerBorderPaint)

        // ===== Top Card: 今月の収支 + Ring Gauge =====
        drawBalanceCard(
            canvas = canvas,
            rect = balanceCardRect,
            snapshot = snapshot,
            palette = palette,
            baseFont = baseFont,
            mediumFont = mediumFont,
            numFont = numFont,
            isCompact = isCompact,
            dp = dp,
            sp = sp
        )

        // ===== Bottom Card: 銀行口座からの引き落とし額 =====
        drawDebitCard(
            canvas = canvas,
            rect = debitCardRect,
            snapshot = snapshot,
            palette = palette,
            baseFont = baseFont,
            mediumFont = mediumFont,
            numFont = numFont,
            isCompact = isCompact,
            isTall = isTall,
            dp = dp,
            sp = sp
        )

        canvas.restore()

        // Outer border stroke
        val outerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.border
            style = Paint.Style.STROKE
            strokeWidth = dp(palette.borderDp)
        }
        canvas.drawRoundRect(outerRect, corner, corner, outerBorderPaint)

        return bitmap
    }

    private fun drawBalanceCard(
        canvas: Canvas,
        rect: RectF,
        snapshot: FinbooWidgetSnapshot,
        palette: WidgetPalette,
        baseFont: Typeface,
        mediumFont: Typeface,
        numFont: Typeface,
        isCompact: Boolean,
        dp: (Float) -> Float,
        sp: (Float) -> Float
    ) {
        val pad = dp(if (isCompact) 9f else 11f)
        val availH = rect.height() - pad * 2f
        val ringDiameter = availH.coerceIn(dp(42f), dp(74f))
        val ringCx = rect.left + pad + ringDiameter * 0.5f
        val ringCy = rect.centerY()
        val ringStroke = dp(if (isCompact) 6.5f else 7.5f)

        // Compute ratio: Expense / Budget (preferred) or Expense / Income
        val denom = when {
            snapshot.budgetLimit > 0 -> snapshot.budgetLimit
            snapshot.income > 0 -> snapshot.income
            else -> 0L
        }
        val rawRatio = if (snapshot.hasData && denom > 0) {
            snapshot.expense.toFloat() / denom.toFloat()
        } else {
            0f
        }
        val clampedRatio = rawRatio.coerceIn(0f, 1f)
        val overLimit = rawRatio > 1f

        val ringColor = when {
            !snapshot.hasData -> palette.accentPrimary
            overLimit -> palette.warnColor
            palette.style == WidgetVisualStyle.HEALTH -> palette.accentPrimary
            else -> palette.accentPrimary
        }

        val ringRect = RectF(
            ringCx - ringDiameter / 2f + ringStroke / 2f,
            ringCy - ringDiameter / 2f + ringStroke / 2f,
            ringCx + ringDiameter / 2f - ringStroke / 2f,
            ringCy + ringDiameter / 2f - ringStroke / 2f
        )

        if (palette.useSegmentedRing) {
            // Nothing OS inspired segmented LED arc
            val segments = 20
            val gapDeg = 5.5f
            val segDeg = (360f / segments) - gapDeg
            val activeSegs = if (snapshot.hasData) (clampedRatio * segments).roundToInt() else 0
            val segPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = ringStroke * 0.85f
                strokeCap = Paint.Cap.BUTT
            }
            for (i in 0 until segments) {
                segPaint.color = if (i < activeSegs) ringColor else palette.ringTrack
                canvas.drawArc(ringRect, -90f + i * (360f / segments), segDeg, false, segPaint)
            }
        } else {
            val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.ringTrack
                style = Paint.Style.STROKE
                strokeWidth = ringStroke
                strokeCap = Paint.Cap.ROUND
            }
            canvas.drawArc(ringRect, 0f, 360f, false, trackPaint)

            if (snapshot.hasData && clampedRatio > 0f) {
                val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = ringColor
                    style = Paint.Style.STROKE
                    strokeWidth = ringStroke
                    strokeCap = if (palette.style == WidgetVisualStyle.MONO) Paint.Cap.BUTT else Paint.Cap.ROUND
                }
                canvas.drawArc(ringRect, -90f, (clampedRatio * 360f).coerceAtLeast(8f), false, arcPaint)
            }
        }

        // Ring center label
        val pctLabel = if (!snapshot.hasData || denom <= 0L) "—" else "${(rawRatio * 100f).roundToInt()}%"
        val pctPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (overLimit) palette.warnColor else palette.textPrimary
            textSize = sp(if (pctLabel.length >= 4) 10f else if (isCompact) 11f else 12.5f)
            typeface = numFont
            textAlign = Paint.Align.CENTER
        }
        val subRingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.textMuted
            textSize = sp(if (isCompact) 7f else 7.8f)
            typeface = baseFont
            textAlign = Paint.Align.CENTER
        }
        val subRingLabel = if (snapshot.budgetLimit > 0) "予算比" else "支出率"
        drawCenteredText(canvas, pctLabel, ringCx, ringCy - dp(4f), pctPaint)
        drawCenteredText(canvas, subRingLabel, ringCx, ringCy + dp(7.5f), subRingPaint)

        // Right column: net balance + income/expense capsules
        val rightLeft = ringCx + ringDiameter / 2f + dp(12f)
        val rightRight = rect.right - pad
        val rightW = (rightRight - rightLeft).coerceAtLeast(dp(80f))

        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.textSecondary
            textSize = sp(if (isCompact) 9f else 9.8f)
            typeface = mediumFont
        }
        val titleY = rect.top + pad + dp(6f)
        drawCenteredText(canvas, "今月の収支", rightLeft, titleY, labelPaint)

        if (!snapshot.hasData) {
            val emptyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.textPrimary
                textSize = sp(13.5f)
                typeface = mediumFont
            }
            drawCenteredText(canvas, "データ未同期", rightLeft, rect.centerY() + dp(1f), emptyPaint)
            val hintPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.textMuted
                textSize = sp(9.5f)
                typeface = baseFont
            }
            drawCenteredText(canvas, "タップしてFinbooを開く", rightLeft, rect.bottom - pad - dp(7f), hintPaint)
            return
        }

        // Big net balance
        val balText = formatSignedYen(snapshot.netBalance)
        val balColor = if (snapshot.netBalance >= 0L) palette.textPrimary else palette.expenseColor
        val balPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = balColor
            textSize = fitTextSize(balText, rightW, sp(if (isCompact) 18.5f else 22f), sp(13f), numFont)
            typeface = numFont
        }
        val balY = titleY + dp(if (isCompact) 16f else 19f)
        drawCenteredText(canvas, balText, rightLeft, balY, balPaint)

        // Income / Expense dual mini bars
        val metricGap = dp(8f)
        val colW = (rightW - metricGap) / 2f
        val metricY = rect.bottom - pad - dp(if (isCompact) 12f else 15f)
        val maxVal = maxOf(snapshot.income, snapshot.expense, 1L).toFloat()

        drawMiniMetric(
            canvas = canvas,
            x = rightLeft,
            centerY = metricY,
            width = colW,
            label = "収入",
            value = formatYen(snapshot.income),
            barRatio = snapshot.income / maxVal,
            accentColor = palette.incomeColor,
            trackColor = palette.incomeSoft,
            textMuted = palette.textMuted,
            textPrimary = palette.textPrimary,
            baseFont = baseFont,
            numFont = numFont,
            isCompact = isCompact,
            dp = dp,
            sp = sp
        )

        drawMiniMetric(
            canvas = canvas,
            x = rightLeft + colW + metricGap,
            centerY = metricY,
            width = colW,
            label = "支出",
            value = formatYen(snapshot.expense),
            barRatio = snapshot.expense / maxVal,
            accentColor = palette.expenseColor,
            trackColor = palette.expenseSoft,
            textMuted = palette.textMuted,
            textPrimary = palette.textPrimary,
            baseFont = baseFont,
            numFont = numFont,
            isCompact = isCompact,
            dp = dp,
            sp = sp
        )
    }

    private fun drawMiniMetric(
        canvas: Canvas,
        x: Float,
        centerY: Float,
        width: Float,
        label: String,
        value: String,
        barRatio: Float,
        accentColor: Int,
        trackColor: Int,
        textMuted: Int,
        textPrimary: Int,
        baseFont: Typeface,
        numFont: Typeface,
        isCompact: Boolean,
        dp: (Float) -> Float,
        sp: (Float) -> Float
    ) {
        val dotR = dp(2.8f)
        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = sp(if (isCompact) 8.2f else 8.8f)
            typeface = baseFont
        }
        val valPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = fitTextSize(value, width - dp(26f), sp(if (isCompact) 9.8f else 10.5f), sp(8f), numFont)
            typeface = numFont
            textAlign = Paint.Align.RIGHT
        }

        val textY = centerY - dp(1.5f)
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
        canvas.drawCircle(x + dotR, textY, dotR, dotPaint)
        drawCenteredText(canvas, label, x + dotR * 2f + dp(3.5f), textY, labelPaint)
        drawCenteredText(canvas, value, x + width, textY, valPaint)

        // Pill progress bar
        val barTop = centerY + dp(if (isCompact) 5f else 6.5f)
        val barH = dp(3.5f)
        val trackRect = RectF(x, barTop, x + width, barTop + barH)
        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = trackColor }
        canvas.drawRoundRect(trackRect, barH / 2f, barH / 2f, trackPaint)

        if (barRatio > 0f) {
            val fillW = (width * barRatio.coerceIn(0f, 1f)).coerceAtLeast(barH)
            val fillRect = RectF(x, barTop, x + fillW, barTop + barH)
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
            canvas.drawRoundRect(fillRect, barH / 2f, barH / 2f, fillPaint)
        }
    }

    private fun drawDebitCard(
        canvas: Canvas,
        rect: RectF,
        snapshot: FinbooWidgetSnapshot,
        palette: WidgetPalette,
        baseFont: Typeface,
        mediumFont: Typeface,
        numFont: Typeface,
        isCompact: Boolean,
        isTall: Boolean,
        dp: (Float) -> Float,
        sp: (Float) -> Float
    ) {
        val padX = dp(11f)
        val padY = dp(if (isCompact) 7f else 9f)
        val left = rect.left + padX
        val right = rect.right - padX

        // Top row: label + next date chip + status badge
        val headerY = rect.top + padY + dp(6f)
        val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.debitColor }
        canvas.drawRoundRect(
            RectF(left, headerY - dp(4.5f), left + dp(12f), headerY + dp(4.5f)),
            dp(2f), dp(2f), iconPaint
        )
        val stripePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.surfaceSoft }
        canvas.drawRect(left + dp(1f), headerY - dp(1.5f), left + dp(11f), headerY + dp(0.3f), stripePaint)

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.textSecondary
            textSize = sp(if (isCompact) 9f else 9.8f)
            typeface = mediumFont
        }
        val titleText = "銀行引き落とし額"
        val titleX = left + dp(16f)
        drawCenteredText(canvas, titleText, titleX, headerY, titlePaint)

        if (snapshot.nextDebitDate.isNotBlank() && snapshot.debitTotal > 0L) {
            val dateChipPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.debitColor
                textSize = sp(8.5f)
                typeface = mediumFont
            }
            val dateTxt = "次回 ${snapshot.nextDebitDate}"
            val dx = titleX + titlePaint.measureText(titleText) + dp(6f)
            drawCenteredText(canvas, dateTxt, dx, headerY, dateChipPaint)
        }

        // Status pill on right
        val (statusText, statusFg, statusBg) = when {
            !snapshot.hasData -> Triple("未同期", palette.textMuted, palette.surface)
            snapshot.bankStatus == "short" -> Triple("残高不足", palette.warnColor, palette.warnSoft)
            snapshot.bankStatus == "ok" -> Triple("引落OK", palette.okColor, palette.okSoft)
            snapshot.bankStatus == "unset" -> Triple("残高未入力", palette.textSecondary, palette.surface)
            snapshot.debitTotal == 0L -> Triple("予定なし", palette.okColor, palette.okSoft)
            else -> Triple("予定", palette.debitColor, palette.debitSoft)
        }
        val stPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = statusFg
            textSize = sp(8.5f)
            typeface = mediumFont
        }
        val stW = stPaint.measureText(statusText) + dp(11f)
        val stH = dp(15f)
        val stRect = RectF(right - stW, headerY - stH / 2f, right, headerY + stH / 2f)
        val stBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = statusBg }
        canvas.drawRoundRect(stRect, stH / 2f, stH / 2f, stBgPaint)
        drawCenteredText(
            canvas, statusText,
            stRect.centerX() - stPaint.measureText(statusText) / 2f,
            headerY, stPaint
        )

        // Main amount row
        val amountY = headerY + dp(if (isCompact) 17f else 20f)
        val amtText = if (snapshot.hasData) formatYen(snapshot.debitTotal) else "—"
        val amtPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (snapshot.bankStatus == "short") palette.warnColor else palette.textPrimary
            textSize = sp(if (isCompact) 15.5f else 18.5f)
            typeface = numFont
        }
        drawCenteredText(canvas, amtText, left, amountY, amtPaint)

        // Right-aligned bank total balance if set
        if (snapshot.hasData && snapshot.bankTotalBalance != null) {
            val balLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.textMuted
                textSize = sp(if (isCompact) 8.3f else 9f)
                typeface = baseFont
                textAlign = Paint.Align.RIGHT
            }
            val balValPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.textSecondary
                textSize = sp(if (isCompact) 9.8f else 10.5f)
                typeface = numFont
                textAlign = Paint.Align.RIGHT
            }
            val rightBal = formatYen(snapshot.bankTotalBalance)
            drawCenteredText(canvas, "口座残高", right, amountY - dp(5f), balLabelPaint)
            drawCenteredText(canvas, rightBal, right, amountY + dp(5.5f), balValPaint)
        }

        // Expanded rows for taller widgets (4x3+)
        if (isTall && snapshot.debitItems.isNotEmpty()) {
            val divY = amountY + dp(14f)
            val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.border
                strokeWidth = dp(0.7f)
            }
            canvas.drawLine(left, divY, right, divY, divPaint)

            val rowStartY = divY + dp(12f)
            val rowStep = dp(17.5f)
            val maxRows = min(snapshot.debitItems.size, ((rect.bottom - padY - divY) / rowStep).toInt()).coerceIn(0, 3)

            val datePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.textMuted
                textSize = sp(9.2f)
                typeface = numFont
            }
            val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.textSecondary
                textSize = sp(9.8f)
                typeface = baseFont
            }
            val rowAmtPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.textPrimary
                textSize = sp(9.8f)
                typeface = numFont
                textAlign = Paint.Align.RIGHT
            }

            for (i in 0 until maxRows) {
                val item = snapshot.debitItems[i]
                val ry = rowStartY + i * rowStep
                drawCenteredText(canvas, item.dateLabel, left, ry, datePaint)
                val amtStr = formatYen(item.amount)
                drawCenteredText(canvas, amtStr, right, ry, rowAmtPaint)
                val maxNameW = (right - left) - dp(42f) - rowAmtPaint.measureText(amtStr) - dp(8f)
                val elided = TextUtils.ellipsize(item.cardName, namePaint, maxNameW.coerceAtLeast(dp(40f)), TextUtils.TruncateAt.END)
                drawCenteredText(canvas, elided.toString(), left + dp(40f), ry, namePaint)
            }
        }
    }

    private fun drawRefreshIcon(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        color: Int,
        strokeWidth: Float
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidth
            strokeCap = Paint.Cap.ROUND
        }
        val oval = RectF(cx - radius, cy - radius, cx + radius, cy + radius)
        canvas.drawArc(oval, -50f, 290f, false, paint)

        val endAngle = Math.toRadians(-50.0)
        val ax = cx + (radius * cos(endAngle)).toFloat()
        val ay = cy + (radius * sin(endAngle)).toFloat()
        val arrowLen = radius * 0.45f
        canvas.drawLine(ax, ay, ax - arrowLen * 0.1f, ay - arrowLen, paint)
        canvas.drawLine(ax, ay, ax - arrowLen, ay + arrowLen * 0.1f, paint)
    }

    private fun drawCenteredText(canvas: Canvas, text: String, x: Float, centerY: Float, paint: Paint) {
        val fm = paint.fontMetrics
        val baseline = centerY - (fm.ascent + fm.descent) / 2f
        canvas.drawText(text, x, baseline, paint)
    }

    private fun fitTextSize(
        text: String,
        maxWidth: Float,
        startSize: Float,
        minSize: Float,
        typeface: Typeface
    ): Float {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textSize = startSize
        }
        var size = startSize
        while (size > minSize && p.measureText(text) > maxWidth) {
            size -= 0.8f
            p.textSize = size
        }
        return size.coerceAtLeast(minSize)
    }

    private fun formatYen(amount: Long): String {
        val absAmt = abs(amount)
        return if (amount < 0) "−¥${yenFormat.format(absAmt)}" else "¥${yenFormat.format(absAmt)}"
    }

    private fun formatSignedYen(amount: Long): String {
        val prefix = if (amount >= 0) "+" else "−"
        return "${prefix}¥${yenFormat.format(abs(amount))}"
    }

    private fun loadTypeface(context: Context, fontResId: Int): Typeface? {
        return try {
            ResourcesCompat.getFont(context, fontResId)
        } catch (_: Exception) {
            null
        }
    }
}
