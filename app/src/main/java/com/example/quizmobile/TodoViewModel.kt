
package com.example.quizmobile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.ktx.toObject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TodoItemWithId(
    val id: String,
    val item: TodoItem
)

class TodoViewModel : ViewModel() {

    private val db = Firebase.firestore
    private val todoCollection = db.collection("todos")

    private val _todoList = MutableStateFlow<List<TodoItemWithId>>(emptyList())
    val todoList: StateFlow<List<TodoItemWithId>> = _todoList.asStateFlow()

    init {
        fetchTodosRealtime()
    }

    private fun fetchTodosRealtime() {
        todoCollection
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val todos = snapshot.documents.mapNotNull { doc ->
                        val todoItem = doc.toObject<TodoItem>()
                        if (todoItem != null) {
                            TodoItemWithId(id = doc.id, item = todoItem)
                        } else {
                            null
                        }
                    }
                    _todoList.value = todos
                }
            }
    }

    fun addTodo(name: String) {
        val newItem = TodoItem(
            name = name,
            timestamp = System.currentTimeMillis(),
            done = false
        )
        viewModelScope.launch {
            todoCollection.add(newItem)
        }
    }

    fun updateTodoStatus(id: String, isDone: Boolean) {
        viewModelScope.launch {
            todoCollection.document(id)
                .update("done", isDone)
        }
    }
    fun deleteTodo(id: String) {
        viewModelScope.launch {
            todoCollection.document(id)
                .delete()
        }
    }

    fun updateTodoName(id: String, newName: String) {
        viewModelScope.launch {
            todoCollection.document(id)
                .update("name", newName)
                .addOnFailureListener {
                }
        }
    }

}