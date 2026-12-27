package com.brechq.voicely.core.design.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object VoicelyIcons {

    private fun strokeIcon(
        name: String,
        strokeWidth: Float = 1.9f,
        builder: ImageVector.Builder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply(builder).build()

    private fun ImageVector.Builder.strokePath(
        strokeWidth: Float = 1.9f,
        builder: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit,
    ) {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = builder,
        )
    }

    val Mic: ImageVector by lazy {
        strokeIcon("VoicelyMic") {
            strokePath {
                moveTo(12f, 3f)
                curveTo(10.34f, 3f, 9f, 4.34f, 9f, 6f)
                verticalLineTo(12f)
                curveTo(9f, 13.66f, 10.34f, 15f, 12f, 15f)
                curveTo(13.66f, 15f, 15f, 13.66f, 15f, 12f)
                verticalLineTo(6f)
                curveTo(15f, 4.34f, 13.66f, 3f, 12f, 3f)
                close()
            }
            strokePath {
                moveTo(5.5f, 11.5f)
                curveTo(5.5f, 15.09f, 8.41f, 18f, 12f, 18f)
                curveTo(15.59f, 18f, 18.5f, 15.09f, 18.5f, 11.5f)
                moveTo(12f, 18f)
                verticalLineTo(21f)
                moveTo(9f, 21f)
                horizontalLineTo(15f)
            }
        }
    }

    val Notes: ImageVector by lazy {
        strokeIcon("VoicelyNotes") {
            strokePath {
                moveTo(6f, 4f)
                horizontalLineTo(18f)
                curveTo(19.1f, 4f, 20f, 4.9f, 20f, 6f)
                verticalLineTo(18f)
                curveTo(20f, 19.1f, 19.1f, 20f, 18f, 20f)
                horizontalLineTo(6f)
                curveTo(4.9f, 20f, 4f, 19.1f, 4f, 18f)
                verticalLineTo(6f)
                curveTo(4f, 4.9f, 4.9f, 4f, 6f, 4f)
                close()
            }
            strokePath {
                moveTo(8f, 9f)
                horizontalLineTo(16f)
                moveTo(8f, 13f)
                horizontalLineTo(16f)
                moveTo(8f, 17f)
                horizontalLineTo(12.5f)
            }
        }
    }

    val Models: ImageVector by lazy {
        strokeIcon("VoicelyModels") {
            strokePath {
                moveTo(12f, 3.5f)
                lineTo(20.5f, 8f)
                lineTo(12f, 12.5f)
                lineTo(3.5f, 8f)
                close()
            }
            strokePath {
                moveTo(3.5f, 12.5f)
                lineTo(12f, 17f)
                lineTo(20.5f, 12.5f)
            }
            strokePath {
                moveTo(3.5f, 16.5f)
                lineTo(12f, 21f)
                lineTo(20.5f, 16.5f)
            }
        }
    }

    val About: ImageVector by lazy {
        strokeIcon("VoicelyAbout") {
            strokePath {
                moveTo(12f, 4f)
                curveTo(13.93f, 4f, 15.5f, 5.57f, 15.5f, 7.5f)
                curveTo(15.5f, 9.43f, 13.93f, 11f, 12f, 11f)
                curveTo(10.07f, 11f, 8.5f, 9.43f, 8.5f, 7.5f)
                curveTo(8.5f, 5.57f, 10.07f, 4f, 12f, 4f)
                close()
            }
            strokePath {
                moveTo(5f, 20f)
                curveTo(5f, 16.69f, 8.13f, 14f, 12f, 14f)
                curveTo(15.87f, 14f, 19f, 16.69f, 19f, 20f)
            }
        }
    }

    val ImportAudio: ImageVector by lazy {
        strokeIcon("VoicelyImportAudio") {
            strokePath {
                moveTo(12f, 15f)
                verticalLineTo(4f)
                moveTo(7.5f, 8.5f)
                lineTo(12f, 4f)
                lineTo(16.5f, 8.5f)
            }
            strokePath {
                moveTo(4f, 16f)
                verticalLineTo(18f)
                curveTo(4f, 19.1f, 4.9f, 20f, 6f, 20f)
                horizontalLineTo(18f)
                curveTo(19.1f, 20f, 20f, 19.1f, 20f, 18f)
                verticalLineTo(16f)
            }
        }
    }

    val Search: ImageVector by lazy {
        strokeIcon("VoicelySearch") {
            strokePath {
                moveTo(11f, 4f)
                curveTo(14.87f, 4f, 18f, 7.13f, 18f, 11f)
                curveTo(18f, 14.87f, 14.87f, 18f, 11f, 18f)
                curveTo(7.13f, 18f, 4f, 14.87f, 4f, 11f)
                curveTo(4f, 7.13f, 7.13f, 4f, 11f, 4f)
                close()
                moveTo(16.5f, 16.5f)
                lineTo(20.5f, 20.5f)
            }
        }
    }

    val Check: ImageVector by lazy {
        strokeIcon("VoicelyCheck") {
            strokePath(strokeWidth = 2.1f) {
                moveTo(5f, 12.5f)
                lineTo(9.5f, 17f)
                lineTo(19f, 7.5f)
            }
        }
    }

    val Copy: ImageVector by lazy {
        strokeIcon("VoicelyCopy") {
            strokePath {
                moveTo(9f, 9f)
                horizontalLineTo(18f)
                curveTo(19.1f, 9f, 20f, 9.9f, 20f, 11f)
                verticalLineTo(18f)
                curveTo(20f, 19.1f, 19.1f, 20f, 18f, 20f)
                horizontalLineTo(9f)
                curveTo(7.9f, 20f, 7f, 19.1f, 7f, 18f)
                verticalLineTo(11f)
                curveTo(7f, 9.9f, 7.9f, 9f, 9f, 9f)
                close()
            }
            strokePath {
                moveTo(16f, 9f)
                verticalLineTo(6f)
                curveTo(16f, 4.9f, 15.1f, 4f, 14f, 4f)
                horizontalLineTo(6f)
                curveTo(4.9f, 4f, 4f, 4.9f, 4f, 6f)
                verticalLineTo(14f)
                curveTo(4f, 15.1f, 4.9f, 16f, 6f, 16f)
                horizontalLineTo(7f)
            }
        }
    }

    val BookmarkSave: ImageVector by lazy {
        strokeIcon("VoicelyBookmarkSave") {
            strokePath {
                moveTo(6.5f, 4f)
                horizontalLineTo(17.5f)
                curveTo(18.33f, 4f, 19f, 4.67f, 19f, 5.5f)
                verticalLineTo(20f)
                lineTo(12f, 15.5f)
                lineTo(5f, 20f)
                verticalLineTo(5.5f)
                curveTo(5f, 4.67f, 5.67f, 4f, 6.5f, 4f)
                close()
            }
        }
    }

    val Trash: ImageVector by lazy {
        strokeIcon("VoicelyTrash") {
            strokePath {
                moveTo(4f, 7f)
                horizontalLineTo(20f)
                moveTo(9f, 7f)
                verticalLineTo(4.5f)
                curveTo(9f, 4.22f, 9.22f, 4f, 9.5f, 4f)
                horizontalLineTo(14.5f)
                curveTo(14.78f, 4f, 15f, 4.22f, 15f, 4.5f)
                verticalLineTo(7f)
                moveTo(6.5f, 7f)
                lineTo(7.5f, 19f)
                curveTo(7.58f, 19.6f, 8.08f, 20f, 8.7f, 20f)
                horizontalLineTo(15.3f)
                curveTo(15.92f, 20f, 16.42f, 19.6f, 16.5f, 19f)
                lineTo(17.5f, 7f)
                moveTo(10f, 11f)
                verticalLineTo(16f)
                moveTo(14f, 11f)
                verticalLineTo(16f)
            }
        }
    }

    val Close: ImageVector by lazy {
        strokeIcon("VoicelyClose") {
            strokePath {
                moveTo(6f, 6f)
                lineTo(18f, 18f)
                moveTo(18f, 6f)
                lineTo(6f, 18f)
            }
        }
    }

    val ArrowBack: ImageVector by lazy {
        strokeIcon("VoicelyArrowBack") {
            strokePath {
                moveTo(19f, 12f)
                horizontalLineTo(5f)
                moveTo(11f, 6f)
                lineTo(5f, 12f)
                lineTo(11f, 18f)
            }
        }
    }

    val Heart: ImageVector by lazy {
        strokeIcon("VoicelyHeart") {
            strokePath {
                moveTo(12f, 20f)
                curveTo(12f, 20f, 4f, 14.8f, 4f, 9.2f)
                curveTo(4f, 6.4f, 6.2f, 4.5f, 8.7f, 4.5f)
                curveTo(10.2f, 4.5f, 11.4f, 5.2f, 12f, 6.3f)
                curveTo(12.6f, 5.2f, 13.8f, 4.5f, 15.3f, 4.5f)
                curveTo(17.8f, 4.5f, 20f, 6.4f, 20f, 9.2f)
                curveTo(20f, 14.8f, 12f, 20f, 12f, 20f)
                close()
            }
        }
    }

    val GitHub: ImageVector by lazy {
        ImageVector.Builder(
            name = "VoicelyGitHub",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.EvenOdd,
            ) {
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                curveTo(2f, 16.42f, 4.87f, 20.17f, 8.84f, 21.5f)
                curveTo(9.34f, 21.58f, 9.5f, 21.27f, 9.5f, 21f)
                verticalLineTo(19.31f)
                curveTo(6.73f, 19.91f, 6.14f, 17.97f, 6.14f, 17.97f)
                curveTo(5.68f, 16.81f, 5.03f, 16.5f, 5.03f, 16.5f)
                curveTo(4.12f, 15.88f, 5.1f, 15.9f, 5.1f, 15.9f)
                curveTo(6.1f, 15.97f, 6.63f, 16.93f, 6.63f, 16.93f)
                curveTo(7.52f, 18.45f, 8.97f, 18f, 9.54f, 17.76f)
                curveTo(9.63f, 17.11f, 9.89f, 16.67f, 10.17f, 16.42f)
                curveTo(7.95f, 16.17f, 5.62f, 15.31f, 5.62f, 11.49f)
                curveTo(5.62f, 10.39f, 6f, 9.5f, 6.65f, 8.79f)
                curveTo(6.55f, 8.54f, 6.2f, 7.5f, 6.75f, 6.15f)
                curveTo(6.75f, 6.15f, 7.59f, 5.88f, 9.5f, 7.17f)
                curveTo(10.29f, 6.95f, 11.15f, 6.84f, 12f, 6.84f)
                curveTo(12.85f, 6.84f, 13.71f, 6.95f, 14.5f, 7.17f)
                curveTo(16.41f, 5.88f, 17.25f, 6.15f, 17.25f, 6.15f)
                curveTo(17.8f, 7.5f, 17.45f, 8.54f, 17.35f, 8.79f)
                curveTo(18f, 9.5f, 18.38f, 10.39f, 18.38f, 11.49f)
                curveTo(18.38f, 15.32f, 16.04f, 16.16f, 13.81f, 16.41f)
                curveTo(14.17f, 16.72f, 14.5f, 17.33f, 14.5f, 18.26f)
                verticalLineTo(21f)
                curveTo(14.5f, 21.27f, 14.66f, 21.59f, 15.17f, 21.5f)
                curveTo(19.14f, 20.16f, 22f, 16.42f, 22f, 12f)
                curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
                close()
            }
        }.build()
    }

    val Backspace: ImageVector by lazy {
        strokeIcon("VoicelyBackspace") {
            strokePath {
                moveTo(21f, 6f)
                horizontalLineTo(9.5f)
                lineTo(3.5f, 12f)
                lineTo(9.5f, 18f)
                horizontalLineTo(21f)
                curveTo(21.55f, 18f, 22f, 17.55f, 22f, 17f)
                verticalLineTo(7f)
                curveTo(22f, 6.45f, 21.55f, 6f, 21f, 6f)
                close()
                moveTo(12.5f, 9.5f)
                lineTo(17.5f, 14.5f)
                moveTo(17.5f, 9.5f)
                lineTo(12.5f, 14.5f)
            }
        }
    }

    val Info: ImageVector by lazy {
        strokeIcon("VoicelyInfo") {
            strokePath {
                moveTo(12f, 3.5f)
                curveTo(16.69f, 3.5f, 20.5f, 7.31f, 20.5f, 12f)
                curveTo(20.5f, 16.69f, 16.69f, 20.5f, 12f, 20.5f)
                curveTo(7.31f, 20.5f, 3.5f, 16.69f, 3.5f, 12f)
                curveTo(3.5f, 7.31f, 7.31f, 3.5f, 12f, 3.5f)
                close()
                moveTo(12f, 11f)
                verticalLineTo(16f)
                moveTo(12f, 7.8f)
                horizontalLineTo(12.01f)
            }
        }
    }

    val Warning: ImageVector by lazy {
        strokeIcon("VoicelyWarning") {
            strokePath {
                moveTo(12f, 3.5f)
                lineTo(21f, 19.5f)
                horizontalLineTo(3f)
                close()
                moveTo(12f, 9.5f)
                verticalLineTo(13.5f)
                moveTo(12f, 16.5f)
                horizontalLineTo(12.01f)
            }
        }
    }
}
