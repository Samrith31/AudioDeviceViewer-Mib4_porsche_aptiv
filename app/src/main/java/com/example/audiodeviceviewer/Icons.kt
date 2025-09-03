package com.example.audiodeviceviewer

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object CustomIcons {
    val InputOutput = ImageVector.Builder(
        name = "InputOutputIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = SolidColor(Color.Transparent),
            stroke = SolidColor(Color(0xFF0F172A)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathFillType = PathFillType.NonZero
        ) {
            moveTo(12f, 18.75f)
            curveTo(15.3137f, 18.75f, 18f, 16.0637f, 18f, 12.75f)
            verticalLineTo(11.25f)

            moveTo(12f, 18.75f)
            curveTo(8.6863f, 18.75f, 6f, 16.0637f, 6f, 12.75f)
            verticalLineTo(11.25f)

            moveTo(12f, 18.75f)
            verticalLineTo(22.5f)

            moveTo(8.25f, 22.5f)
            horizontalLineTo(15.75f)

            moveTo(12f, 15.75f)
            curveTo(10.3431f, 15.75f, 9f, 14.4069f, 9f, 12.75f)
            verticalLineTo(4.5f)
            curveTo(9f, 2.8431f, 10.3431f, 1.5f, 12f, 1.5f)
            curveTo(13.6569f, 1.5f, 15f, 2.8431f, 15f, 4.5f)
            verticalLineTo(12.75f)
            curveTo(15f, 14.4069f, 13.6569f, 15.75f, 12f, 15.75f)
        }
    }.build()


    val SpeakerIcon = ImageVector.Builder(
        name = "SpeakerIcon",
        defaultWidth = 16.dp,
        defaultHeight = 16.dp,
        viewportWidth = 16f,
        viewportHeight = 16f
    ).apply {
        path(
            fill = SolidColor(Color(0xFF000000)),
            pathFillType = PathFillType.NonZero
        ) {
            moveTo(12f, 1f)
            arcToRelative(1f, 1f, 0f, false, true, 1f, 1f)
            verticalLineToRelative(12f)
            arcToRelative(1f, 1f, 0f, false, true, -1f, 1f)
            horizontalLineTo(4f)
            arcToRelative(1f, 1f, 0f, false, true, -1f, -1f)
            verticalLineTo(2f)
            arcToRelative(1f, 1f, 0f, false, true, 1f, -1f)
            close()

            moveTo(4f, 0f)
            arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
            verticalLineToRelative(12f)
            arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
            horizontalLineToRelative(8f)
            arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
            verticalLineTo(2f)
            arcToRelative(2f, 2f, 0f, false, false, -2f, -2f)
            close()
        }

        path(
            fill = SolidColor(Color(0xFF000000)),
            pathFillType = PathFillType.NonZero
        ) {
            moveTo(8f, 4.75f)
            arcToRelative(0.75f, 0.75f, 0f, true, true, 0f, -1.5f)
            arcToRelative(0.75f, 0.75f, 0f, false, true, 0f, 1.5f)
            close()

            moveTo(8f, 6f)
            arcToRelative(2f, 2f, 0f, true, false, 0f, -4f)
            arcToRelative(2f, 2f, 0f, false, false, 0f, 4f)
            close()

            moveTo(8f, 9f)
            arcToRelative(1.5f, 1.5f, 0f, true, false, 0f, 3f)
            arcToRelative(1.5f, 1.5f, 0f, false, false, 0f, -3f)
            close()

            moveTo(4.5f, 10.5f)
            arcToRelative(3.5f, 3.5f, 0f, true, true, 7f, 0f)
            arcToRelative(3.5f, 3.5f, 0f, false, true, -7f, 0f)
            close()
        }
    }.build()



}
