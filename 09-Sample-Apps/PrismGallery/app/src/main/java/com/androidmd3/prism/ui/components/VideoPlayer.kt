package com.androidmd3.prism.ui.components

import android.net.Uri
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.media3.common.MediaItem as ExoMediaItem

/**
 * 视频播放。
 *
 * 选型：androidx.media3（ExoPlayer 的官方归宿）。官方已把 `MediaPlayer` / `VideoView`
 * 标为不推荐用于新的视频播放实现，media3 是同一组织维护的替代品，符合知识库
 * `AI-INSTRUCTIONS.md` 的来源层级（AndroidX 官方库优先）。
 *
 * PlayerView 与部分 media3 UI API 标注了 `@UnstableApi`，所以这里必须显式 OptIn；
 * 该注解表示「API 可能小版本变动」，不代表不能用于生产。
 */
@OptIn(UnstableApi::class)
@Composable
fun VideoPlayer(
    uri: Uri,
    playing: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val player = remember(uri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(ExoMediaItem.fromUri(uri))
            prepare()
            playWhenReady = playing
        }
    }

    // Pager 会把相邻页也保留在组合里；离开当前页就暂停，避免多路解码。
    LaunchedEffect(playing) {
        player.playWhenReady = playing
    }

    DisposableEffect(player) {
        onDispose { player.release() }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            PlayerView(ctx).apply {
                this.player = player
                useController = true
                setShowNextButton(false)
                setShowPreviousButton(false)
                setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
            }
        },
    )
}
