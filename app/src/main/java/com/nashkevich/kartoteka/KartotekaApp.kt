package com.nashkevich.kartoteka

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

enum class Screen(@param:StringRes val title: Int) {
    HOME(R.string.app_name),
    ADD(R.string.action_add),
    LIST(R.string.title_list),
    DELETE(R.string.action_delete),
}

enum class Destination(
    val screen: Screen,
    @param:StringRes val action: Int,
    @param:StringRes val tab: Int,
    val icon: ImageVector,
) {
    ADD(Screen.ADD, R.string.action_add, R.string.tab_add, Icons.Default.Add),
    LIST(Screen.LIST, R.string.action_list, R.string.tab_list, Icons.AutoMirrored.Filled.List),
    DELETE(Screen.DELETE, R.string.action_delete, R.string.tab_delete, Icons.Default.Delete),
}

private val FormSaver = listSaver<PersonForm, String>(
    save = { form -> Field.entries.map { form[it] } },
    restore = { saved -> Field.entries.zip(saved).fold(PersonForm()) { form, (field, value) -> form.with(field, value) } },
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KartotekaApp(viewModel: PeopleViewModel = viewModel()) {
    val people by viewModel.people.collectAsStateWithLifecycle()
    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
    var form by rememberSaveable(stateSaver = FormSaver) { mutableStateOf(PersonForm()) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current

    fun show(message: String) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(message)
        }
    }

    BackHandler(enabled = screen != Screen.HOME) { screen = Screen.HOME }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(screen.title)) },
                navigationIcon = {
                    if (screen != Screen.HOME) {
                        IconButton(onClick = { screen = Screen.HOME }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                        }
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar {
                Destination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = screen == destination.screen,
                        onClick = { screen = destination.screen },
                        icon = { Icon(destination.icon, contentDescription = null) },
                        label = { Text(stringResource(destination.tab)) },
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        val modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .consumeWindowInsets(padding)
            .imePadding()
        when (screen) {
            Screen.HOME -> HomeScreen(people?.size, onOpen = { screen = it }, modifier)

            Screen.ADD -> AddScreen(
                form = form,
                onChange = { form = it },
                onSave = { person, onFinished ->
                    viewModel.add(person) { added ->
                        onFinished()
                        if (added) {
                            form = PersonForm()
                            screen = Screen.LIST
                            show(resources.getString(R.string.person_added, person.fullName))
                        } else {
                            show(resources.getString(R.string.person_duplicate))
                        }
                    }
                },
                modifier = modifier,
            )

            Screen.LIST -> PeopleScreen(people, onDelete = null, modifier)

            Screen.DELETE -> PeopleScreen(
                people = people,
                onDelete = { person ->
                    viewModel.delete(person) { show(resources.getString(R.string.person_deleted, person.fullName)) }
                },
                modifier = modifier,
            )
        }
    }
}
