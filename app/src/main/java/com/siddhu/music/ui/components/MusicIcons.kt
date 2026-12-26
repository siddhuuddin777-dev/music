package com.siddhu.music.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lightweight Apple Music-inspired 24dp vector icons (avoids heavy material-icons-extended dep).
 */
object MusicIcons {

    val Home: ImageVector by lazy {
        ImageVector.Builder(
            name = "Home",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.NonZero,
            ) {
                moveTo(12f, 3.1f)
                curveTo(11.6f, 3.1f, 11.2f, 3.25f, 10.9f, 3.5f)
                lineTo(3.6f, 9.75f)
                curveTo(3.2f, 10.1f, 3f, 10.6f, 3f, 11.1f)
                verticalLineTo(19.2f)
                curveTo(3f, 20.2f, 3.8f, 21f, 4.8f, 21f)
                horizontalLineTo(8.8f)
                curveTo(9.35f, 21f, 9.8f, 20.55f, 9.8f, 20f)
                verticalLineTo(15.2f)
                curveTo(9.8f, 14.5f, 10.35f, 14f, 11f, 14f)
                horizontalLineTo(13f)
                curveTo(13.65f, 14f, 14.2f, 14.5f, 14.2f, 15.2f)
                verticalLineTo(20f)
                curveTo(14.2f, 20.55f, 14.65f, 21f, 15.2f, 21f)
                horizontalLineTo(19.2f)
                curveTo(20.2f, 21f, 21f, 20.2f, 21f, 19.2f)
                verticalLineTo(11.1f)
                curveTo(21f, 10.6f, 20.8f, 10.1f, 20.4f, 9.75f)
                lineTo(13.1f, 3.5f)
                curveTo(12.8f, 3.25f, 12.4f, 3.1f, 12f, 3.1f)
                close()
            }
        }.build()
    }

    val Library: ImageVector by lazy {
        ImageVector.Builder(
            name = "Library",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
            ) {
                // Back stacked card top bar
                moveTo(6.5f, 3f)
                horizontalLineTo(17.5f)
                curveTo(18.05f, 3f, 18.5f, 3.45f, 18.5f, 4f)
                curveTo(18.5f, 4.55f, 18.05f, 5f, 17.5f, 5f)
                horizontalLineTo(6.5f)
                curveTo(5.95f, 5f, 5.5f, 4.55f, 5.5f, 4f)
                curveTo(5.5f, 3.45f, 5.95f, 3f, 6.5f, 3f)
                close()
                // Front rounded square container with note cutout
                moveTo(5.6f, 6.8f)
                horizontalLineTo(18.4f)
                curveTo(19.83f, 6.8f, 21f, 7.97f, 21f, 9.4f)
                verticalLineTo(18.4f)
                curveTo(21f, 19.83f, 19.83f, 21f, 18.4f, 21f)
                horizontalLineTo(5.6f)
                curveTo(4.17f, 21f, 3f, 19.83f, 3f, 18.4f)
                verticalLineTo(9.4f)
                curveTo(3f, 7.97f, 4.17f, 6.8f, 5.6f, 6.8f)
                close()
            }
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.EvenOdd,
            ) {
                moveTo(14.5f, 10.2f)
                lineTo(10.7f, 11.1f)
                verticalLineTo(15.6f)
                curveTo(10.4f, 15.4f, 9.9f, 15.3f, 9.4f, 15.4f)
                curveTo(8.5f, 15.6f, 7.9f, 16.3f, 8.1f, 17.1f)
                curveTo(8.3f, 17.9f, 9.1f, 18.4f, 10f, 18.2f)
                curveTo(10.9f, 18f, 11.5f, 17.3f, 11.5f, 16.5f)
                verticalLineTo(12.6f)
                lineTo(13.8f, 12.1f)
                verticalLineTo(14.7f)
                curveTo(13.5f, 14.5f, 13f, 14.4f, 12.5f, 14.5f)
                curveTo(11.6f, 14.7f, 11.1f, 15.4f, 11.2f, 16.2f)
                curveTo(11.4f, 17f, 12.2f, 17.5f, 13.1f, 17.3f)
                curveTo(14f, 17.1f, 14.6f, 16.4f, 14.6f, 15.6f)
                verticalLineTo(10.7f)
                curveTo(14.6f, 10.4f, 14.55f, 10.2f, 14.5f, 10.2f)
                close()
            }
        }.build()
    }

    val LibrarySimple: ImageVector by lazy {
        ImageVector.Builder(
            name = "LibrarySimple",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4f, 6f)
                lineTo(4f, 18f)
                moveTo(8.5f, 5f)
                lineTo(8.5f, 19f)
                moveTo(13f, 6f)
                lineTo(18.5f, 18.5f)
            }
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(13f, 18.5f)
                lineTo(13f, 6f)
            }
        }.build()
    }

    val Search: ImageVector by lazy {
        ImageVector.Builder(
            name = "Search",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(10.8f, 4.2f)
                curveTo(14.44f, 4.2f, 17.4f, 7.16f, 17.4f, 10.8f)
                curveTo(17.4f, 14.44f, 14.44f, 17.4f, 10.8f, 17.4f)
                curveTo(7.16f, 17.4f, 4.2f, 14.44f, 4.2f, 10.8f)
                curveTo(4.2f, 7.16f, 7.16f, 4.2f, 10.8f, 4.2f)
                close()
                moveTo(15.7f, 15.7f)
                lineTo(20.1f, 20.1f)
            }
        }.build()
    }

    val Play: ImageVector by lazy {
        ImageVector.Builder(
            name = "Play",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(7.4f, 4.8f)
                curveTo(6.7f, 4.35f, 5.8f, 4.85f, 5.8f, 5.7f)
                verticalLineTo(18.3f)
                curveTo(5.8f, 19.15f, 6.7f, 19.65f, 7.4f, 19.2f)
                lineTo(18.2f, 12.9f)
                curveTo(18.9f, 12.5f, 18.9f, 11.5f, 18.2f, 11.1f)
                close()
            }
        }.build()
    }

    val Pause: ImageVector by lazy {
        ImageVector.Builder(
            name = "Pause",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(7f, 5f)
                horizontalLineTo(9.8f)
                curveTo(10.35f, 5f, 10.8f, 5.45f, 10.8f, 6f)
                verticalLineTo(18f)
                curveTo(10.8f, 18.55f, 10.35f, 19f, 9.8f, 19f)
                horizontalLineTo(7f)
                curveTo(6.45f, 19f, 6f, 18.55f, 6f, 18f)
                verticalLineTo(6f)
                curveTo(6f, 5.45f, 6.45f, 5f, 7f, 5f)
                close()
                moveTo(14.2f, 5f)
                horizontalLineTo(17f)
                curveTo(17.55f, 5f, 18f, 5.45f, 18f, 6f)
                verticalLineTo(18f)
                curveTo(18f, 18.55f, 17.55f, 19f, 17f, 19f)
                horizontalLineTo(14.2f)
                curveTo(13.65f, 19f, 13.2f, 18.55f, 13.2f, 18f)
                verticalLineTo(6f)
                curveTo(13.2f, 5.45f, 13.65f, 5f, 14.2f, 5f)
                close()
            }
        }.build()
    }

    val SkipNext: ImageVector by lazy {
        ImageVector.Builder(
            name = "SkipNext",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(5.6f, 5.9f)
                curveTo(5f, 5.5f, 4.2f, 5.95f, 4.2f, 6.7f)
                verticalLineTo(17.3f)
                curveTo(4.2f, 18.05f, 5f, 18.5f, 5.6f, 18.1f)
                lineTo(13.4f, 12.8f)
                curveTo(13.95f, 12.42f, 13.95f, 11.58f, 13.4f, 11.2f)
                close()
                moveTo(13.4f, 5.9f)
                curveTo(12.8f, 5.5f, 12f, 5.95f, 12f, 6.7f)
                verticalLineTo(17.3f)
                curveTo(12f, 18.05f, 12.8f, 18.5f, 13.4f, 18.1f)
                lineTo(20.6f, 12.8f)
                curveTo(21.15f, 12.42f, 21.15f, 11.58f, 20.6f, 11.2f)
                close()
            }
        }.build()
    }

    val MusicNote: ImageVector by lazy {
        ImageVector.Builder(
            name = "MusicNote",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(18.2f, 3.6f)
                lineTo(10.1f, 5.4f)
                curveTo(9.45f, 5.55f, 9f, 6.1f, 9f, 6.75f)
                verticalLineTo(15.6f)
                curveTo(8.5f, 15.32f, 7.9f, 15.2f, 7.25f, 15.3f)
                curveTo(5.7f, 15.52f, 4.6f, 16.75f, 4.8f, 18.05f)
                curveTo(5f, 19.35f, 6.4f, 20.2f, 7.95f, 19.98f)
                curveTo(9.4f, 19.77f, 10.5f, 18.65f, 10.5f, 17.4f)
                verticalLineTo(9.55f)
                lineTo(17.7f, 7.95f)
                verticalLineTo(13.8f)
                curveTo(17.2f, 13.52f, 16.6f, 13.4f, 15.95f, 13.5f)
                curveTo(14.4f, 13.72f, 13.3f, 14.95f, 13.5f, 16.25f)
                curveTo(13.7f, 17.55f, 15.1f, 18.4f, 16.65f, 18.18f)
                curveTo(18.1f, 17.97f, 19.2f, 16.85f, 19.2f, 15.6f)
                verticalLineTo(4.7f)
                curveTo(19.2f, 4f, 18.8f, 3.47f, 18.2f, 3.6f)
                close()
            }
        }.build()
    }

    val Headphones: ImageVector by lazy {
        ImageVector.Builder(
            name = "Headphones",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4f, 13f)
                verticalLineTo(12f)
                curveTo(4f, 7.58f, 7.58f, 4f, 12f, 4f)
                curveTo(16.42f, 4f, 20f, 7.58f, 20f, 12f)
                verticalLineTo(13f)
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(4.5f, 12.2f)
                horizontalLineTo(6.5f)
                curveTo(7.33f, 12.2f, 8f, 12.87f, 8f, 13.7f)
                verticalLineTo(18.2f)
                curveTo(8f, 19.03f, 7.33f, 19.7f, 6.5f, 19.7f)
                horizontalLineTo(5.2f)
                curveTo(3.98f, 19.7f, 3f, 18.72f, 3f, 17.5f)
                verticalLineTo(13.7f)
                curveTo(3f, 12.87f, 3.67f, 12.2f, 4.5f, 12.2f)
                close()
                moveTo(17.5f, 12.2f)
                horizontalLineTo(19.5f)
                curveTo(20.33f, 12.2f, 21f, 12.87f, 21f, 13.7f)
                verticalLineTo(17.5f)
                curveTo(21f, 18.72f, 20.02f, 19.7f, 18.8f, 19.7f)
                horizontalLineTo(17.5f)
                curveTo(16.67f, 19.7f, 16f, 19.03f, 16f, 18.2f)
                verticalLineTo(13.7f)
                curveTo(16f, 12.87f, 16.67f, 12.2f, 17.5f, 12.2f)
                close()
            }
        }.build()
    }

    val Close: ImageVector by lazy {
        ImageVector.Builder(
            name = "Close",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
            ) {
                moveTo(7f, 7f)
                lineTo(17f, 17f)
                moveTo(17f, 7f)
                lineTo(7f, 17f)
            }
        }.build()
    }

    val Shuffle: ImageVector by lazy {
        ImageVector.Builder(
            name = "Shuffle",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(4f, 17f)
                horizontalLineTo(6.5f)
                curveTo(8.3f, 17f, 9.6f, 16f, 11f, 14f)
                lineTo(13f, 10f)
                curveTo(14.4f, 8f, 15.7f, 7f, 17.5f, 7f)
                horizontalLineTo(20f)
                moveTo(17.5f, 4.5f)
                lineTo(20f, 7f)
                lineTo(17.5f, 9.5f)
                moveTo(4f, 7f)
                horizontalLineTo(6.5f)
                curveTo(7.9f, 7f, 9f, 7.6f, 10f, 8.9f)
                moveTo(14f, 15.1f)
                curveTo(15f, 16.4f, 16.1f, 17f, 17.5f, 17f)
                horizontalLineTo(20f)
                moveTo(17.5f, 14.5f)
                lineTo(20f, 17f)
                lineTo(17.5f, 19.5f)
            }
        }.build()
    }
}
