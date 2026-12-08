package com.yehorsk.medical_platform_mobile.core.ui.components.layouts

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.yehorsk.medical_platform_mobile.core.ui.components.buttons.TabToggleButton
import com.yehorsk.medical_platform_mobile.core.util.WindowLayout
import com.yehorsk.medical_platform_mobile.core.util.currentWindowLayout

@Composable
fun DefaultTwoPaneLayout(
    firstLabel: String,
    secondLabel: String,
    showSecondPane: Boolean,
    onShowSecondPaneChanged: (Boolean) -> Unit,
    firstPane: @Composable () -> Unit,
    secondPane: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    windowLayout: WindowLayout = currentWindowLayout()
) {
    if (windowLayout.isExpanded) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(modifier = Modifier.weight(1f).fillMaxHeight()) { firstPane() }
            Box(modifier = Modifier.weight(1f).fillMaxHeight()) { secondPane() }
        }
    } else {
        Column(modifier = modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF0F0F0))
                    .padding(4.dp)
            ) {
                Row {
                    TabToggleButton(
                        roundCorners = false,
                        label = firstLabel,
                        selected = !showSecondPane,
                        onClick = { onShowSecondPaneChanged(false) },
                        modifier = Modifier.weight(1f)
                    )
                    TabToggleButton(
                        roundCorners = false,
                        label = secondLabel,
                        selected = showSecondPane,
                        onClick = { onShowSecondPaneChanged(true) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            AnimatedContent(
                targetState = showSecondPane,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                transitionSpec = {
                    val direction = if (targetState) {
                        AnimatedContentTransitionScope.SlideDirection.Left
                    } else {
                        AnimatedContentTransitionScope.SlideDirection.Right
                    }
                    (slideIntoContainer(direction, animationSpec = tween(300)) + fadeIn(tween(300)))
                        .togetherWith(
                            slideOutOfContainer(direction, animationSpec = tween(300)) + fadeOut(tween(300))
                        )
                },
                label = "two_pane_switch"
            ) { second ->
                if (second) secondPane() else firstPane()
            }
        }
    }
}
