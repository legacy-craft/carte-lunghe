package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Minimal vector icon set replacing `material-icons-extended` so the APK stays lean and fast.
 */
object OsteriaIcons {

    val MenuBook: ImageVector by lazy {
        icon("MenuBook") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(21f, 5f)
                curveToRelative(-1.11f, -0.35f, -2.33f, -0.5f, -3.5f, -0.5f)
                curveToRelative(-1.95f, 0f, -4.05f, 0.4f, -5.5f, 1.5f)
                curveToRelative(-1.45f, -1.1f, -3.55f, -1.5f, -5.5f, -1.5f)
                reflectiveCurveTo(2.45f, 4.9f, 1f, 6f)
                verticalLineToRelative(14.65f)
                curveToRelative(0f, 0.25f, 0.25f, 0.5f, 0.5f, 0.5f)
                curveToRelative(0.1f, 0f, 0.15f, -0.05f, 0.25f, -0.05f)
                curveTo(3.1f, 20.45f, 5.05f, 20f, 6.5f, 20f)
                curveToRelative(1.95f, 0f, 4.05f, 0.4f, 5.5f, 1.5f)
                curveToRelative(1.35f, -0.85f, 3.8f, -1.5f, 5.5f, -1.5f)
                curveToRelative(1.65f, 0f, 3.35f, 0.3f, 4.75f, 1.05f)
                curveToRelative(0.1f, 0.05f, 0.15f, 0.05f, 0.25f, 0.05f)
                curveToRelative(0.25f, 0f, 0.5f, -0.25f, 0.5f, -0.5f)
                verticalLineTo(6f)
                curveToRelative(-0.6f, -0.45f, -1.25f, -0.75f, -2f, -1f)
                close()
                moveTo(21f, 18.5f)
                curveToRelative(-1.1f, -0.35f, -2.3f, -0.5f, -3.5f, -0.5f)
                curveToRelative(-1.7f, 0f, -4.15f, 0.65f, -5.5f, 1.5f)
                verticalLineTo(8f)
                curveToRelative(1.35f, -0.85f, 3.8f, -1.5f, 5.5f, -1.5f)
                curveToRelative(1.2f, 0f, 2.4f, 0.15f, 3.5f, 0.5f)
                verticalLineToRelative(11.5f)
                close()
            }
        }
    }

    val Power: ImageVector by lazy {
        icon("Power") {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 3f)
                verticalLineTo(11f)
                moveTo(7.05f, 6.05f)
                arcToRelative(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = false, 9.9f, 0f)
            }
        }
    }

    val History: ImageVector by lazy {
        icon("History") {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 12f)
                arcToRelative(9f, 9f, 0f, isMoreThanHalf = true, isPositiveArc = false, 3f, -6.7f)
                lineTo(3f, 8f)
                moveTo(3f, 3f)
                verticalLineTo(8f)
                horizontalLineTo(8f)
                moveTo(12f, 7f)
                verticalLineTo(12f)
                lineTo(15.5f, 14f)
            }
        }
    }

    val Style: ImageVector by lazy {
        icon("Style") {
            // Overlapping two cards icon
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 4f)
                horizontalLineTo(18f)
                arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                verticalLineTo(18f)
                arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                horizontalLineTo(9f)
                arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                verticalLineTo(6f)
                arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                close()
                moveTo(7f, 6.5f)
                lineTo(4.5f, 7.2f)
                arcToRelative(1.5f, 1.5f, 0f, false, false, -1f, 1.85f)
                lineTo(6.2f, 19.2f)
                arcToRelative(1.5f, 1.5f, 0f, false, false, 1.85f, 1.05f)
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(13.5f, 8.8f)
                lineTo(15.8f, 12f)
                lineTo(13.5f, 15.2f)
                lineTo(11.2f, 12f)
                close()
            }
        }
    }

    val VolumeUp: ImageVector by lazy {
        icon("VolumeUp") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(3f, 9f)
                verticalLineToRelative(6f)
                horizontalLineToRelative(4f)
                lineToRelative(5f, 5f)
                verticalLineTo(4f)
                lineTo(7f, 9f)
                horizontalLineTo(3f)
                close()
            }
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(15.5f, 8.5f)
                arcToRelative(5f, 5f, 0f, false, true, 0f, 7f)
                moveTo(18.5f, 5.5f)
                arcToRelative(9f, 9f, 0f, false, true, 0f, 13f)
            }
        }
    }

    val VolumeOff: ImageVector by lazy {
        icon("VolumeOff") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(3f, 9f)
                verticalLineToRelative(6f)
                horizontalLineToRelative(4f)
                lineToRelative(5f, 5f)
                verticalLineTo(4f)
                lineTo(7f, 9f)
                horizontalLineTo(3f)
                close()
            }
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(16f, 9f)
                lineTo(21f, 14f)
                moveTo(21f, 9f)
                lineTo(16f, 14f)
            }
        }
    }

    val TavernGlass: ImageVector by lazy {
        icon("TavernGlass") {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6f, 4f)
                horizontalLineTo(18f)
                lineTo(13.5f, 11.5f)
                verticalLineTo(19f)
                moveTo(10.5f, 11.5f)
                lineTo(6f, 4f)
                moveTo(10.5f, 11.5f)
                verticalLineTo(19f)
                moveTo(8f, 19f)
                horizontalLineTo(16f)
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(8f, 7f)
                horizontalLineTo(16f)
                lineTo(12f, 11.5f)
                close()
            }
        }
    }

    val Sparkle: ImageVector by lazy {
        icon("Sparkle") {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
                moveTo(12f, 2f)
                lineTo(14.6f, 9.4f)
                lineTo(22f, 12f)
                lineTo(14.6f, 14.6f)
                lineTo(12f, 22f)
                lineTo(9.4f, 14.6f)
                lineTo(2f, 12f)
                lineTo(9.4f, 9.4f)
                close()
            }
        }
    }

    val AutoWand: ImageVector by lazy {
        icon("AutoWand") {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(4f, 20f)
                lineTo(15f, 9f)
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(17f, 3f)
                lineTo(18.1f, 5.9f)
                lineTo(21f, 7f)
                lineTo(18.1f, 8.1f)
                lineTo(17f, 11f)
                lineTo(15.9f, 8.1f)
                lineTo(13f, 7f)
                lineTo(15.9f, 5.9f)
                close()
            }
        }
    }

    val Cut: ImageVector by lazy {
        icon("Cut") {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6f, 3f)
                lineTo(19f, 16f)
                moveTo(6f, 21f)
                lineTo(19f, 8f)
                moveTo(4f, 6f)
                arcToRelative(2.2f, 2.2f, 0f, true, false, 4.4f, 0f)
                arcToRelative(2.2f, 2.2f, 0f, true, false, -4.4f, 0f)
                moveTo(4f, 18f)
                arcToRelative(2.2f, 2.2f, 0f, true, false, 4.4f, 0f)
                arcToRelative(2.2f, 2.2f, 0f, true, false, -4.4f, 0f)
            }
        }
    }

    private inline fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()
    }
}
