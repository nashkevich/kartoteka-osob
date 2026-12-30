package com.nashkevich.kartoteka

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun AddScreen(
    form: PersonForm,
    onChange: (PersonForm) -> Unit,
    onSave: (person: Person, onFinished: () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showErrors by rememberSaveable { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var pickingDate by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val errors = if (showErrors) validate(form) else emptyMap()

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Field.entries.forEach { field ->
            val isDate = field == Field.BIRTH_DATE
            OutlinedTextField(
                value = form[field],
                onValueChange = { onChange(form.with(field, it)) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(field.label)) },
                placeholder = if (isDate) ({ Text(stringResource(R.string.birth_date_hint)) }) else null,
                trailingIcon = if (isDate) {
                    {
                        IconButton(onClick = { pickingDate = true }) {
                            Icon(Icons.Default.DateRange, stringResource(R.string.pick_date))
                        }
                    }
                } else {
                    null
                },
                isError = field in errors,
                supportingText = errors[field]?.let { { Text(stringResource(it.message)) } },
                singleLine = true,
                keyboardOptions = field.keyboard,
            )
        }
        Button(
            onClick = {
                showErrors = true
                if (validate(form).isEmpty()) {
                    saving = true
                    focusManager.clearFocus()
                    onSave(toPerson(form)) { saving = false }
                }
            },
            enabled = !saving,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp),
        ) {
            Text(stringResource(R.string.save))
        }
    }

    if (pickingDate) {
        BirthDateDialog(
            initial = parseDate(form[Field.BIRTH_DATE]),
            onPick = { onChange(form.with(Field.BIRTH_DATE, it.format(DATE_FORMAT))) },
            onClose = { pickingDate = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BirthDateDialog(initial: LocalDate?, onPick: (LocalDate) -> Unit, onClose: () -> Unit) {
    val today = LocalDate.now()
    val years = MIN_BIRTH_DATE.year..today.year
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initial
            ?.takeIf { it in MIN_BIRTH_DATE..today }
            ?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli(),
        yearRange = years,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis.toUtcDate() <= today
        },
    )
    DatePickerDialog(
        onDismissRequest = onClose,
        confirmButton = {
            TextButton(
                enabled = state.selectedDateMillis != null,
                onClick = {
                    state.selectedDateMillis?.let { onPick(it.toUtcDate()) }
                    onClose()
                },
            ) { Text(stringResource(R.string.ok)) }
        },
        dismissButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.cancel)) } },
    ) {
        DatePicker(state, Modifier.verticalScroll(rememberScrollState()))
    }
}

private fun Long.toUtcDate(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

@get:StringRes
private val Field.label: Int
    get() = when (this) {
        Field.FIRST_NAME -> R.string.first_name
        Field.LAST_NAME -> R.string.last_name
        Field.BIRTH_DATE -> R.string.birth_date
        Field.PHONE -> R.string.phone
        Field.EMAIL -> R.string.email
        Field.ADDRESS -> R.string.address
    }

private val Field.keyboard: KeyboardOptions
    get() = when (this) {
        Field.FIRST_NAME, Field.LAST_NAME ->
            KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next)
        Field.BIRTH_DATE -> KeyboardOptions(imeAction = ImeAction.Next)
        Field.PHONE -> KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next)
        Field.EMAIL -> KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
        Field.ADDRESS -> KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done)
    }

@get:StringRes
private val FieldError.message: Int
    get() = when (this) {
        FieldError.REQUIRED -> R.string.error_required
        FieldError.TOO_LONG -> R.string.error_too_long
        FieldError.NAME -> R.string.error_name
        FieldError.DATE_FORMAT -> R.string.error_date_format
        FieldError.DATE_FUTURE -> R.string.error_date_future
        FieldError.DATE_TOO_OLD -> R.string.error_date_too_old
        FieldError.PHONE -> R.string.error_phone
        FieldError.EMAIL -> R.string.error_email
    }
