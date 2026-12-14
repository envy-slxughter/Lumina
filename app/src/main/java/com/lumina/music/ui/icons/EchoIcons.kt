package com.lumina.music.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.unit.dp

/**
 * Rounded-stroke icon set in the spirit of Echo Music.
 *
 * Every glyph is drawn on a 24 x 24 viewport with a 1.8dp stroke, round caps and round
 * joins. Nothing here is a raster asset: the icons scale cleanly and are tinted by
 * `Icon(tint = ...)`, so they always inherit the contrast-safe theme colours.
 */
object EchoIcons {

    private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply(block).build()

    private fun ImageVector.Builder.stroke(
        width: Float = 1.8f,
        block: PathBuilder.() -> Unit,
    ) = apply {
        addPath(
            pathData = PathBuilder().apply(block).nodes,
            pathFillType = PathFillType.NonZero,
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }

    private fun ImageVector.Builder.solid(block: PathBuilder.() -> Unit) = apply {
        addPath(
            pathData = PathBuilder().apply(block).nodes,
            pathFillType = PathFillType.NonZero,
            fill = SolidColor(Color.Black),
            stroke = null,
        )
    }

    private fun PathBuilder.circle(cx: Float, cy: Float, r: Float) {
        val k = r * 0.5523f
        moveTo(cx, cy - r)
        curveTo(cx + k, cy - r, cx + r, cy - k, cx + r, cy)
        curveTo(cx + r, cy + k, cx + k, cy + r, cx, cy + r)
        curveTo(cx - k, cy + r, cx - r, cy + k, cx - r, cy)
        curveTo(cx - r, cy - k, cx - k, cy - r, cx, cy - r)
        close()
    }

    private fun ImageVector.Builder.chevron(x: Float, y: Float, dx: Float, dy: Float) {
        stroke {
            moveTo(x - dx, y - dy)
            lineTo(x, y)
            lineTo(x - dx, y + dy)
        }
    }

    // ------------------------------------------------------------------ navigation

    val Home: ImageVector = icon("EchoHome") {
        stroke {
            moveTo(3.4f, 10.9f)
            lineTo(12f, 3.8f)
            lineTo(20.6f, 10.9f)
        }
        stroke {
            moveTo(5.9f, 9.7f)
            lineTo(5.9f, 19.6f)
            lineTo(18.1f, 19.6f)
            lineTo(18.1f, 9.7f)
        }
        stroke {
            moveTo(10f, 19.6f)
            lineTo(10f, 14.2f)
            lineTo(14f, 14.2f)
            lineTo(14f, 19.6f)
        }
    }

    /** Broadcast-style radio glyph used for Explore. */
    val Radio: ImageVector = icon("EchoRadio") {
        solid { circle(12f, 12f, 1.9f) }
        stroke {
            moveTo(7.4f, 7.4f)
            curveTo(4.6f, 10f, 4.6f, 14f, 7.4f, 16.6f)
        }
        stroke {
            moveTo(16.6f, 7.4f)
            curveTo(19.4f, 10f, 19.4f, 14f, 16.6f, 16.6f)
        }
        stroke {
            moveTo(4.4f, 4.4f)
            curveTo(0.6f, 8.4f, 0.6f, 15.6f, 4.4f, 19.6f)
        }
        stroke {
            moveTo(19.6f, 4.4f)
            curveTo(23.4f, 8.4f, 23.4f, 15.6f, 19.6f, 19.6f)
        }
    }

    val Search: ImageVector = icon("EchoSearch") {
        stroke { circle(10.6f, 10.6f, 6.3f) }
        stroke {
            moveTo(15.3f, 15.3f)
            lineTo(20.2f, 20.2f)
        }
    }

    val Library: ImageVector = icon("EchoLibrary") {
        stroke {
            moveTo(5.4f, 5.6f)
            lineTo(5.4f, 18.6f)
        }
        stroke {
            moveTo(10f, 3.9f)
            lineTo(10f, 20.1f)
        }
        stroke {
            moveTo(14.6f, 6f)
            lineTo(14.6f, 18f)
        }
        stroke {
            moveTo(18f, 7.2f)
            lineTo(20.4f, 17.4f)
        }
    }

    val More: ImageVector = icon("EchoMore") {
        solid { circle(5.6f, 12f, 1.45f) }
        solid { circle(12f, 12f, 1.45f) }
        solid { circle(18.4f, 12f, 1.45f) }
    }

    // ------------------------------------------------------------------ top bar

    val History: ImageVector = icon("EchoHistory") {
        stroke { circle(12f, 12.4f, 7.9f) }
        stroke {
            moveTo(12f, 8.2f)
            lineTo(12f, 12.4f)
            lineTo(15.2f, 13.9f)
        }
    }

    val Settings: ImageVector = icon("EchoSettings") {
        stroke { circle(12f, 12f, 3.1f) }
        stroke { moveTo(17.4f, 12f); lineTo(19.4f, 12f) }
        stroke { moveTo(15.8f, 15.8f); lineTo(17.2f, 17.2f) }
        stroke { moveTo(12f, 17.4f); lineTo(12f, 19.4f) }
        stroke { moveTo(8.2f, 15.8f); lineTo(6.8f, 17.2f) }
        stroke { moveTo(6.6f, 12f); lineTo(4.6f, 12f) }
        stroke { moveTo(8.2f, 8.2f); lineTo(6.8f, 6.8f) }
        stroke { moveTo(12f, 6.6f); lineTo(12f, 4.6f) }
        stroke { moveTo(15.8f, 8.2f); lineTo(17.2f, 6.8f) }
    }

    val Equalizer: ImageVector = icon("EchoEqualizer") {
        stroke { moveTo(6f, 4.6f); lineTo(6f, 19.4f) }
        solid { circle(6f, 9.4f, 1.9f) }
        stroke { moveTo(12f, 4.6f); lineTo(12f, 19.4f) }
        solid { circle(12f, 15f, 1.9f) }
        stroke { moveTo(18f, 4.6f); lineTo(18f, 19.4f) }
        solid { circle(18f, 7.6f, 1.9f) }
    }

    val Back: ImageVector = icon("EchoBack") {
        stroke {
            moveTo(15f, 4.8f)
            lineTo(8f, 12f)
            lineTo(15f, 19.2f)
        }
    }

    val ChevronDown: ImageVector = icon("EchoChevronDown") {
        stroke {
            moveTo(6.4f, 9.4f)
            lineTo(12f, 15f)
            lineTo(17.6f, 9.4f)
        }
    }

    val Close: ImageVector = icon("EchoClose") {
        stroke { moveTo(7f, 7f); lineTo(17f, 17f) }
        stroke { moveTo(17f, 7f); lineTo(7f, 17f) }
    }

    // ------------------------------------------------------------------ transport

    val Previous: ImageVector = icon("EchoPrevious") {
        stroke(width = 2.1f) { moveTo(6.2f, 6.4f); lineTo(6.2f, 17.6f) }
        solid {
            moveTo(18.2f, 6.2f)
            lineTo(8.9f, 12f)
            lineTo(18.2f, 17.8f)
            close()
        }
    }

    val Next: ImageVector = icon("EchoNext") {
        stroke(width = 2.1f) { moveTo(17.8f, 6.4f); lineTo(17.8f, 17.6f) }
        solid {
            moveTo(5.8f, 6.2f)
            lineTo(15.1f, 12f)
            lineTo(5.8f, 17.8f)
            close()
        }
    }

    val Play: ImageVector = icon("EchoPlay") {
        solid {
            moveTo(7.8f, 4.9f)
            lineTo(19.2f, 12f)
            lineTo(7.8f, 19.1f)
            close()
        }
    }

    val Pause: ImageVector = icon("EchoPause") {
        stroke(width = 3.3f) { moveTo(9f, 5.8f); lineTo(9f, 18.2f) }
        stroke(width = 3.3f) { moveTo(15.2f, 5.8f); lineTo(15.2f, 18.2f) }
    }

    // ------------------------------------------------------------------ now playing

    val Heart: ImageVector = icon("EchoHeart") {
        stroke {
            moveTo(12f, 19.8f)
            curveTo(6.3f, 16.1f, 3.5f, 13.4f, 3.5f, 9.9f)
            curveTo(3.5f, 7.2f, 5.7f, 5.2f, 8.3f, 5.2f)
            curveTo(10.1f, 5.2f, 11.3f, 6.4f, 12f, 7.5f)
            curveTo(12.7f, 6.4f, 13.9f, 5.2f, 15.7f, 5.2f)
            curveTo(18.3f, 5.2f, 20.5f, 7.2f, 20.5f, 9.9f)
            curveTo(20.5f, 13.4f, 17.7f, 16.1f, 12f, 19.8f)
            close()
        }
    }

    val HeartFilled: ImageVector = icon("EchoHeartFilled") {
        solid {
            moveTo(12f, 19.8f)
            curveTo(6.3f, 16.1f, 3.5f, 13.4f, 3.5f, 9.9f)
            curveTo(3.5f, 7.2f, 5.7f, 5.2f, 8.3f, 5.2f)
            curveTo(10.1f, 5.2f, 11.3f, 6.4f, 12f, 7.5f)
            curveTo(12.7f, 6.4f, 13.9f, 5.2f, 15.7f, 5.2f)
            curveTo(18.3f, 5.2f, 20.5f, 7.2f, 20.5f, 9.9f)
            curveTo(20.5f, 13.4f, 17.7f, 16.1f, 12f, 19.8f)
            close()
        }
    }

    val PlaylistAdd: ImageVector = icon("EchoPlaylistAdd") {
        stroke { moveTo(4f, 6.6f); lineTo(13f, 6.6f) }
        stroke { moveTo(4f, 11.6f); lineTo(13f, 11.6f) }
        stroke { moveTo(4f, 16.6f); lineTo(9.8f, 16.6f) }
        stroke { moveTo(18f, 9.4f); lineTo(18f, 16.2f) }
        stroke { moveTo(14.6f, 12.8f); lineTo(21.4f, 12.8f) }
    }

    val Queue: ImageVector = icon("EchoQueue") {
        stroke { moveTo(4f, 6.4f); lineTo(15.4f, 6.4f) }
        stroke { moveTo(4f, 11.4f); lineTo(15.4f, 11.4f) }
        stroke { moveTo(4f, 16.4f); lineTo(10.4f, 16.4f) }
        stroke { circle(17.2f, 16.8f, 2.2f) }
        stroke { moveTo(19.4f, 16.8f); lineTo(19.4f, 9.6f) }
        stroke { moveTo(19.4f, 9.6f); lineTo(21.6f, 10.4f) }
    }

    val Speaker: ImageVector = icon("EchoSpeaker") {
        stroke {
            moveTo(5.4f, 9.4f)
            lineTo(5.4f, 14.6f)
            lineTo(8.6f, 14.6f)
            lineTo(13.4f, 18.2f)
            lineTo(13.4f, 5.8f)
            lineTo(8.6f, 9.4f)
            close()
        }
        stroke {
            moveTo(16.2f, 9.2f)
            curveTo(17.4f, 10.6f, 17.4f, 13.4f, 16.2f, 14.8f)
        }
        stroke {
            moveTo(18.6f, 6.8f)
            curveTo(20.9f, 9.8f, 20.9f, 14.2f, 18.6f, 17.2f)
        }
    }

    val SleepTimer: ImageVector = icon("EchoSleepTimer") {
        stroke { moveTo(9.4f, 3.4f); lineTo(14.6f, 3.4f) }
        stroke { moveTo(12f, 3.4f); lineTo(12f, 5.9f) }
        stroke { circle(12f, 13.2f, 7.3f) }
        stroke {
            moveTo(12f, 9.4f)
            lineTo(12f, 13.2f)
            lineTo(15f, 14.8f)
        }
    }

    val Lyrics: ImageVector = icon("EchoLyrics") {
        stroke {
            moveTo(6f, 4f)
            lineTo(14.6f, 4f)
            lineTo(18f, 7.4f)
            lineTo(18f, 20f)
            lineTo(6f, 20f)
            close()
        }
        stroke { moveTo(9f, 11.4f); lineTo(15f, 11.4f) }
        stroke { moveTo(9f, 15.4f); lineTo(15f, 15.4f) }
    }

    val Speed: ImageVector = icon("EchoSpeed") {
        stroke {
            moveTo(4.2f, 16.8f)
            curveTo(4.2f, 9.8f, 7.8f, 5.8f, 12f, 5.8f)
            curveTo(16.2f, 5.8f, 19.8f, 9.8f, 19.8f, 16.8f)
        }
        stroke {
            moveTo(12f, 16.8f)
            lineTo(16.1f, 10.5f)
        }
        stroke(width = 2.2f) { moveTo(12f, 16.8f); lineTo(12f, 16.9f) }
    }

    val Shuffle: ImageVector = icon("EchoShuffle") {
        stroke {
            moveTo(4f, 17f)
            lineTo(20f, 7.2f)
        }
        stroke {
            moveTo(4f, 7.2f)
            lineTo(20f, 17f)
        }
        stroke {
            moveTo(17.2f, 6.2f)
            lineTo(20f, 7.2f)
            lineTo(19.2f, 10.2f)
        }
        stroke {
            moveTo(17.2f, 18f)
            lineTo(20f, 17f)
            lineTo(19.2f, 14f)
        }
    }

    val Repeat: ImageVector = icon("EchoRepeat") {
        stroke {
            moveTo(7.6f, 5.6f)
            lineTo(17.6f, 5.6f)
            lineTo(17.6f, 10.4f)
        }
        stroke {
            moveTo(15.8f, 3.9f)
            lineTo(17.6f, 5.6f)
            lineTo(15.8f, 7.3f)
        }
        stroke {
            moveTo(16.4f, 18.4f)
            lineTo(6.4f, 18.4f)
            lineTo(6.4f, 13.6f)
        }
        stroke {
            moveTo(8.2f, 20.1f)
            lineTo(6.4f, 18.4f)
            lineTo(8.2f, 16.7f)
        }
    }

    val RepeatOne: ImageVector = icon("EchoRepeatOne") {
        stroke {
            moveTo(7.6f, 5.6f)
            lineTo(17.6f, 5.6f)
            lineTo(17.6f, 10.4f)
        }
        stroke {
            moveTo(15.8f, 3.9f)
            lineTo(17.6f, 5.6f)
            lineTo(15.8f, 7.3f)
        }
        stroke {
            moveTo(16.4f, 18.4f)
            lineTo(6.4f, 18.4f)
            lineTo(6.4f, 13.6f)
        }
        stroke {
            moveTo(8.2f, 20.1f)
            lineTo(6.4f, 18.4f)
            lineTo(8.2f, 16.7f)
        }
        stroke(width = 1.7f) {
            moveTo(12.2f, 10.4f)
            lineTo(12.2f, 14.6f)
        }
        stroke(width = 1.7f) {
            moveTo(13.6f, 10.4f)
            lineTo(12.2f, 10.4f)
        }
    }
}
