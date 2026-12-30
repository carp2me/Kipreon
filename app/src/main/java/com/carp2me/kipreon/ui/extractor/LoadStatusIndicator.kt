package com.carp2me.kipreon.ui.extractor

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun LoadStatusIndicator(
    status: PageLoadStatus,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.size(56.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF4A4A4A)
    ) {
        Box(contentAlignment = Alignment.Center) {
            when (status) {
                PageLoadStatus.Idle -> {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        tint = Color(0xFFBDBDBD)
                    )
                }
                PageLoadStatus.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color(0xFFEEEEEE), // Светло-серый/беловатый спиннер
                        strokeWidth = 2.5.dp
                    )
                }
                PageLoadStatus.Success -> {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color(0xFF4CAF50) // Зелёная галочка
                    )
                }
                PageLoadStatus.NetworkError -> {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = Color(0xFFF44336) // Красный крестик
                    )
                }
                PageLoadStatus.InternalError -> {
                    Icon(
                        imageVector = Icons.Default.Circle,
                        contentDescription = null,
                        tint = Color(0xFFF44336) // Красный круг
                    )
                }
                PageLoadStatus.Warning -> {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = Color(0xFFFFEB3B) // Жёлтый знак
                    )
                }
                PageLoadStatus.Blocked -> {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = Color(0xFF121212) // Чёрный крестик
                    )
                }
            }
        }
    }
}
