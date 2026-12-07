package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Brand100
import com.example.ui.theme.Brand200
import com.example.ui.theme.Brand500
import com.example.ui.theme.Brand600
import com.example.ui.theme.Brand800
import com.example.ui.theme.Rose500
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate800

@Composable
fun CalculatorPad(
    expression: String,
    onKeyPress: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onEvaluate: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    testTagPrefix: String = "calc",
) {
    val keyRows = listOf(
        listOf("7" to "7", "8" to "8", "9" to "9", "÷" to "/"),
        listOf("4" to "4", "5" to "5", "6" to "6", "×" to "*"),
        listOf("1" to "1", "2" to "2", "3" to "3", "-" to "-"),
        listOf("0" to "0", "." to ".", "=" to "=", "+" to "+"),
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Amount Display
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Slate50)
                .border(2.dp, Brand200, RoundedCornerShape(18.dp))
                .padding(horizontal = 8.dp, vertical = if (compact) 6.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onClear,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("${testTagPrefix}_clear_btn"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Cancel,
                    contentDescription = "ล้างตัวเลข",
                    tint = Slate400,
                    modifier = Modifier.size(22.dp),
                )
            }

            IconButton(
                onClick = onBackspace,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("${testTagPrefix}_backspace_btn"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = "ลบตัวอักษรล่าสุด",
                    tint = Rose500.copy(alpha = 0.75f),
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Text(
                text = expression,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = if (compact) 24.sp else 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = Slate800,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp)
                    .testTag("${testTagPrefix}_display"),
            )
        }

        // Keypad Grid
        keyRows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { (label, token) ->
                    val isEquals = token == "="
                    val isOperator = token in setOf("/", "*", "-", "+")
                    CalcKeyButton(
                        label = label,
                        containerColor = when {
                            isEquals -> Brand500
                            isOperator -> Brand100
                            else -> Slate100
                        },
                        contentColor = when {
                            isEquals -> Color.White
                            isOperator -> Brand800
                            else -> Slate800
                        },
                        borderColor = if (isEquals) Brand600 else Color.Transparent,
                        compact = compact,
                        onClick = {
                            if (isEquals) onEvaluate() else onKeyPress(token)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("${testTagPrefix}_key_$token"),
                    )
                }
            }
        }
    }
}

@Composable
private fun CalcKeyButton(
    label: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "calc_key_scale",
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = if (borderColor != Color.Transparent) BorderStroke(1.dp, borderColor) else null,
        shadowElevation = if (containerColor == Brand500) 3.dp else 1.dp,
        modifier = modifier
            .height(if (compact) 48.dp else 52.dp)
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = if (compact) 18.sp else 20.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = contentColor,
            )
        }
    }
}
