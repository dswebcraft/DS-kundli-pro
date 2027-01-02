package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.i18n.LocalizationManager
import com.example.data.model.AppLanguage
import com.example.data.model.ChartStyle
import com.example.data.model.PlanetPosition
import com.example.ui.theme.LocalDSColors

/**
 * Interactive vector North Indian (Diamond) and South Indian (Square) Vedic chart renderer.
 */
@Composable
fun KundliChartView(
    chartStyle: ChartStyle,
    lagnaRashiIndex: Int,
    planets: List<PlanetPosition>,
    useNavamsha: Boolean,
    lang: AppLanguage,
    centerTitle: String,
    modifier: Modifier = Modifier
) {
    val dsColors = LocalDSColors.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val borderColor = dsColors.chartBorder
    val houseNumColor = dsColors.chartHouseNumber
    val planetTextColor = dsColors.chartPlanetText
    val retroColor = dsColors.chartRetroText
    val bgColor = dsColors.chartBackground

    val planetItems: List<Triple<Int, String, Boolean>> = planets.map { p ->
        val rIdx = if (useNavamsha) p.navamshaRashiIndex else p.rashiIndex
        val short = LocalizationManager.planetShort(lang, p.planet)
        Triple(rIdx, if (p.isRetrograde) "$short(R)" else short, p.isRetrograde)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
            .padding(6.dp)
            .semantics { contentDescription = "Vedic ${chartStyle.name} chart" }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val strokeW = 1.8.dp.toPx()

            if (chartStyle == ChartStyle.NORTH) {
                // Outer square
                drawRect(color = borderColor, topLeft = Offset.Zero, size = Size(w, h), style = Stroke(strokeW))
                // Diagonals
                drawLine(borderColor, Offset(0f, 0f), Offset(w, h), strokeW)
                drawLine(borderColor, Offset(w, 0f), Offset(0f, h), strokeW)
                // Inner diamond
                val diamond = Path().apply {
                    moveTo(w / 2f, 0f)
                    lineTo(w, h / 2f)
                    lineTo(w / 2f, h)
                    lineTo(0f, h / 2f)
                    close()
                }
                drawPath(diamond, color = borderColor, style = Stroke(strokeW))

                // Subtle highlight on 1st house (top diamond)
                val house1 = Path().apply {
                    moveTo(w / 2f, 0f)
                    lineTo(w * 0.75f, h * 0.25f)
                    lineTo(w / 2f, h / 2f)
                    lineTo(w * 0.25f, h * 0.25f)
                    close()
                }
                drawPath(house1, color = primaryColor.copy(alpha = 0.08f))

                // Centers of 12 North Indian houses (anti-clockwise from top)
                val centers = listOf(
                    0.50f to 0.24f, 0.25f to 0.11f, 0.10f to 0.25f, 0.24f to 0.50f,
                    0.10f to 0.75f, 0.25f to 0.89f, 0.50f to 0.76f, 0.75f to 0.89f,
                    0.90f to 0.75f, 0.76f to 0.50f, 0.90f to 0.25f, 0.75f to 0.11f
                )
                val rashiPos = listOf(
                    0.50f to 0.42f, 0.25f to 0.21f, 0.18f to 0.25f, 0.42f to 0.50f,
                    0.18f to 0.75f, 0.25f to 0.79f, 0.50f to 0.58f, 0.75f to 0.79f,
                    0.82f to 0.75f, 0.58f to 0.50f, 0.82f to 0.25f, 0.75f to 0.21f
                )

                drawIntoCanvas { canvas ->
                    val rPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = houseNumColor.toArgb()
                        textSize = w * 0.036f
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    }
                    val pPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = planetTextColor.toArgb()
                        textSize = w * 0.041f
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    }
                    val lagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = primaryColor.toArgb()
                        textSize = w * 0.039f
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    }
                    val retPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = retroColor.toArgb()
                        textSize = w * 0.039f
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    }

                    for (house in 1..12) {
                        val rashiIdx = (lagnaRashiIndex + house - 1) % 12
                        val (rx, ry) = rashiPos[house - 1]
                        canvas.nativeCanvas.drawText("${rashiIdx + 1}", w * rx, h * ry + rPaint.textSize * 0.35f, rPaint)

                        val (cx, cy) = centers[house - 1]
                        val list = mutableListOf<Pair<String, Paint>>()
                        if (house == 1) list.add(LocalizationManager.lagnaShort(lang) to lagPaint)
                        planetItems.filter { it.first == rashiIdx }.forEach {
                            list.add(it.second to if (it.third) retPaint else pPaint)
                        }

                        val lineH = w * 0.048f
                        val startY = h * cy - ((list.size - 1).coerceAtLeast(0) / 2) * lineH * 0.6f
                        val rows = list.chunked(2)
                        rows.forEachIndexed { rIdx, pairList ->
                            val yLine = startY + (rIdx - (rows.size - 1) / 2f) * lineH
                            if (pairList.size == 1) {
                                canvas.nativeCanvas.drawText(pairList[0].first, w * cx, yLine + 4f, pairList[0].second)
                            } else {
                                val offsetX = w * 0.055f
                                canvas.nativeCanvas.drawText(pairList[0].first, w * cx - offsetX, yLine + 4f, pairList[0].second)
                                canvas.nativeCanvas.drawText(pairList[1].first, w * cx + offsetX, yLine + 4f, pairList[1].second)
                            }
                        }
                    }
                }
            } else if (chartStyle == ChartStyle.EAST) {
                // East Indian (Bengali / Odia) 3x3 grid with corner diagonals
                val x1 = w / 3f
                val x2 = (w * 2f) / 3f
                val y1 = h / 3f
                val y2 = (h * 2f) / 3f
                drawRect(color = borderColor, topLeft = Offset.Zero, size = Size(w, h), style = Stroke(strokeW))
                drawLine(borderColor, Offset(x1, 0f), Offset(x1, h), strokeW * 0.9f)
                drawLine(borderColor, Offset(x2, 0f), Offset(x2, h), strokeW * 0.9f)
                drawLine(borderColor, Offset(0f, y1), Offset(w, y1), strokeW * 0.9f)
                drawLine(borderColor, Offset(0f, y2), Offset(w, y2), strokeW * 0.9f)
                // Corner diagonals
                drawLine(borderColor, Offset(0f, 0f), Offset(x1, y1), strokeW * 0.85f)
                drawLine(borderColor, Offset(w, 0f), Offset(x2, y1), strokeW * 0.85f)
                drawLine(borderColor, Offset(0f, h), Offset(x1, y2), strokeW * 0.85f)
                drawLine(borderColor, Offset(w, h), Offset(x2, y2), strokeW * 0.85f)

                val centers = listOf(
                    0.50f to 0.17f, // 0 Aries top-mid
                    0.22f to 0.08f, // 1 Taurus
                    0.09f to 0.23f, // 2 Gemini
                    0.17f to 0.50f, // 3 Cancer
                    0.09f to 0.77f, // 4 Leo
                    0.22f to 0.92f, // 5 Virgo
                    0.50f to 0.83f, // 6 Libra
                    0.78f to 0.92f, // 7 Scorpio
                    0.91f to 0.77f, // 8 Sagittarius
                    0.83f to 0.50f, // 9 Capricorn
                    0.91f to 0.23f, // 10 Aquarius
                    0.78f to 0.08f  // 11 Pisces
                )
                drawIntoCanvas { canvas ->
                    val rPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = houseNumColor.toArgb()
                        textSize = w * 0.032f
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    }
                    val pPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = planetTextColor.toArgb()
                        textSize = w * 0.034f
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    }
                    val retPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = retroColor.toArgb()
                        textSize = w * 0.033f
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    }
                    val lagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = primaryColor.toArgb()
                        textSize = w * 0.033f
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    }
                    for (rashiIdx in 0..11) {
                        val (fx, fy) = centers[rashiIdx]
                        val cx = w * fx
                        val cy = h * fy
                        canvas.nativeCanvas.drawText("${rashiIdx + 1}", cx, cy - w * 0.032f, rPaint)
                        val items = mutableListOf<Pair<String, Paint>>()
                        if (rashiIdx == lagnaRashiIndex) items.add(LocalizationManager.lagnaShort(lang) to lagPaint)
                        planetItems.filter { it.first == rashiIdx }.forEach {
                            items.add(it.second to if (it.third) retPaint else pPaint)
                        }
                        val rows = items.chunked(2).take(2)
                        val lh = w * 0.042f
                        rows.forEachIndexed { rowIdx, pairList ->
                            val yLine = cy + rowIdx * lh
                            if (pairList.size == 1) {
                                canvas.nativeCanvas.drawText(pairList[0].first, cx, yLine, pairList[0].second)
                            } else {
                                canvas.nativeCanvas.drawText(pairList[0].first, cx - w * 0.042f, yLine, pairList[0].second)
                                canvas.nativeCanvas.drawText(pairList[1].first, cx + w * 0.042f, yLine, pairList[1].second)
                            }
                        }
                    }
                    val titleP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = primaryColor.toArgb()
                        textSize = w * 0.050f
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                    }
                    val subP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = houseNumColor.toArgb()
                        textSize = w * 0.032f
                        textAlign = Paint.Align.CENTER
                    }
                    canvas.nativeCanvas.drawText(centerTitle, w / 2f, h / 2f - 4f, titleP)
                    canvas.nativeCanvas.drawText("East Indian", w / 2f, h / 2f + w * 0.05f, subP)
                }
            } else {
                // South Indian Square Chart (Fixed rashis: Pisces top-left, Aries next, clockwise)
                val cw = w / 4f
                val ch = h / 4f
                drawRect(color = borderColor, topLeft = Offset.Zero, size = Size(w, h), style = Stroke(strokeW))
                val map = listOf(
                    11 to (0 to 0), 0 to (1 to 0), 1 to (2 to 0), 2 to (3 to 0),
                    10 to (0 to 1), 3 to (3 to 1),
                    9 to (0 to 2), 4 to (3 to 2),
                    8 to (0 to 3), 7 to (1 to 3), 6 to (2 to 3), 5 to (3 to 3)
                )

                map.forEach { (rashiIdx, rc) ->
                    val left = rc.first * cw
                    val top = rc.second * ch
                    if (rashiIdx == lagnaRashiIndex) {
                        drawRect(color = primaryColor.copy(alpha = 0.11f), topLeft = Offset(left, top), size = Size(cw, ch))
                    }
                    drawRect(color = borderColor, topLeft = Offset(left, top), size = Size(cw, ch), style = Stroke(strokeW * 0.85f))
                }

                drawIntoCanvas { canvas ->
                    val rPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = houseNumColor.toArgb()
                        textSize = cw * 0.14f
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    }
                    val pPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = planetTextColor.toArgb()
                        textSize = cw * 0.175f
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    }
                    val retPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = retroColor.toArgb()
                        textSize = cw * 0.165f
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    }
                    val lagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = primaryColor.toArgb()
                        textSize = cw * 0.165f
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    }

                    map.forEach { (rashiIdx, rc) ->
                        val left = rc.first * cw
                        val top = rc.second * ch
                        canvas.nativeCanvas.drawText("${rashiIdx + 1}", left + cw * 0.08f, top + ch * 0.20f, rPaint)
                        val items = mutableListOf<Pair<String, Paint>>()
                        if (rashiIdx == lagnaRashiIndex) items.add(LocalizationManager.lagnaShort(lang) to lagPaint)
                        planetItems.filter { it.first == rashiIdx }.forEach {
                            items.add(it.second to if (it.third) retPaint else pPaint)
                        }
                        val rows = items.chunked(2)
                        val lineH = ch * 0.22f
                        val centerX = left + cw / 2f
                        val baseY = top + ch * 0.56f
                        rows.forEachIndexed { rowIdx, pairList ->
                            val y = baseY + (rowIdx - (rows.size - 1) / 2f) * lineH
                            if (pairList.size == 1) {
                                canvas.nativeCanvas.drawText(pairList[0].first, centerX, y, pairList[0].second)
                            } else {
                                canvas.nativeCanvas.drawText(pairList[0].first, centerX - cw * 0.22f, y, pairList[0].second)
                                canvas.nativeCanvas.drawText(pairList[1].first, centerX + cw * 0.22f, y, pairList[1].second)
                            }
                        }
                    }

                    // Center label
                    val titleP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = primaryColor.toArgb()
                        textSize = w * 0.056f
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                    }
                    val subP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = houseNumColor.toArgb()
                        textSize = w * 0.036f
                        textAlign = Paint.Align.CENTER
                    }
                    canvas.nativeCanvas.drawText(centerTitle, w / 2f, h / 2f - 6f, titleP)
                    canvas.nativeCanvas.drawText("DS Kundli Pro", w / 2f, h / 2f + w * 0.055f, subP)
                }
            }
        }
    }
}
