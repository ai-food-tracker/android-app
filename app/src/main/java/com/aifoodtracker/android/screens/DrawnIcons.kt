package com.aifoodtracker.android.screens

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke

/** A flame. cutColor is the colour of whatever is behind it (it is cut out of the middle). */
@Composable
fun FlameIcon(color: Color, cutColor: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val s = size.minDimension / 24f

        fun Path.cu(a: Float, b: Float, c: Float, d: Float, e: Float, f: Float) =
            cubicTo(a * s, b * s, c * s, d * s, e * s, f * s)

        val outer = Path().apply {
            moveTo(12f * s, 2f * s)
            cu(13f, 6f, 18f, 9f, 18f, 14.5f)
            cu(18f, 18.6f, 15.3f, 22f, 12f, 22f)
            cu(8.7f, 22f, 6f, 18.6f, 6f, 14.5f)
            cu(6f, 11.8f, 7.2f, 9.8f, 8.8f, 8.2f)
            cu(9.2f, 9.8f, 10f, 10.8f, 11f, 11f)
            cu(10.8f, 8f, 10.8f, 4.8f, 12f, 2f)
            close()
        }
        val inner = Path().apply {
            moveTo(12f * s, 13f * s)
            cu(13.6f, 14.6f, 14.6f, 16f, 14.6f, 17.4f)
            cu(14.6f, 19f, 13.5f, 20f, 12f, 20f)
            cu(10.5f, 20f, 9.4f, 19f, 9.4f, 17.4f)
            cu(9.4f, 16f, 10.6f, 14.6f, 12f, 13f)
            close()
        }

        drawPath(outer, color)
        drawPath(inner, cutColor)
    }
}

/** Two rings and a dot. */
@Composable
fun TargetIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val d = size.minDimension
        val stroke = d * 0.09f
        drawCircle(color, radius = d * 0.42f, center = center, style = Stroke(width = stroke))
        drawCircle(color, radius = d * 0.22f, center = center, style = Stroke(width = stroke))
        drawCircle(color, radius = d * 0.07f, center = center)
    }
}