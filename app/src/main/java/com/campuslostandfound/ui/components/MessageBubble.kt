package com.campuslostandfound.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.campuslostandfound.data.model.Message
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.systemDefault())

@Composable
fun MessageBubble(message: Message, isOwnMessage: Boolean) {
    val bubbleColor  = if (isOwnMessage) MaterialTheme.colorScheme.primary
                       else MaterialTheme.colorScheme.surfaceVariant
    val textColor    = if (isOwnMessage) MaterialTheme.colorScheme.onPrimary
                       else MaterialTheme.colorScheme.onSurfaceVariant
    val alignment    = if (isOwnMessage) Alignment.End else Alignment.Start
    val cornerStart  = if (isOwnMessage) 16.dp else 4.dp
    val cornerEnd    = if (isOwnMessage) 4.dp else 16.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = if (isOwnMessage) 48.dp else 0.dp,
                end   = if (isOwnMessage) 0.dp else 48.dp,
                top   = 2.dp, bottom = 2.dp
            )
    ) {
        Surface(
            color = bubbleColor,
            shape = RoundedCornerShape(
                topStart     = 16.dp,
                topEnd       = 16.dp,
                bottomStart  = cornerStart,
                bottomEnd    = cornerEnd
            ),
            modifier = Modifier.align(if (isOwnMessage) Alignment.CenterEnd else Alignment.CenterStart)
        ) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(
                    text  = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text  = runCatching {
                        timeFormatter.format(Instant.parse(message.createdAt))
                    }.getOrDefault(""),
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor.copy(alpha = 0.7f),
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}
