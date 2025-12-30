package com.itlsco.facedetection.utils

import android.content.Context
import androidx.core.content.edit

object FaceStorage {
    private const val PREF = "FACE_PREF"

    fun saveFace(context: Context, data: FaceData) {
        val sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        sp.edit {
            putFloat("w", data.width)
                .putFloat("h", data.height)
        }
    }

    fun getFace(context: Context): FaceData? {
        val sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        if (!sp.contains("w")) return null

        return FaceData(
            sp.getFloat("w", 0f),
            sp.getFloat("h", 0f)
        )
    }

    fun isFaceMatched(saved: FaceData, live: FaceData): Boolean {
        return kotlin.math.abs(saved.width - live.width) < 40 &&
                kotlin.math.abs(saved.height - live.height) < 40
    }
}