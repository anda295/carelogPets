package co.betafocus.carelog.pets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Switch
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlin.time.Clock
@Composable
internal fun PetAvatar(photoPath: String, modifier: Modifier = Modifier) {
    val photoBitmap = rememberPetPhotoBitmap(photoPath)
    if (photoBitmap != null) {
        Image(
            bitmap = photoBitmap,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(CircleShape)
        )
    } else {
        DogAvatar(modifier)
    }
}

@Composable
internal fun DogAvatar(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFFEFE7DA))
    ) {
        val w = size.width
        val h = size.height
        drawCircle(Color(0xFFF4D8B1), radius = w * 0.32f, center = Offset(w * 0.5f, h * 0.48f))
        drawOval(Color(0xFFB77B40), topLeft = Offset(w * 0.17f, h * 0.28f), size = Size(w * 0.2f, h * 0.43f))
        drawOval(Color(0xFFB77B40), topLeft = Offset(w * 0.63f, h * 0.28f), size = Size(w * 0.2f, h * 0.43f))
        drawCircle(Color(0xFFF6C98B), radius = w * 0.25f, center = Offset(w * 0.5f, h * 0.58f))
        drawCircle(Color(0xFF2C1C16), radius = w * 0.035f, center = Offset(w * 0.4f, h * 0.45f))
        drawCircle(Color(0xFF2C1C16), radius = w * 0.035f, center = Offset(w * 0.6f, h * 0.45f))
        drawOval(Color(0xFF2C1C16), topLeft = Offset(w * 0.445f, h * 0.54f), size = Size(w * 0.11f, h * 0.075f))
        drawArc(
            color = Color(0xFF2C1C16),
            startAngle = 18f,
            sweepAngle = 144f,
            useCenter = false,
            topLeft = Offset(w * 0.39f, h * 0.58f),
            size = Size(w * 0.22f, h * 0.15f),
            style = Stroke(width = w * 0.025f, cap = StrokeCap.Round)
        )
        drawRoundRect(
            color = Color(0xFFE87371),
            topLeft = Offset(w * 0.47f, h * 0.66f),
            size = Size(w * 0.08f, h * 0.13f),
            cornerRadius = CornerRadius(w * 0.04f)
        )
    }
}

@Composable
internal fun PawIcon(modifier: Modifier = Modifier, color: Color) {
    Canvas(modifier) {
        drawCircle(color, radius = size.minDimension * 0.18f, center = Offset(size.width * 0.5f, size.height * 0.62f))
        drawCircle(color, radius = size.minDimension * 0.11f, center = Offset(size.width * 0.24f, size.height * 0.45f))
        drawCircle(color, radius = size.minDimension * 0.12f, center = Offset(size.width * 0.42f, size.height * 0.27f))
        drawCircle(color, radius = size.minDimension * 0.12f, center = Offset(size.width * 0.61f, size.height * 0.27f))
        drawCircle(color, radius = size.minDimension * 0.11f, center = Offset(size.width * 0.78f, size.height * 0.45f))
    }
}

@Composable
internal fun MenuIcon() = Canvas(Modifier.size(21.dp)) {
    val stroke = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
    drawLine(Ink, Offset(0f, size.height * 0.25f), Offset(size.width * 0.72f, size.height * 0.25f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(Ink, Offset(0f, size.height * 0.5f), Offset(size.width * 0.52f, size.height * 0.5f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(Ink, Offset(0f, size.height * 0.75f), Offset(size.width * 0.65f, size.height * 0.75f), strokeWidth = stroke.width, cap = StrokeCap.Round)
}

@Composable
internal fun BellIcon() = Canvas(Modifier.size(23.dp)) {
    val strokeWidth = 1.9.dp.toPx()
    val path = Path().apply {
        moveTo(size.width * 0.25f, size.height * 0.62f)
        cubicTo(size.width * 0.28f, size.height * 0.43f, size.width * 0.25f, size.height * 0.28f, size.width * 0.5f, size.height * 0.22f)
        cubicTo(size.width * 0.75f, size.height * 0.28f, size.width * 0.72f, size.height * 0.43f, size.width * 0.75f, size.height * 0.62f)
        lineTo(size.width * 0.84f, size.height * 0.72f)
        lineTo(size.width * 0.16f, size.height * 0.72f)
        close()
    }
    drawPath(path, Ink, style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawLine(Ink, Offset(size.width * 0.43f, size.height * 0.84f), Offset(size.width * 0.57f, size.height * 0.84f), strokeWidth, StrokeCap.Round)
}

@Composable
internal fun BackIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.9.dp.toPx()
    drawLine(color, Offset(size.width * 0.62f, size.height * 0.2f), Offset(size.width * 0.34f, size.height * 0.5f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.34f, size.height * 0.5f), Offset(size.width * 0.62f, size.height * 0.8f), strokeWidth, StrokeCap.Round)
}

@Composable
internal fun FilterIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.9.dp.toPx()
    val path = Path().apply {
        moveTo(size.width * 0.16f, size.height * 0.18f)
        lineTo(size.width * 0.84f, size.height * 0.18f)
        lineTo(size.width * 0.58f, size.height * 0.5f)
        lineTo(size.width * 0.58f, size.height * 0.78f)
        lineTo(size.width * 0.42f, size.height * 0.86f)
        lineTo(size.width * 0.42f, size.height * 0.5f)
        close()
    }
    drawPath(path, color, style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

@Composable
internal fun MoreIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    drawCircle(color, radius = size.minDimension * 0.06f, center = Offset(size.width * 0.32f, size.height * 0.5f))
    drawCircle(color, radius = size.minDimension * 0.06f, center = Offset(size.width * 0.5f, size.height * 0.5f))
    drawCircle(color, radius = size.minDimension * 0.06f, center = Offset(size.width * 0.68f, size.height * 0.5f))
}

@Composable
internal fun PhoneBubbleIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.8.dp.toPx()
    drawCircle(color, radius = size.minDimension * 0.34f, center = center, style = Stroke(strokeWidth))
    drawLine(color, Offset(size.width * 0.34f, size.height * 0.72f), Offset(size.width * 0.25f, size.height * 0.84f), strokeWidth, StrokeCap.Round)
    val handset = Path().apply {
        moveTo(size.width * 0.38f, size.height * 0.34f)
        cubicTo(size.width * 0.52f, size.height * 0.52f, size.width * 0.48f, size.height * 0.6f, size.width * 0.66f, size.height * 0.66f)
    }
    drawPath(handset, color, style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

@Composable
internal fun MailIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.8.dp.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(size.width * 0.16f, size.height * 0.26f),
        size = Size(size.width * 0.68f, size.height * 0.48f),
        cornerRadius = CornerRadius(size.width * 0.06f),
        style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawLine(color, Offset(size.width * 0.18f, size.height * 0.32f), Offset(size.width * 0.5f, size.height * 0.55f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.82f, size.height * 0.32f), Offset(size.width * 0.5f, size.height * 0.55f), strokeWidth, StrokeCap.Round)
}

@Composable
internal fun GearIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 2.dp.toPx()
    drawCircle(color, radius = size.minDimension * 0.2f, center = center, style = Stroke(strokeWidth))
    repeat(8) { index ->
        val angle = index * 45f
        rotate(angle) {
            drawLine(color, Offset(size.width * 0.5f, size.height * 0.08f), Offset(size.width * 0.5f, size.height * 0.22f), strokeWidth, StrokeCap.Round)
        }
    }
}

@Composable
internal fun PencilIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 2.2.dp.toPx()
    drawLine(color, Offset(size.width * 0.25f, size.height * 0.74f), Offset(size.width * 0.72f, size.height * 0.27f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.62f, size.height * 0.18f), Offset(size.width * 0.82f, size.height * 0.38f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.2f, size.height * 0.8f), Offset(size.width * 0.34f, size.height * 0.76f), strokeWidth, StrokeCap.Round)
}

@Composable
internal fun RulerIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 2.dp.toPx()
    rotate(-38f) {
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * 0.22f, size.height * 0.36f),
            size = Size(size.width * 0.56f, size.height * 0.28f),
            cornerRadius = CornerRadius(size.width * 0.05f),
            style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        repeat(4) { index ->
            val x = size.width * (0.34f + index * 0.1f)
            drawLine(color, Offset(x, size.height * 0.38f), Offset(x, size.height * 0.48f), strokeWidth * 0.75f, StrokeCap.Round)
        }
    }
}

@Composable
internal fun ShieldIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 2.dp.toPx()
    val path = Path().apply {
        moveTo(size.width * 0.5f, size.height * 0.14f)
        lineTo(size.width * 0.78f, size.height * 0.25f)
        lineTo(size.width * 0.74f, size.height * 0.56f)
        cubicTo(size.width * 0.7f, size.height * 0.72f, size.width * 0.58f, size.height * 0.82f, size.width * 0.5f, size.height * 0.88f)
        cubicTo(size.width * 0.42f, size.height * 0.82f, size.width * 0.3f, size.height * 0.72f, size.width * 0.26f, size.height * 0.56f)
        lineTo(size.width * 0.22f, size.height * 0.25f)
        close()
    }
    drawPath(path, color, style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

@Composable
internal fun ClinicIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.8.dp.toPx()
    drawRoundRect(color, Offset(size.width * 0.2f, size.height * 0.22f), Size(size.width * 0.6f, size.height * 0.62f), CornerRadius(size.width * 0.05f), style = Stroke(strokeWidth))
    drawLine(color, Offset(size.width * 0.36f, size.height * 0.38f), Offset(size.width * 0.64f, size.height * 0.38f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.5f, size.height * 0.26f), Offset(size.width * 0.5f, size.height * 0.5f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.32f, size.height * 0.84f), Offset(size.width * 0.32f, size.height * 0.62f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.68f, size.height * 0.84f), Offset(size.width * 0.68f, size.height * 0.62f), strokeWidth, StrokeCap.Round)
}

@Composable
internal fun ChevronRightIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.9.dp.toPx()
    drawLine(color, Offset(size.width * 0.38f, size.height * 0.25f), Offset(size.width * 0.63f, size.height * 0.5f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.63f, size.height * 0.5f), Offset(size.width * 0.38f, size.height * 0.75f), strokeWidth, StrokeCap.Round)
}

@Composable
internal fun DownChevronIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.7.dp.toPx()
    drawLine(color, Offset(size.width * 0.25f, size.height * 0.38f), Offset(size.width * 0.5f, size.height * 0.62f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.5f, size.height * 0.62f), Offset(size.width * 0.75f, size.height * 0.38f), strokeWidth, StrokeCap.Round)
}

@Composable
internal fun CapsuleIcon(modifier: Modifier = Modifier) = Canvas(modifier) {
    rotate(-42f) {
        val rect = Rect(Offset(size.width * 0.15f, size.height * 0.28f), Size(size.width * 0.7f, size.height * 0.44f))
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Purple, Color(0xFFD8CBFF))),
            topLeft = rect.topLeft,
            size = rect.size,
            cornerRadius = CornerRadius(size.height * 0.22f)
        )
        drawLine(Color.White.copy(alpha = 0.8f), Offset(size.width * 0.5f, size.height * 0.3f), Offset(size.width * 0.5f, size.height * 0.7f), 1.2.dp.toPx())
    }
}

@Composable
internal fun SymptomIcon(modifier: Modifier = Modifier) = Canvas(modifier) {
    val green = Color(0xFF46B978)
    drawCircle(green, radius = size.minDimension * 0.43f, center = center)
    drawCircle(Color.White, radius = size.minDimension * 0.04f, center = Offset(size.width * 0.36f, size.height * 0.4f))
    drawCircle(Color.White, radius = size.minDimension * 0.04f, center = Offset(size.width * 0.64f, size.height * 0.4f))
    drawArc(
        color = Color.White,
        startAngle = 205f,
        sweepAngle = 130f,
        useCenter = false,
        topLeft = Offset(size.width * 0.32f, size.height * 0.56f),
        size = Size(size.width * 0.36f, size.height * 0.28f),
        style = Stroke(3.dp.toPx(), cap = StrokeCap.Round)
    )
}

@Composable
internal fun AppetiteIcon(modifier: Modifier = Modifier) = Canvas(modifier) {
    val green = Color(0xFF41B875)
    drawRoundRect(
        color = green,
        topLeft = Offset(size.width * 0.16f, size.height * 0.48f),
        size = Size(size.width * 0.68f, size.height * 0.28f),
        cornerRadius = CornerRadius(size.width * 0.1f, size.width * 0.1f)
    )
    drawArc(
        color = green,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(size.width * 0.22f, size.height * 0.26f),
        size = Size(size.width * 0.56f, size.height * 0.44f)
    )
    drawCircle(Color.White, radius = size.minDimension * 0.045f, center = Offset(size.width * 0.42f, size.height * 0.4f))
    drawCircle(Color.White, radius = size.minDimension * 0.04f, center = Offset(size.width * 0.55f, size.height * 0.34f))
    drawCircle(Color.White, radius = size.minDimension * 0.035f, center = Offset(size.width * 0.65f, size.height * 0.43f))
}

@Composable
internal fun StoolIcon(modifier: Modifier = Modifier) = Canvas(modifier) {
    val brown = Color(0xFF9A6A38)
    drawOval(brown, Offset(size.width * 0.16f, size.height * 0.66f), Size(size.width * 0.68f, size.height * 0.18f))
    drawOval(brown.copy(alpha = 0.95f), Offset(size.width * 0.24f, size.height * 0.51f), Size(size.width * 0.52f, size.height * 0.18f))
    drawOval(brown.copy(alpha = 0.92f), Offset(size.width * 0.32f, size.height * 0.37f), Size(size.width * 0.36f, size.height * 0.17f))
    val top = Path().apply {
        moveTo(size.width * 0.49f, size.height * 0.22f)
        cubicTo(size.width * 0.62f, size.height * 0.3f, size.width * 0.6f, size.height * 0.39f, size.width * 0.45f, size.height * 0.42f)
        cubicTo(size.width * 0.56f, size.height * 0.32f, size.width * 0.45f, size.height * 0.28f, size.width * 0.49f, size.height * 0.22f)
    }
    drawPath(top, brown)
}

@Composable
internal fun VomitIcon(modifier: Modifier = Modifier) = Canvas(modifier) {
    val pink = Color(0xFFE97896)
    drawRoundRect(
        color = pink.copy(alpha = 0.94f),
        topLeft = Offset(size.width * 0.22f, size.height * 0.55f),
        size = Size(size.width * 0.56f, size.height * 0.2f),
        cornerRadius = CornerRadius(size.width * 0.07f)
    )
    drawArc(
        color = pink,
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(size.width * 0.24f, size.height * 0.44f),
        size = Size(size.width * 0.52f, size.height * 0.38f)
    )
    drawCircle(pink, radius = size.minDimension * 0.045f, center = Offset(size.width * 0.38f, size.height * 0.34f))
    drawCircle(pink, radius = size.minDimension * 0.05f, center = Offset(size.width * 0.52f, size.height * 0.24f))
    drawCircle(pink, radius = size.minDimension * 0.035f, center = Offset(size.width * 0.62f, size.height * 0.37f))
    drawCircle(pink.copy(alpha = 0.7f), radius = size.minDimension * 0.03f, center = Offset(size.width * 0.46f, size.height * 0.43f))
}

@Composable
internal fun ActivityIcon(modifier: Modifier = Modifier) = Canvas(modifier) {
    val blue = Color(0xFF4598DA)
    val body = Path().apply {
        moveTo(size.width * 0.25f, size.height * 0.48f)
        cubicTo(size.width * 0.36f, size.height * 0.35f, size.width * 0.58f, size.height * 0.35f, size.width * 0.68f, size.height * 0.48f)
        lineTo(size.width * 0.58f, size.height * 0.62f)
        lineTo(size.width * 0.34f, size.height * 0.62f)
        close()
    }
    drawPath(body, blue)
    drawRoundRect(blue, Offset(size.width * 0.64f, size.height * 0.28f), Size(size.width * 0.18f, size.height * 0.16f), CornerRadius(4.dp.toPx()))
    drawLine(blue, Offset(size.width * 0.74f, size.height * 0.28f), Offset(size.width * 0.82f, size.height * 0.2f), 3.dp.toPx(), StrokeCap.Round)
    drawLine(blue, Offset(size.width * 0.31f, size.height * 0.46f), Offset(size.width * 0.2f, size.height * 0.36f), 3.dp.toPx(), StrokeCap.Round)
    drawLine(blue, Offset(size.width * 0.36f, size.height * 0.62f), Offset(size.width * 0.3f, size.height * 0.78f), 3.dp.toPx(), StrokeCap.Round)
    drawLine(blue, Offset(size.width * 0.57f, size.height * 0.62f), Offset(size.width * 0.66f, size.height * 0.78f), 3.dp.toPx(), StrokeCap.Round)
}

@Composable
internal fun WeightIcon(modifier: Modifier = Modifier) = Canvas(modifier) {
    val violet = Color(0xFF615A99)
    drawRoundRect(
        color = violet,
        topLeft = Offset(size.width * 0.18f, size.height * 0.18f),
        size = Size(size.width * 0.64f, size.height * 0.64f),
        cornerRadius = CornerRadius(size.width * 0.08f)
    )
    drawArc(
        color = Color.White,
        startAngle = 198f,
        sweepAngle = 144f,
        useCenter = false,
        topLeft = Offset(size.width * 0.34f, size.height * 0.31f),
        size = Size(size.width * 0.32f, size.height * 0.24f),
        style = Stroke(3.dp.toPx(), cap = StrokeCap.Round)
    )
    drawLine(Color.White, Offset(size.width * 0.5f, size.height * 0.42f), Offset(size.width * 0.56f, size.height * 0.35f), 2.dp.toPx(), StrokeCap.Round)
}

@Composable
internal fun CakeIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 2.dp.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(size.width * 0.18f, size.height * 0.48f),
        size = Size(size.width * 0.64f, size.height * 0.34f),
        cornerRadius = CornerRadius(size.width * 0.08f),
        style = Stroke(strokeWidth)
    )
    drawLine(
        color,
        Offset(size.width * 0.18f, size.height * 0.63f),
        Offset(size.width * 0.82f, size.height * 0.63f),
        strokeWidth,
        StrokeCap.Round
    )
    drawLine(
        color,
        Offset(size.width * 0.5f, size.height * 0.29f),
        Offset(size.width * 0.5f, size.height * 0.48f),
        strokeWidth,
        StrokeCap.Round
    )
    drawCircle(
        color = color,
        radius = size.minDimension * 0.07f,
        center = Offset(size.width * 0.5f, size.height * 0.2f)
    )
}

@Composable
internal fun NoteIcon(modifier: Modifier = Modifier) = Canvas(modifier) {
    val yellow = Color(0xFFF5AF31)
    drawRoundRect(
        color = yellow,
        topLeft = Offset(size.width * 0.18f, size.height * 0.14f),
        size = Size(size.width * 0.64f, size.height * 0.72f),
        cornerRadius = CornerRadius(size.width * 0.06f)
    )
    repeat(3) { index ->
        val y = size.height * (0.34f + index * 0.14f)
        drawLine(Color.White, Offset(size.width * 0.32f, y), Offset(size.width * 0.68f, y), 2.dp.toPx(), StrokeCap.Round)
    }
}

@Composable
internal fun TemperatureIcon(modifier: Modifier = Modifier) = Canvas(modifier) {
    val red = Color(0xFFFF5C35)
    val strokeWidth = 3.dp.toPx()
    drawLine(red, Offset(size.width * 0.5f, size.height * 0.22f), Offset(size.width * 0.5f, size.height * 0.62f), strokeWidth, StrokeCap.Round)
    drawCircle(red, radius = size.minDimension * 0.18f, center = Offset(size.width * 0.5f, size.height * 0.68f), style = Stroke(strokeWidth))
    drawCircle(red, radius = size.minDimension * 0.07f, center = Offset(size.width * 0.5f, size.height * 0.68f))
    drawRoundRect(
        color = red,
        topLeft = Offset(size.width * 0.42f, size.height * 0.14f),
        size = Size(size.width * 0.16f, size.height * 0.48f),
        cornerRadius = CornerRadius(size.width * 0.08f),
        style = Stroke(strokeWidth)
    )
}

@Composable
internal fun CameraIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    drawRoundRect(
        color = color,
        topLeft = Offset(size.width * 0.12f, size.height * 0.24f),
        size = Size(size.width * 0.76f, size.height * 0.58f),
        cornerRadius = CornerRadius(size.width * 0.08f)
    )
    drawRoundRect(
        color = color,
        topLeft = Offset(size.width * 0.28f, size.height * 0.14f),
        size = Size(size.width * 0.2f, size.height * 0.16f),
        cornerRadius = CornerRadius(size.width * 0.03f)
    )
    drawCircle(Color(0xFFC8C8D1), radius = size.minDimension * 0.16f, center = Offset(size.width * 0.52f, size.height * 0.54f))
    drawCircle(color, radius = size.minDimension * 0.1f, center = Offset(size.width * 0.52f, size.height * 0.54f))
}

@Composable
internal fun CalendarIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.7.dp.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(size.width * 0.18f, size.height * 0.22f),
        size = Size(size.width * 0.64f, size.height * 0.62f),
        cornerRadius = CornerRadius(size.width * 0.08f),
        style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawLine(color, Offset(size.width * 0.18f, size.height * 0.4f), Offset(size.width * 0.82f, size.height * 0.4f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.33f, size.height * 0.14f), Offset(size.width * 0.33f, size.height * 0.28f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.67f, size.height * 0.14f), Offset(size.width * 0.67f, size.height * 0.28f), strokeWidth, StrokeCap.Round)
}

@Composable
internal fun PersonBadgeIcon(modifier: Modifier = Modifier) = Canvas(modifier) {
    val gray = Color(0xFFE5E6EA)
    val charcoal = Color(0xFF3A3D49)
    drawCircle(gray, radius = size.minDimension * 0.5f, center = center)
    drawCircle(charcoal, radius = size.minDimension * 0.15f, center = Offset(size.width * 0.5f, size.height * 0.36f))
    drawArc(
        color = charcoal,
        startAngle = 205f,
        sweepAngle = 130f,
        useCenter = false,
        topLeft = Offset(size.width * 0.27f, size.height * 0.53f),
        size = Size(size.width * 0.46f, size.height * 0.34f),
        style = Stroke(2.dp.toPx(), cap = StrokeCap.Round)
    )
}

@Composable
internal fun AppetiteNoneIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 2.dp.toPx()
    drawLine(color, Offset(size.width * 0.34f, size.height * 0.26f), Offset(size.width * 0.5f, size.height * 0.42f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.66f, size.height * 0.26f), Offset(size.width * 0.5f, size.height * 0.42f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.32f, size.height * 0.68f), Offset(size.width * 0.68f, size.height * 0.68f), strokeWidth, StrokeCap.Round)
}

@Composable
internal fun AppetiteLowIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    drawRoundRect(
        color = color,
        topLeft = Offset(size.width * 0.24f, size.height * 0.46f),
        size = Size(size.width * 0.52f, size.height * 0.22f),
        cornerRadius = CornerRadius(size.width * 0.08f)
    )
    drawArc(
        color = color,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(size.width * 0.32f, size.height * 0.26f),
        size = Size(size.width * 0.36f, size.height * 0.32f)
    )
    drawCircle(Color.White, radius = size.minDimension * 0.035f, center = Offset(size.width * 0.5f, size.height * 0.38f))
}

@Composable
internal fun AppetiteNormalIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    drawRoundRect(
        color = color,
        topLeft = Offset(size.width * 0.22f, size.height * 0.5f),
        size = Size(size.width * 0.56f, size.height * 0.2f),
        cornerRadius = CornerRadius(size.width * 0.08f)
    )
    drawArc(
        color = color,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(size.width * 0.26f, size.height * 0.28f),
        size = Size(size.width * 0.48f, size.height * 0.36f)
    )
    drawLine(Color.White, Offset(size.width * 0.36f, size.height * 0.44f), Offset(size.width * 0.64f, size.height * 0.44f), 1.4.dp.toPx(), StrokeCap.Round)
}

@Composable
internal fun HeartIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val path = Path().apply {
        moveTo(size.width * 0.5f, size.height * 0.78f)
        cubicTo(size.width * 0.18f, size.height * 0.58f, size.width * 0.18f, size.height * 0.28f, size.width * 0.38f, size.height * 0.28f)
        cubicTo(size.width * 0.48f, size.height * 0.28f, size.width * 0.5f, size.height * 0.38f, size.width * 0.5f, size.height * 0.38f)
        cubicTo(size.width * 0.5f, size.height * 0.38f, size.width * 0.52f, size.height * 0.28f, size.width * 0.62f, size.height * 0.28f)
        cubicTo(size.width * 0.82f, size.height * 0.28f, size.width * 0.82f, size.height * 0.58f, size.width * 0.5f, size.height * 0.78f)
    }
    drawPath(path, color, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
}

@Composable
internal fun StoolStateIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    drawOval(color, Offset(size.width * 0.16f, size.height * 0.58f), Size(size.width * 0.68f, size.height * 0.18f))
    drawOval(color, Offset(size.width * 0.25f, size.height * 0.44f), Size(size.width * 0.5f, size.height * 0.18f))
    drawOval(color, Offset(size.width * 0.34f, size.height * 0.31f), Size(size.width * 0.32f, size.height * 0.17f))
}

@Composable
internal fun SoftStoolIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val path = Path().apply {
        moveTo(size.width * 0.25f, size.height * 0.74f)
        lineTo(size.width * 0.5f, size.height * 0.24f)
        lineTo(size.width * 0.78f, size.height * 0.74f)
        close()
    }
    drawPath(path, color)
}

@Composable
internal fun DiarrheaIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    drawRoundRect(
        color = color,
        topLeft = Offset(size.width * 0.22f, size.height * 0.32f),
        size = Size(size.width * 0.56f, size.height * 0.36f),
        cornerRadius = CornerRadius(size.width * 0.13f),
        style = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawLine(color, Offset(size.width * 0.38f, size.height * 0.72f), Offset(size.width * 0.32f, size.height * 0.82f), 1.8.dp.toPx(), StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.62f, size.height * 0.72f), Offset(size.width * 0.68f, size.height * 0.82f), 1.8.dp.toPx(), StrokeCap.Round)
}

@Composable
internal fun ConstipationIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.8.dp.toPx()
    repeat(4) { index ->
        val y = size.height * (0.28f + index * 0.13f)
        drawLine(color, Offset(size.width * 0.26f, y), Offset(size.width * 0.74f, y), strokeWidth, StrokeCap.Round)
    }
}

@Composable
internal fun DropsIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val path = Path().apply {
        moveTo(size.width * 0.36f, size.height * 0.2f)
        cubicTo(size.width * 0.22f, size.height * 0.44f, size.width * 0.18f, size.height * 0.68f, size.width * 0.36f, size.height * 0.78f)
        cubicTo(size.width * 0.54f, size.height * 0.68f, size.width * 0.5f, size.height * 0.44f, size.width * 0.36f, size.height * 0.2f)
    }
    drawPath(path, color)
    drawCircle(color, radius = size.minDimension * 0.12f, center = Offset(size.width * 0.68f, size.height * 0.58f))
}

@Composable
internal fun SparkIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.8.dp.toPx()
    drawLine(color, Offset(size.width * 0.5f, size.height * 0.18f), Offset(size.width * 0.5f, size.height * 0.42f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.5f, size.height * 0.58f), Offset(size.width * 0.5f, size.height * 0.82f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.18f, size.height * 0.5f), Offset(size.width * 0.42f, size.height * 0.5f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.58f, size.height * 0.5f), Offset(size.width * 0.82f, size.height * 0.5f), strokeWidth, StrokeCap.Round)
    drawCircle(color, radius = size.minDimension * 0.06f, center = center)
}

@Composable
internal fun FoodIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    drawRoundRect(
        color = color,
        topLeft = Offset(size.width * 0.2f, size.height * 0.52f),
        size = Size(size.width * 0.6f, size.height * 0.2f),
        cornerRadius = CornerRadius(size.width * 0.08f),
        style = Stroke(1.8.dp.toPx())
    )
    drawLine(color, Offset(size.width * 0.32f, size.height * 0.4f), Offset(size.width * 0.68f, size.height * 0.4f), 1.8.dp.toPx(), StrokeCap.Round)
}

@Composable
internal fun FoamIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    drawCircle(color, radius = size.minDimension * 0.09f, center = Offset(size.width * 0.36f, size.height * 0.55f), style = Stroke(1.7.dp.toPx()))
    drawCircle(color, radius = size.minDimension * 0.12f, center = Offset(size.width * 0.5f, size.height * 0.42f), style = Stroke(1.7.dp.toPx()))
    drawCircle(color, radius = size.minDimension * 0.09f, center = Offset(size.width * 0.65f, size.height * 0.56f), style = Stroke(1.7.dp.toPx()))
}

@Composable
internal fun HairballIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.7.dp.toPx()
    drawArc(color, 210f, 250f, false, Offset(size.width * 0.25f, size.height * 0.3f), Size(size.width * 0.5f, size.height * 0.42f), style = Stroke(strokeWidth, cap = StrokeCap.Round))
    drawArc(color, 20f, 260f, false, Offset(size.width * 0.32f, size.height * 0.22f), Size(size.width * 0.36f, size.height * 0.52f), style = Stroke(strokeWidth, cap = StrokeCap.Round))
}

@Composable
internal fun BloodIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.9.dp.toPx()
    drawLine(color, Offset(size.width * 0.5f, size.height * 0.18f), Offset(size.width * 0.5f, size.height * 0.58f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.5f, size.height * 0.58f), Offset(size.width * 0.28f, size.height * 0.78f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.5f, size.height * 0.58f), Offset(size.width * 0.72f, size.height * 0.78f), strokeWidth, StrokeCap.Round)
}

@Composable
internal fun ActivityLevelIcon(modifier: Modifier = Modifier, color: Color, brisk: Boolean) = Canvas(modifier) {
    val strokeWidth = 1.8.dp.toPx()
    drawLine(color, Offset(size.width * 0.25f, size.height * 0.56f), Offset(size.width * 0.7f, size.height * 0.56f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.36f, size.height * 0.56f), Offset(size.width * 0.3f, size.height * 0.78f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.62f, size.height * 0.56f), Offset(size.width * 0.72f, size.height * 0.76f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.25f, size.height * 0.56f), Offset(size.width * 0.18f, size.height * 0.44f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.7f, size.height * 0.56f), Offset(size.width * 0.82f, size.height * 0.44f), strokeWidth, StrokeCap.Round)
    drawCircle(color, radius = size.minDimension * 0.08f, center = Offset(size.width * 0.79f, size.height * 0.36f))
    if (brisk) {
        drawLine(color, Offset(size.width * 0.16f, size.height * 0.32f), Offset(size.width * 0.1f, size.height * 0.22f), strokeWidth, StrokeCap.Round)
        drawLine(color, Offset(size.width * 0.26f, size.height * 0.3f), Offset(size.width * 0.25f, size.height * 0.16f), strokeWidth, StrokeCap.Round)
    }
}

@Composable
internal fun PawBadgeIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    drawCircle(color, radius = size.minDimension * 0.17f, center = Offset(size.width * 0.5f, size.height * 0.62f))
    drawCircle(color, radius = size.minDimension * 0.08f, center = Offset(size.width * 0.32f, size.height * 0.45f))
    drawCircle(color, radius = size.minDimension * 0.09f, center = Offset(size.width * 0.44f, size.height * 0.34f))
    drawCircle(color, radius = size.minDimension * 0.09f, center = Offset(size.width * 0.58f, size.height * 0.34f))
    drawCircle(color, radius = size.minDimension * 0.08f, center = Offset(size.width * 0.72f, size.height * 0.45f))
}

@Composable
internal fun SleepyPawIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    drawCircle(color, radius = size.minDimension * 0.15f, center = Offset(size.width * 0.42f, size.height * 0.64f))
    drawCircle(color, radius = size.minDimension * 0.07f, center = Offset(size.width * 0.25f, size.height * 0.47f))
    drawCircle(color, radius = size.minDimension * 0.08f, center = Offset(size.width * 0.36f, size.height * 0.36f))
    drawCircle(color, radius = size.minDimension * 0.08f, center = Offset(size.width * 0.5f, size.height * 0.36f))
    drawCircle(color, radius = size.minDimension * 0.07f, center = Offset(size.width * 0.63f, size.height * 0.47f))
    val strokeWidth = 1.5.dp.toPx()
    drawLine(color, Offset(size.width * 0.66f, size.height * 0.2f), Offset(size.width * 0.82f, size.height * 0.2f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.82f, size.height * 0.2f), Offset(size.width * 0.66f, size.height * 0.34f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.66f, size.height * 0.34f), Offset(size.width * 0.82f, size.height * 0.34f), strokeWidth, StrokeCap.Round)
}

@Composable
internal fun RestlessIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.7.dp.toPx()
    drawLine(color, Offset(size.width * 0.24f, size.height * 0.72f), Offset(size.width * 0.4f, size.height * 0.44f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.4f, size.height * 0.44f), Offset(size.width * 0.52f, size.height * 0.66f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.52f, size.height * 0.66f), Offset(size.width * 0.7f, size.height * 0.34f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.28f, size.height * 0.26f), Offset(size.width * 0.22f, size.height * 0.16f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.78f, size.height * 0.7f), Offset(size.width * 0.86f, size.height * 0.78f), strokeWidth, StrokeCap.Round)
}

@Composable
internal fun PlusIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 2.5.dp.toPx()
    drawLine(color, Offset(size.width * 0.5f, size.height * 0.22f), Offset(size.width * 0.5f, size.height * 0.78f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.22f, size.height * 0.5f), Offset(size.width * 0.78f, size.height * 0.5f), strokeWidth, StrokeCap.Round)
}

@Composable
internal fun HomeIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.9.dp.toPx()
    val roof = Path().apply {
        moveTo(size.width * 0.16f, size.height * 0.47f)
        lineTo(size.width * 0.5f, size.height * 0.18f)
        lineTo(size.width * 0.84f, size.height * 0.47f)
    }
    val body = Path().apply {
        moveTo(size.width * 0.25f, size.height * 0.43f)
        lineTo(size.width * 0.25f, size.height * 0.82f)
        lineTo(size.width * 0.75f, size.height * 0.82f)
        lineTo(size.width * 0.75f, size.height * 0.43f)
    }
    drawPath(roof, color, style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(body, color, style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawRoundRect(color, Offset(size.width * 0.44f, size.height * 0.62f), Size(size.width * 0.12f, size.height * 0.2f), CornerRadius(2.dp.toPx()))
}

@Composable
internal fun ClockIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.8.dp.toPx()
    drawCircle(color, radius = size.minDimension * 0.33f, center = center, style = Stroke(strokeWidth))
    drawLine(color, center, Offset(size.width * 0.5f, size.height * 0.32f), strokeWidth, StrokeCap.Round)
    drawLine(color, center, Offset(size.width * 0.63f, size.height * 0.54f), strokeWidth, StrokeCap.Round)
}

@Composable
internal fun ReportIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.7.dp.toPx()
    drawRoundRect(color, Offset(size.width * 0.2f, size.height * 0.18f), Size(size.width * 0.6f, size.height * 0.66f), CornerRadius(3.dp.toPx()), style = Stroke(strokeWidth))
    drawLine(color, Offset(size.width * 0.35f, size.height * 0.65f), Offset(size.width * 0.35f, size.height * 0.5f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.5f, size.height * 0.65f), Offset(size.width * 0.5f, size.height * 0.42f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.65f, size.height * 0.65f), Offset(size.width * 0.65f, size.height * 0.56f), strokeWidth, StrokeCap.Round)
}

@Composable
internal fun UserIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.8.dp.toPx()
    drawCircle(color, radius = size.minDimension * 0.16f, center = Offset(size.width * 0.5f, size.height * 0.34f), style = Stroke(strokeWidth))
    drawArc(
        color = color,
        startAngle = 205f,
        sweepAngle = 130f,
        useCenter = false,
        topLeft = Offset(size.width * 0.24f, size.height * 0.52f),
        size = Size(size.width * 0.52f, size.height * 0.42f),
        style = Stroke(strokeWidth, cap = StrokeCap.Round)
    )
}
