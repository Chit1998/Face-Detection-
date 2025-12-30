package com.itlsco.facedetection.utils

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.View

class GraphicOverlay(context: Context, attrs: AttributeSet?) :
    View(context, attrs) {

    private val graphics = mutableListOf<Graphic>()

    abstract class Graphic {
        abstract fun draw(canvas: Canvas)
    }

    fun clear() {
        graphics.clear()
        postInvalidate()
    }

    fun add(graphic: Graphic) {
        graphics.add(graphic)
        postInvalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        graphics.forEach { it.draw(canvas) }
    }
}