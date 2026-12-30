package com.nashkevich.kartoteka

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PeopleViewModel(application: Application) : AndroidViewModel(application) {
    private val database = PersonDatabase(application)
    private val _people = MutableStateFlow<List<Person>?>(null)

    /** Null until the first read from the database ends. */
    val people = _people.asStateFlow()

    init {
        viewModelScope.launch { reload() }
    }

    fun add(person: Person, onResult: (added: Boolean) -> Unit) {
        viewModelScope.launch {
            val added = withContext(Dispatchers.IO) { database.add(person) }
            reload()
            onResult(added)
        }
    }

    fun delete(person: Person, onDeleted: () -> Unit) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { database.delete(person.id) }
            reload()
            onDeleted()
        }
    }

    private suspend fun reload() {
        _people.value = withContext(Dispatchers.IO) { database.all() }
    }

    override fun onCleared() = database.close()
}
