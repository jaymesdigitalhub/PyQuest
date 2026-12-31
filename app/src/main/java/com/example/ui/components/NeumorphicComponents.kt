package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.avatarDrawableForId
import com.example.ui.theme.CodeTextStyle
import com.example.ui.theme.PyAmber
import com.example.ui.theme.PyBgSecondary
import com.example.ui.theme.PyCardMain
import com.example.ui.theme.PyCardSoft
import com.example.ui.theme.PyCoral
import com.example.ui.theme.PyDivider
import com.example.ui.theme.PyHighlightSoft
import com.example.ui.theme.PyLavender
import com.example.ui.theme.PyLime
import com.example.ui.theme.PyShadowDark
import com.example.ui.theme.PyTextMain
import com.example.ui.theme.PyTextMuted

/**
 * Deep neumorphic raised surface used across PyQuest main cards.
 * Uses solid surface color with offset top-left highlight and bottom-right dark depth.
 */
@Composable
fun DeepNeuCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    containerColor: Color = PyCardMain,
    elevationDp: Dp = 7.dp,
    borderColor: Color = PyHighlightSoft.copy(alpha = 0.55f),
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .drawBehind {
                val r = cornerRadius.toPx()
                val offsetPx = elevationDp.toPx()
                // Deep dark bottom-right shadow
                drawRoundRect(
                    color = PyShadowDark.copy(alpha = 0.65f),
                    topLeft = Offset(offsetPx * 0.7f, offsetPx),
                    size = size,
                    cornerRadius = CornerRadius(r, r),
                )
                // Soft light top-left bevel shadow
                drawRoundRect(
                    color = PyHighlightSoft.copy(alpha = 0.30f),
                    topLeft = Offset(-offsetPx * 0.45f, -offsetPx * 0.45f),
                    size = size,
                    cornerRadius = CornerRadius(r, r),
                )
            }
            .clip(shape)
            .background(containerColor)
            .border(1.dp, borderColor, shape),
    ) {
        content()
    }
}

/**
 * Soft neumorphic surface tailored for Profile Setup & Profile Editing.
 */
@Composable
fun SoftNeuCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    containerColor: Color = PyCardSoft,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .drawBehind {
                val r = cornerRadius.toPx()
                val e = 4.dp.toPx()
                drawRoundRect(
                    color = PyShadowDark.copy(alpha = 0.42f),
                    topLeft = Offset(e * 0.6f, e * 0.85f),
                    size = size,
                    cornerRadius = CornerRadius(r, r),
                )
                drawRoundRect(
                    color = PyHighlightSoft.copy(alpha = 0.35f),
                    topLeft = Offset(-e * 0.45f, -e * 0.45f),
                    size = size,
                    cornerRadius = CornerRadius(r, r),
                )
            }
            .clip(shape)
            .background(containerColor)
            .border(1.dp, PyHighlightSoft.copy(alpha = 0.4f), shape),
    ) {
        content()
    }
}

/**
 * Solid high-impact accent card with tactile bottom lip for main Home CTAs.
 */
@Composable
fun SolidActionCard(
    containerColor: Color,
    lipColor: Color,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .drawBehind {
                val r = cornerRadius.toPx()
                drawRoundRect(
                    color = PyShadowDark.copy(alpha = 0.6f),
                    topLeft = Offset(0f, 8.dp.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(r, r),
                )
                drawRoundRect(
                    color = lipColor,
                    topLeft = Offset(0f, 5.dp.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(r, r),
                )
            }
            .clip(shape)
            .background(containerColor)
            .clickable(onClick = onClick),
    ) {
        content()
    }
}

/**
 * Tactile solid button with crisp dark lip.
 */
@Composable
fun PyQuestButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = PyAmber,
    contentColor: Color = PyBgSecondary,
    lipColor: Color = Color(0xFFB5760D),
) {
    val bg by animateColorAsState(if (enabled) containerColor else PyCardMain, label = "btnBg")
    val fg by animateColorAsState(if (enabled) contentColor else PyTextMuted, label = "btnFg")
    val lip = if (enabled) lipColor else PyShadowDark
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .height(54.dp)
            .drawBehind {
                val r = 18.dp.toPx()
                drawRoundRect(
                    color = lip,
                    topLeft = Offset(0f, 4.dp.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(r, r),
                )
            }
            .clip(shape)
            .background(bg)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                color = fg,
            ),
        )
    }
}

/**
 * Recessed JetBrains Mono Python code block with clean palette-matched syntax highlighting.
 */
@Composable
fun PythonCodeBlock(
    code: String,
    modifier: Modifier = Modifier,
    title: String = "Python",
) {
    val highlighted = remember(code) { highlightPythonSyntax(code) }
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PyBgSecondary)
            .border(1.dp, PyDivider, shape)
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(9.dp).clip(CircleShape).background(PyCoral))
                Box(Modifier.size(9.dp).clip(CircleShape).background(PyAmber))
                Box(Modifier.size(9.dp).clip(CircleShape).background(PyLime))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(color = PyTextMuted),
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = highlighted,
            style = CodeTextStyle,
        )
    }
}

private val PYTHON_KEYWORDS = setOf(
    "def", "class", "return", "if", "elif", "else", "for", "while", "in", "not",
    "and", "or", "import", "from", "as", "try", "except", "finally", "with", "yield",
    "lambda", "pass", "break", "continue", "raise", "assert", "match", "case", "super",
    "True", "False", "None",
)

private val PYTHON_BUILTINS = setOf(
    "print", "len", "int", "float", "str", "bool", "list", "dict", "set", "tuple",
    "range", "enumerate", "zip", "sorted", "sum", "min", "max", "type", "open", "next",
    "any", "all", "isinstance", "round",
)

private fun highlightPythonSyntax(code: String): AnnotatedString = buildAnnotatedString {
    append(code)
    var i = 0
    while (i < code.length) {
        val ch = code[i]
        when {
            // Comments
            ch == '#' -> {
                val end = code.indexOf('\n', i).let { if (it == -1) code.length else it }
                addStyle(SpanStyle(color = PyTextMuted.copy(alpha = 0.72f)), i, end)
                i = end
            }
            // Strings
            ch == '"' || ch == '\'' -> {
                val quote = ch
                var j = i + 1
                while (j < code.length && code[j] != quote) {
                    if (code[j] == '\\' && j + 1 < code.length) j++
                    j++
                }
                val end = (j + 1).coerceAtMost(code.length)
                addStyle(SpanStyle(color = PyLime), i, end)
                i = end
            }
            // Decorators
            ch == '@' -> {
                var j = i + 1
                while (j < code.length && (code[j].isLetterOrDigit() || code[j] == '_' || code[j] == '.')) j++
                addStyle(SpanStyle(color = PyAmber, fontWeight = FontWeight.Bold), i, j)
                i = j
            }
            // Numbers
            ch.isDigit() -> {
                var j = i + 1
                while (j < code.length && (code[j].isDigit() || code[j] == '.')) j++
                addStyle(SpanStyle(color = PyCoral), i, j)
                i = j
            }
            // Identifiers / Keywords
            ch.isLetter() || ch == '_' -> {
                var j = i + 1
                while (j < code.length && (code[j].isLetterOrDigit() || code[j] == '_')) j++
                val token = code.substring(i, j)
                when {
                    token in PYTHON_KEYWORDS -> addStyle(SpanStyle(color = PyLavender, fontWeight = FontWeight.Bold), i, j)
                    token in PYTHON_BUILTINS -> addStyle(SpanStyle(color = PyAmber), i, j)
                }
                i = j
            }
            else -> i++
        }
    }
}

/**
 * Illustrated avatar loader backed by Coil AsyncImage.
 */
@Composable
fun PlayerAvatar(
    avatarId: String,
    size: Dp,
    modifier: Modifier = Modifier,
    borderColor: Color = PyAmber,
    borderWidth: Dp = 2.5.dp,
) {
    val resId = avatarDrawableForId(avatarId)
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(PyCardMain)
            .border(borderWidth, borderColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = resId,
            contentDescription = "Player avatar",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().clip(CircleShape),
        )
    }
}

/**
 * Orange flame streak badge (strictly flame icon, never crown).
 */
@Composable
fun StreakFlameBadge(streak: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(PyBgSecondary)
            .border(1.dp, PyCoral.copy(alpha = 0.5f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.LocalFireDepartment,
            contentDescription = "Daily streak flame",
            tint = if (streak > 0) PyCoral else PyTextMuted,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = "$streak",
            style = MaterialTheme.typography.labelLarge.copy(
                color = if (streak > 0) PyTextMain else PyTextMuted,
                fontWeight = FontWeight.ExtraBold,
            ),
        )
    }
}

/**
 * Smooth sliding circular toggle switch per PyQuest Settings spec.
 */
@Composable
fun SlidingCircleToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) PyAmber else PyBgSecondary,
        label = "toggleTrack",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 24.dp else 4.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "toggleThumb",
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .width(54.dp)
            .height(32.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(1.dp, if (checked) PyAmber else PyDivider, CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(24.dp)
                .clip(CircleShape)
                .background(if (checked) PyBgSecondary else PyTextMuted),
        )
    }
}

/**
 * Official-inspired Python two-snakes emblem drawn cleanly via Compose Canvas.
 * Top/left snake in classic Python blue (#3776AB) and bottom/right snake in warm Python yellow/amber (#FFD43B).
 */
@Composable
fun PythonTwoSnakesLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val u = minOf(w, h)
        val cx = w / 2f
        val cy = h / 2f
        val pad = u * 0.14f
        val unit = u * 0.72f
        val left = cx - unit / 2f
        val top = cy - unit / 2f

        val pythonBlue = Color(0xFF3776AB)
        val pythonGold = Color(0xFFF5A623)

        // Upper/left snake
        val topSnake = Path().apply {
            moveTo(left + unit * 0.50f, top + unit * 0.02f)
            lineTo(left + unit * 0.72f, top + unit * 0.02f)
            quadraticTo(left + unit * 0.74f, top + unit * 0.02f, left + unit * 0.74f, top + unit * 0.24f)
            lineTo(left + unit * 0.74f, top + unit * 0.44f)
            quadraticTo(left + unit * 0.74f, top + unit * 0.53f, left + unit * 0.62f, top + unit * 0.53f)
            lineTo(left + unit * 0.28f, top + unit * 0.53f)
            quadraticTo(left + unit * 0.22f, top + unit * 0.53f, left + unit * 0.22f, top + unit * 0.62f)
            lineTo(left + unit * 0.22f, top + unit * 0.72f)
            lineTo(left + unit * 0.08f, top + unit * 0.72f)
            quadraticTo(left + unit * 0.02f, top + unit * 0.72f, left + unit * 0.02f, top + unit * 0.50f)
            quadraticTo(left + unit * 0.02f, top + unit * 0.27f, left + unit * 0.22f, top + unit * 0.27f)
            lineTo(left + unit * 0.49f, top + unit * 0.27f)
            lineTo(left + unit * 0.49f, top + unit * 0.21f)
            lineTo(left + unit * 0.26f, top + unit * 0.21f)
            lineTo(left + unit * 0.26f, top + unit * 0.14f)
            quadraticTo(left + unit * 0.26f, top + unit * 0.02f, left + unit * 0.50f, top + unit * 0.02f)
            close()
        }

        // Lower/right snake (rotated 180 deg symmetry)
        val bottomSnake = Path().apply {
            moveTo(left + unit * 0.50f, top + unit * 0.98f)
            lineTo(left + unit * 0.28f, top + unit * 0.98f)
            quadraticTo(left + unit * 0.26f, top + unit * 0.98f, left + unit * 0.26f, top + unit * 0.76f)
            lineTo(left + unit * 0.26f, top + unit * 0.56f)
            quadraticTo(left + unit * 0.26f, top + unit * 0.47f, left + unit * 0.38f, top + unit * 0.47f)
            lineTo(left + unit * 0.72f, top + unit * 0.47f)
            quadraticTo(left + unit * 0.78f, top + unit * 0.47f, left + unit * 0.78f, top + unit * 0.38f)
            lineTo(left + unit * 0.78f, top + unit * 0.28f)
            lineTo(left + unit * 0.92f, top + unit * 0.28f)
            quadraticTo(left + unit * 0.98f, top + unit * 0.28f, left + unit * 0.98f, top + unit * 0.50f)
            quadraticTo(left + unit * 0.98f, top + unit * 0.73f, left + unit * 0.78f, top + unit * 0.73f)
            lineTo(left + unit * 0.51f, top + unit * 0.73f)
            lineTo(left + unit * 0.51f, top + unit * 0.79f)
            lineTo(left + unit * 0.74f, top + unit * 0.79f)
            lineTo(left + unit * 0.74f, top + unit * 0.86f)
            quadraticTo(left + unit * 0.74f, top + unit * 0.98f, left + unit * 0.50f, top + unit * 0.98f)
            close()
        }

        // Subtle outer soft glow circle backing
        drawCircle(
            color = PyShadowDark.copy(alpha = 0.5f),
            radius = u * 0.50f,
            center = Offset(cx, cy + pad * 0.16f),
        )
        drawCircle(
            color = PyCardMain,
            radius = u * 0.49f,
            center = Offset(cx, cy),
        )
        drawCircle(
            color = PyHighlightSoft.copy(alpha = 0.55f),
            radius = u * 0.49f,
            center = Offset(cx, cy),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
        )

        drawPath(path = topSnake, color = pythonBlue, style = Fill)
        drawPath(path = bottomSnake, color = pythonGold, style = Fill)

        // Snake eyes
        val eyeR = unit * 0.044f
        drawCircle(color = PyTextMain, radius = eyeR, center = Offset(left + unit * 0.37f, top + unit * 0.115f))
        drawCircle(color = PyTextMain, radius = eyeR, center = Offset(left + unit * 0.63f, top + unit * 0.885f))
    }
}

/**
 * Clean solid rounded progress bar.
 */
@Composable
fun SolidProgressBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp,
    trackColor: Color = PyBgSecondary,
) {
    val clamped = progress.coerceIn(0f, 1f)
    Canvas(modifier = modifier.fillMaxWidth().height(height)) {
        val r = size.height / 2f
        drawRoundRect(
            color = trackColor,
            size = size,
            cornerRadius = CornerRadius(r, r),
        )
        if (clamped > 0f) {
            drawRoundRect(
                color = color,
                size = Size(width = (size.width * clamped).coerceAtLeast(size.height), height = size.height),
                cornerRadius = CornerRadius(r, r),
            )
        }
    }
}
