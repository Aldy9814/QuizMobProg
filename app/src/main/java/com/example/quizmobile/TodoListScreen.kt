package com.example.quizmobile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Alignment
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoListScreen(todoViewModel: TodoViewModel = viewModel()) {

    val todoList by todoViewModel.todoList.collectAsState()
    var textInput by remember { mutableStateOf("") }

    var showEditDialog by remember { mutableStateOf(false) }
    var selectedTodo by remember { mutableStateOf<TodoItemWithId?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Kegiatan Budi") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    label = { Text("Kegiatan baru...") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = {
                    if (textInput.isNotBlank()) {
                        todoViewModel.addTodo(textInput)
                        textInput = ""
                    }
                }) {
                    Text("Add")
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(todoList, key = { it.id }) { todoItemWithId ->

                    TodoItemCard(
                        todo = todoItemWithId,
                        onCheckedChange = { id, isDone ->
                            todoViewModel.updateTodoStatus(id, isDone)
                        },
                        onDeleteClick = { id ->
                            todoViewModel.deleteTodo(id)
                        },
                        onItemClick = { todo ->
                            selectedTodo = todo
                            showEditDialog = true
                        }
                    )
                }
            }
        }

        if (showEditDialog && selectedTodo != null) {
            EditTodoDialog(
                todo = selectedTodo!!,
                onDismiss = {
                    showEditDialog = false
                    selectedTodo = null
                },
                onSave = { id, newName ->
                    todoViewModel.updateTodoName(id, newName)
                    showEditDialog = false
                    selectedTodo = null
                }
            )
        }
    }
}

@Composable
fun EditTodoDialog(
    todo: TodoItemWithId,
    onDismiss: () -> Unit,
    onSave: (id: String, newName: String) -> Unit
) {
    var newName by remember(todo) { mutableStateOf(todo.item.name) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Kegiatan") },
        text = {
            OutlinedTextField(
                value = newName,
                onValueChange = { newName = it },
                label = { Text("Nama Kegiatan") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    if (newName.isNotBlank()) {
                        onSave(todo.id, newName)
                    }
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}