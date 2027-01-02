package com.example.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.text.TextPaint
import android.text.TextUtils
import com.example.data.i18n.LocalizationManager
import com.example.data.model.AppLanguage
import com.example.data.model.ChartStyle
import com.example.data.model.KundliResult
import com.example.data.model.LifeSummaryReport
import com.example.data.model.MilanResult
import com.example.data.model.PanditBranding
import com.example.data.model.PdfReportMode
import com.example.domain.astrology.VedicMathEngine
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Zero-cloud-storage "Aam Bhasha" Complete Kundli & Milan A4 PDF Generator.
 * Supports Compact 3-Page Summary PDF and Full Detailed 10-Page Book PDF
 * in North, South, or East Indian chart styles, plus Open, WhatsApp Share, and Print.
 */
object PdfReportGenerator {

    fun openPdfFile(context: Context, file: File): Boolean = PdfDrawUtils.openPdfFile(context, file)
    fun sharePdfFile(context: Context, file: File, directWhatsApp: Boolean, subject: String) =
        PdfDrawUtils.sharePdfFile(context, file, directWhatsApp, subject)
    fun printPdfFile(context: Context, file: File, jobName: String) =
        PdfDrawUtils.printPdfFile(context, file, jobName)

    fun generateKundliPdf(
        context: Context,
        kundli: KundliResult,
        summary: LifeSummaryReport,
        lang: AppLanguage,
        chartStyle: ChartStyle,
        bilingual: Boolean,
        panditBranding: PanditBranding,
        mode: PdfReportMode = PdfReportMode.FULL_BOOK
    ): File {
        PdfDrawUtils.initFonts(context, lang)
        val doc = PdfDocument()
        try {
            val isWhiteLabel = panditBranding.enabled && panditBranding.shopName.isNotBlank()
            val footerText = if (isWhiteLabel) PdfDrawUtils.FOOTER_WHITE_LABEL else PdfDrawUtils.FOOTER_DEFAULT
            val headerTitle = if (isWhiteLabel) panditBranding.shopName else "DS Kundli Pro"
            val panditMeta = if (isWhiteLabel) {
                listOf(panditBranding.city, panditBranding.phoneNumber).filter { it.isNotBlank() }.joinToString("  •  ")
            } else {
                "Powered by DS WebCraft  •  dswebcraft.pages.dev"
            }

            if (mode == PdfReportMode.COMPACT_3_PAGE) {
                buildCompact3PagePdf(doc, kundli, summary, lang, chartStyle, bilingual, headerTitle, panditMeta, footerText)
            } else {
                buildFullBook10PagePdf(doc, kundli, summary, lang, chartStyle, bilingual, headerTitle, panditMeta, footerText)
            }

            val safeName = kundli.details.name.replace(Regex("[^a-zA-Z0-9_]"), "_").ifBlank { "Report" }
            val suffix = if (mode == PdfReportMode.COMPACT_3_PAGE) "Summary" else "FullBook"
            return PdfDrawUtils.saveDocument(context, doc, "DS_Kundli_${safeName}_${suffix}.pdf")
        } finally {
            doc.close()
        }
    }

    private class PdfPageFlow(
        private val doc: PdfDocument,
        var page: PdfDocument.Page,
        var pageNum: Int,
        val expectedTotal: Int,
        private val bannerTitle: String,
        private val bannerSubtitle: String,
        private val footerText: String,
        var y: Float = 68f
    ) {
        fun ensureSpace(neededHeight: Float) {
            if (y + neededHeight > PdfDrawUtils.BOTTOM_LIMIT && y > 90f) {
                PdfDrawUtils.drawFooter(page.canvas, footerText, pageNum, maxOf(expectedTotal, pageNum))
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(PdfDrawUtils.PAGE_W, PdfDrawUtils.PAGE_H, pageNum).create())
                PdfDrawUtils.drawCompactBanner(page.canvas, "$bannerTitle (cont.)", bannerSubtitle)
                y = 68f
            }
        }

        fun finishCurrent() {
            PdfDrawUtils.drawFooter(page.canvas, footerText, pageNum, maxOf(expectedTotal, pageNum))
            doc.finishPage(page)
        }
    }

    private fun buildCompact3PagePdf(
        doc: PdfDocument,
        kundli: KundliResult,
        summary: LifeSummaryReport,
        lang: AppLanguage,
        chartStyle: ChartStyle,
        bilingual: Boolean,
        headerTitle: String,
        panditMeta: String,
        footerText: String
    ) {
        val total = 3
        // Page 1: Cover + Birth Card + D1/D9 Charts + Planet Table
        val p1 = doc.startPage(PdfDocument.PageInfo.Builder(PdfDrawUtils.PAGE_W, PdfDrawUtils.PAGE_H, 1).create())
        PdfDrawUtils.drawMagazineHeader(
            p1.canvas, headerTitle,
            LocalizationManager.tBilingual(lang, "kundli_title", bilingual) + " (3-Page Summary)",
            kundli.details.name, panditMeta
        )
        var y = 112f
        y = drawBirthMetaCard(p1.canvas, y, kundli, lang, bilingual)
        drawDualCharts(p1.canvas, y, kundli, lang, chartStyle, bilingual, false)
        y += 264f
        drawPlanetsTable(p1.canvas, y, kundli, summary, lang, bilingual)
        PdfDrawUtils.drawFooter(p1.canvas, footerText, 1, total)
        doc.finishPage(p1)

        // Page 2: Snapshot + 4 Meters + Yogas/Mangal Bhang + Lal Kitab + Lucky Guide
        val p2 = doc.startPage(PdfDocument.PageInfo.Builder(PdfDrawUtils.PAGE_W, PdfDrawUtils.PAGE_H, 2).create())
        PdfDrawUtils.drawCompactBanner(
            p2.canvas,
            "${kundli.details.name} — ${LocalizationManager.tBilingual(lang, "tab_summary", bilingual)}",
            "Plain-Language Life Snapshot, Yogas & Daily Remedies"
        )
        var y2 = 68f
        y2 = drawMetersGrid(p2.canvas, y2, summary, lang, bilingual)
        y2 = PdfDrawUtils.drawInfoBox(p2.canvas, PdfDrawUtils.MARGIN, y2, PdfDrawUtils.CONTENT_W, LocalizationManager.tBilingual(lang, "summary_strengths", bilingual), summary.strengthsText, maxLines = 4)
        y2 = PdfDrawUtils.drawInfoBox(p2.canvas, PdfDrawUtils.MARGIN, y2, PdfDrawUtils.CONTENT_W, LocalizationManager.tBilingual(lang, "summary_challenges", bilingual), summary.challengesText, maxLines = 3)
        y2 = drawMangalBhangBox(p2.canvas, y2, summary)
        y2 = drawYogasGrid(p2.canvas, y2, summary, lang, bilingual)
        y2 = drawLalKitabCompact(p2.canvas, y2, summary, lang, bilingual)
        drawLuckyStrip(p2.canvas, y2, summary)
        PdfDrawUtils.drawFooter(p2.canvas, footerText, 2, total)
        doc.finishPage(p2)

        // Page 3: Key Dasha + Sade Sati 2027-2037 + Gochar Impact (auto page-break safe)
        val p3 = doc.startPage(PdfDocument.PageInfo.Builder(PdfDrawUtils.PAGE_W, PdfDrawUtils.PAGE_H, 3).create())
        val flow3 = PdfPageFlow(
            doc, p3, 3, total,
            "${kundli.details.name} — Dasha, Sade Sati & 2027 Guidance",
            "Easy-to-follow roadmap for your upcoming years",
            footerText,
            y = 68f
        )
        PdfDrawUtils.drawCompactBanner(
            flow3.page.canvas,
            "${kundli.details.name} — Dasha, Sade Sati & 2027 Guidance",
            "Easy-to-follow roadmap for your upcoming years"
        )
        flow3.y = PdfDrawUtils.drawInfoBox(flow3.page.canvas, PdfDrawUtils.MARGIN, flow3.y, PdfDrawUtils.CONTENT_W, "Varshaphal 2027", summary.varshaphal2027, fillColor = PdfDrawUtils.softGoldBg, maxLines = 5)
        flow3.ensureSpace(140f)
        flow3.y = drawSadeSatiSection(flow3.page.canvas, flow3.y, summary)
        flow3.ensureSpace(130f)
        flow3.y = drawGocharImpactSection(flow3.page.canvas, flow3.y, summary, lang)
        drawDashaSection(flow3, summary, lang, bilingual, maxItems = 3)
        flow3.finishCurrent()
    }

    private fun buildFullBook10PagePdf(
        doc: PdfDocument,
        kundli: KundliResult,
        summary: LifeSummaryReport,
        lang: AppLanguage,
        chartStyle: ChartStyle,
        bilingual: Boolean,
        headerTitle: String,
        panditMeta: String,
        footerText: String
    ) {
        val total = 10

        // PAGE 1: Cover Page & Table of Contents
        val p1 = doc.startPage(PdfDocument.PageInfo.Builder(PdfDrawUtils.PAGE_W, PdfDrawUtils.PAGE_H, 1).create())
        val c1 = p1.canvas
        PdfDrawUtils.drawMagazineHeader(
            c1, headerTitle,
            LocalizationManager.tBilingual(lang, "kundli_title", bilingual),
            "Personal Plain-Language Consultation Book",
            panditMeta
        )
        var y1 = 122f
        val heroCard = RectF(PdfDrawUtils.MARGIN, y1, PdfDrawUtils.PAGE_W - PdfDrawUtils.MARGIN, y1 + 178f)
        c1.drawRoundRect(heroCard, 12f, 12f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = PdfDrawUtils.softGoldBg })
        c1.drawRoundRect(heroCard, 12f, 12f, PdfDrawUtils.strokePaint)
        val nameP = PdfDrawUtils.serifBold(24f, PdfDrawUtils.deepMaroon).apply { textAlign = Paint.Align.CENTER }
        val metaP = Paint(PdfDrawUtils.labelMuted).apply { color = PdfDrawUtils.inkColor; textSize = 10.6f; textAlign = Paint.Align.CENTER }
        val hiP = PdfDrawUtils.sansBold(10.8f, PdfDrawUtils.saffronColor).apply { textAlign = Paint.Align.CENTER }
        c1.drawText(kundli.details.name, PdfDrawUtils.PAGE_W / 2f, y1 + 42f, nameP)
        val placeDisplay = listOf(kundli.details.placeName, kundli.details.stateName).filter { it.isNotBlank() }.distinct().joinToString(", ")
        c1.drawText("Date of Birth: ${kundli.details.dateString()}   •   Time: ${kundli.details.timeString()}", PdfDrawUtils.PAGE_W / 2f, y1 + 72f, metaP)
        val fitPlace = TextUtils.ellipsize("Place: $placeDisplay", TextPaint(metaP), PdfDrawUtils.CONTENT_W - 24f, TextUtils.TruncateAt.END).toString()
        c1.drawText(fitPlace, PdfDrawUtils.PAGE_W / 2f, y1 + 92f, metaP)
        val summaryLine = "Lagna: ${LocalizationManager.rashiName(lang, kundli.lagnaRashiIndex)}  |  Moon: ${LocalizationManager.rashiName(lang, kundli.moonRashiIndex)}  |  Nakshatra: ${LocalizationManager.nakshatraName(lang, kundli.moonNakshatraIndex)} (P${kundli.moonPada})"
        val fitSummary = TextUtils.ellipsize(summaryLine, TextPaint(hiP), PdfDrawUtils.CONTENT_W - 24f, TextUtils.TruncateAt.END).toString()
        c1.drawText(fitSummary, PdfDrawUtils.PAGE_W / 2f, y1 + 124f, hiP)
        c1.drawText("Ayanamsha: ${kundli.ayanamshaType.label} (${VedicMathEngine.formatDegreeDms(kundli.ayanamshaDegrees)})  •  Chart Style: ${chartStyle.name}", PdfDrawUtils.PAGE_W / 2f, y1 + 148f, Paint(metaP).apply { textSize = 9.2f; color = PdfDrawUtils.mutedColor })

        y1 += 206f
        PdfDrawUtils.drawSectionHeading(c1, "Table of Contents — Inside Your Report", PdfDrawUtils.MARGIN, y1)
        y1 += 16f
        val toc = listOf(
            "Page 1" to "Cover Page & Personal Birth Profile",
            "Page 2" to "Executive Life Snapshot & 4 Life Probability Meters",
            "Page 3" to "Visual Kundli Charts (D1 Lagna, D9 Navamsha, Moon & Bhav Chalit)",
            "Page 4" to "Planetary Table, Shadbala Strength & Sarvashtakavarga (337 Bindus)",
            "Page 5" to "Houses 1 to 6 Explained Simply (Self, Money, Effort, Home, Study, Job)",
            "Page 6" to "Houses 7 to 12 Explained Simply (Marriage, Luck, Career, Income, Foreign)",
            "Page 7" to "Planets 1 to 5 Deep Reading (Fayda, Kami & Daily Remedy)",
            "Page 8" to "Planets 6 to 9 Deep Reading (Fayda, Kami & Daily Remedy)",
            "Page 9" to "Yogas, Mangal Dosha Bhang, Sade Sati (2027–2037) & Gochar Impact",
            "Page 10" to "Mahadasha Life Timeline, Lal Kitab Upay & Lucky Guide"
        )
        toc.forEachIndexed { idx, (pg, desc) ->
            val ry = y1 + idx * 32f
            val bg = if (idx % 2 == 0) PdfDrawUtils.creamBg else Color.WHITE
            c1.drawRoundRect(RectF(PdfDrawUtils.MARGIN, ry, PdfDrawUtils.PAGE_W - PdfDrawUtils.MARGIN, ry + 26f), 5f, 5f, Paint().apply { color = bg })
            c1.drawRoundRect(RectF(PdfDrawUtils.MARGIN, ry, PdfDrawUtils.PAGE_W - PdfDrawUtils.MARGIN, ry + 26f), 5f, 5f, PdfDrawUtils.strokePaint)
            c1.drawText(pg, PdfDrawUtils.MARGIN + 10f, ry + 17f, Paint(PdfDrawUtils.smallTitle).apply { color = PdfDrawUtils.saffronColor })
            c1.drawText(desc, PdfDrawUtils.MARGIN + 68f, ry + 17f, Paint(PdfDrawUtils.labelMuted).apply { color = PdfDrawUtils.inkColor; textSize = 9.3f })
        }
        PdfDrawUtils.drawFooter(c1, footerText, 1, total)
        doc.finishPage(p1)

        // PAGE 2: Executive Life Snapshot & 4 Life Probability Meters
        val p2 = doc.startPage(PdfDocument.PageInfo.Builder(PdfDrawUtils.PAGE_W, PdfDrawUtils.PAGE_H, 2).create())
        PdfDrawUtils.drawCompactBanner(p2.canvas, "Executive Life Snapshot", "Your whole chart explained clearly in everyday language")
        var y2 = 72f
        y2 = PdfDrawUtils.drawInfoBox(p2.canvas, PdfDrawUtils.MARGIN, y2, PdfDrawUtils.CONTENT_W, LocalizationManager.tBilingual(lang, "summary_strengths", bilingual), summary.strengthsText, maxLines = 7)
        y2 = PdfDrawUtils.drawInfoBox(p2.canvas, PdfDrawUtils.MARGIN, y2, PdfDrawUtils.CONTENT_W, LocalizationManager.tBilingual(lang, "summary_growth", bilingual), summary.growthDriversText, maxLines = 6, accentBarColor = PdfDrawUtils.goodGreen)
        y2 = PdfDrawUtils.drawInfoBox(p2.canvas, PdfDrawUtils.MARGIN, y2, PdfDrawUtils.CONTENT_W, LocalizationManager.tBilingual(lang, "summary_challenges", bilingual), summary.challengesText, maxLines = 6, accentBarColor = PdfDrawUtils.warnAmber)
        y2 = PdfDrawUtils.drawInfoBox(p2.canvas, PdfDrawUtils.MARGIN, y2, PdfDrawUtils.CONTENT_W, "2027 Varshaphal Focus", summary.varshaphal2027, fillColor = PdfDrawUtils.softGoldBg, maxLines = 5)
        y2 += 6f
        y2 = drawMetersGrid(p2.canvas, y2, summary, lang, bilingual)
        PdfDrawUtils.drawInfoBox(p2.canvas, PdfDrawUtils.MARGIN, y2 + 6f, PdfDrawUtils.CONTENT_W, "How to Read This Report", "Every Sanskrit/Jyotish term in the coming pages is paired with simple everyday meaning. Remember: planets show weather patterns — your calm choices, honesty, and daily habits steer the journey.", fillColor = PdfDrawUtils.softGreenBg, accentBarColor = PdfDrawUtils.goodGreen, maxLines = 4)
        PdfDrawUtils.drawFooter(p2.canvas, footerText, 2, total)
        doc.finishPage(p2)

        // PAGE 3: 4 Visual Charts (D1, D9, Moon, Bhav Chalit)
        val p3 = doc.startPage(PdfDocument.PageInfo.Builder(PdfDrawUtils.PAGE_W, PdfDrawUtils.PAGE_H, 3).create())
        PdfDrawUtils.drawCompactBanner(p3.canvas, "Visual Vedic Charts (${chartStyle.name} Style)", "D1 Lagna • D9 Navamsha • Moon Chart • Bhav Chalit")
        var y3 = 72f
        drawDualCharts(p3.canvas, y3, kundli, lang, chartStyle, bilingual, false)
        y3 += 282f
        drawDualCharts(p3.canvas, y3, kundli, lang, chartStyle, bilingual, true)
        y3 += 284f
        PdfDrawUtils.drawInfoBox(p3.canvas, PdfDrawUtils.MARGIN, y3, PdfDrawUtils.CONTENT_W, "Understanding Your 4 Charts", "D1 Lagna shows overall life events. D9 Navamsha reveals inner strength, marriage, and results after age 30. Moon Chart shows your emotional mind and daily comfort. Bhav Chalit shows exact house-energy shifts of planets.", maxLines = 5)
        PdfDrawUtils.drawFooter(p3.canvas, footerText, 3, total)
        doc.finishPage(p3)

        // PAGE 4: Planetary Table + SAV 337 Grid + Shadbala Bars
        val p4 = doc.startPage(PdfDocument.PageInfo.Builder(PdfDrawUtils.PAGE_W, PdfDrawUtils.PAGE_H, 4).create())
        PdfDrawUtils.drawCompactBanner(p4.canvas, "Planetary Details, Shadbala & Ashtakavarga", "Exact degrees, KP lords, R (Retrograde), C (Combust), and House Points")
        var y4 = 70f
        y4 = drawPlanetsTable(p4.canvas, y4, kundli, summary, lang, bilingual)
        y4 += 14f
        y4 = drawSavGrid(p4.canvas, y4, summary, lang, bilingual)
        y4 += 12f
        y4 = drawShadbalaBars(p4.canvas, y4, summary, lang)
        drawMahadashaCompactGrid(p4.canvas, y4 + 6f, kundli, lang)
        PdfDrawUtils.drawFooter(p4.canvas, footerText, 4, total)
        doc.finishPage(p4)

        // PAGE 5: Houses 1–6 Explained Simply (auto page-break safe)
        val p5 = doc.startPage(PdfDocument.PageInfo.Builder(PdfDrawUtils.PAGE_W, PdfDrawUtils.PAGE_H, 5).create())
        val flow5 = PdfPageFlow(
            doc, p5, 5, total,
            "Your 12 Houses Explained Simply (Part 1: Houses 1–6)",
            "Plain-language meaning of Self, Wealth, Courage, Home, Study & Job",
            footerText
        )
        PdfDrawUtils.drawCompactBanner(flow5.page.canvas, "Your 12 Houses Explained Simply (Part 1: Houses 1–6)", "Plain-language meaning of Self, Wealth, Courage, Home, Study & Job")
        drawHousesPage(flow5, summary.houseReadings.take(6), lang)
        flow5.finishCurrent()
        var nextPage = flow5.pageNum + 1

        // PAGE 6: Houses 7–12 Explained Simply (auto page-break safe)
        val p6 = doc.startPage(PdfDocument.PageInfo.Builder(PdfDrawUtils.PAGE_W, PdfDrawUtils.PAGE_H, nextPage).create())
        val flow6 = PdfPageFlow(
            doc, p6, nextPage, maxOf(total, nextPage),
            "Your 12 Houses Explained Simply (Part 2: Houses 7–12)",
            "Plain-language meaning of Marriage, Changes, Luck, Career, Income & Peace",
            footerText
        )
        PdfDrawUtils.drawCompactBanner(flow6.page.canvas, "Your 12 Houses Explained Simply (Part 2: Houses 7–12)", "Plain-language meaning of Marriage, Changes, Luck, Career, Income & Peace")
        drawHousesPage(flow6, summary.houseReadings.drop(6).take(6), lang)
        flow6.finishCurrent()
        nextPage = flow6.pageNum + 1

        // PAGE 7: Planets 1–5 Deep Reading (auto page-break safe)
        val p7 = doc.startPage(PdfDocument.PageInfo.Builder(PdfDrawUtils.PAGE_W, PdfDrawUtils.PAGE_H, nextPage).create())
        val flow7 = PdfPageFlow(
            doc, p7, nextPage, maxOf(total, nextPage),
            "9 Planets Deep Reading (Part 1: Sun to Jupiter)",
            "What helps you (Fayda), what slows you (Kami), and 1 simple daily remedy",
            footerText
        )
        PdfDrawUtils.drawCompactBanner(flow7.page.canvas, "9 Planets Deep Reading (Part 1: Sun to Jupiter)", "What helps you (Fayda), what slows you (Kami), and 1 simple daily remedy")
        drawPlanetsDeepPage(flow7, summary.planetReadings.take(5), lang)
        flow7.finishCurrent()
        nextPage = flow7.pageNum + 1

        // PAGE 8: Planets 6–9 Deep Reading (auto page-break safe)
        val p8 = doc.startPage(PdfDocument.PageInfo.Builder(PdfDrawUtils.PAGE_W, PdfDrawUtils.PAGE_H, nextPage).create())
        val flow8 = PdfPageFlow(
            doc, p8, nextPage, maxOf(total, nextPage),
            "9 Planets Deep Reading (Part 2: Venus to Ketu)",
            "Plain-language strengths, cautions, and gentle everyday remedies",
            footerText
        )
        PdfDrawUtils.drawCompactBanner(flow8.page.canvas, "9 Planets Deep Reading (Part 2: Venus to Ketu)", "Plain-language strengths, cautions, and gentle everyday remedies")
        drawPlanetsDeepPage(flow8, summary.planetReadings.drop(5).take(4), lang)
        val noteText = "A Vakri (retrograde) planet works inward—it may ask you to try twice before giving even stronger results. An Ast (combust) planet sits close to the Sun and simply needs patience and steady habits to shine fully."
        flow8.ensureSpace(PdfDrawUtils.measureInfoBoxHeight(PdfDrawUtils.CONTENT_W, noteText, maxLines = 6))
        PdfDrawUtils.drawInfoBox(flow8.page.canvas, PdfDrawUtils.MARGIN, flow8.y + 4f, PdfDrawUtils.CONTENT_W, "Note on Retrograde (Vakri) & Combust (Ast) Planets", noteText, fillColor = PdfDrawUtils.softGoldBg, maxLines = 6)
        flow8.finishCurrent()
        nextPage = flow8.pageNum + 1

        // PAGE 9: Yogas, Mangal Dosha Bhang, Sade Sati 2027-2037 & Gochar Impact
        val p9 = doc.startPage(PdfDocument.PageInfo.Builder(PdfDrawUtils.PAGE_W, PdfDrawUtils.PAGE_H, nextPage).create())
        val flow9 = PdfPageFlow(
            doc, p9, nextPage, maxOf(total, nextPage),
            "Yogas, Doshas, Sade Sati (2027–2037) & Transits",
            "Clear truth with cancellation rules — zero fear, practical guidance",
            footerText,
            y = 70f
        )
        PdfDrawUtils.drawCompactBanner(flow9.page.canvas, "Yogas, Doshas, Sade Sati (2027–2037) & Transits", "Clear truth with cancellation rules — zero fear, practical guidance")
        flow9.y = drawYogasGrid(flow9.page.canvas, flow9.y, summary, lang, bilingual)
        flow9.ensureSpace(80f)
        flow9.y = drawMangalBhangBox(flow9.page.canvas, flow9.y + 4f, summary)
        flow9.ensureSpace(140f)
        flow9.y = drawSadeSatiSection(flow9.page.canvas, flow9.y + 4f, summary)
        flow9.ensureSpace(140f)
        drawGocharImpactSection(flow9.page.canvas, flow9.y + 6f, summary, lang)
        flow9.finishCurrent()
        nextPage = flow9.pageNum + 1

        // PAGE 10: Mahadasha Timeline + Lal Kitab Upay + Lucky Guide (auto page-break safe)
        val p10 = doc.startPage(PdfDocument.PageInfo.Builder(PdfDrawUtils.PAGE_W, PdfDrawUtils.PAGE_H, nextPage).create())
        val flow10 = PdfPageFlow(
            doc, p10, nextPage, maxOf(total, nextPage),
            "Life Timeline, Lal Kitab Upay & Lucky Guide",
            "Current & upcoming Mahadasha roadmap plus safe daily remedies",
            footerText,
            y = 68f
        )
        PdfDrawUtils.drawCompactBanner(flow10.page.canvas, "Life Timeline, Lal Kitab Upay & Lucky Guide", "Current & upcoming Mahadasha roadmap plus safe daily remedies")
        drawDashaSection(flow10, summary, lang, bilingual, maxItems = 4)
        flow10.ensureSpace(120f)
        flow10.y = drawLalKitabCompact(flow10.page.canvas, flow10.y + 4f, summary, lang, bilingual)
        flow10.ensureSpace(95f)
        drawLuckyGuideFull(flow10.page.canvas, flow10.y + 6f, summary)
        flow10.finishCurrent()
    }

    fun generateMilanPdf(
        context: Context,
        milan: MilanResult,
        lang: AppLanguage,
        chartStyle: ChartStyle,
        bilingual: Boolean,
        panditBranding: PanditBranding
    ): File {
        PdfDrawUtils.initFonts(context, lang)
        val doc = PdfDocument()
        try {
        val isWhiteLabel = panditBranding.enabled && panditBranding.shopName.isNotBlank()
        val footerText = if (isWhiteLabel) PdfDrawUtils.FOOTER_WHITE_LABEL else PdfDrawUtils.FOOTER_DEFAULT
        val headerTitle = if (isWhiteLabel) panditBranding.shopName else "DS Kundli Pro"
        val panditMeta = if (isWhiteLabel) {
            listOf(panditBranding.city, panditBranding.phoneNumber).filter { it.isNotBlank() }.joinToString("  •  ")
        } else {
            "Powered by DS WebCraft  •  dswebcraft.pages.dev"
        }

        // Page 1: Ashtakoot + 4 Compatibility Bars + Mangal Bhang + Remedies
        val p1 = doc.startPage(PdfDocument.PageInfo.Builder(PdfDrawUtils.PAGE_W, PdfDrawUtils.PAGE_H, 1).create())
        val c = p1.canvas
        PdfDrawUtils.drawMagazineHeader(
            c, headerTitle,
            LocalizationManager.tBilingual(lang, "milan_title", bilingual),
            "${milan.boyDetails.name}  &  ${milan.girlDetails.name}",
            panditMeta
        )

        var y = 112f
        val scoreCard = RectF(PdfDrawUtils.MARGIN, y, PdfDrawUtils.PAGE_W - PdfDrawUtils.MARGIN, y + 72f)
        c.drawRoundRect(scoreCard, 10f, 10f, PdfDrawUtils.boxPaint)
        c.drawRoundRect(scoreCard, 10f, 10f, PdfDrawUtils.strokePaint)
        val titleP = PdfDrawUtils.sansBold(16.5f, PdfDrawUtils.saffronColor)
        c.drawText("${LocalizationManager.tBilingual(lang, "ashtakoot_score", bilingual)}: ${milan.totalScore} / 36  (${LocalizationManager.verdictLabel(lang, milan.verdictKey)})", PdfDrawUtils.MARGIN + 14f, y + 26f, titleP)
        c.drawText("${milan.boyDetails.name}: ${LocalizationManager.rashiName(lang, milan.boyKundli.moonRashiIndex)} • ${LocalizationManager.nakshatraName(lang, milan.boyKundli.moonNakshatraIndex)}  |  ${milan.boyDetails.dateString()}", PdfDrawUtils.MARGIN + 14f, y + 46f, PdfDrawUtils.labelMuted)
        c.drawText("${milan.girlDetails.name}: ${LocalizationManager.rashiName(lang, milan.girlKundli.moonRashiIndex)} • ${LocalizationManager.nakshatraName(lang, milan.girlKundli.moonNakshatraIndex)}  |  ${milan.girlDetails.dateString()}", PdfDrawUtils.MARGIN + 14f, y + 61f, PdfDrawUtils.labelMuted)

        y += 86f
        // Ashtakoot 36-pt table
        val headBg = Paint().apply { color = PdfDrawUtils.saffronColor }
        c.drawRect(PdfDrawUtils.MARGIN, y, PdfDrawUtils.PAGE_W - PdfDrawUtils.MARGIN, y + 22f, headBg)
        val hTxt = PdfDrawUtils.sansBold(9.1f, Color.WHITE)
        c.drawText("Koota", PdfDrawUtils.MARGIN + 10f, y + 14.5f, hTxt)
        c.drawText(milan.boyDetails.name.take(14), PdfDrawUtils.MARGIN + 150f, y + 14.5f, hTxt)
        c.drawText(milan.girlDetails.name.take(14), PdfDrawUtils.MARGIN + 275f, y + 14.5f, hTxt)
        c.drawText("Score", PdfDrawUtils.MARGIN + 405f, y + 14.5f, hTxt)
        c.drawText("Max", PdfDrawUtils.MARGIN + 470f, y + 14.5f, hTxt)
        y += 22f
        val rowP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = PdfDrawUtils.inkColor; textSize = 9.2f }
        milan.kootas.forEachIndexed { idx, k ->
            val bg = if (idx % 2 == 0) Color.WHITE else PdfDrawUtils.creamBg
            c.drawRect(PdfDrawUtils.MARGIN, y, PdfDrawUtils.PAGE_W - PdfDrawUtils.MARGIN, y + 24f, Paint().apply { color = bg })
            c.drawLine(PdfDrawUtils.MARGIN, y + 24f, PdfDrawUtils.PAGE_W - PdfDrawUtils.MARGIN, y + 24f, PdfDrawUtils.strokePaint)
            c.drawText(LocalizationManager.kootaName(lang, k.key), PdfDrawUtils.MARGIN + 10f, y + 15.5f, rowP)
            c.drawText(k.boyAttr, PdfDrawUtils.MARGIN + 150f, y + 15.5f, rowP)
            c.drawText(k.girlAttr, PdfDrawUtils.MARGIN + 275f, y + 15.5f, rowP)
            c.drawText("${k.obtained}", PdfDrawUtils.MARGIN + 405f, y + 15.5f, rowP)
            c.drawText("${k.maxScore.toInt()}", PdfDrawUtils.MARGIN + 470f, y + 15.5f, rowP)
            y += 24f
        }

        // 4 Compatibility Bars
        y += 18f
        PdfDrawUtils.drawSectionHeading(c, "4-Area Relationship Harmony", PdfDrawUtils.MARGIN, y)
        y += 8f
        val bars = listOf(
            "Mind / Emotional" to milan.compatibilityBars.emotionalPercent,
            "Family Bonding" to milan.compatibilityBars.familyPercent,
            "Finances & Growth" to milan.compatibilityBars.financesPercent,
            "Career Support" to milan.compatibilityBars.careerPercent
        )
        val colW = (PdfDrawUtils.CONTENT_W - 12f) / 2f
        bars.forEachIndexed { idx, (label, pct) ->
            val mx = PdfDrawUtils.MARGIN + (idx % 2) * (colW + 12f)
            val my = y + (idx / 2) * 38f
            c.drawRoundRect(RectF(mx, my, mx + colW, my + 32f), 6f, 6f, PdfDrawUtils.boxPaint)
            c.drawRoundRect(RectF(mx, my, mx + colW, my + 32f), 6f, 6f, PdfDrawUtils.strokePaint)
            c.drawText(label, mx + 9f, my + 13f, Paint(PdfDrawUtils.smallTitle).apply { textSize = 8.6f })
            c.drawText("$pct%", mx + colW - 9f, my + 13f, Paint(PdfDrawUtils.smallTitle).apply { color = PdfDrawUtils.saffronColor; textAlign = Paint.Align.RIGHT })
            val track = RectF(mx + 9f, my + 19f, mx + colW - 9f, my + 25f)
            c.drawRoundRect(track, 3f, 3f, Paint().apply { color = Color.rgb(235, 222, 204) })
            val fillRight = track.left + track.width() * (pct.coerceIn(0, 100) / 100f)
            c.drawRoundRect(RectF(track.left, track.top, fillRight, track.bottom), 3f, 3f, Paint().apply { color = if (pct >= 70) PdfDrawUtils.goodGreen else PdfDrawUtils.saffronColor })
        }
        y += 88f

        // Mangal Dosha cancellation check
        val mColor = if (milan.mangalDosha.isCancelled) PdfDrawUtils.goodGreen else PdfDrawUtils.warnAmber
        val mBg = if (milan.mangalDosha.isCancelled) PdfDrawUtils.softGreenBg else PdfDrawUtils.softWarnBg
        y = PdfDrawUtils.drawInfoBox(
            c, PdfDrawUtils.MARGIN, y, PdfDrawUtils.CONTENT_W,
            "Mangal Dosha Check — ${if (milan.mangalDosha.isCancelled) "Balanced / Cancelled" else "Attention Needed"}",
            "${milan.boyDetails.name}: ${if (milan.mangalDosha.isBoyManglik) "Manglik (H${milan.mangalDosha.boyHouse})" else "Non-Manglik"}  •  ${milan.girlDetails.name}: ${if (milan.mangalDosha.isGirlManglik) "Manglik (H${milan.mangalDosha.girlHouse})" else "Non-Manglik"}\n${milan.mangalCancellationReason}",
            fillColor = mBg, accentBarColor = mColor, maxLines = 5
        )
        PdfDrawUtils.drawInfoBox(
            c, PdfDrawUtils.MARGIN, y + 2f, PdfDrawUtils.CONTENT_W,
            "Nadi & Bhakoot Plain-Language Guidance",
            milan.nadiBhakootRemedy,
            fillColor = PdfDrawUtils.softGoldBg, accentBarColor = PdfDrawUtils.goldColor, maxLines = 5
        )
        PdfDrawUtils.drawFooter(c, footerText, 1, 2)
        doc.finishPage(p1)

        // Page 2: Side-by-side D1 & D9 Charts for Both Partners
        val p2 = doc.startPage(PdfDocument.PageInfo.Builder(PdfDrawUtils.PAGE_W, PdfDrawUtils.PAGE_H, 2).create())
        PdfDrawUtils.drawCompactBanner(
            p2.canvas,
            "Side-by-Side Chart Comparison (${chartStyle.name} Style)",
            "${milan.boyDetails.name} vs ${milan.girlDetails.name} — D1 Lagna & D9 Navamsha"
        )
        var yc = 74f
        val cs = 248f
        PdfDrawUtils.drawSectionHeading(p2.canvas, "${milan.boyDetails.name} — D1 Lagna", PdfDrawUtils.MARGIN, yc)
        PdfDrawUtils.drawSectionHeading(p2.canvas, "${milan.girlDetails.name} — D1 Lagna", PdfDrawUtils.PAGE_W - PdfDrawUtils.MARGIN - cs, yc)
        yc += 8f
        PdfDrawUtils.drawChart(
            p2.canvas, RectF(PdfDrawUtils.MARGIN, yc, PdfDrawUtils.MARGIN + cs, yc + cs),
            milan.boyKundli.lagnaRashiIndex,
            milan.boyKundli.planets.map { it.rashiIndex to PdfDrawUtils.formatPlanetTag(lang, it.planet.index, it.isRetrograde) },
            lang, chartStyle
        )
        PdfDrawUtils.drawChart(
            p2.canvas, RectF(PdfDrawUtils.PAGE_W - PdfDrawUtils.MARGIN - cs, yc, PdfDrawUtils.PAGE_W - PdfDrawUtils.MARGIN, yc + cs),
            milan.girlKundli.lagnaRashiIndex,
            milan.girlKundli.planets.map { it.rashiIndex to PdfDrawUtils.formatPlanetTag(lang, it.planet.index, it.isRetrograde) },
            lang, chartStyle
        )
        yc += cs + 28f
        PdfDrawUtils.drawSectionHeading(p2.canvas, "${milan.boyDetails.name} — D9 Navamsha", PdfDrawUtils.MARGIN, yc)
        PdfDrawUtils.drawSectionHeading(p2.canvas, "${milan.girlDetails.name} — D9 Navamsha", PdfDrawUtils.PAGE_W - PdfDrawUtils.MARGIN - cs, yc)
        yc += 8f
        PdfDrawUtils.drawChart(
            p2.canvas, RectF(PdfDrawUtils.MARGIN, yc, PdfDrawUtils.MARGIN + cs, yc + cs),
            milan.boyKundli.lagnaNavamshaRashiIndex,
            milan.boyKundli.planets.map { it.navamshaRashiIndex to PdfDrawUtils.formatPlanetTag(lang, it.planet.index, it.isRetrograde) },
            lang, chartStyle
        )
        PdfDrawUtils.drawChart(
            p2.canvas, RectF(PdfDrawUtils.PAGE_W - PdfDrawUtils.MARGIN - cs, yc, PdfDrawUtils.PAGE_W - PdfDrawUtils.MARGIN, yc + cs),
            milan.girlKundli.lagnaNavamshaRashiIndex,
            milan.girlKundli.planets.map { it.navamshaRashiIndex to PdfDrawUtils.formatPlanetTag(lang, it.planet.index, it.isRetrograde) },
            lang, chartStyle
        )
        yc += cs + 24f
        PdfDrawUtils.drawInfoBox(
            p2.canvas, PdfDrawUtils.MARGIN, yc, PdfDrawUtils.CONTENT_W,
            "Note for Both Families",
            "Guna Milan scores are one helpful guide among many. Mutual respect, shared values, kindness, and calm communication create the strongest foundation for a happy married life.",
            fillColor = PdfDrawUtils.softGreenBg, accentBarColor = PdfDrawUtils.goodGreen, maxLines = 4
        )
        PdfDrawUtils.drawFooter(p2.canvas, footerText, 2, 2)
        doc.finishPage(p2)

        val safeBoy = milan.boyDetails.name.replace(Regex("[^a-zA-Z0-9_]"), "_").ifBlank { "Boy" }
        val safeGirl = milan.girlDetails.name.replace(Regex("[^a-zA-Z0-9_]"), "_").ifBlank { "Girl" }
        return PdfDrawUtils.saveDocument(context, doc, "DS_Milan_${safeBoy}_${safeGirl}.pdf")
        } finally {
            doc.close()
        }
    }

    // ==================== Reusable Section Renderers ====================

    private fun drawBirthMetaCard(c: Canvas, y: Float, kundli: KundliResult, lang: AppLanguage, bilingual: Boolean): Float {
        val rect = RectF(PdfDrawUtils.MARGIN, y, PdfDrawUtils.PAGE_W - PdfDrawUtils.MARGIN, y + 72f)
        c.drawRoundRect(rect, 10f, 10f, PdfDrawUtils.boxPaint)
        c.drawRoundRect(rect, 10f, 10f, PdfDrawUtils.strokePaint)
        c.drawRoundRect(RectF(PdfDrawUtils.MARGIN, y, PdfDrawUtils.MARGIN + 5f, y + 72f), 4f, 4f, Paint().apply { color = PdfDrawUtils.goldColor })
        val place = listOf(kundli.details.placeName, kundli.details.stateName).filter { it.isNotBlank() }.distinct().joinToString(", ")
        c.drawText("${kundli.details.name}  •  ${LocalizationManager.tBilingual(lang, "dob", bilingual)}: ${kundli.details.dateString()}  •  ${kundli.details.timeString()}", PdfDrawUtils.MARGIN + 14f, y + 20f, PdfDrawUtils.smallTitle)
        c.drawText("$place (${String.format(Locale.US, "%.2f", kundli.details.latitude)}°N, ${String.format(Locale.US, "%.2f", kundli.details.longitude)}°E)", PdfDrawUtils.MARGIN + 14f, y + 36f, PdfDrawUtils.labelMuted)
        c.drawText("Lagna: ${LocalizationManager.rashiName(lang, kundli.lagnaRashiIndex)}  |  Moon: ${LocalizationManager.rashiName(lang, kundli.moonRashiIndex)}  |  Nakshatra: ${LocalizationManager.nakshatraName(lang, kundli.moonNakshatraIndex)} (P${kundli.moonPada})", PdfDrawUtils.MARGIN + 14f, y + 54f, Paint(PdfDrawUtils.smallTitle).apply { color = PdfDrawUtils.saffronColor; textSize = 9f })
        return y + 86f
    }

    private fun drawDualCharts(
        c: Canvas, y: Float, kundli: KundliResult, lang: AppLanguage,
        style: ChartStyle, bilingual: Boolean, secondPair: Boolean
    ) {
        val cs = 248f
        val leftR = RectF(PdfDrawUtils.MARGIN, y + 8f, PdfDrawUtils.MARGIN + cs, y + 8f + cs)
        val rightR = RectF(PdfDrawUtils.PAGE_W - PdfDrawUtils.MARGIN - cs, y + 8f, PdfDrawUtils.PAGE_W - PdfDrawUtils.MARGIN, y + 8f + cs)
        if (!secondPair) {
            PdfDrawUtils.drawSectionHeading(c, LocalizationManager.tBilingual(lang, "d1_lagna", bilingual), PdfDrawUtils.MARGIN, y)
            PdfDrawUtils.drawSectionHeading(c, LocalizationManager.tBilingual(lang, "d9_navamsha", bilingual), rightR.left, y)
            PdfDrawUtils.drawChart(c, leftR, kundli.lagnaRashiIndex, kundli.planets.map { it.rashiIndex to PdfDrawUtils.formatPlanetTag(lang, it.planet.index, it.isRetrograde) }, lang, style)
            PdfDrawUtils.drawChart(c, rightR, kundli.lagnaNavamshaRashiIndex, kundli.planets.map { it.navamshaRashiIndex to PdfDrawUtils.formatPlanetTag(lang, it.planet.index, it.isRetrograde) }, lang, style)
        } else {
            PdfDrawUtils.drawSectionHeading(c, "Moon Chart (Chandra)", PdfDrawUtils.MARGIN, y)
            PdfDrawUtils.drawSectionHeading(c, "Bhav Chalit (Approx)", rightR.left, y)
            PdfDrawUtils.drawChart(c, leftR, kundli.moonRashiIndex, kundli.planets.map { it.rashiIndex to PdfDrawUtils.formatPlanetTag(lang, it.planet.index, it.isRetrograde) }, lang, style)
            val bhavItems = kundli.planets.map {
                val shift = if (it.degreeInRashi < 3.0) -1 else if (it.degreeInRashi > 27.0) 1 else 0
                ((it.rashiIndex + shift + 12) % 12) to PdfDrawUtils.formatPlanetTag(lang, it.planet.index, it.isRetrograde)
            }
            PdfDrawUtils.drawChart(c, rightR, kundli.lagnaRashiIndex, bhavItems, lang, style)
        }
    }

    private fun drawPlanetsTable(c: Canvas, startY: Float, kundli: KundliResult, summary: LifeSummaryReport, lang: AppLanguage, bilingual: Boolean): Float {
        var y = startY
        PdfDrawUtils.drawSectionHeading(c, LocalizationManager.tBilingual(lang, "tab_planets", bilingual), PdfDrawUtils.MARGIN, y)
        y += 8f
        val cols = floatArrayOf(PdfDrawUtils.MARGIN, PdfDrawUtils.MARGIN + 68f, PdfDrawUtils.MARGIN + 132f, PdfDrawUtils.MARGIN + 190f, PdfDrawUtils.MARGIN + 278f, PdfDrawUtils.MARGIN + 306f, PdfDrawUtils.MARGIN + 346f, PdfDrawUtils.MARGIN + 485f)
        c.drawRect(PdfDrawUtils.MARGIN, y, PdfDrawUtils.PAGE_W - PdfDrawUtils.MARGIN, y + 21f, Paint().apply { color = PdfDrawUtils.saffronColor })
        val ht = PdfDrawUtils.sansBold(8.2f, Color.WHITE)
        c.drawText("Planet", cols[0] + 5f, y + 14f, ht)
        c.drawText("Rashi", cols[1] + 2f, y + 14f, ht)
        c.drawText("Degree", cols[2] + 2f, y + 14f, ht)
        c.drawText("Nakshatra", cols[3] + 2f, y + 14f, ht)
        c.drawText("H", cols[4] + 3f, y + 14f, ht)
        c.drawText("R/C", cols[5] + 2f, y + 14f, ht)
        c.drawText("KP (S / St / Sub)", cols[6] + 2f, y + 14f, ht)
        c.drawText("Bal%", cols[7] + 2f, y + 14f, ht)
        y += 21f
        val rt = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = PdfDrawUtils.inkColor; textSize = 8.0f }
        val sbMap = summary.shadbala.associateBy { it.planet }
        kundli.planets.forEachIndexed { idx, p ->
            c.drawRect(PdfDrawUtils.MARGIN, y, PdfDrawUtils.PAGE_W - PdfDrawUtils.MARGIN, y + 20f, Paint().apply { color = if (idx % 2 == 0) Color.WHITE else PdfDrawUtils.creamBg })
            c.drawLine(PdfDrawUtils.MARGIN, y + 20f, PdfDrawUtils.PAGE_W - PdfDrawUtils.MARGIN, y + 20f, PdfDrawUtils.strokePaint)
            val sb = sbMap[p.planet]?.score ?: 50
            val flags = buildList { if (p.isRetrograde) add("R"); if (p.isCombust) add("C") }.joinToString("/").ifEmpty { "D" }
            c.drawText(LocalizationManager.planetName(lang, p.planet), cols[0] + 5f, y + 13.5f, rt)
            c.drawText(LocalizationManager.rashiName(lang, p.rashiIndex), cols[1] + 2f, y + 13.5f, rt)
            c.drawText(VedicMathEngine.formatDegreeDms(p.degreeInRashi), cols[2] + 2f, y + 13.5f, rt)
            c.drawText("${LocalizationManager.nakshatraName(lang, p.nakshatraIndex)} P${p.pada}", cols[3] + 2f, y + 13.5f, rt)
            c.drawText("${p.houseFromLagna}", cols[4] + 3f, y + 13.5f, rt)
            c.drawText(flags, cols[5] + 2f, y + 13.5f, Paint(rt).apply { color = if (p.isCombust || p.isRetrograde) PdfDrawUtils.warnAmber else PdfDrawUtils.mutedColor })
            c.drawText("${p.signLord.symbol} / ${p.starLord.symbol} / ${p.subLord.symbol}", cols[6] + 2f, y + 13.5f, rt)
            c.drawText("$sb%", cols[7] + 2f, y + 13.5f, Paint(rt).apply { color = if (sb >= 65) PdfDrawUtils.goodGreen else if (sb < 42) PdfDrawUtils.warnAmber else PdfDrawUtils.inkColor })
            y += 20f
        }
        return y
    }

    private fun drawMetersGrid(c: Canvas, startY: Float, summary: LifeSummaryReport, lang: AppLanguage, bilingual: Boolean): Float {
        PdfDrawUtils.drawSectionHeading(c, LocalizationManager.tBilingual(lang, "life_meters", bilingual), PdfDrawUtils.MARGIN, startY)
        val y = startY + 8f
        val colW = (PdfDrawUtils.CONTENT_W - 12f) / 2f
        val trackP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(235, 222, 204) }
        val fillP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = PdfDrawUtils.saffronColor }
        summary.meters.take(4).forEachIndexed { idx, m ->
            val mx = PdfDrawUtils.MARGIN + (idx % 2) * (colW + 12f)
            val my = y + (idx / 2) * 58f
            c.drawRoundRect(RectF(mx, my, mx + colW, my + 50f), 7f, 7f, PdfDrawUtils.boxPaint)
            c.drawRoundRect(RectF(mx, my, mx + colW, my + 50f), 7f, 7f, PdfDrawUtils.strokePaint)
            c.drawText(m.title, mx + 9f, my + 14f, Paint(PdfDrawUtils.smallTitle).apply { textSize = 8.6f })
            c.drawText("${m.percent}%", mx + colW - 9f, my + 14f, Paint(PdfDrawUtils.smallTitle).apply { color = PdfDrawUtils.saffronColor; textAlign = Paint.Align.RIGHT })
            val bl = mx + 9f; val br = mx + colW - 9f
            c.drawRoundRect(RectF(bl, my + 20f, br, my + 26f), 3f, 3f, trackP)
            c.drawRoundRect(RectF(bl, my + 20f, bl + (br - bl) * (m.percent / 100f), my + 26f), 3f, 3f, fillP)
            PdfDrawUtils.drawWrappedText(c, m.reason, bl, my + 30f, br - bl, PdfDrawUtils.mutedTp, maxLines = 2)
        }
        return y + 122f
    }

    private fun drawYogasGrid(c: Canvas, startY: Float, summary: LifeSummaryReport, lang: AppLanguage, bilingual: Boolean): Float {
        PdfDrawUtils.drawSectionHeading(c, LocalizationManager.tBilingual(lang, "yogas_doshas", bilingual), PdfDrawUtils.MARGIN, startY)
        val y = startY + 8f
        val colW = (PdfDrawUtils.CONTENT_W - 10f) / 2f
        summary.yogasAndDoshas.take(6).forEachIndexed { idx, item ->
            val yx = PdfDrawUtils.MARGIN + (idx % 2) * (colW + 10f)
            val yy = y + (idx / 2) * 52f
            val dotColor = when { !item.isPresent -> PdfDrawUtils.mutedColor; item.isDosha -> PdfDrawUtils.warnAmber; else -> PdfDrawUtils.goodGreen }
            c.drawRoundRect(RectF(yx, yy, yx + colW, yy + 46f), 6f, 6f, PdfDrawUtils.boxPaint)
            c.drawRoundRect(RectF(yx, yy, yx + colW, yy + 46f), 6f, 6f, PdfDrawUtils.strokePaint)
            c.drawCircle(yx + 10f, yy + 13f, 3.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = dotColor })
            c.drawText(item.title, yx + 19f, yy + 15f, Paint(PdfDrawUtils.smallTitle).apply { textSize = 8.4f })
            c.drawText(item.severityLabel, yx + colW - 8f, yy + 15f, Paint(PdfDrawUtils.labelMuted).apply { textSize = 7.3f; color = dotColor; textAlign = Paint.Align.RIGHT })
            PdfDrawUtils.drawWrappedText(c, item.description, yx + 9f, yy + 20f, colW - 18f, PdfDrawUtils.mutedTp, maxLines = 2)
        }
        return y + ((summary.yogasAndDoshas.take(6).size + 1) / 2) * 52f + 6f
    }

    private fun drawMangalBhangBox(c: Canvas, y: Float, summary: LifeSummaryReport): Float {
        val color = when (summary.mangalDoshaStatus) {
            "None", "Cancelled" -> PdfDrawUtils.goodGreen
            else -> PdfDrawUtils.warnAmber
        }
        val bg = if (color == PdfDrawUtils.goodGreen) PdfDrawUtils.softGreenBg else PdfDrawUtils.softWarnBg
        return PdfDrawUtils.drawInfoBox(
            c, PdfDrawUtils.MARGIN, y, PdfDrawUtils.CONTENT_W,
            "Mangal Dosha Cancellation (Bhang) Check: ${summary.mangalDoshaStatus}",
            summary.mangalDoshaReason.ifBlank { "Balanced Mars energy — no major dosha concern." },
            fillColor = bg, accentBarColor = color, maxLines = 4
        )
    }

    private fun drawSadeSatiSection(c: Canvas, startY: Float, summary: LifeSummaryReport): Float {
        PdfDrawUtils.drawSectionHeading(c, "Sade Sati & Dhaiya 10-Year Timeline (2027–2037)", PdfDrawUtils.MARGIN, startY)
        var y = startY + 8f
        summary.sadeSatiTimeline.take(4).forEach { item ->
            val bg = if (item.status == "Current") PdfDrawUtils.softGoldBg else PdfDrawUtils.creamBg
            y = PdfDrawUtils.drawInfoBox(
                c, PdfDrawUtils.MARGIN, y, PdfDrawUtils.CONTENT_W,
                "${item.periodLabel}  •  ${item.phaseName}  [${item.status}]",
                item.explanation,
                fillColor = bg,
                accentBarColor = if (item.status == "Current") PdfDrawUtils.saffronColor else PdfDrawUtils.goldColor,
                maxLines = 2
            )
        }
        return y
    }

    private fun drawGocharImpactSection(c: Canvas, startY: Float, summary: LifeSummaryReport, lang: AppLanguage): Float {
        PdfDrawUtils.drawSectionHeading(c, "Personalized Gochar (Transit) Impact vs. Moon Sign", PdfDrawUtils.MARGIN, startY)
        var y = startY + 8f
        val colW = (PdfDrawUtils.CONTENT_W - 10f) / 2f
        summary.gocharImpacts.take(4).forEachIndexed { idx, item ->
            val gx = PdfDrawUtils.MARGIN + (idx % 2) * (colW + 10f)
            val gy = y + (idx / 2) * 58f
            val badgeCol = when (item.badge) {
                "Good" -> PdfDrawUtils.goodGreen
                "Caution" -> PdfDrawUtils.warnAmber
                else -> PdfDrawUtils.goldColor
            }
            c.drawRoundRect(RectF(gx, gy, gx + colW, gy + 51f), 6f, 6f, PdfDrawUtils.boxPaint)
            c.drawRoundRect(RectF(gx, gy, gx + colW, gy + 51f), 6f, 6f, PdfDrawUtils.strokePaint)
            c.drawText("${LocalizationManager.planetName(lang, item.planet)} (H${item.houseFromMoon})", gx + 9f, gy + 15f, Paint(PdfDrawUtils.smallTitle).apply { textSize = 8.4f })
            c.drawText(item.badge, gx + colW - 9f, gy + 15f, Paint(PdfDrawUtils.smallTitle).apply { color = badgeCol; textSize = 8f; textAlign = Paint.Align.RIGHT })
            PdfDrawUtils.drawWrappedText(c, item.takeaway, gx + 9f, gy + 21f, colW - 18f, PdfDrawUtils.mutedTp, maxLines = 2)
        }
        return y + 124f
    }

    private fun drawSavGrid(c: Canvas, startY: Float, summary: LifeSummaryReport, lang: AppLanguage, bilingual: Boolean): Float {
        val totalBindus = summary.savScores.sum()
        PdfDrawUtils.drawSectionHeading(c, "${LocalizationManager.tBilingual(lang, "sav_grid", bilingual)} — Total: $totalBindus Bindus (Avg 28)", PdfDrawUtils.MARGIN, startY)
        val y = startY + 8f
        val savW = (PdfDrawUtils.CONTENT_W - 20f) / 6f
        summary.savScores.take(12).forEachIndexed { idx, pts ->
            val sx = PdfDrawUtils.MARGIN + (idx % 6) * (savW + 4f)
            val sy = y + (idx / 6) * 34f
            val strong = pts >= 28
            c.drawRoundRect(RectF(sx, sy, sx + savW, sy + 29f), 5f, 5f, Paint().apply { color = if (strong) PdfDrawUtils.softGreenBg else PdfDrawUtils.creamBg })
            c.drawRoundRect(RectF(sx, sy, sx + savW, sy + 29f), 5f, 5f, PdfDrawUtils.strokePaint)
            c.drawText("H${idx + 1}", sx + 7f, sy + 12f, PdfDrawUtils.labelMuted)
            c.drawText("$pts", sx + savW - 8f, sy + 21f, Paint(PdfDrawUtils.smallTitle).apply { textSize = 11f; color = if (strong) PdfDrawUtils.goodGreen else PdfDrawUtils.inkColor; textAlign = Paint.Align.RIGHT })
        }
        return y + 76f
    }

    private fun drawShadbalaBars(c: Canvas, startY: Float, summary: LifeSummaryReport, lang: AppLanguage): Float {
        PdfDrawUtils.drawSectionHeading(c, "Planetary Strength (Shadbala %) — Higher Bar = Stronger Support", PdfDrawUtils.MARGIN, startY)
        var y = startY + 12f
        val trackW = PdfDrawUtils.CONTENT_W - 140f
        summary.shadbala.forEach { sb ->
            c.drawText(LocalizationManager.planetName(lang, sb.planet), PdfDrawUtils.MARGIN, y + 9f, PdfDrawUtils.smallTitle)
            val bx = PdfDrawUtils.MARGIN + 78f
            c.drawRoundRect(RectF(bx, y + 2f, bx + trackW, y + 10f), 4f, 4f, Paint().apply { color = Color.rgb(235, 222, 204) })
            val fillC = when { sb.score >= 70 -> PdfDrawUtils.goodGreen; sb.score < 48 -> PdfDrawUtils.warnAmber; else -> PdfDrawUtils.saffronColor }
            c.drawRoundRect(RectF(bx, y + 2f, bx + trackW * (sb.score / 100f), y + 10f), 4f, 4f, Paint().apply { color = fillC })
            c.drawText("${sb.score}% (${sb.status})", bx + trackW + 8f, y + 9f, Paint(PdfDrawUtils.labelMuted).apply { textSize = 7.7f })
            y += 18f
        }
        return y + 6f
    }

    private fun drawMahadashaCompactGrid(c: Canvas, startY: Float, kundli: KundliResult, lang: AppLanguage) {
        if (startY > PdfDrawUtils.PAGE_H - 135f) return
        PdfDrawUtils.drawSectionHeading(c, "Vimshottari Mahadasha Cycle", PdfDrawUtils.MARGIN, startY)
        val y = startY + 8f
        val df = SimpleDateFormat("yyyy", Locale.getDefault())
        val colW = PdfDrawUtils.CONTENT_W / 3f
        kundli.mahadashas.take(9).forEachIndexed { i, md ->
            val bx = PdfDrawUtils.MARGIN + (i % 3) * colW
            val by = y + (i / 3) * 27f
            c.drawRoundRect(RectF(bx + 2f, by + 2f, bx + colW - 4f, by + 23f), 5f, 5f, Paint().apply { color = if (md.isCurrent) PdfDrawUtils.softGoldBg else PdfDrawUtils.creamBg })
            c.drawRoundRect(RectF(bx + 2f, by + 2f, bx + colW - 4f, by + 23f), 5f, 5f, PdfDrawUtils.strokePaint)
            c.drawText("${LocalizationManager.planetName(lang, md.lord)}${if (md.isCurrent) " ★" else ""} (${df.format(Date(md.startEpochMillis))}–${df.format(Date(md.endEpochMillis))})", bx + 7f, by + 16f, Paint(PdfDrawUtils.labelMuted).apply { color = PdfDrawUtils.inkColor; textSize = 7.6f })
        }
    }

    private fun drawHousesPage(flow: PdfPageFlow, houses: List<com.example.data.model.HouseReading>, lang: AppLanguage) {
        val paint = TextPaint(PdfDrawUtils.bodyTp).apply { textSize = 9.0f }
        houses.forEachIndexed { idx, h ->
            val occ = if (h.occupants.isEmpty()) "Empty (Follows Lord)" else h.occupants.joinToString(", ") { LocalizationManager.planetName(lang, it) }
            val meta = "Sign: ${LocalizationManager.rashiName(lang, h.rashiIndex)}  •  House Lord: ${LocalizationManager.planetName(lang, h.lord)}  •  Planets Here: $occ"
            val body = "$meta\n${h.reading}"
            val needed = PdfDrawUtils.measureInfoBoxHeight(PdfDrawUtils.CONTENT_W, body, paint, maxLines = 12) + 6f
            flow.ensureSpace(needed)
            flow.y = PdfDrawUtils.drawInfoBox(
                flow.page.canvas, PdfDrawUtils.MARGIN, flow.y, PdfDrawUtils.CONTENT_W,
                h.title, body,
                paint = paint,
                maxLines = 12,
                accentBarColor = if (idx % 2 == 0) PdfDrawUtils.saffronColor else PdfDrawUtils.goldColor
            )
            flow.y += 6f
        }
    }

    private fun drawPlanetsDeepPage(flow: PdfPageFlow, planets: List<com.example.data.model.PlanetReading>, lang: AppLanguage) {
        val paint = TextPaint(PdfDrawUtils.bodyTp).apply { textSize = 8.9f }
        planets.forEach { pr ->
            val flags = buildList { if (pr.isRetrograde) add("Vakri / Retrograde"); if (pr.isCombust) add("Ast / Combust") }.joinToString(" • ")
            val badge = if (flags.isNotBlank()) "  [$flags]" else ""
            val title = "${LocalizationManager.planetName(lang, pr.planet)} — House ${pr.house} (${LocalizationManager.rashiName(lang, pr.rashiIndex)}) • ${pr.dignity} (${pr.score}%)$badge"
            val body = "Role & Strength: ${pr.controlsAndStrength}\n• Fayda (Strength): ${pr.positiveEffect}\n• Kami & Simple Daily Remedy: ${pr.challengeAndRemedy}"
            val accent = when { pr.score >= 70 -> PdfDrawUtils.goodGreen; pr.score < 48 -> PdfDrawUtils.warnAmber; else -> PdfDrawUtils.saffronColor }
            val needed = PdfDrawUtils.measureInfoBoxHeight(PdfDrawUtils.CONTENT_W, body, paint, maxLines = 14) + 6f
            flow.ensureSpace(needed)
            flow.y = PdfDrawUtils.drawInfoBox(
                flow.page.canvas, PdfDrawUtils.MARGIN, flow.y, PdfDrawUtils.CONTENT_W,
                title, body,
                paint = paint,
                maxLines = 14,
                accentBarColor = accent
            )
            flow.y += 6f
        }
    }

    private fun drawDashaSection(flow: PdfPageFlow, summary: LifeSummaryReport, lang: AppLanguage, bilingual: Boolean, maxItems: Int) {
        flow.ensureSpace(80f)
        PdfDrawUtils.drawSectionHeading(flow.page.canvas, LocalizationManager.tBilingual(lang, "life_timeline", bilingual), PdfDrawUtils.MARGIN, flow.y)
        flow.y += 8f
        val paint = TextPaint(PdfDrawUtils.bodyTp).apply { textSize = 8.2f }
        summary.dashaPhases.take(maxItems).forEach { phase ->
            val fill = if (phase.isCurrent) PdfDrawUtils.softGoldBg else PdfDrawUtils.creamBg
            val body = buildString {
                if (phase.antardashaSummary.isNotBlank()) append("${phase.antardashaSummary}\n")
                append("Career: ${phase.careerText}  •  Money: ${phase.moneyText}\n")
                append("Marriage/Family: ${phase.marriageText}  •  Health: ${phase.healthText}")
                if (phase.whatToDo.isNotBlank()) append("\nDo: ${phase.whatToDo}  |  Avoid: ${phase.whatToAvoid}")
            }
            val needed = PdfDrawUtils.measureInfoBoxHeight(PdfDrawUtils.CONTENT_W, body, paint, maxLines = 10)
            flow.ensureSpace(needed)
            flow.y = PdfDrawUtils.drawInfoBox(
                flow.page.canvas, PdfDrawUtils.MARGIN, flow.y, PdfDrawUtils.CONTENT_W,
                "${phase.periodTitle}${if (phase.isCurrent) " ★ ACTIVE" else ""}  (${phase.dateRange})",
                body,
                paint = paint,
                maxLines = 10,
                fillColor = fill,
                accentBarColor = if (phase.isCurrent) PdfDrawUtils.saffronColor else PdfDrawUtils.goldColor
            )
        }
    }

    private fun drawLalKitabCompact(c: Canvas, startY: Float, summary: LifeSummaryReport, lang: AppLanguage, bilingual: Boolean): Float {
        if (startY > PdfDrawUtils.PAGE_H - 135f) return startY
        PdfDrawUtils.drawSectionHeading(c, LocalizationManager.tBilingual(lang, "lal_kitab", bilingual), PdfDrawUtils.MARGIN, startY)
        val y = startY + 8f
        val body = summary.lalKitabUpay.take(4).joinToString("\n") {
            "• ${LocalizationManager.planetName(lang, it.planet)} (House ${it.house}): ${it.remedy}"
        }
        return PdfDrawUtils.drawInfoBox(
            c, PdfDrawUtils.MARGIN, y, PdfDrawUtils.CONTENT_W,
            "Simple Daily Remedies (Zero Cost / Home-Based)",
            body,
            paint = TextPaint(PdfDrawUtils.bodyTp).apply { textSize = 8.4f },
            maxLines = 8,
            accentBarColor = PdfDrawUtils.goodGreen
        )
    }

    private fun drawLuckyStrip(c: Canvas, y: Float, summary: LifeSummaryReport) {
        if (y + 38f > PdfDrawUtils.BOTTOM_LIMIT) return
        val lg = summary.luckyGuide
        val r = RectF(PdfDrawUtils.MARGIN, y + 4f, PdfDrawUtils.PAGE_W - PdfDrawUtils.MARGIN, y + 34f)
        c.drawRoundRect(r, 6f, 6f, Paint().apply { color = PdfDrawUtils.softGoldBg })
        c.drawRoundRect(r, 6f, 6f, PdfDrawUtils.strokePaint)
        val p = PdfDrawUtils.sansBold(8.1f, PdfDrawUtils.deepMaroon)
        val txt = TextUtils.ellipsize(
            "Lucky: ${lg.luckyColor}  •  No. ${lg.luckyNumber}  •  ${lg.luckyDay}  •  Gem: ${lg.gemstone} (Consult pundit first)",
            TextPaint(p),
            PdfDrawUtils.CONTENT_W - 20f,
            TextUtils.TruncateAt.END
        ).toString()
        c.drawText(txt, PdfDrawUtils.MARGIN + 10f, y + 23f, p)
    }

    private fun drawLuckyGuideFull(c: Canvas, y: Float, summary: LifeSummaryReport) {
        if (y + 92f > PdfDrawUtils.BOTTOM_LIMIT) {
            drawLuckyStrip(c, y, summary)
            return
        }
        val lg = summary.luckyGuide
        val text = "Lucky Color: ${lg.luckyColor}   •   Lucky Number: ${lg.luckyNumber}   •   Lucky Day: ${lg.luckyDay}\n" +
            "Suggested Gemstone: ${lg.gemstone}   •   Rudraksha: ${lg.rudraksha}\n" +
            "Daily Mantra: ${lg.mantra}\n" +
            "Note: ${lg.gemstoneNote}"
        PdfDrawUtils.drawInfoBox(
            c, PdfDrawUtils.MARGIN, y, PdfDrawUtils.CONTENT_W,
            "Lucky Guide & Gemstone Safety Note",
            text,
            paint = TextPaint(PdfDrawUtils.bodyTp).apply { textSize = 8.4f },
            fillColor = PdfDrawUtils.softGoldBg,
            accentBarColor = PdfDrawUtils.goldColor,
            maxLines = 7
        )
    }
}
