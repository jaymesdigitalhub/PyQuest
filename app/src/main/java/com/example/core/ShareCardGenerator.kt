package com.example.core

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.model.AchievementDef
import com.example.ui.theme.PyAmber
import com.example.ui.theme.PyBgMain
import com.example.ui.theme.PyBgSecondary
import com.example.ui.theme.PyCardMain
import com.example.ui.theme.PyShadowDark
import com.example.ui.theme.PyTextMain
import com.example.ui.theme.PyTextMuted
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ShareCardGenerator {
    fun shareAchievement(
        context: Context,
        achievement: AchievementDef,
        playerNickname: String,
        unlockedAtMillis: Long,
    ) {
        val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(unlockedAtMillis))
        val caption = "I just completed ${achievement.name} on PyQuest!"

        val bitmap = renderAchievementBitmap(context, achievement, playerNickname, dateStr, caption)
        val cacheDir = File(context.cacheDir, "achievements").apply { mkdirs() }
        val file = File(cacheDir, "pyquest_${achievement.id}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "$caption Learn. Debug. Level Up.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Achievement"))
    }

    private fun renderAchievementBitmap(
        context: Context,
        achievement: AchievementDef,
        playerNickname: String,
        dateStr: String,
        caption: String,
    ): Bitmap {
        val w = 1080
        val h = 1080
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val nunito = ResourcesCompat.getFont(context, R.font.nunito) ?: Typeface.DEFAULT
        val nunitoBold = Typeface.create(nunito, Typeface.BOLD)

        // Solid PyQuest background
        canvas.drawColor(PyBgMain.toArgb())

        // Card drop shadow
        val cardRect = RectF(90f, 110f, w - 90f, h - 110f)
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = PyShadowDark.toArgb()
        }
        canvas.drawRoundRect(RectF(108f, 134f, w - 72f, h - 86f), 64f, 64f, shadowPaint)

        // Card body
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = PyCardMain.toArgb()
        }
        canvas.drawRoundRect(cardRect, 64f, 64f, cardPaint)

        // Top accent bar inside card
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = achievement.accent.toArgb()
        }
        canvas.drawRoundRect(RectF(150f, 155f, w - 150f, 173f), 9f, 9f, accentPaint)

        // Badge circle illustration
        val cx = w / 2f
        val cy = 415f
        val outerRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = PyBgSecondary.toArgb()
        }
        canvas.drawCircle(cx, cy, 148f, outerRing)
        canvas.drawCircle(cx, cy, 122f, accentPaint)

        // Emblem star/trophy glyph drawn cleanly
        val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = PyBgSecondary.toArgb()
        }
        val starPath = android.graphics.Path().apply {
            val points = 5
            val outerR = 64f
            val innerR = 28f
            for (i in 0 until points * 2) {
                val r = if (i % 2 == 0) outerR else innerR
                val angle = Math.toRadians((i * 36.0) - 90.0)
                val x = (cx + r * Math.cos(angle)).toFloat()
                val y = (cy + r * Math.sin(angle)).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        canvas.drawPath(starPath, innerPaint)

        // PyQuest Branding pill
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = PyAmber.toArgb()
            textSize = 44f
            typeface = nunitoBold
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("PyQuest", cx, 240f, brandPaint)

        // Achievement name
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = PyTextMain.toArgb()
            textSize = 62f
            typeface = nunitoBold
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(achievement.name, cx, 645f, titlePaint)

        // Caption
        val captionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = achievement.accent.toArgb()
            textSize = 36f
            typeface = nunito
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(caption, cx, 718f, captionPaint)

        // Player nickname & date pill
        val pillRect = RectF(200f, 770f, w - 200f, 862f)
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = PyBgSecondary.toArgb() }
        canvas.drawRoundRect(pillRect, 46f, 46f, pillPaint)

        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = PyTextMain.toArgb()
            textSize = 34f
            typeface = nunitoBold
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("$playerNickname  •  $dateStr", cx, 828f, metaPaint)

        // Tagline footer
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = PyTextMuted.toArgb()
            textSize = 30f
            typeface = nunito
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Learn. Debug. Level Up.", cx, 922f, footerPaint)

        return bitmap
    }
}
