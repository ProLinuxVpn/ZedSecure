package com.prolinux.vpn.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * In-app replacement for plain Android toasts: user-facing messages are
 * published here and rendered by [AppMessageHost] as a Liquid Glass style
 * banner that matches the app theme instead of the system toast box.
 * Safe to call from any thread and before the UI is composed; the latest
 * message is kept until the host shows and dismisses it.
 */
object AppMessages {
    data class Message(val id: Long, val text: String)

    private val _current = MutableStateFlow<Message?>(null)
    val current: StateFlow<Message?> = _current.asStateFlow()

    private var nextId = 0L

    fun show(text: String) {
        if (text.isBlank()) return
        synchronized(this) {
            nextId += 1
            _current.value = Message(nextId, text)
        }
    }

    fun dismiss(id: Long) {
        synchronized(this) {
            if (_current.value?.id == id) _current.value = null
        }
    }
}

@Composable
fun AppMessageHost(modifier: Modifier = Modifier) {
    val message by AppMessages.current.collectAsState()

    LaunchedEffect(message?.id) {
        val shown = message ?: return@LaunchedEffect
        delay(3400)
        AppMessages.dismiss(shown.id)
    }

    Box(modifier.fillMaxSize().navigationBarsPadding(), contentAlignment = Alignment.BottomCenter) {
        AnimatedVisibility(
            visible = message != null,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
        ) {
            val shown = message
            if (shown != null) {
                val shape = RoundedCornerShape(22.dp)
                Row(
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 96.dp)
                        .fillMaxWidth()
                        .shadow(18.dp, shape)
                        .clip(shape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xF2141E33), Color(0xF21B2A45)),
                            ),
                        )
                        .border(1.dp, Color(0xFF35D6F5).copy(alpha = 0.45f), shape)
                        .clickable { AppMessages.dismiss(shown.id) }
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF35D6F5)),
                    )
                    Text(
                        text = shown.text,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(start = 12.dp),
                    )
                }
            }
        }
    }
}
