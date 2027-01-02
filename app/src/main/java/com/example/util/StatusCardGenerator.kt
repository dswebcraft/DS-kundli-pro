package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.i18n.LocalizationManager
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.data.model.ChartStyle
import com.example.data.model.KundliResult
import com.example.data.model.LifeSummaryReport
import com.example.data.model.RashifalEntry
import java.io.File
import java.io.FileOutputStream

/**
 * Generates vertical 1080x1920 WhatsApp Status Rashifal cards, 1-Page Kundli Summary images,
 * and minimal 1080x2400 theme-matched phone wallpapers via native Canvas + FileProvider.
 */
object StatusCardGenerator {

    fun shareRashifalCard(
        context: Context,
        entry: RashifalEntry,
        dateLabel: String,
        lang: AppLanguage
    ) {
        val w = 1080
        val h = 1920
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        val bg = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                intArrayOf(Color.rgb(66, 20, 8), Color.rgb(140, 44, 12), Color.rgb(34, 12, 8)),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bg)

        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(240, 180, 76)
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        c.drawRoundRect(54f, 54f, w - 54f, h - 54f, 44f, 44f, border)

        val gold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 214, 130)
            textSize = 42f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val title = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 96f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val sub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 232, 198)
            textSize = 44f
            textAlign = Paint.Align.CENTER
        }

        c.drawText("DAILY RASHIFAL", w / 2f, 220f, gold)
        c.drawText(dateLabel, w / 2f, 290f, sub)
        c.drawText(LocalizationManager.rashiName(lang, entry.rashiIndex), w / 2f, 500f, title)

        val ringBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(60, 255, 214, 130); style = Paint.Style.STROKE; strokeWidth = 22f }
        val ringFg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 206, 98); style = Paint.Style.STROKE; strokeWidth = 22f; strokeCap = Paint.Cap.ROUND }
        c.drawArc(380f, 600f, 700f, 920f, 0f, 360f, false, ringBg)
        c.drawArc(380f, 600f, 700f, 920f, -90f, entry.luckScore * 3.6f, false, ringFg)
        c.drawText("${entry.luckScore}%", w / 2f, 780f, title.apply { textSize = 72f })
        c.drawText(entry.moodKey, w / 2f, 845f, sub.apply { textSize = 34f })

        val tipPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 48f
        }
        val tipText = LocalizationManager.rashifalTip(lang, entry.tipIndex)
        val layout = StaticLayout.Builder.obtain(tipText, 0, tipText.length, tipPaint, w - 200).build()
        c.save()
        c.translate(100f, 1060f)
        layout.draw(c)
        c.restore()

        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(95, 0, 0, 0) }
        c.drawRoundRect(110f, 1460f, w - 110f, 1610f, 28f, 28f, badgePaint)
        c.drawText("Lucky No: ${entry.luckyNumber}   •   Color: ${entry.luckyColorKey}", w / 2f, 1552f, gold.apply { textSize = 42f })

        c.drawText("DS Kundli Pro • dswebcraft.pages.dev", w / 2f, 1785f, sub.apply { textSize = 34f })
        c.drawText("Powered by DS WebCraft", w / 2f, 1835f, gold.apply { textSize = 28f })

        saveAndSharePng(context, bmp, "DS_Rashifal_Status.png", "Share WhatsApp Status", "Check today's Rashifal on DS Kundli Pro • https://dswebcraft.pages.dev")
    }

    /**
     * Generates a crisp 1-Page vertical Kundli Summary Image ready for WhatsApp sharing.
     */
    fun shareKundliSummaryCard(
        context: Context,
        kundli: KundliResult,
        summary: LifeSummaryReport,
        lang: AppLanguage,
        chartStyle: ChartStyle
    ) {
        val w = 1080
        val h = 1920
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        val bg = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                intArrayOf(Color.rgb(255, 248, 236), Color.rgb(255, 237, 210), Color.rgb(248, 224, 188)),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bg)

        // Header banner
        c.drawRect(0f, 0f, w.toFloat(), 250f, Paint().apply { color = Color.rgb(106, 23, 5) })
        c.drawRect(0f, 242f, w.toFloat(), 254f, Paint().apply { color = Color.rgb(212, 160, 44) })

        val gold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 218, 138); textSize = 32f; textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD) }
        val whiteTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 62f; textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD) }
        val whiteSub = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 232, 204); textSize = 30f; textAlign = Paint.Align.CENTER }

        c.drawText("JANAM KUNDLI SUMMARY", w / 2f, 82f, gold)
        c.drawText(kundli.details.name, w / 2f, 158f, whiteTitle)
        c.drawText("${kundli.details.dateString()}  •  ${kundli.details.timeString()}  •  ${kundli.details.districtOnly}", w / 2f, 212f, whiteSub)

        // Key Vedic pills
        val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(66, 28, 12); textSize = 30f; textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        c.drawRoundRect(RectF(64f, 290f, w - 64f, 380f), 22f, 22f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        c.drawRoundRect(RectF(64f, 290f, w - 64f, 380f), 22f, 22f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(212, 160, 44); style = Paint.Style.STROKE; strokeWidth = 3f })
        c.drawText(
            "Lagna: ${LocalizationManager.rashiName(lang, kundli.lagnaRashiIndex)}   |   Moon: ${LocalizationManager.rashiName(lang, kundli.moonRashiIndex)}   |   ${LocalizationManager.nakshatraName(lang, kundli.moonNakshatraIndex)}",
            w / 2f, 346f, ink
        )

        // Draw Lagna Chart
        val chartSize = 620f
        val left = (w - chartSize) / 2f
        val top = 420f
        val chartRect = RectF(left, top, left + chartSize, top + chartSize)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(169, 50, 8); style = Paint.Style.STROKE; strokeWidth = 5f }
        c.drawRect(chartRect, Paint().apply { color = Color.rgb(255, 252, 245) })
        c.drawRect(chartRect, stroke)

        val entries = kundli.planets.map {
            val s = LocalizationManager.planetShort(lang, it.planet)
            it.rashiIndex to (if (it.isRetrograde) "$s(R)" else s)
        }

        if (chartStyle == ChartStyle.NORTH) {
            c.drawLine(chartRect.left, chartRect.top, chartRect.right, chartRect.bottom, stroke)
            c.drawLine(chartRect.right, chartRect.top, chartRect.left, chartRect.bottom, stroke)
            val mx = chartRect.centerX()
            val my = chartRect.centerY()
            val diamond = Path().apply {
                moveTo(mx, chartRect.top); lineTo(chartRect.right, my); lineTo(mx, chartRect.bottom); lineTo(chartRect.left, my); close()
            }
            c.drawPath(diamond, stroke)
            val centers = listOf(
                0.50f to 0.25f, 0.25f to 0.12f, 0.11f to 0.25f, 0.25f to 0.50f,
                0.11f to 0.75f, 0.25f to 0.88f, 0.50f to 0.75f, 0.75f to 0.88f,
                0.89f to 0.75f, 0.75f to 0.50f, 0.89f to 0.25f, 0.75f to 0.12f
            )
            val hPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(138, 102, 78); textSize = 24f; textAlign = Paint.Align.CENTER }
            val pPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(54, 22, 10); textSize = 27f; textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
            for (house in 1..12) {
                val rIdx = (kundli.lagnaRashiIndex + house - 1) % 12
                val (fx, fy) = centers[house - 1]
                val cx = chartRect.left + chartRect.width() * fx
                val cy = chartRect.top + chartRect.height() * fy
                c.drawText("${rIdx + 1}", cx, cy - 22f, hPaint)
                val here = entries.filter { it.first == rIdx }.map { it.second }.toMutableList()
                if (house == 1) here.add(0, LocalizationManager.lagnaShort(lang))
                here.chunked(2).take(3).forEachIndexed { row, chunk ->
                    c.drawText(chunk.joinToString(" "), cx, cy + 12f + row * 30f, pPaint)
                }
            }
        } else {
            val cw = chartSize / 4f
            val ch = chartSize / 4f
            val mapping = listOf(
                11 to (0 to 0), 0 to (1 to 0), 1 to (2 to 0), 2 to (3 to 0),
                10 to (0 to 1), 3 to (3 to 1),
                9 to (0 to 2), 4 to (3 to 2),
                8 to (0 to 3), 7 to (1 to 3), 6 to (2 to 3), 5 to (3 to 3)
            )
            val hPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(138, 102, 78); textSize = 22f }
            val pPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(54, 22, 10); textSize = 26f; textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
            mapping.forEach { (rIdx, rc) ->
                val l = chartRect.left + rc.first * cw
                val t = chartRect.top + rc.second * ch
                c.drawRect(l, t, l + cw, t + ch, stroke)
                c.drawText("${rIdx + 1}", l + 10f, t + 26f, hPaint)
                val here = entries.filter { it.first == rIdx }.map { it.second }.toMutableList()
                if (rIdx == kundli.lagnaRashiIndex) here.add(0, LocalizationManager.lagnaShort(lang))
                here.chunked(2).take(3).forEachIndexed { row, chunk ->
                    c.drawText(chunk.joinToString(" "), l + cw / 2f, t + 68f + row * 28f, pPaint)
                }
            }
        }

        // Top Strengths box
        val cardRect = RectF(64f, 1090f, w - 64f, 1480f)
        c.drawRoundRect(cardRect, 28f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        c.drawRoundRect(cardRect, 28f, 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(212, 160, 44); style = Paint.Style.STROKE; strokeWidth = 3f })
        val secHeading = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(169, 50, 8); textSize = 34f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        c.drawText(LocalizationManager.t(lang, "summary_strengths"), 100f, 1148f, secHeading)

        val bodyTp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(54, 28, 16); textSize = 31f }
        val layout = StaticLayout.Builder.obtain(summary.strengthsText, 0, summary.strengthsText.length, bodyTp, w - 200)
            .setMaxLines(7)
            .build()
        c.save()
        c.translate(100f, 1175f)
        layout.draw(c)
        c.restore()

        // Lucky strip
        val lg = summary.luckyGuide
        c.drawRoundRect(RectF(64f, 1520f, w - 64f, 1690f), 26f, 26f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(106, 23, 5) })
        c.drawText("Lucky Color: ${lg.luckyColor}   •   Lucky No: ${lg.luckyNumber}", w / 2f, 1588f, gold.apply { textSize = 34f })
        c.drawText("Lucky Day: ${lg.luckyDay}   •   Rudraksha: ${lg.rudraksha}", w / 2f, 1648f, whiteSub.apply { textSize = 28f })

        // Footer watermark
        val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(106, 23, 5); textSize = 32f; textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        c.drawText("DS Kundli Pro | dswebcraft.pages.dev", w / 2f, 1810f, footPaint)
        c.drawText("Powered by DS WebCraft", w / 2f, 1855f, Paint(footPaint).apply { textSize = 25f; color = Color.rgb(120, 74, 46) })

        val safeName = kundli.details.name.replace(Regex("[^a-zA-Z0-9_]"), "_").ifBlank { "Kundli" }
        saveAndSharePng(context, bmp, "DS_Kundli_Card_$safeName.png", "Share 1-Page Kundli Card", "Janam Kundli Summary for ${kundli.details.name} — DS Kundli Pro | dswebcraft.pages.dev")
    }

    /**
     * Generates a minimal luxury phone wallpaper (1080x2400) in the active theme with subtle DS Kundli Pro branding.
     */
    fun saveThemeWallpaper(
        context: Context,
        themeMode: AppThemeMode,
        headline: String,
        subtitle: String
    ) {
        val w = 1080
        val h = 2400
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        val colors = when (themeMode) {
            AppThemeMode.MIDNIGHT_DARK -> intArrayOf(Color.rgb(14, 16, 36), Color.rgb(28, 22, 62), Color.rgb(8, 10, 22))
            AppThemeMode.CLEAN_LIGHT -> intArrayOf(Color.rgb(252, 250, 245), Color.rgb(245, 236, 220), Color.rgb(235, 218, 192))
            AppThemeMode.SAFFRON_LIGHT -> intArrayOf(Color.rgb(92, 24, 6), Color.rgb(169, 58, 14), Color.rgb(52, 14, 6))
        }
        val accentColor = when (themeMode) {
            AppThemeMode.CLEAN_LIGHT -> Color.rgb(169, 50, 8)
            else -> Color.rgb(255, 214, 128)
        }
        val textColor = when (themeMode) {
            AppThemeMode.CLEAN_LIGHT -> Color.rgb(54, 24, 10)
            else -> Color.WHITE
        }

        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), Paint().apply {
            shader = LinearGradient(0f, 0f, 0f, h.toFloat(), colors, floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
        })

        // Minimal sacred mandala rings
        val cx = w / 2f
        val cy = h * 0.44f
        val ringP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor; alpha = 68; style = Paint.Style.STROKE; strokeWidth = 4f }
        listOf(180f, 260f, 340f, 430f).forEach { r -> c.drawCircle(cx, cy, r, ringP) }
        val dotP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor; alpha = 110 }
        for (i in 0 until 12) {
            val ang = Math.toRadians(i * 30.0)
            val dx = (cx + 340f * Math.cos(ang)).toFloat()
            val dy = (cy + 340f * Math.sin(ang)).toFloat()
            c.drawCircle(dx, dy, 10f, dotP)
        }

        val hPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = textColor; textSize = 84f; textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD) }
        val sPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor; textSize = 38f; textAlign = Paint.Align.CENTER }
        c.drawText(headline, cx, cy + 20f, hPaint)
        c.drawText(subtitle, cx, cy + 88f, sPaint)

        c.drawText("DS Kundli Pro", cx, h - 180f, Paint(sPaint).apply { textSize = 34f; alpha = 185 })
        c.drawText("Powered by DS WebCraft", cx, h - 132f, Paint(sPaint).apply { textSize = 24f; alpha = 140 })

        saveAndSharePng(context, bmp, "DS_Kundli_Wallpaper.png", "Save / Set Wallpaper", "DS Kundli Pro Minimal Wallpaper")
    }

    private fun saveAndSharePng(
        context: Context,
        bmp: Bitmap,
        fileName: String,
        chooserTitle: String,
        shareText: String
    ) {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(dir, fileName)
        FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 95, it) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val share = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, shareText)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(share, chooserTitle).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
