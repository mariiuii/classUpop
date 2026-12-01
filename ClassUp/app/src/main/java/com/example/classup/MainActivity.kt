package com.example.classup

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val PinkBackground = Color(0xFFFFF5F8)
private val PinkPrimary = Color(0xFFCE7296)
private val PinkLight = Color(0xFFF9DFE9)
private val PurpleLight = Color(0xFFECE5F7)
private val TextDark = Color(0xFF37313A)
private val WhiteCard = Color(0xFFFFFFFF)

data class ClassNote(
    val id: String,
    val subject: String,
    val course: String,
    val date: String,
    val title: String,
    val description: String,
    val homework: String
)

private fun saveNotes(context: Context, notes: List<ClassNote>) {
    val array = JSONArray()
    notes.forEach { note ->
        array.put(JSONObject().apply {
            put("id", note.id)
            put("subject", note.subject)
            put("course", note.course)
            put("date", note.date)
            put("title", note.title)
            put("description", note.description)
            put("homework", note.homework)
        })
    }
    context.getSharedPreferences("classup_data", Context.MODE_PRIVATE)
        .edit().putString("notes", array.toString()).apply()
}

private fun loadNotes(context: Context): List<ClassNote> {
    val saved = context.getSharedPreferences("classup_data", Context.MODE_PRIVATE)
        .getString("notes", "[]") ?: "[]"
    return try {
        val array = JSONArray(saved)
        List(array.length()) { index ->
            val obj = array.getJSONObject(index)
            ClassNote(
                id = obj.optString("id"),
                subject = obj.optString("subject"),
                course = obj.optString("course"),
                date = obj.optString("date"),
                title = obj.optString("title"),
                description = obj.optString("description"),
                homework = obj.optString("homework")
            )
        }
    } catch (_: Exception) {
        emptyList()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ClassUpApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassUpApp() {
    val context = LocalContext.current
    var notes by remember { mutableStateOf(loadNotes(context)) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchText by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    LaunchedEffect(notes) { saveNotes(context, notes) }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = PinkPrimary,
            background = PinkBackground,
            surface = WhiteCard
        )
    ) {
        Scaffold(
            containerColor = PinkBackground,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("ClassUp", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = PinkPrimary)
                            Text("Tu aprendizaje continúa aquí", fontSize = 12.sp, color = TextDark)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = PinkBackground)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = WhiteCard) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Text("⌂", fontSize = 23.sp) },
                        label = { Text("Inicio") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Text("▤", fontSize = 23.sp) },
                        label = { Text("Materias") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Text("+", fontSize = 23.sp) },
                        label = { Text("Publicar") }
                    )
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        Spacer(Modifier.height(15.dp))
                        WelcomeCard()
                        Spacer(Modifier.height(20.dp))
                        Text("¿Qué te perdiste?", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = TextDark)
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = searchText,
                            onValueChange = { searchText = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Buscar asignatura, curso o tema...") },
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true
                        )
                        Spacer(Modifier.height(15.dp))
                        Text("Últimas publicaciones", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextDark)
                        Spacer(Modifier.height(10.dp))
                        NotesList(
                            notes.filter {
                                it.subject.contains(searchText, true) ||
                                it.title.contains(searchText, true) ||
                                it.course.contains(searchText, true)
                            }
                        )
                    }
                    1 -> {
                        Spacer(Modifier.height(20.dp))
                        Text("Todas las materias", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = TextDark)
                        Spacer(Modifier.height(15.dp))
                        NotesList(notes)
                    }
                    else -> {
                        Spacer(Modifier.height(25.dp))
                        Text("Compartir materia", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextDark)
                        Spacer(Modifier.height(8.dp))
                        Text("Ayuda a tus compañeros a mantenerse al día.", color = Color.Gray)
                        Spacer(Modifier.height(20.dp))
                        Button(
                            onClick = { showAddDialog = true },
                            modifier = Modifier.fillMaxWidth().height(55.dp),
                            shape = RoundedCornerShape(15.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)
                        ) {
                            Text("+ Publicar nueva clase", fontSize = 16.sp)
                        }
                        Spacer(Modifier.height(20.dp))
                        Text("Publicaciones realizadas: ${notes.size}", fontWeight = FontWeight.Medium, color = TextDark)
                        Spacer(Modifier.height(12.dp))
                        NotesList(notes)
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddNoteDialog(
            onDismiss = { showAddDialog = false },
            onSave = { newNote ->
                notes = listOf(newNote) + notes
                showAddDialog = false
                selectedTab = 1
            }
        )
    }
}

@Composable
private fun WelcomeCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = PinkLight)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text("¡Hola! 👋", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(Modifier.height(8.dp))
            Text(
                "¿Faltaste a clases? No te preocupes. Encuentra aquí los contenidos que necesitas para continuar aprendiendo.",
                fontSize = 14.sp,
                color = TextDark,
                lineHeight = 21.sp
            )
            Spacer(Modifier.height(12.dp))
            Text("Tu materia, siempre a tu alcance. ✨", color = PinkPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun NotesList(notes: List<ClassNote>) {
    if (notes.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(30.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Todavía no hay materias publicadas. 📚\n¡Pronto encontrarás nuevos contenidos!",
                color = Color.Gray,
                lineHeight = 24.sp
            )
        }
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            items(notes, key = { it.id }) { note -> NoteCard(note) }
        }
    }
}

@Composable
private fun NoteCard(note: ClassNote) {
    var expanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = WhiteCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(Modifier.padding(17.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = PurpleLight, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        note.subject,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        color = TextDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Text(note.date, color = Color.Gray, fontSize = 12.sp)
            }
            Spacer(Modifier.height(12.dp))
            Text(note.title, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(Modifier.height(5.dp))
            Text("Curso: ${note.course}", color = PinkPrimary, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            Text(
                note.description,
                fontSize = 14.sp,
                color = TextDark,
                lineHeight = 21.sp,
                maxLines = if (expanded) Int.MAX_VALUE else 3
            )
            if (note.homework.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text("📝 Tarea: ${note.homework}", fontSize = 14.sp, color = TextDark)
            }
            Spacer(Modifier.height(5.dp))
            TextButton(onClick = { expanded = !expanded }) {
                Text(if (expanded) "Ver menos" else "Ver contenido completo", color = PinkPrimary)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddNoteDialog(
    onDismiss: () -> Unit,
    onSave: (ClassNote) -> Unit
) {
    var subject by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var homework by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva publicación 📚", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(subject, { subject = it }, label = { Text("Asignatura") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(course, { course = it }, label = { Text("Curso (ej. 2° Medio)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(date, { date = it }, label = { Text("Fecha (ej. 01/12/2026)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(title, { title = it }, label = { Text("Título de la clase") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(description, { description = it }, label = { Text("Materia y contenidos") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(homework, { homework = it }, label = { Text("Tarea o actividad (opcional)") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                if (error) {
                    Spacer(Modifier.height(6.dp))
                    Text("Completa todos los campos obligatorios.", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (subject.isNotBlank() && course.isNotBlank() && date.isNotBlank() &&
                        title.isNotBlank() && description.isNotBlank()
                    ) {
                        onSave(
                            ClassNote(
                                id = UUID.randomUUID().toString(),
                                subject = subject.trim(),
                                course = course.trim(),
                                date = date.trim(),
                                title = title.trim(),
                                description = description.trim(),
                                homework = homework.trim()
                            )
                        )
                    } else {
                        error = true
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)
            ) { Text("Publicar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
        containerColor = WhiteCard
    )
}
