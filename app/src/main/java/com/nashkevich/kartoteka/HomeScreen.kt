package com.nashkevich.kartoteka

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(peopleCount: Int?, onOpen: (Screen) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.home_subtitle), style = MaterialTheme.typography.headlineSmall)
        if (peopleCount != null) {
            Text(
                pluralStringResource(R.plurals.people_count, peopleCount, peopleCount),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Destination.entries.forEach { destination ->
            Button(
                onClick = { onOpen(destination.screen) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp),
                shape = MaterialTheme.shapes.large,
            ) {
                Icon(destination.icon, contentDescription = null, Modifier.size(24.dp))
                Spacer(Modifier.width(12.dp))
                Text(stringResource(destination.action), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
