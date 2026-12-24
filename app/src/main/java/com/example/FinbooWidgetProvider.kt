package com.example

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.widget.RemoteViews
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

class FinbooWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateSingleWidget(context, appWidgetManager, appWidgetId)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            updateAll(context)
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.example.finboo.ACTION_WIDGET_REFRESH"
        const val EXTRA_WIDGET_TAB = "extra_widget_tab"

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, FinbooWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return
            for (id in ids) {
                updateSingleWidget(context, manager, id)
            }
        }

        private fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val snapshot = FinbooWidgetStore.getSnapshot(context)
            val themeMode = FinbooWidgetStore.getThemeMode(context)
            val appTheme = FinbooWidgetStore.getAppTheme(context)
            val style = WidgetVisualStyle.resolve(themeMode, appTheme)

            val systemDark = (context.resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
            val isDark = FinbooWidgetStore.getDarkMode(context) ?: systemDark

            val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
            val isLandscape = context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            val minW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 320).takeIf { it > 0 } ?: 320
            val maxW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, minW).takeIf { it > 0 } ?: minW
            val minH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 160).takeIf { it > 0 } ?: 160
            val maxH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, minH).takeIf { it > 0 } ?: minH

            val widthDp = if (isLandscape) maxW else minW
            val heightDp = if (isLandscape) minH else maxH

            val bitmap = FinbooWidgetRenderer.render(
                context = context,
                snapshot = snapshot,
                visualStyle = style,
                isDark = isDark,
                widthDp = widthDp,
                heightDp = heightDp
            )

            val views = RemoteViews(context.packageName, R.layout.widget_finboo)
            views.setImageViewBitmap(R.id.widget_canvas_image, bitmap)
            views.setContentDescription(R.id.widget_canvas_image, buildContentDescription(snapshot))

            // Top area opens Finboo Dashboard
            views.setOnClickPendingIntent(
                R.id.widget_tap_dashboard,
                buildLaunchIntent(context, "dashboard", 1001 + appWidgetId)
            )
            // Bottom area opens Finboo Wallet / Bank withdrawals
            views.setOnClickPendingIntent(
                R.id.widget_tap_wallet,
                buildLaunchIntent(context, "wallet", 2001 + appWidgetId)
            )
            // Top-right icon triggers immediate re-render
            views.setOnClickPendingIntent(
                R.id.widget_tap_refresh,
                buildRefreshIntent(context, 3001 + appWidgetId)
            )

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun buildLaunchIntent(context: Context, tab: String, requestCode: Int): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_WIDGET_TAB, tab)
            }
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0
            return PendingIntent.getActivity(context, requestCode, intent, flags)
        }

        private fun buildRefreshIntent(context: Context, requestCode: Int): PendingIntent {
            val intent = Intent(context, FinbooWidgetProvider::class.java).apply {
                action = ACTION_REFRESH
            }
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0
            return PendingIntent.getBroadcast(context, requestCode, intent, flags)
        }

        private fun buildContentDescription(snapshot: FinbooWidgetSnapshot): String {
            if (!snapshot.hasData) {
                return "Finboo家計ウィジェット。データ未同期。タップしてFinbooを開く。"
            }
            val nf = NumberFormat.getNumberInstance(Locale.JAPAN)
            val sign = if (snapshot.netBalance >= 0) "プラス" else "マイナス"
            val balStr = "${sign}${nf.format(abs(snapshot.netBalance))}円"
            val incStr = "${nf.format(snapshot.income)}円"
            val expStr = "${nf.format(snapshot.expense)}円"
            val debStr = "${nf.format(snapshot.debitTotal)}円"
            return "${snapshot.month}月の収支は${balStr}、収入${incStr}、支出${expStr}、銀行引き落とし額${debStr}です。"
        }
    }
}
