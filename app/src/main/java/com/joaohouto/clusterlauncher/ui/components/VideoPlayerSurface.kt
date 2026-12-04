package com.joaohouto.clusterlauncher.ui.components

import android.view.LayoutInflater
import androidx.annotation.OptIn
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.joaohouto.clusterlauncher.R
import com.joaohouto.clusterlauncher.ui.theme.SurfaceCardBorder

private val VideoCardShape = RoundedCornerShape(14.dp)

@OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalFoundationApi::class)
@Composable
fun VideoPlayerSurface(
    player: Player?,
    modifier: Modifier = Modifier,
    onDoubleTap: (() -> Unit)? = null
) {
    var playerViewRef by remember { mutableStateOf<PlayerView?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            playerViewRef?.player = null
            playerViewRef = null
        }
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(VideoCardShape)
            .background(Color.Black)
            .border(1.dp, SurfaceCardBorder, VideoCardShape)
            .then(
                if (onDoubleTap != null) {
                    Modifier.combinedClickable(
                        onClick = {},
                        onDoubleClick = onDoubleTap
                    )
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { ctx ->
                val view = LayoutInflater.from(ctx)
                    .inflate(R.layout.view_texture_player, null, false) as PlayerView
                view.useController = false
                view.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                view.player = player
                playerViewRef = view
                view
            },
            update = { view ->
                view.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                if (view.player !== player) {
                    view.player = player
                }
                playerViewRef = view
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}
