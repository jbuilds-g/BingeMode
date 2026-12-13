package com.jbuilds.bingemode.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Animate the group at draw time so each placeholder doesn't recompose on every frame.
@Composable
private fun LoadingGroup(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val transition = rememberInfiniteTransition(label = "Loading")
    val opacity by transition.animateFloat(
        initialValue = 0.48f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(850), RepeatMode.Reverse),
        label = "Skeleton opacity"
    )
    Column(
        modifier = modifier.fillMaxWidth()
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate }
            .graphicsLayer { alpha = opacity },
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content
    )
}

@Composable
private fun Block(modifier: Modifier, radius: Dp = 8.dp) {
    Spacer(modifier.background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f), RoundedCornerShape(radius)))
}

@Composable
private fun Poster(modifier: Modifier) {
    Column(
        modifier.background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f), RoundedCornerShape(22.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Block(Modifier.fillMaxWidth().aspectRatio(0.68f), 16.dp)
        Block(Modifier.fillMaxWidth(0.84f).height(14.dp))
        Block(Modifier.fillMaxWidth(0.46f).height(10.dp))
    }
}

@Composable
private fun PosterRow(artwork: Boolean = false) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        userScrollEnabled = false
    ) {
        items(5) {
            if (artwork) Block(Modifier.width(124.dp).aspectRatio(0.72f), 10.dp)
            else Poster(Modifier.width(140.dp))
        }
    }
}

@Composable
internal fun FeedSkeleton(artwork: Boolean = false) {
    LoadingGroup(Modifier.padding(top = 16.dp)) {
        if (!artwork) {
            Block(Modifier.padding(horizontal = 16.dp).width(120.dp).height(12.dp))
            Block(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(220.dp), 24.dp)
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(4) { Block(Modifier.weight(1f).height(34.dp), 20.dp) }
            }
        }
        repeat(2) {
            Block(Modifier.padding(horizontal = 16.dp).width(164.dp).height(18.dp))
            PosterRow(artwork)
        }
    }
}

@Composable
internal fun GenreSkeleton() {
    LoadingGroup { PosterRow() }
}

@Composable
internal fun GridSkeleton(modifier: Modifier = Modifier, rows: Int = 3) {
    LoadingGroup(modifier) {
        repeat(rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                repeat(2) { Poster(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
internal fun DetailSkeleton(modifier: Modifier = Modifier, checklist: Boolean = false) {
    LoadingGroup(modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Block(Modifier.width(if (checklist) 100.dp else 110.dp).aspectRatio(0.68f), 16.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Block(Modifier.fillMaxWidth().height(24.dp))
                Block(Modifier.fillMaxWidth(0.65f).height(14.dp))
                Block(Modifier.fillMaxWidth(0.45f).height(14.dp))
            }
        }
        if (checklist) {
            repeat(6) { Block(Modifier.fillMaxWidth().height(64.dp), 16.dp) }
        } else {
            repeat(3) { Block(Modifier.fillMaxWidth(if (it == 2) 0.65f else 1f).height(14.dp)) }
            Block(Modifier.fillMaxWidth().height(48.dp), 24.dp)
        }
    }
}
