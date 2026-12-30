package com.nashkevich.kartoteka

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Shows all people. With [onDelete] every row also gets a delete button that asks for confirmation. */
@Composable
fun PeopleScreen(people: List<Person>?, onDelete: ((Person) -> Unit)?, modifier: Modifier = Modifier) {
    var pendingId by rememberSaveable { mutableStateOf<Long?>(null) }

    when {
        people == null -> Unit
        people.isEmpty() -> EmptyList(modifier)
        else -> LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(people, key = { it.id }) { person ->
                PersonCard(person, onDelete = if (onDelete != null) ({ pendingId = person.id }) else null)
            }
        }
    }

    val pending = people?.find { it.id == pendingId }
    if (pending != null && onDelete != null) {
        AlertDialog(
            onDismissRequest = { pendingId = null },
            title = { Text(stringResource(R.string.delete_question)) },
            text = { Text(stringResource(R.string.delete_message, pending.fullName)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingId = null
                        onDelete(pending)
                    },
                ) { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { pendingId = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun PersonCard(person: Person, onDelete: (() -> Unit)?) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(person.fullName, style = MaterialTheme.typography.titleMedium)
                Detail(R.string.birth_date, person.birthDate.format(DATE_FORMAT))
                Detail(R.string.phone, person.phone)
                Detail(R.string.email, person.email)
                Detail(R.string.address, person.address)
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        stringResource(R.string.delete_person, person.fullName),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Composable
private fun Detail(label: Int, value: String) {
    Text(
        "${stringResource(label)}: $value",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun EmptyList(modifier: Modifier) {
    Column(
        modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.empty_title), style = MaterialTheme.typography.titleLarge)
        Text(stringResource(R.string.empty_message), textAlign = TextAlign.Center)
    }
}
