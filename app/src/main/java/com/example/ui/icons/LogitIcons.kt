package com.example.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object LogitIcons {
  val PinFilled: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("PinFilled") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(16f, 12f)
        verticalLineTo(4f)
        horizontalLineTo(17f)
        verticalLineTo(2f)
        horizontalLineTo(7f)
        verticalLineTo(4f)
        horizontalLineTo(8f)
        verticalLineTo(12f)
        lineTo(6f, 14f)
        verticalLineTo(16f)
        horizontalLineTo(11.2f)
        verticalLineTo(22f)
        horizontalLineTo(12.8f)
        verticalLineTo(16f)
        horizontalLineTo(18f)
        verticalLineTo(14f)
        close()
      }
    }
  }

  val PinOutlined: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("PinOutlined") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(14f, 4f)
        verticalLineTo(12.83f)
        lineTo(15.17f, 14f)
        horizontalLineTo(8.83f)
        lineTo(10f, 12.83f)
        verticalLineTo(4f)
        horizontalLineTo(14f)
        moveTo(17f, 2f)
        horizontalLineTo(7f)
        verticalLineTo(4f)
        horizontalLineTo(8f)
        verticalLineTo(12f)
        lineTo(6f, 14f)
        verticalLineTo(16f)
        horizontalLineTo(11.2f)
        verticalLineTo(22f)
        horizontalLineTo(12.8f)
        verticalLineTo(16f)
        horizontalLineTo(18f)
        verticalLineTo(14f)
        lineTo(16f, 12f)
        verticalLineTo(4f)
        horizontalLineTo(17f)
        close()
      }
    }
  }

  val CheckBoxChecked: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("CheckBoxChecked") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(19f, 3f)
        horizontalLineTo(5f)
        curveTo(3.89f, 3f, 3f, 3.9f, 3f, 5f)
        verticalLineTo(19f)
        curveTo(3f, 20.1f, 3.89f, 21f, 5f, 21f)
        horizontalLineTo(19f)
        curveTo(20.11f, 21f, 21f, 20.1f, 21f, 19f)
        verticalLineTo(5f)
        curveTo(21f, 3.9f, 20.11f, 3f, 19f, 3f)
        close()
        moveTo(10f, 17f)
        lineTo(5f, 12f)
        lineTo(6.41f, 10.59f)
        lineTo(10f, 14.17f)
        lineTo(17.59f, 6.58f)
        lineTo(19f, 8f)
        lineTo(10f, 17f)
        close()
      }
    }
  }

  val CheckBoxUnchecked: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("CheckBoxUnchecked") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(19f, 5f)
        verticalLineTo(19f)
        horizontalLineTo(5f)
        verticalLineTo(5f)
        horizontalLineTo(19f)
        moveTo(19f, 3f)
        horizontalLineTo(5f)
        curveTo(3.9f, 3f, 3f, 3.9f, 3f, 5f)
        verticalLineTo(19f)
        curveTo(3f, 20.1f, 3.9f, 21f, 5f, 21f)
        horizontalLineTo(19f)
        curveTo(20.1f, 21f, 21f, 20.1f, 21f, 19f)
        verticalLineTo(5f)
        curveTo(21f, 3.9f, 20.1f, 3f, 19f, 3f)
        close()
      }
    }
  }

  val Notes: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("Notes") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(3f, 18f)
        horizontalLineTo(15f)
        verticalLineTo(16f)
        horizontalLineTo(3f)
        verticalLineTo(18f)
        close()
        moveTo(3f, 13f)
        horizontalLineTo(21f)
        verticalLineTo(11f)
        horizontalLineTo(3f)
        verticalLineTo(13f)
        close()
        moveTo(3f, 6f)
        verticalLineTo(8f)
        horizontalLineTo(21f)
        verticalLineTo(6f)
        horizontalLineTo(3f)
        close()
      }
    }
  }

  val Duplicate: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("Duplicate") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(16f, 1f)
        horizontalLineTo(4f)
        curveTo(2.9f, 1f, 2f, 1.9f, 2f, 3f)
        verticalLineTo(17f)
        horizontalLineTo(4f)
        verticalLineTo(3f)
        horizontalLineTo(16f)
        verticalLineTo(1f)
        close()
        moveTo(19f, 5f)
        horizontalLineTo(8f)
        curveTo(6.9f, 5f, 6f, 5.9f, 6f, 7f)
        verticalLineTo(21f)
        curveTo(6f, 22.1f, 6.9f, 23f, 8f, 23f)
        horizontalLineTo(19f)
        curveTo(20.1f, 23f, 21f, 22.1f, 21f, 21f)
        verticalLineTo(7f)
        curveTo(21f, 5.9f, 20.1f, 5f, 19f, 5f)
        close()
        moveTo(19f, 21f)
        horizontalLineTo(8f)
        verticalLineTo(7f)
        horizontalLineTo(19f)
        verticalLineTo(21f)
        close()
      }
    }
  }

  val Palette: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("Palette") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(12f, 3f)
        curveTo(7.03f, 3f, 3f, 7.03f, 3f, 12f)
        curveTo(3f, 16.97f, 7.03f, 21f, 12f, 21f)
        curveTo(12.83f, 21f, 13.5f, 20.33f, 13.5f, 19.5f)
        curveTo(13.5f, 19.11f, 13.35f, 18.76f, 13.11f, 18.49f)
        curveTo(12.88f, 18.23f, 12.73f, 17.88f, 12.73f, 17.5f)
        curveTo(12.73f, 16.67f, 13.4f, 16f, 14.23f, 16f)
        horizontalLineTo(16f)
        curveTo(19.31f, 16f, 22f, 13.31f, 22f, 10f)
        curveTo(22f, 6.13f, 17.52f, 3f, 12f, 3f)
        close()
      }
    }
  }

  val Sort: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("Sort") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(3f, 18f)
        horizontalLineTo(9f)
        verticalLineTo(16f)
        horizontalLineTo(3f)
        close()
        moveTo(3f, 6f)
        verticalLineTo(8f)
        horizontalLineTo(21f)
        verticalLineTo(6f)
        close()
        moveTo(3f, 13f)
        horizontalLineTo(15f)
        verticalLineTo(11f)
        horizontalLineTo(3f)
        close()
      }
    }
  }

  val Download: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    icon("Download") {
      path(fill = SolidColor(Color.Black)) {
        moveTo(5f, 20f)
        horizontalLineTo(19f)
        verticalLineTo(18f)
        horizontalLineTo(5f)
        verticalLineTo(20f)
        close()
        moveTo(19f, 9f)
        horizontalLineTo(15f)
        verticalLineTo(3f)
        horizontalLineTo(9f)
        verticalLineTo(9f)
        horizontalLineTo(5f)
        lineTo(12f, 16f)
        lineTo(19f, 9f)
        close()
      }
    }
  }

  private inline fun icon(
    name: String,
    block: ImageVector.Builder.() -> Unit,
  ): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
      )
      .apply(block)
      .build()
}
