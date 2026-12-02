package com.linkside.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.linkside.app.data.model.TeeTime
import com.linkside.app.ui.theme.LinksideColors

/** "1:13 PM MST at the course" — hidden when the course clock matches the phone. */
@Composable
fun CourseLocalTimeNote(
    teeTime: TeeTime,
    modifier: Modifier = Modifier,
) {
    val note = teeTime.courseLocalTimeNote() ?: return
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Default.Public,
            contentDescription = null,
            tint = LinksideColors.AccentLabel,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = note,
            style = MaterialTheme.typography.labelSmall,
            color = LinksideColors.AccentLabel,
        )
    }
}
