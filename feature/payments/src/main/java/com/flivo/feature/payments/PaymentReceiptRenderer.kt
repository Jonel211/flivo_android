package com.flivo.feature.payments

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.flivo.core.model.Payment
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PaymentReceiptSharer {

    fun shareReceipt(context: Context, payment: Payment, customerName: String): Boolean {
        return try {
            val bitmap = renderReceiptBitmap(payment, customerName)
            val dateStamp = SimpleDateFormat("yyyy-MM-dd-HHmm", Locale.US).format(Date())
            val outDir = File(context.cacheDir, "receipts").apply { mkdirs() }
            val outFile = File(outDir, "comprobante-pago-$dateStamp.png")
            outFile.outputStream().use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Compartir comprobante de pago")
            context.startActivity(chooser)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun renderReceiptBitmap(payment: Payment, customerName: String): Bitmap {
        val width = 1080
        val padding = 72f
        val products = if (payment.products.isEmpty()) listOf("Abono correspondiente a cuenta") else payment.products
        val estimatedHeight = 1520 + (products.size * 54) + if (payment.reference.isNullOrEmpty()) 0 else 60
        val bitmap = Bitmap.createBitmap(width, estimatedHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val teal = Color.parseColor("#47908F")
        val tealDark = Color.parseColor("#2B6665")
        val tealSoft = Color.parseColor("#E8F2F1")
        val navy = Color.parseColor("#263650")
        val textPrimary = Color.parseColor("#1F2937")
        val textSecondary = Color.parseColor("#6B7280")
        val textTertiary = Color.parseColor("#9CA3AF")
        val skySoft = Color.parseColor("#EAF3FB")
        val sky = Color.parseColor("#BAD7F0")
        val border = Color.parseColor("#DDE3E8")

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = border
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRoundRect(RectF(24f, 24f, width - 24f, estimatedHeight - 24f), 48f, 48f, cardPaint)
        canvas.drawRoundRect(RectF(24f, 24f, width - 24f, estimatedHeight - 24f), 48f, 48f, borderPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = navy
            textSize = 48f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 52f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textSecondary
            textSize = 32f
            textAlign = Paint.Align.CENTER
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textSecondary
            textSize = 34f
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tealDark
            textSize = 38f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val dashedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = border
            strokeWidth = 3f
            pathEffect = DashPathEffect(floatArrayOf(12f, 12f), 0f)
        }

        var y = 120f
        canvas.drawText("FLIVO", padding, y, titlePaint)

        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = tealSoft }
        val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = teal
            textSize = 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val badgeRect = RectF(width - padding - 220f, y - 42f, width - padding, y + 16f)
        canvas.drawRoundRect(badgeRect, 30f, 30f, badgePaint)
        canvas.drawText("✓ Exitoso", badgeRect.centerX(), y - 3f, badgeTextPaint)

        y += 95f
        canvas.drawText("Comprobante de pago", width / 2f, y, headingPaint)
        y += 46f
        canvas.drawText("Gracias por confiar en Flivo", width / 2f, y, subPaint)

        y += 54f
        canvas.drawLine(padding, y, width - padding, y, dashedPaint)
        y += 66f

        val displayCustomer = customerName.trim().ifEmpty { "Cliente Flivo" }
        canvas.drawText("Cliente", padding, y, labelPaint)
        canvas.drawText(displayCustomer, width - padding, y, valuePaint)
        y += 56f

        canvas.drawText("Fecha y hora", padding, y, labelPaint)
        canvas.drawText("${payment.date} · ${payment.time}", width - padding, y, valuePaint)
        y += 56f

        if (!payment.reference.isNullOrEmpty()) {
            canvas.drawText("Referencia", padding, y, labelPaint)
            canvas.drawText(payment.reference.orEmpty(), width - padding, y, valuePaint)
            y += 56f
        }

        y += 16f
        canvas.drawLine(padding, y, width - padding, y, dashedPaint)
        y += 68f

        canvas.drawText("Información del pago", padding, y, sectionPaint)
        y += 58f

        canvas.drawText("Tienda", padding, y, labelPaint)
        canvas.drawText(payment.store, width - padding, y, valuePaint)
        y += 56f

        canvas.drawText("Productos / Detalle", padding, y, labelPaint)
        y += 46f
        val prodPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 34f
        }
        products.forEach { prod ->
            canvas.drawText("• $prod", padding + 24f, y, prodPaint)
            y += 48f
        }

        y += 16f
        canvas.drawText("Monto abonado", padding, y, labelPaint)
        val tealValuePaint = Paint(valuePaint).apply { color = teal }
        canvas.drawText(payment.amount, width - padding, y, tealValuePaint)
        y += 56f

        canvas.drawText("Método de pago", padding, y, labelPaint)
        canvas.drawText(payment.method, width - padding, y, valuePaint)
        y += 56f

        canvas.drawLine(padding, y, width - padding, y, dashedPaint)
        y += 56f

        // Caja resumen
        val boxTop = y
        val boxHeight = 310f
        val boxRect = RectF(padding, boxTop, width - padding, boxTop + boxHeight)
        canvas.drawRoundRect(boxRect, 36f, 36f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = skySoft })
        canvas.drawRoundRect(
            boxRect,
            36f,
            36f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = sky
                style = Paint.Style.STROKE
                strokeWidth = 3f
            }
        )

        var sy = boxTop + 62f
        val innerLeft = padding + 36f
        val innerRight = width - padding - 36f
        canvas.drawText("Resumen de cuenta", innerLeft, sy, sectionPaint)
        sy += 56f

        payment.fiadoTotal?.let { total ->
            canvas.drawText("Total fiado relacionado", innerLeft, sy, labelPaint)
            canvas.drawText(String.format(Locale.US, "S/ %.2f", total), innerRight, sy, valuePaint)
            sy += 48f
        }

        canvas.drawText("Abono aplicado", innerLeft, sy, labelPaint)
        canvas.drawText(payment.amount, innerRight, sy, valuePaint)
        sy += 42f

        canvas.drawLine(innerLeft, sy, innerRight, sy, Paint().apply { color = teal; alpha = 64; strokeWidth = 2f })
        sy += 54f

        canvas.drawText("Total abonado", innerLeft, sy, Paint(valuePaint).apply { textAlign = Paint.Align.LEFT })
        canvas.drawText(
            payment.amount,
            innerRight,
            sy,
            Paint(tealValuePaint).apply { textSize = 48f }
        )

        y = boxTop + boxHeight + 66f
        canvas.drawLine(padding, y, width - padding, y, dashedPaint)
        y += 72f

        canvas.drawText(
            "Gracias por tu pago",
            width / 2f,
            y,
            Paint(sectionPaint).apply { textAlign = Paint.Align.CENTER }
        )
        y += 42f
        canvas.drawText(
            "Flivo · Tu crédito al día",
            width / 2f,
            y,
            Paint(subPaint).apply { color = textTertiary; textSize = 28f }
        )

        return bitmap
    }
}
