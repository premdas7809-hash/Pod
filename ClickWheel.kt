package com.prem.pod

import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.atan2

@Composable
fun ClickWheel(
    onScrollDown: () -> Unit,
    onScrollUp: () -> Unit,
    onSelectClicked: () -> Unit,
    onMenuClicked: () -> Unit,
    onPlayPauseClicked: () -> Unit,
    onNextClicked: () -> Unit,
    onPrevClicked: () -> Unit
) {
    val view = LocalView.current
    var previousAngle by remember { mutableDoubleStateOf(0.0) }
    var accumulatedDelta by remember { mutableDoubleStateOf(0.0) }
    val scrollThreshold = 15.0 

    Box(
        modifier = Modifier
            .size(299.dp)
            .shadow(10.dp, CircleShape)
            .clip(CircleShape)
            .background(Color(0xFFE0E0E0))
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val centerX = size.width / 2f
                        val centerY = size.height / 2f
                        previousAngle = Math.toDegrees(atan2((offset.y - centerY).toDouble(), (offset.x - centerX).toDouble()))
                    },
                    onDrag = { change, _ ->
                        val centerX = size.width / 2f
                        val centerY = size.height / 2f
                        val currentAngle = Math.toDegrees(atan2((change.position.y - centerY).toDouble(), (change.position.x - centerX).toDouble()))
                        var delta = currentAngle - previousAngle
                        if (delta < -180) delta += 360
                        if (delta > 180) delta -= 360
                        accumulatedDelta += delta
                        previousAngle = currentAngle

                        if (accumulatedDelta >= scrollThreshold) {
                            onScrollDown()
                            triggerHaptic(view)
                            accumulatedDelta = 0.0
                        } else if (accumulatedDelta <= -scrollThreshold) {
                            onScrollUp()
                            triggerHaptic(view)
                            accumulatedDelta = 0.0
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text("MENU", Modifier.align(Alignment.TopCenter).padding(20.dp).clickable { onMenuClicked() }, fontWeight = FontWeight.Bold, color = Color.Gray)
        Text("▶||", Modifier.align(Alignment.BottomCenter).padding(20.dp).clickable { onPlayPauseClicked() }, fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 18.sp)
        Text(">>|", Modifier.align(Alignment.CenterEnd).padding(20.dp).clickable { onNextClicked() }, fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 18.sp)
        Text("|<<", Modifier.align(Alignment.CenterStart).padding(20.dp).clickable { onPrevClicked() }, fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 18.sp)

        Box(
            modifier = Modifier
                .size(100.dp)
                .shadow(5.dp, CircleShape)
                .clip(CircleShape)
                .background(Color(0xFFBDBDBD))
                .clickable { 
                    triggerHaptic(view)
                    onSelectClicked() 
                }
        )
    }
}

fun triggerHaptic(view: View) {
    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
}
