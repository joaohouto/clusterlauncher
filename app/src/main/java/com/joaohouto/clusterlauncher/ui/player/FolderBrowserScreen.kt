package com.joaohouto.clusterlauncher.ui.player

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import java.io.File
import com.joaohouto.clusterlauncher.R
import com.joaohouto.clusterlauncher.data.model.Folder
import com.joaohouto.clusterlauncher.data.model.Track
import com.joaohouto.clusterlauncher.ui.components.MetallicButton
import com.joaohouto.clusterlauncher.ui.components.MetallicButtonStyle
import com.joaohouto.clusterlauncher.ui.components.SquareAlbumArt
import com.joaohouto.clusterlauncher.ui.theme.ClusterTokens
import com.joaohouto.clusterlauncher.ui.theme.DeepMetallicBackground
import com.joaohouto.clusterlauncher.ui.theme.DeepMetallicBackgroundSecondary
import com.joaohouto.clusterlauncher.ui.theme.LocalClusterAccent
import com.joaohouto.clusterlauncher.ui.theme.LocalClusterColors
import com.joaohouto.clusterlauncher.ui.theme.MetallicIntermediate
import com.joaohouto.clusterlauncher.ui.theme.SurfaceCard
import com.joaohouto.clusterlauncher.ui.theme.SurfaceCardBorder
import com.joaohouto.clusterlauncher.ui.theme.TextPrimary
import com.joaohouto.clusterlauncher.ui.theme.TextSecondary

@Composable
fun FolderBrowserScreen(
    viewModel: HomeViewModel,
    onNavigateToPlayer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val folders by viewModel.folders.collectAsState()
    val selectedFolder by viewModel.selectedFolder.collectAsState()
    val selectedFolderTracks by viewModel.selectedFolderTracks.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val bottomBarState by viewModel.bottomBarState.collectAsState()
    val accent = LocalClusterAccent.current.primary
    val colors = LocalClusterColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // Main Split-View Area
        if (folders.isEmpty() && !isScanning) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.Folder,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.empty_folders_title),
                        color = TextSecondary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.empty_folders_subtitle),
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    MetallicButton(
                        onClick = { viewModel.rescan() },
                        icon = Icons.Rounded.Refresh,
                        text = stringResource(R.string.btn_refresh),
                        minSize = 58.dp,
                        iconSize = 24.dp,
                        textSize = 15.sp,
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                        contentDescription = stringResource(R.string.desc_refresh)
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Left Column: Refresh Button + Folders List (42%)
                Column(
                    modifier = Modifier
                        .weight(0.42f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetallicButton(
                        onClick = { viewModel.rescan() },
                        icon = Icons.Rounded.Refresh,
                        text = if (isScanning) stringResource(R.string.status_scanning) else stringResource(R.string.btn_refresh),
                        isLoading = isScanning,
                        minSize = 56.dp,
                        iconSize = 24.dp,
                        textSize = 15.sp,
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        contentDescription = stringResource(R.string.desc_refresh),
                        modifier = Modifier.fillMaxWidth()
                    )

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clipToBounds(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(top = 4.dp, bottom = 14.dp)
                    ) {
                        items(folders, key = { it.path }, contentType = { "folder_item" }) { folder ->
                            val isSelected = selectedFolder?.path == folder.path
                            val isPlayingFolder = bottomBarState.currentTrack?.folderPath == folder.path
                            SplitFolderItem(
                                folder = folder,
                                isSelected = isSelected,
                                isPlayingFolder = isPlayingFolder,
                                isAudioActivelyPlaying = isPlayingFolder && bottomBarState.isPlaying,
                                onSelect = { viewModel.selectFolder(folder) },
                                onPlayFolderNow = {
                                    viewModel.playFolder(folder.path, shuffle = false)
                                    onNavigateToPlayer()
                                }
                            )
                        }
                    }
                }

                // Right Column: Selected Folder Tracks & Actions (58%)
                Surface(
                    modifier = Modifier
                        .weight(0.58f)
                        .fillMaxHeight()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceCard,
                    border = BorderStroke(1.dp, colors.surfaceCardBorder)
                ) {
                    val activeFolder = selectedFolder
                    if (activeFolder == null) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.select_folder_to_play),
                                color = TextSecondary,
                                fontSize = 16.sp
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp)
                        ) {
                            // Folder Detail Header
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (activeFolder.isUsbOrExternal) Icons.Rounded.Usb else Icons.Rounded.Folder,
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Text(
                                            text = activeFolder.name,
                                            color = TextPrimary,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val folderTrackCount = selectedFolderTracks.size.takeIf { it > 0 } ?: activeFolder.trackCount
                                    Text(
                                        text = pluralStringResource(R.plurals.tracks_count_plural, folderTrackCount, folderTrackCount),
                                        color = colors.textSecondary,
                                        fontSize = 15.sp
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    MetallicButton(
                                        onClick = {
                                            viewModel.playFolder(activeFolder.path, shuffle = true)
                                            onNavigateToPlayer()
                                        },
                                        icon = Icons.Rounded.Shuffle,
                                        text = stringResource(R.string.btn_shuffle_folder),
                                        minSize = 52.dp,
                                        iconSize = 22.dp,
                                        textSize = 14.sp,
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                        contentDescription = stringResource(R.string.btn_shuffle_folder)
                                    )

                                    MetallicButton(
                                        onClick = {
                                            viewModel.playFolder(activeFolder.path, shuffle = false)
                                            onNavigateToPlayer()
                                        },
                                        style = MetallicButtonStyle.Accent,
                                        icon = Icons.Rounded.PlayArrow,
                                        text = stringResource(R.string.btn_play_all),
                                        minSize = 52.dp,
                                        iconSize = 24.dp,
                                        textSize = 14.sp,
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                        contentDescription = stringResource(R.string.btn_play_all)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = SurfaceCardBorder, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(10.dp))

                            // Tracks List
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(
                                    count = selectedFolderTracks.size,
                                    key = { idx ->
                                        val t = selectedFolderTracks[idx]
                                        if (t.id != 0L) t.id else t.uri
                                    },
                                    contentType = { "folder_track_row" }
                                ) { index ->
                                    val track = selectedFolderTracks[index]
                                    val isCurrentTrack = bottomBarState.currentTrack?.uri == track.uri
                                    FolderTrackRow(
                                        index = index,
                                        track = track,
                                        isCurrent = isCurrentTrack,
                                        isPlaying = isCurrentTrack && bottomBarState.isPlaying,
                                        onClick = {
                                            viewModel.playTrackInSelectedFolder(index)
                                            onNavigateToPlayer()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Mini-Player Bar when a track is loaded
        val currentTrack = bottomBarState.currentTrack
        if (currentTrack != null) {
            FullControlsBottomPlaybackBar(
                track = currentTrack,
                isPlaying = bottomBarState.isPlaying,
                isShuffleEnabled = bottomBarState.isShuffleEnabled,
                repeatMode = bottomBarState.repeatMode,
                onPlayPause = { viewModel.playPause() },
                onNext = { viewModel.next() },
                onPrevious = { viewModel.previous() },
                onToggleShuffle = { viewModel.toggleShuffle() },
                onCycleRepeatMode = { viewModel.cycleRepeatMode() },
                onBarClick = onNavigateToPlayer
            )
        }
    }
}

@Composable
private fun SplitFolderItem(
    folder: Folder,
    isSelected: Boolean,
    isPlayingFolder: Boolean,
    isAudioActivelyPlaying: Boolean,
    onSelect: () -> Unit,
    onPlayFolderNow: () -> Unit
) {
    val accent = LocalClusterAccent.current.primary
    val colors = LocalClusterColors.current
    val shape = ClusterTokens.CardCompactShape
    // Diferenciação explícita: selecionada tem fundo preenchido + borda; em reprodução mantém borda neutra + equalizador animado
    val bgColor = if (isSelected) colors.metallicIntermediate else colors.surfaceCard
    val borderColor = if (isSelected) accent else colors.surfaceCardBorder
    val borderWidth = if (isSelected) ClusterTokens.BorderActive else ClusterTokens.BorderDefault

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgColor)
            .border(borderWidth, borderColor, shape)
            .clickable(onClick = onSelect)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val context = LocalContext.current
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(ClusterTokens.ItemShape)
                .background(if (isSelected) accent.copy(alpha = 0.2f) else DeepMetallicBackgroundSecondary),
            contentAlignment = Alignment.Center
        ) {
            val fallbackIcon: @Composable () -> Unit = {
                Icon(
                    imageVector = if (folder.isUsbOrExternal) Icons.Rounded.Usb else Icons.Rounded.Folder,
                    contentDescription = null,
                    tint = if (isSelected || isPlayingFolder) accent else colors.textSecondary,
                    modifier = Modifier.size(26.dp)
                )
            }
            val coverPath = folder.coverPath
            if (!coverPath.isNullOrBlank()) {
                val imageRequest = remember(coverPath) {
                    ImageRequest.Builder(context)
                        .data(File(coverPath))
                        .size(160)
                        .crossfade(true)
                        .build()
                }
                SubcomposeAsyncImage(
                    model = imageRequest,
                    contentDescription = folder.name,
                    contentScale = ContentScale.Crop,
                    filterQuality = FilterQuality.Medium,
                    modifier = Modifier.fillMaxSize(),
                    loading = { fallbackIcon() },
                    error = { fallbackIcon() }
                )
            } else {
                fallbackIcon()
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isPlayingFolder) {
                    AnimatedEqualizerIcon(
                        color = accent,
                        isAnimating = isAudioActivelyPlaying
                    )
                }
                Text(
                    text = folder.name,
                    color = if (isSelected || isPlayingFolder) colors.textPrimary else colors.textPrimary.copy(alpha = 0.94f),
                    fontSize = 18.sp,
                    fontWeight = if (isSelected || isPlayingFolder) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = pluralStringResource(R.plurals.tracks_count_plural, folder.trackCount, folder.trackCount),
                color = colors.textSecondary,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
private fun AnimatedEqualizerIcon(
    color: Color,
    isAnimating: Boolean,
    modifier: Modifier = Modifier
) {
    if (!isAnimating) {
        Icon(
            imageVector = Icons.Rounded.GraphicEq,
            contentDescription = null,
            tint = color,
            modifier = modifier.size(18.dp)
        )
        return
    }
    val infiniteTransition = rememberInfiniteTransition(label = "EqBars")
    val bar1 by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "Bar1"
    )
    val bar2 by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 0.30f,
        animationSpec = infiniteRepeatable(tween(340), RepeatMode.Reverse),
        label = "Bar2"
    )
    val bar3 by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(480), RepeatMode.Reverse),
        label = "Bar3"
    )
    Row(
        modifier = modifier.size(width = 16.dp, height = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Box(
            modifier = Modifier
                .width(3.5.dp)
                .fillMaxHeight(bar1)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Box(
            modifier = Modifier
                .width(3.5.dp)
                .fillMaxHeight(bar2)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Box(
            modifier = Modifier
                .width(3.5.dp)
                .fillMaxHeight(bar3)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
    }
}

@Composable
private fun FolderTrackRow(
    index: Int,
    track: Track,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit
) {
    val accent = LocalClusterAccent.current.primary
    val colors = LocalClusterColors.current
    val shape = ClusterTokens.ItemShape
    val formattedIndex = remember(index) {
        val num = index + 1
        if (num < 10) "0$num" else num.toString()
    }
    val formattedDuration = remember(track.durationMs) {
        ClusterTokens.formatMediaTime((track.durationMs / 1000L).coerceAtLeast(0L))
    }
    val showArtist = remember(track.artist) {
        !ClusterTokens.isUnknownArtist(track.artist)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isCurrent) accent.copy(alpha = 0.16f) else colors.backgroundSecondary)
            .border(
                width = if (isCurrent) ClusterTokens.BorderActive else ClusterTokens.BorderDefault,
                color = if (isCurrent) accent else colors.surfaceCardBorder,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isCurrent) {
            Box(
                modifier = Modifier.width(32.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                AnimatedEqualizerIcon(
                    color = accent,
                    isAnimating = isPlaying
                )
            }
        } else {
            Text(
                text = formattedIndex,
                color = colors.textSecondary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.width(32.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                color = if (isCurrent) accent else colors.textPrimary,
                fontSize = 17.sp,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (showArtist) {
                Text(
                    text = track.artist,
                    color = colors.textSecondary,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        if (track.isVideo) {
            Icon(
                imageVector = Icons.Rounded.Movie,
                contentDescription = null,
                tint = if (isCurrent) accent else colors.textSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }

        Text(
            text = formattedDuration,
            color = if (isCurrent) accent else colors.textSecondary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FullControlsBottomPlaybackBar(
    track: Track,
    isPlaying: Boolean,
    isShuffleEnabled: Boolean,
    repeatMode: Int,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeatMode: () -> Unit,
    onBarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalClusterColors.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(104.dp),
        color = colors.surfaceCard,
        border = BorderStroke(1.dp, colors.surfaceCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onBarClick),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SquareAlbumArt(
                    uriOrPath = track.path.ifEmpty { track.uri },
                    modifier = Modifier.size(80.dp)
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = track.title,
                        color = colors.textPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier
                            .fillMaxWidth()
                            .basicMarquee(
                                iterations = Int.MAX_VALUE,
                                delayMillis = 2000,
                                velocity = 28.dp
                            )
                    )
                    val (resolvedArtist, isFallback) = remember(track.artist, track.folderPath) {
                        ClusterTokens.resolveDisplayArtist(track.artist, track.folderPath)
                    }
                    if (!resolvedArtist.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = resolvedArtist,
                            color = if (isFallback) colors.textDisabled else colors.textSecondary,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetallicButton(
                    onClick = onToggleShuffle,
                    icon = Icons.Rounded.Shuffle,
                    isActive = isShuffleEnabled,
                    minSize = 58.dp,
                    iconSize = 28.dp,
                    contentDescription = stringResource(R.string.desc_shuffle)
                )

                MetallicButton(
                    onClick = onPrevious,
                    icon = Icons.Rounded.SkipPrevious,
                    minSize = 58.dp,
                    iconSize = 28.dp,
                    contentDescription = stringResource(R.string.desc_previous)
                )

                MetallicButton(
                    onClick = onPlayPause,
                    style = MetallicButtonStyle.Accent,
                    icon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    minSize = 62.dp,
                    iconSize = 30.dp,
                    contentDescription = if (isPlaying) stringResource(R.string.desc_pause) else stringResource(R.string.desc_play)
                )

                MetallicButton(
                    onClick = onNext,
                    icon = Icons.Rounded.SkipNext,
                    minSize = 58.dp,
                    iconSize = 28.dp,
                    contentDescription = stringResource(R.string.desc_next)
                )

                val isRepeatActive = repeatMode != Player.REPEAT_MODE_OFF
                val repeatIcon = if (repeatMode == Player.REPEAT_MODE_ONE) {
                    Icons.Rounded.RepeatOne
                } else {
                    Icons.Rounded.Repeat
                }
                MetallicButton(
                    onClick = onCycleRepeatMode,
                    icon = repeatIcon,
                    isActive = isRepeatActive,
                    minSize = 58.dp,
                    iconSize = 28.dp,
                    contentDescription = stringResource(R.string.desc_repeat)
                )
            }
        }
    }
}
