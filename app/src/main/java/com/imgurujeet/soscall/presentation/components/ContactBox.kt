package com.imgurujeet.soscall.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imgurujeet.soscall.data.contacts.PhoneContact

@Composable
fun ContactBox(
    contact: PhoneContact?,   // <-- nullable
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    onRemove: () -> Unit = {},
    editable: Boolean
) {

    Column(
        modifier = modifier.padding(vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = CircleShape
                )
                .size(60.dp).clickable(
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            if (editable){
                Icon(
                    imageVector = Icons.Default.Clear,
                    contentDescription = "Clear",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onRemove() }
                )
            }

            Text(
                text = contact?.name?.firstOrNull()?.uppercase() ?: "+",
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                ),
            )
        }

        Text(
            text = contact?.name?.trim().ifNullOrBlank { "Add Contact" },
            style = TextStyle(
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
            ),
            modifier = Modifier.padding(vertical = 10.dp)
        )
    }
}

// small extension helper  ifNullOrBlank
private inline fun String?.ifNullOrBlank(default: () -> String): String =
    if (this.isNullOrBlank()) default() else this

