package com.example.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.local.DigitalProductEntity
import com.example.data.local.OrderEntity
import com.example.data.model.DesignConfig
import com.example.data.model.MarketplacePlatform
import com.example.data.model.ProductChapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProductExporter(private val context: Context) {

    suspend fun exportProductPdfToUri(
        uri: Uri,
        product: DigitalProductEntity,
        chapters: List<ProductChapter>,
        design: DesignConfig
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                writeProductPdf(out, product, chapters, design)
            } ?: error("Unable to open destination file.")
        }
    }

    suspend fun createShareableProductPdf(
        product: DigitalProductEntity,
        chapters: List<ProductChapter>,
        design: DesignConfig
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val safeName = product.title.replace(Regex("[^A-Za-z0-9]+"), "_").take(32).ifBlank { "product" }
            val outDir = File(context.filesDir, "exports").apply { mkdirs() }
            val file = File(outDir, "${safeName}_studio.pdf")
            FileOutputStream(file).use { out ->
                writeProductPdf(out, product, chapters, design)
            }
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }
    }

    suspend fun createShareableReceiptPdf(order: OrderEntity): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val outDir = File(context.filesDir, "exports").apply { mkdirs() }
            val file = File(outDir, "receipt_${order.receiptNumber}.pdf")
            FileOutputStream(file).use { out ->
                val pdf = PdfDocument()
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
                val page = pdf.startPage(pageInfo)
                val canvas = page.canvas

                val headerPaint = Paint().apply { color = Color.rgb(123, 17, 75) }
                canvas.drawRect(0f, 0f, 595f, 120f, headerPaint)

                val goldPaint = Paint().apply {
                    color = Color.rgb(201, 161, 74)
                    strokeWidth = 4f
                }
                canvas.drawLine(40f, 120f, 555f, 120f, goldPaint)

                val titlePaint = TextPaint().apply {
                    color = Color.WHITE
                    textSize = 24f
                    typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                }
                canvas.drawText("Redeemed Warrior Studio", 40f, 58f, titlePaint)
                titlePaint.textSize = 14f
                canvas.drawText("OFFICIAL CUSTOMER RECEIPT", 40f, 88f, titlePaint)

                val bodyPaint = TextPaint().apply {
                    color = Color.rgb(38, 16, 28)
                    textSize = 13f
                }
                val dateFmt = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.US).format(Date(order.createdAt))
                var y = 168f
                listOf(
                    "Receipt Number: ${order.receiptNumber}",
                    "Date: $dateFmt",
                    "Customer: ${order.customerName} (${order.customerEmail})",
                    "Product: ${order.productTitle}",
                    "Payment Method: ${order.paymentProcessor}",
                    "Status: ${order.paymentStatus}",
                    "---------------------------------------------",
                    "Subtotal: $${String.format(Locale.US, "%.2f", order.subtotalUsd)}",
                    "Discount (${order.discountCode.ifBlank { "None" }}): -$${String.format(Locale.US, "%.2f", order.discountUsd)}",
                    "Total Paid: $${String.format(Locale.US, "%.2f", order.totalUsd)}"
                ).forEach { line ->
                    canvas.drawText(line, 40f, y, bodyPaint)
                    y += 28f
                }

                pdf.finishPage(page)
                pdf.writeTo(out)
                pdf.close()
            }
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }
    }

    fun buildMarkdownExport(product: DigitalProductEntity, chapters: List<ProductChapter>): String {
        return buildString {
            appendLine("# ${product.title}")
            appendLine("*${product.subtitle}*")
            appendLine()
            appendLine("**Type:** ${product.productType} | **Audience:** ${product.targetAudience} | **Price:** $${String.format(Locale.US, "%.2f", product.priceUsd)}")
            appendLine()
            appendLine("## Overview")
            appendLine(product.description)
            appendLine()
            chapters.sortedBy { it.order }.forEach { chapter ->
                appendLine("---")
                appendLine("## ${chapter.order}. ${chapter.title}")
                appendLine(chapter.content)
                if (chapter.illustrationPrompt.isNotBlank()) {
                    appendLine()
                    appendLine("> *Visual Direction:* ${chapter.illustrationPrompt}")
                }
                appendLine()
            }
        }
    }

    fun buildHtmlExport(product: DigitalProductEntity, chapters: List<ProductChapter>, design: DesignConfig): String {
        val primaryHex = String.format("#%06X", 0xFFFFFF and design.primaryColorHex.toInt())
        val accentHex = String.format("#%06X", 0xFFFFFF and design.accentColorHex.toInt())
        return buildString {
            appendLine("<!DOCTYPE html><html><head><meta charset='UTF-8'>")
            appendLine("<title>${product.title}</title>")
            appendLine("<style>body{font-family:Georgia,serif;background:#FFFBF8;color:#26101C;max-width:760px;margin:40px auto;padding:24px;line-height:1.65;}header{background:$primaryHex;color:#fff;padding:36px;border-radius:16px;border-bottom:4px solid $accentHex;}h2{color:$primaryHex;border-bottom:1px solid $accentHex;padding-bottom:6px;margin-top:32px;}</style>")
            appendLine("</head><body>")
            appendLine("<header><h1>${product.title}</h1><p>${product.subtitle}</p></header>")
            appendLine("<p>${product.description.replace("\n", "<br/>")}</p>")
            chapters.sortedBy { it.order }.forEach { ch ->
                appendLine("<h2>${ch.order}. ${ch.title}</h2>")
                appendLine("<p>${ch.content.replace("\n", "<br/>")}</p>")
            }
            appendLine("</body></html>")
        }
    }

    fun buildListingPackageText(
        platform: MarketplacePlatform,
        product: DigitalProductEntity,
        chapters: List<ProductChapter>
    ): String {
        return buildString {
            appendLine("==================================================")
            appendLine("REDEEMED WARRIOR MARKETPLACE LISTING PACKAGE")
            appendLine("Target Platform: ${platform.displayName}")
            appendLine("==================================================")
            appendLine()
            appendLine("SEO LISTING TITLE:")
            appendLine(product.title)
            appendLine()
            appendLine("SUBTITLE / TAGLINE:")
            appendLine(product.subtitle)
            appendLine()
            appendLine("SUGGESTED PRICE (USD): $${String.format(Locale.US, "%.2f", product.priceUsd)}")
            appendLine("COLLECTION / CATEGORY: ${product.storefrontCollection} (${product.productType})")
            appendLine()
            appendLine("PRODUCT DESCRIPTION:")
            appendLine(product.description)
            appendLine()
            appendLine("INCLUDED CHAPTERS / SECTIONS (${chapters.size}):")
            chapters.forEach { appendLine("  - ${it.order}. ${it.title}") }
            appendLine()
            appendLine("GUIDED UPLOAD STEPS FOR ${platform.displayName.uppercase()}:")
            appendLine("1. Export the product PDF from the Product Generator or Design Studio.")
            appendLine("2. Log in to your ${platform.displayName} seller dashboard.")
            appendLine("3. Paste the SEO Title, Price, and Description above.")
            appendLine("4. Attach your exported PDF as the digital download file and publish.")
        }
    }

    suspend fun shareTextFile(fileName: String, content: String, mimeType: String): Result<Uri> =
        withContext(Dispatchers.IO) {
            runCatching {
                val outDir = File(context.filesDir, "exports").apply { mkdirs() }
                val file = File(outDir, fileName)
                file.writeText(content)
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            }
        }

    fun launchShareIntent(uri: Uri, mimeType: String, subject: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(intent, subject).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun writeProductPdf(
        outputStream: OutputStream,
        product: DigitalProductEntity,
        chapters: List<ProductChapter>,
        design: DesignConfig
    ) {
        val pdf = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val primaryRgb = Color.rgb(
            ((design.primaryColorHex shr 16) and 0xFF).toInt(),
            ((design.primaryColorHex shr 8) and 0xFF).toInt(),
            (design.primaryColorHex and 0xFF).toInt()
        )
        val goldRgb = Color.rgb(201, 161, 74)

        // Page 1: Luxury Cover Page
        var pageNum = 1
        val coverPage = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        drawCoverPage(coverPage.canvas, pageWidth, pageHeight, product, primaryRgb, goldRgb)
        pdf.finishPage(coverPage)

        // Content pages
        val margin = 52f
        val contentWidth = (pageWidth - margin * 2).toInt()
        val headingPaint = TextPaint().apply {
            color = primaryRgb
            textSize = 18f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = TextPaint().apply {
            color = Color.rgb(38, 16, 28)
            textSize = 12f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            isAntiAlias = true
        }
        val footerPaint = TextPaint().apply {
            color = Color.rgb(120, 90, 106)
            textSize = 9.5f
            isAntiAlias = true
        }

        val sorted = chapters.sortedBy { it.order }
        sorted.forEach { chapter ->
            pageNum += 1
            val page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
            val canvas = page.canvas

            canvas.drawColor(Color.rgb(255, 251, 248))
            val rulePaint = Paint().apply {
                color = goldRgb
                strokeWidth = 2f
            }
            canvas.drawLine(margin, 54f, pageWidth - margin, 54f, rulePaint)

            val chapterLabelPaint = TextPaint().apply {
                color = goldRgb
                textSize = 11f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            canvas.drawText("SECTION ${chapter.order} • ${product.productType.uppercase()}", margin, 82f, chapterLabelPaint)

            val titleLayout = StaticLayout.Builder.obtain(
                chapter.title, 0, chapter.title.length, headingPaint, contentWidth
            ).build()
            canvas.save()
            canvas.translate(margin, 94f)
            titleLayout.draw(canvas)
            canvas.restore()

            val bodyTop = 104f + titleLayout.height + 16f
            val bodyLayout = StaticLayout.Builder.obtain(
                chapter.content, 0, chapter.content.length, bodyPaint, contentWidth
            ).setLineSpacing(4f, 1.15f).build()
            canvas.save()
            canvas.translate(margin, bodyTop)
            bodyLayout.draw(canvas)
            canvas.restore()

            canvas.drawLine(margin, pageHeight - 54f, pageWidth - margin, pageHeight - 54f, rulePaint)
            canvas.drawText("${product.title} • Redeemed Warrior Studio", margin, pageHeight - 36f, footerPaint)
            canvas.drawText("Page $pageNum", pageWidth - margin - 45f, pageHeight - 36f, footerPaint)

            pdf.finishPage(page)
        }

        pdf.writeTo(outputStream)
        pdf.close()
    }

    private fun drawCoverPage(
        canvas: Canvas,
        width: Int,
        height: Int,
        product: DigitalProductEntity,
        primaryRgb: Int,
        goldRgb: Int
    ) {
        canvas.drawColor(primaryRgb)
        val borderPaint = Paint().apply {
            color = goldRgb
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        canvas.drawRect(36f, 36f, width - 36f, height - 36f, borderPaint)
        borderPaint.strokeWidth = 1.5f
        canvas.drawRect(46f, 46f, width - 46f, height - 46f, borderPaint)

        val badgePaint = TextPaint().apply {
            color = Color.rgb(246, 231, 193)
            textSize = 12f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText(product.productType.uppercase(), 72f, 130f, badgePaint)

        val titlePaint = TextPaint().apply {
            color = Color.WHITE
            textSize = 34f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val titleLayout = StaticLayout.Builder.obtain(
            product.title, 0, product.title.length, titlePaint, width - 144
        ).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()
        canvas.save()
        canvas.translate(72f, 220f)
        titleLayout.draw(canvas)
        canvas.restore()

        val subtitlePaint = TextPaint().apply {
            color = Color.rgb(252, 231, 240)
            textSize = 15f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            isAntiAlias = true
        }
        val subtitleLayout = StaticLayout.Builder.obtain(
            product.subtitle, 0, product.subtitle.length, subtitlePaint, width - 144
        ).build()
        canvas.save()
        canvas.translate(72f, 240f + titleLayout.height + 24f)
        subtitleLayout.draw(canvas)
        canvas.restore()

        val footerPaint = TextPaint().apply {
            color = goldRgb
            textSize = 12f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText("REDEEMED WARRIOR STUDIO EDITION", 72f, height - 92f, footerPaint)
    }
}
