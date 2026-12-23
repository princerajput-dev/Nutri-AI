package com.example.nutri.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Custom minimalist rounded-stroke vector icons tailored to the Nutri AI visual language.
 * Keeps APK size tiny and matches the reference UI closely without extra icon-pack bloat.
 */
object NutriIcons {

    private fun strokeIcon(
        name: String,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply(block).build()

    private val StrokeColor = SolidColor(Color(0xFF18181B))

    val Home: ImageVector by lazy {
        strokeIcon("NutriHome") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.5f, 10.6f)
                lineTo(12f, 3.8f)
                lineTo(20.5f, 10.6f)
                moveTo(5.8f, 9.5f)
                verticalLineTo(18.6f)
                curveTo(5.8f, 19.4f, 6.4f, 20f, 7.2f, 20f)
                horizontalLineTo(16.8f)
                curveTo(17.6f, 20f, 18.2f, 19.4f, 18.2f, 18.6f)
                verticalLineTo(9.5f)
                moveTo(9.8f, 20f)
                verticalLineTo(14.5f)
                curveTo(9.8f, 13.9f, 10.3f, 13.4f, 10.9f, 13.4f)
                horizontalLineTo(13.1f)
                curveTo(13.7f, 13.4f, 14.2f, 13.9f, 14.2f, 14.5f)
                verticalLineTo(20f)
            }
        }
    }

    val ClipboardPlan: ImageVector by lazy {
        strokeIcon("NutriClipboardPlan") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 5.2f)
                horizontalLineTo(6.8f)
                curveTo(5.8f, 5.2f, 5f, 6f, 5f, 7f)
                verticalLineTo(18.6f)
                curveTo(5f, 19.6f, 5.8f, 20.4f, 6.8f, 20.4f)
                horizontalLineTo(17.2f)
                curveTo(18.2f, 20.4f, 19f, 19.6f, 19f, 18.6f)
                verticalLineTo(7f)
                curveTo(19f, 6f, 18.2f, 5.2f, 17.2f, 5.2f)
                horizontalLineTo(15f)
                moveTo(9.2f, 3.8f)
                horizontalLineTo(14.8f)
                curveTo(15.3f, 3.8f, 15.7f, 4.2f, 15.7f, 4.7f)
                verticalLineTo(5.9f)
                curveTo(15.7f, 6.4f, 15.3f, 6.8f, 14.8f, 6.8f)
                horizontalLineTo(9.2f)
                curveTo(8.7f, 6.8f, 8.3f, 6.4f, 8.3f, 5.9f)
                verticalLineTo(4.7f)
                curveTo(8.3f, 4.2f, 8.7f, 3.8f, 9.2f, 3.8f)
                close()
                moveTo(8.8f, 11.4f)
                horizontalLineTo(15.2f)
                moveTo(8.8f, 15.4f)
                horizontalLineTo(13.2f)
            }
        }
    }

    val Sparkle: ImageVector by lazy {
        strokeIcon("NutriSparkle") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(11f, 3.5f)
                lineTo(12.6f, 8.9f)
                lineTo(18f, 10.5f)
                lineTo(12.6f, 12.1f)
                lineTo(11f, 17.5f)
                lineTo(9.4f, 12.1f)
                lineTo(4f, 10.5f)
                lineTo(9.4f, 8.9f)
                close()
                moveTo(18.2f, 15.2f)
                lineTo(18.9f, 17.3f)
                lineTo(21f, 18f)
                lineTo(18.9f, 18.7f)
                lineTo(18.2f, 20.8f)
                lineTo(17.5f, 18.7f)
                lineTo(15.4f, 18f)
                lineTo(17.5f, 17.3f)
                close()
            }
        }
    }

    val SparkleFilled: ImageVector by lazy {
        strokeIcon("NutriSparkleFilled") {
            path(fill = StrokeColor) {
                moveTo(11f, 3.2f)
                lineTo(12.7f, 8.7f)
                lineTo(18.2f, 10.4f)
                lineTo(12.7f, 12.1f)
                lineTo(11f, 17.6f)
                lineTo(9.3f, 12.1f)
                lineTo(3.8f, 10.4f)
                lineTo(9.3f, 8.7f)
                close()
                moveTo(18.2f, 14.8f)
                lineTo(19f, 17.2f)
                lineTo(21.4f, 18f)
                lineTo(19f, 18.8f)
                lineTo(18.2f, 21.2f)
                lineTo(17.4f, 18.8f)
                lineTo(15f, 18f)
                lineTo(17.4f, 17.2f)
                close()
            }
        }
    }

    val Compass: ImageVector by lazy {
        strokeIcon("NutriCompass") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3.2f)
                arcTo(8.8f, 8.8f, 0f, true, true, 11.99f, 3.2f)
                close()
                moveTo(15.6f, 8.4f)
                lineTo(13.4f, 13.4f)
                lineTo(8.4f, 15.6f)
                lineTo(10.6f, 10.6f)
                close()
            }
        }
    }

    val Person: ImageVector by lazy {
        strokeIcon("NutriPerson") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 4.4f)
                arcTo(3.6f, 3.6f, 0f, true, true, 11.99f, 4.4f)
                close()
                moveTo(5.2f, 19.6f)
                curveTo(5.4f, 15.8f, 8.3f, 13.6f, 12f, 13.6f)
                curveTo(15.7f, 13.6f, 18.6f, 15.8f, 18.8f, 19.6f)
            }
        }
    }

    val Basket: ImageVector by lazy {
        strokeIcon("NutriBasket") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.2f, 10.2f)
                horizontalLineTo(19.8f)
                lineTo(18.2f, 18.5f)
                curveTo(18f, 19.4f, 17.2f, 20f, 16.3f, 20f)
                horizontalLineTo(7.7f)
                curveTo(6.8f, 20f, 6f, 19.4f, 5.8f, 18.5f)
                close()
                moveTo(8.4f, 10.2f)
                lineTo(10.5f, 5f)
                moveTo(15.6f, 10.2f)
                lineTo(13.5f, 5f)
                moveTo(9.5f, 13.4f)
                verticalLineTo(16.6f)
                moveTo(12f, 13.4f)
                verticalLineTo(16.6f)
                moveTo(14.5f, 13.4f)
                verticalLineTo(16.6f)
            }
        }
    }

    val CheckCircle: ImageVector by lazy {
        strokeIcon("NutriCheckCircle") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3.5f)
                arcTo(8.5f, 8.5f, 0f, true, true, 11.99f, 3.5f)
                close()
                moveTo(8.4f, 12.2f)
                lineTo(10.8f, 14.6f)
                lineTo(15.8f, 9.6f)
            }
        }
    }

    val CloseCircle: ImageVector by lazy {
        strokeIcon("NutriCloseCircle") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3.5f)
                arcTo(8.5f, 8.5f, 0f, true, true, 11.99f, 3.5f)
                close()
                moveTo(9.3f, 9.3f)
                lineTo(14.7f, 14.7f)
                moveTo(14.7f, 9.3f)
                lineTo(9.3f, 14.7f)
            }
        }
    }

    val Flame: ImageVector by lazy {
        strokeIcon("NutriFlame") {
            path(fill = StrokeColor) {
                moveTo(12.8f, 2.5f)
                curveTo(13.2f, 5.4f, 16.5f, 7.6f, 17.5f, 11.3f)
                curveTo(18.6f, 15.2f, 16.2f, 20.6f, 11.9f, 20.6f)
                curveTo(7.9f, 20.6f, 5.5f, 16.9f, 6.2f, 12.7f)
                curveTo(6.6f, 10.6f, 7.8f, 8.9f, 8.9f, 7.9f)
                curveTo(8.8f, 9.4f, 9.4f, 10.6f, 10.4f, 10.8f)
                curveTo(9.6f, 7.8f, 11f, 4.4f, 12.8f, 2.5f)
                close()
            }
        }
    }

    val Dumbbell: ImageVector by lazy {
        strokeIcon("NutriDumbbell") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 10f)
                verticalLineTo(14f)
                moveTo(6.5f, 7.8f)
                verticalLineTo(16.2f)
                moveTo(17.5f, 7.8f)
                verticalLineTo(16.2f)
                moveTo(20f, 10f)
                verticalLineTo(14f)
                moveTo(6.5f, 12f)
                horizontalLineTo(17.5f)
            }
        }
    }

    val Utensils: ImageVector by lazy {
        strokeIcon("NutriUtensils") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.5f, 4f)
                verticalLineTo(10f)
                curveTo(6.5f, 11.4f, 7.6f, 12.5f, 9f, 12.5f)
                moveTo(11.5f, 4f)
                verticalLineTo(10f)
                curveTo(11.5f, 11.4f, 10.4f, 12.5f, 9f, 12.5f)
                moveTo(9f, 4f)
                verticalLineTo(20f)
                moveTo(17f, 4f)
                curveTo(15.2f, 5.8f, 15.2f, 10.8f, 17f, 12.6f)
                verticalLineTo(20f)
            }
        }
    }

    val Calendar: ImageVector by lazy {
        strokeIcon("NutriCalendar") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.5f, 6.5f)
                horizontalLineTo(18.5f)
                curveTo(19.3f, 6.5f, 20f, 7.2f, 20f, 8f)
                verticalLineTo(18.5f)
                curveTo(20f, 19.3f, 19.3f, 20f, 18.5f, 20f)
                horizontalLineTo(5.5f)
                curveTo(4.7f, 20f, 4f, 19.3f, 4f, 18.5f)
                verticalLineTo(8f)
                curveTo(4f, 7.2f, 4.7f, 6.5f, 5.5f, 6.5f)
                close()
                moveTo(8f, 4f)
                verticalLineTo(7f)
                moveTo(16f, 4f)
                verticalLineTo(7f)
                moveTo(4f, 10.8f)
                horizontalLineTo(20f)
            }
        }
    }

    val ListRows: ImageVector by lazy {
        strokeIcon("NutriListRows") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(9f, 7f)
                horizontalLineTo(19.5f)
                moveTo(9f, 12f)
                horizontalLineTo(19.5f)
                moveTo(9f, 17f)
                horizontalLineTo(19.5f)
                moveTo(4.8f, 7f)
                horizontalLineTo(5.1f)
                moveTo(4.8f, 12f)
                horizontalLineTo(5.1f)
                moveTo(4.8f, 17f)
                horizontalLineTo(5.1f)
            }
        }
    }

    val ChevronLeft: ImageVector by lazy {
        strokeIcon("NutriChevronLeft") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14.5f, 6.5f)
                lineTo(9f, 12f)
                lineTo(14.5f, 17.5f)
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        strokeIcon("NutriChevronRight") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.5f, 6.5f)
                lineTo(15f, 12f)
                lineTo(9.5f, 17.5f)
            }
        }
    }

    val PlusCircle: ImageVector by lazy {
        strokeIcon("NutriPlusCircle") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3.5f)
                arcTo(8.5f, 8.5f, 0f, true, true, 11.99f, 3.5f)
                close()
                moveTo(12f, 8.3f)
                verticalLineTo(15.7f)
                moveTo(8.3f, 12f)
                horizontalLineTo(15.7f)
            }
        }
    }

    val Logout: ImageVector by lazy {
        strokeIcon("NutriLogout") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(10.5f, 5f)
                horizontalLineTo(6.5f)
                curveTo(5.7f, 5f, 5f, 5.7f, 5f, 6.5f)
                verticalLineTo(17.5f)
                curveTo(5f, 18.3f, 5.7f, 19f, 6.5f, 19f)
                horizontalLineTo(10.5f)
                moveTo(14.5f, 8.5f)
                lineTo(18.5f, 12f)
                lineTo(14.5f, 15.5f)
                moveTo(9.8f, 12f)
                horizontalLineTo(18.5f)
            }
        }
    }

    val Crown: ImageVector by lazy {
        strokeIcon("NutriCrown") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 17f)
                lineTo(3.2f, 7.6f)
                lineTo(8.4f, 11.4f)
                lineTo(12f, 5.8f)
                lineTo(15.6f, 11.4f)
                lineTo(20.8f, 7.6f)
                lineTo(20f, 17f)
                close()
                moveTo(5.5f, 19.6f)
                horizontalLineTo(18.5f)
            }
        }
    }

    val EditPencil: ImageVector by lazy {
        strokeIcon("NutriEditPencil") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14.8f, 5.2f)
                lineTo(18.8f, 9.2f)
                lineTo(8.8f, 19.2f)
                horizontalLineTo(4.8f)
                verticalLineTo(15.2f)
                close()
                moveTo(12.6f, 7.4f)
                lineTo(16.6f, 11.4f)
            }
        }
    }

    val Mail: ImageVector by lazy {
        strokeIcon("NutriMail") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 7f)
                curveTo(4f, 6.2f, 4.7f, 5.5f, 5.5f, 5.5f)
                horizontalLineTo(18.5f)
                curveTo(19.3f, 5.5f, 20f, 6.2f, 20f, 7f)
                verticalLineTo(17f)
                curveTo(20f, 17.8f, 19.3f, 18.5f, 18.5f, 18.5f)
                horizontalLineTo(5.5f)
                curveTo(4.7f, 18.5f, 4f, 17.8f, 4f, 17f)
                close()
                moveTo(4.5f, 7f)
                lineTo(12f, 12.6f)
                lineTo(19.5f, 7f)
            }
        }
    }

    val Sliders: ImageVector by lazy {
        strokeIcon("NutriSliders") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(4.5f, 7f)
                horizontalLineTo(10f)
                moveTo(14f, 7f)
                horizontalLineTo(19.5f)
                moveTo(12f, 5f)
                verticalLineTo(9f)
                moveTo(4.5f, 12f)
                horizontalLineTo(14f)
                moveTo(18f, 12f)
                horizontalLineTo(19.5f)
                moveTo(16f, 10f)
                verticalLineTo(14f)
                moveTo(4.5f, 17f)
                horizontalLineTo(7.5f)
                moveTo(11.5f, 17f)
                horizontalLineTo(19.5f)
                moveTo(9.5f, 15f)
                verticalLineTo(19f)
            }
        }
    }

    val HelpCircle: ImageVector by lazy {
        strokeIcon("NutriHelpCircle") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3.5f)
                arcTo(8.5f, 8.5f, 0f, true, true, 11.99f, 3.5f)
                close()
                moveTo(9.7f, 9.4f)
                curveTo(9.9f, 8.1f, 10.9f, 7.4f, 12.1f, 7.4f)
                curveTo(13.5f, 7.4f, 14.5f, 8.3f, 14.5f, 9.6f)
                curveTo(14.5f, 11f, 12.4f, 11.3f, 12.1f, 12.8f)
                moveTo(12f, 16.4f)
                horizontalLineTo(12.05f)
            }
        }
    }

    val Clock: ImageVector by lazy {
        strokeIcon("NutriClock") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3.5f)
                arcTo(8.5f, 8.5f, 0f, true, true, 11.99f, 3.5f)
                close()
                moveTo(12f, 7.5f)
                verticalLineTo(12.2f)
                lineTo(15.2f, 14f)
            }
        }
    }

    val Bowl: ImageVector by lazy {
        strokeIcon("NutriBowl") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 12f)
                horizontalLineTo(20f)
                curveTo(19.6f, 16.4f, 16.2f, 19.5f, 12f, 19.5f)
                curveTo(7.8f, 19.5f, 4.4f, 16.4f, 4f, 12f)
                close()
                moveTo(9f, 8.6f)
                verticalLineTo(6.2f)
                moveTo(12.5f, 8.6f)
                verticalLineTo(5.2f)
                moveTo(16f, 8.6f)
                verticalLineTo(6.6f)
            }
        }
    }

    val Refresh: ImageVector by lazy {
        strokeIcon("NutriRefresh") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.2f, 12f)
                arcTo(7.2f, 7.2f, 0f, true, true, 17f, 6.8f)
                moveTo(19.2f, 5.2f)
                verticalLineTo(9.2f)
                horizontalLineTo(15.2f)
            }
        }
    }

    val TrendUp: ImageVector by lazy {
        strokeIcon("NutriTrendUp") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 16.5f)
                lineTo(9.5f, 11f)
                lineTo(13.2f, 14.5f)
                lineTo(20f, 7.5f)
                moveTo(15.4f, 7.5f)
                horizontalLineTo(20f)
                verticalLineTo(12.1f)
            }
        }
    }

    val Check: ImageVector by lazy {
        strokeIcon("NutriCheck") {
            path(
                stroke = StrokeColor,
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.2f, 12.6f)
                lineTo(9.6f, 17f)
                lineTo(18.8f, 7.8f)
            }
        }
    }
}
