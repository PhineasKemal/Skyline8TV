package com.example.skyline8

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay

private val Brand = Color(0xFFE4002B)
private val Background = Color(0xFF0B1020)
private val Surface = Color(0xFF151B30)
private val SurfaceSelected = Color(0xFF22294A)
private val TextPrimary = Color.White
private val TextSecondary = Color(0xFFA8B0C8)

class MainActivity : ComponentActivity() {

    private var player: ExoPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val exo = ExoPlayer.Builder(this).build().also { it.playWhenReady = true }
        player = exo

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Brand,
                    background = Background,
                    surface = Surface,
                )
            ) {
                SkylineApp(exo)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        player?.play()
    }

    override fun onStop() {
        player?.pause()
        super.onStop()
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }
}

@Composable
private fun SkylineApp(player: ExoPlayer) {
    val activity = LocalContext.current as ComponentActivity
    var selected by remember { mutableStateOf(Channels.first()) }
    var error by remember { mutableStateOf<String?>(null) }
    var buffering by remember { mutableStateOf(true) }
    val landscape =
        LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    val now by produceState(System.currentTimeMillis()) {
        while (true) {
            delay(60_000)
            value = System.currentTimeMillis()
        }
    }

    LaunchedEffect(selected) {
        error = null
        buffering = true
        player.setMediaItem(MediaItem.fromUri(selected.url))
        player.prepare()
        player.play()
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlayerError(e: PlaybackException) {
                error = "This channel isn't available right now."
            }

            override fun onPlaybackStateChanged(state: Int) {
                buffering = state == Player.STATE_BUFFERING
                if (state == Player.STATE_READY) error = null
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    // Immersive mode in landscape.
    LaunchedEffect(landscape) {
        val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
        if (landscape) {
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    if (landscape) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            PlayerArea(
                player = player,
                channel = selected,
                buffering = buffering,
                error = error,
                modifier = Modifier.fillMaxSize(),
            )
        }
    } else {
        Column(
            Modifier
                .fillMaxSize()
                .background(Background)
        ) {
            Header()
            PlayerArea(
                player = player,
                channel = selected,
                buffering = buffering,
                error = error,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
            )
            NowPlaying(selected, now)
            Text(
                "CHANNELS",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp,
                modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 6.dp),
            )
            LazyColumn(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 12.dp, vertical = 4.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(Channels, key = { it.number }) { channel ->
                    ChannelRow(
                        channel = channel,
                        now = now,
                        isSelected = channel.number == selected.number,
                        onClick = { selected = channel },
                    )
                }
            }
        }
    }
}

@Composable
private fun Header() {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(Brand)
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text("8", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 20.sp)
        }
        Spacer(Modifier.width(10.dp))
        Text(
            "Skyline",
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
        )
    }
}

@Composable
private fun PlayerArea(
    player: ExoPlayer,
    channel: Channel,
    buffering: Boolean,
    error: String?,
    modifier: Modifier = Modifier,
) {
    Box(modifier.background(Color.Black)) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                PlayerView(ctx).apply {
                    this.player = player
                    useController = true
                    keepScreenOn = true
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                }
            },
        )

        // LIVE badge
        Row(
            Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Brand)
                .padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            )
            Spacer(Modifier.width(5.dp))
            Text("LIVE  ${channel.name}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }

        if (buffering && error == null) {
            CircularProgressIndicator(
                color = Brand,
                modifier = Modifier.align(Alignment.Center),
            )
        }

        if (error != null) {
            Column(
                Modifier
                    .align(Alignment.Center)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(error, color = Color.White, fontSize = 14.sp)
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { player.prepare(); player.play() },
                    colors = ButtonDefaults.buttonColors(containerColor = Brand),
                ) { Text("Retry") }
            }
        }
    }
}

@Composable
private fun NowPlaying(channel: Channel, now: Long) {
    val (current, next) = channel.nowAndNext(now)
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text("NOW PLAYING", color = Brand, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        Text(current, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Up next: $next", color = TextSecondary, fontSize = 13.sp)
    }
}

@Composable
private fun ChannelRow(
    channel: Channel,
    now: Long,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val (current, _) = channel.nowAndNext(now)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) SurfaceSelected else Surface)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (isSelected) Brand else Background),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                channel.number.toString(),
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(channel.name, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Text(
                current,
                color = TextSecondary,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (isSelected) {
            Text("● LIVE", color = Brand, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}
