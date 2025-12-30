package com.itlsco.facedetection.utils

import android.graphics.*
import com.google.mlkit.vision.face.Face

class FaceGraphic(
    private val face: Face,
    private val showText: Boolean
) : GraphicOverlay.Graphic() {

    private val rectPaint = Paint().apply {
        color = Color.GREEN
        strokeWidth = 6f
        style = Paint.Style.STROKE
    }

    private val textPaint = Paint().apply {
        color = Color.RED
        textSize = 40f
    }

    override fun draw(canvas: Canvas) {
        val rect = face.boundingBox
        canvas.drawRect(rect, rectPaint)

        if (showText) {
            canvas.drawText(
                "Eye blink karni hai",
                rect.right + 10f,
                rect.centerY().toFloat(),
                textPaint
            )
        }
    }
}