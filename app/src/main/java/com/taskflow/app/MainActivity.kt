package com.taskflow.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

private val Purple = Color(0xFF7654D6)
private val PalePurple = Color(0xFFF1EDFF)
private val Ink = Color(0xFF24213A)
private val Muted = Color(0xFF85819A)
private val Green = Color(0xFF269B72)
private val Red = Color(0xFFE45B70)

data class Task(
    val id: Long, val title: String, val description: String,
    val category: String, val priority: String, val dueDate: String,
    val done: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TaskFlowApp() }
    }
}

@Composable
fun TaskFlowApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("taskflow_data", 0) }
    var tasks by remember {
        mutableStateOf(loadTasks(prefs.getString("tasks", "[]") ?: "[]"))
    }
    fun save(list: List<Task>) {
        tasks = list
        prefs.edit().putString("tasks", JSONArray().apply {
            list.forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id); put("title", t.title); put("description", t.description)
                    put("category", t.category); put("priority", t.priority)
                    put("dueDate", t.dueDate); put("done", t.done)
                })
            }
        }.toString()).apply()
    }

    var tab by remember { mutableStateOf("Home") }
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Task?>(null) }
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    val completed = tasks.count { it.done }
    val pending = tasks.size - completed
    val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())

    MaterialTheme(
        colorScheme = lightColorScheme(primary = Purple, secondary = Purple, background = Color(0xFFFAF9FE), surface = Color.White)
    ) {
        Scaffold(
            containerColor = Color(0xFFFAF9FE),
            floatingActionButton = {
                FloatingActionButton(onClick = { editing = null; showEditor = true }, containerColor = Purple, contentColor = Color.White) {
                    Icon(Icons.Default.Add, contentDescription = "Add task")
                }
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf("Home", "Tasks", "Stats", "Settings").forEach { item ->
                        NavigationBarItem(
                            selected = tab == item, onClick = { tab = item },
                            icon = { Icon(when(item) { "Home" -> Icons.Default.Home; "Tasks" -> Icons.Default.CheckCircle; "Stats" -> Icons.Default.BarChart; else -> Icons.Default.Settings }, null) },
                            label = { Text(item) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Purple, indicatorColor = PalePurple, selectedTextColor = Purple)
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)) {
                when (tab) {
                    "Home" -> {
                        Spacer(Modifier.height(18.dp))
                        Text("Hello there 👋", color = Muted, fontSize = 14.sp)
                        Text("Stay on top of your day", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SummaryCard("Total tasks", tasks.size.toString(), Purple, Modifier.weight(1f))
                            SummaryCard("Completed", completed.toString(), Green, Modifier.weight(1f))
                            SummaryCard("Pending", pending.toString(), Red, Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(20.dp))
                        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = PalePurple), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(18.dp)) {
                                Text("Your daily progress", color = Ink, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(10.dp))
                                LinearProgressIndicator(progress = { if (tasks.isEmpty()) 0f else completed.toFloat()/tasks.size }, modifier = Modifier.fillMaxWidth().height(9.dp), color = Purple, trackColor = Color.White)
                                Spacer(Modifier.height(7.dp))
                                Text(if (tasks.isEmpty()) "Add your first task to get started." else "$completed of ${tasks.size} tasks completed", color = Muted, fontSize = 12.sp)
                            }
                        }
                        Spacer(Modifier.height(22.dp))
                        SectionTitle("Today's focus")
                        val todayTasks = tasks.filter { it.dueDate.isBlank() || it.dueDate == today }
                        if (todayTasks.isEmpty()) EmptyState("No tasks for today", "Tap + to add a task and plan your day.")
                        else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(todayTasks.take(8), key = { it.id }) { task ->
                                TaskRow(task, onToggle = { save(tasks.map { if (it.id == task.id) it.copy(done = !it.done) else it }) },
                                    onEdit = { editing = task; showEditor = true }, onDelete = { save(tasks.filterNot { it.id == task.id }) })
                            }
                        }
                    }
                    "Tasks" -> {
                        Spacer(Modifier.height(20.dp))
                        Text("My Tasks", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Search tasks") }, leadingIcon = { Icon(Icons.Default.Search, null) }, shape = RoundedCornerShape(14.dp), singleLine = true)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("All", "Pending", "Completed").forEach { f ->
                                FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(f) })
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        val shown = tasks.filter {
                            (filter == "All" || (filter == "Pending" && !it.done) || (filter == "Completed" && it.done)) &&
                            (it.title.contains(query, true) || it.category.contains(query, true))
                        }
                        if (shown.isEmpty()) EmptyState("Nothing here yet", "Your tasks will appear here.")
                        else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(shown, key = { it.id }) { task ->
                                TaskRow(task, onToggle = { save(tasks.map { if (it.id == task.id) it.copy(done = !it.done) else it }) },
                                    onEdit = { editing = task; showEditor = true }, onDelete = { save(tasks.filterNot { it.id == task.id }) })
                            }
                        }
                    }
                    "Stats" -> {
                        Spacer(Modifier.height(24.dp))
                        Text("Your productivity", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Spacer(Modifier.height(18.dp))
                        SummaryCard("Completion rate", if (tasks.isEmpty()) "0%" else "${completed * 100 / tasks.size}%", Purple, Modifier.fillMaxWidth())
                        Spacer(Modifier.height(12.dp))
                        SummaryCard("Tasks completed", completed.toString(), Green, Modifier.fillMaxWidth())
                        Spacer(Modifier.height(12.dp))
                        SummaryCard("Tasks remaining", pending.toString(), Red, Modifier.fillMaxWidth())
                        Spacer(Modifier.height(20.dp))
                        Text("Keep going — every completed task is progress.", color = Muted)
                    }
                    else -> {
                        Spacer(Modifier.height(24.dp))
                        Text("Settings", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Spacer(Modifier.height(14.dp))
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                            Column(Modifier.padding(18.dp)) {
                                Text("TaskFlow", fontWeight = FontWeight.Bold, color = Ink, fontSize = 18.sp)
                                Text("Version 1.0 • Works offline", color = Muted)
                                Spacer(Modifier.height(14.dp))
                                Text("Your tasks are stored locally on this device.", color = Ink)
                                Spacer(Modifier.height(18.dp))
                                TextButton(onClick = { save(emptyList()) }) { Text("Clear all tasks", color = Red) }
                            }
                        }
                    }
                }
            }
        }
        if (showEditor) {
            TaskEditorDialog(editing, onDismiss = { showEditor = false }, onSave = { newTask ->
                val updated = if (editing == null) tasks + newTask else tasks.map { if (it.id == editing!!.id) newTask else it }
                save(updated); showEditor = false
            })
        }
    }
}

@Composable
fun SummaryCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(14.dp)) {
            Text(value, color = color, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Muted, fontSize = 11.sp)
        }
    }
}
@Composable fun SectionTitle(s: String) { Text(s, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
@Composable fun EmptyState(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 45.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.EventNote, null, tint = Purple, modifier = Modifier.size(42.dp))
        Spacer(Modifier.height(10.dp)); Text(title, color = Ink, fontWeight = FontWeight.SemiBold)
        Text(subtitle, color = Muted, fontSize = 12.sp)
    }
}
@Composable
fun TaskRow(task: Task, onToggle: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(task.done, { onToggle() }, colors = CheckboxDefaults.colors(checkedColor = Purple))
            Column(Modifier.weight(1f).clickable { onEdit() }) {
                Text(task.title, color = if (task.done) Muted else Ink, fontWeight = FontWeight.SemiBold,
                    textDecoration = if (task.done) androidx.compose.ui.text.style.TextDecoration.LineThrough else null)
                Text("${task.category} • ${task.priority}${if (task.dueDate.isNotBlank()) " • ${task.dueDate}" else ""}", color = Muted, fontSize = 11.sp)
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Edit", tint = Purple) }
            IconButton(onClick = onDelete) { Icon(Icons.Default.DeleteOutline, "Delete", tint = Red) }
        }
    }
}
@Composable
fun TaskEditorDialog(existing: Task?, onDismiss: () -> Unit, onSave: (Task) -> Unit) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "Personal") }
    var priority by remember { mutableStateOf(existing?.priority ?: "Medium") }
    var dueDate by remember { mutableStateOf(existing?.dueDate ?: "") }
    var error by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Create a task" else "Edit task", color = Ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it; error = false }, label = { Text("Task title *") }, singleLine = true)
                OutlinedTextField(description, { description = it }, label = { Text("Description (optional)") })
                OutlinedTextField(dueDate, { dueDate = it }, label = { Text("Due date (YYYY-MM-DD)") }, singleLine = true)
                Text("Category", color = Ink, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("Personal", "Work", "Study").forEach { c -> FilterChip(category == c, { category = c }, label = { Text(c, fontSize = 11.sp) }) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("Shopping", "Health", "Other").forEach { c -> FilterChip(category == c, { category = c }, label = { Text(c, fontSize = 11.sp) }) }
                }
                Text("Priority", color = Ink, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("Low", "Medium", "High", "Urgent").forEach { p -> FilterChip(priority == p, { priority = p }, label = { Text(p, fontSize = 11.sp) }) }
                }
                if (error) Text("Please enter a task title.", color = Red, fontSize = 12.sp)
            }
        },
        confirmButton = { TextButton(onClick = {
            if (title.isBlank()) error = true else onSave(Task(existing?.id ?: System.currentTimeMillis(), title.trim(), description.trim(), category, priority, dueDate.trim(), existing?.done ?: false))
        }) { Text("Save", color = Purple) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) } },
        containerColor = Color.White
    )
}
fun loadTasks(raw: String): List<Task> = try {
    val arr = JSONArray(raw)
    (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        Task(o.getLong("id"), o.getString("title"), o.optString("description"), o.optString("category", "Personal"),
            o.optString("priority", "Medium"), o.optString("dueDate"), o.optBoolean("done"))
    }
} catch (_: Exception) { emptyList() }
