package com.pinkplanner.app

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

private val PinkBg = Color(0xFFFFF5F8)
private val DeepPink = Color(0xFFD8759D)
private val PalePink = Color(0xFFFFE4ED)
private val Ink = Color(0xFF70485A)
private val White = Color.White

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PinkPlannerApp(this) }
    }
}

data class Book(val title: String, val author: String, val total: Int, val read: Int)
data class Note(val title: String, val body: String)

@Composable
fun PinkPlannerApp(context: Context) {
    val prefs = remember { context.getSharedPreferences("pink_planner", Context.MODE_PRIVATE) }
    var tab by remember { mutableStateOf("الرئيسية") }
    var books by remember { mutableStateOf(loadBooks(prefs)) }
    var quranGoal by remember { mutableIntStateOf(prefs.getInt("qgoal", 5)) }
    var quranDone by remember { mutableIntStateOf(prefs.getInt("qdone", 0)) }
    val water by remember { mutableIntStateOf(prefs.getInt("water", 0)) }
    var habits by remember {
        mutableStateOf(
            listOf("الصلاة في وقتها", "قراءة وردي", "شرب الماء", "القراءة", "ترتيب الغرفة")
        )
    }
    var checked by remember { mutableStateOf(setOf<String>()) }
    var notes by remember { mutableStateOf(loadNotes(prefs)) }

    MaterialTheme(
        colorScheme = lightColorScheme(primary = DeepPink, background = PinkBg, surface = White)
    ) {
        Scaffold(
            containerColor = PinkBg,
            bottomBar = {
                NavigationBar(containerColor = White, tonalElevation = 8.dp) {
                    val destinations = listOf(
                        "الرئيسية" to Icons.Default.Home,
                        "مكتبتي" to Icons.Default.MenuBook,
                        "وردي" to Icons.Default.AutoStories,
                        "عاداتي" to Icons.Default.Favorite,
                        "يومياتي" to Icons.Default.EditNote
                    )
                    destinations.forEach { (name, icon) ->
                        NavigationBarItem(
                            selected = tab == name,
                            onClick = { tab = name },
                            icon = { Icon(icon, null) },
                            label = { Text(name, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = DeepPink,
                                selectedTextColor = DeepPink,
                                indicatorColor = PalePink,
                                unselectedIconColor = Color(0xFFB99AA8)
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                when (tab) {
                    "الرئيسية" -> HomeScreen(
                        done = checked.size,
                        total = habits.size,
                        bookCount = books.size,
                        qDone = quranDone,
                        qGoal = quranGoal,
                        water = water,
                        onNavigate = { tab = it }
                    )
                    "مكتبتي" -> LibraryScreen(
                        books = books,
                        onAdd = { title, author, total ->
                            books = books + Book(title, author, total, 0)
                            saveBooks(prefs, books)
                        },
                        onProgress = { index, value ->
                            books = books.toMutableList().also {
                                it[index] = it[index].copy(read = value.coerceIn(0, it[index].total))
                            }
                            saveBooks(prefs, books)
                        },
                        onDelete = { index ->
                            books = books.toMutableList().also { it.removeAt(index) }
                            saveBooks(prefs, books)
                        }
                    )
                    "وردي" -> QuranScreen(
                        goal = quranGoal,
                        done = quranDone,
                        onGoal = { quranGoal = it; prefs.edit().putInt("qgoal", it).apply() },
                        onDone = { quranDone = it; prefs.edit().putInt("qdone", it).apply() }
                    )
                    "عاداتي" -> HabitsScreen(
                        habits = habits,
                        checked = checked,
                        onToggle = { item ->
                            checked = if (item in checked) checked - item else checked + item
                        },
                        onAdd = { habits = habits + it }
                    )
                    else -> DiaryScreen(
                        notes = notes,
                        onAdd = { title, body ->
                            notes = notes + Note(title, body)
                            saveNotes(prefs, notes)
                        },
                        onDelete = { index ->
                            notes = notes.toMutableList().also { it.removeAt(index) }
                            saveNotes(prefs, notes)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun Header(title: String, subtitle: String = "خطوات صغيرة، أيام جميلة ♡") {
    Column(Modifier.fillMaxWidth().background(PinkBg).padding(horizontal = 20.dp, vertical = 18.dp)) {
        Text(title, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text(subtitle, fontSize = 13.sp, color = DeepPink)
    }
}

@Composable
fun CuteCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) { Column(Modifier.padding(16.dp), content = content) }
}

@Composable
fun HomeScreen(
    done: Int,
    total: Int,
    bookCount: Int,
    qDone: Int,
    qGoal: Int,
    water: Int,
    onNavigate: (String) -> Unit
) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        item {
            Text("بلانري الوردي 🌷", fontSize = 14.sp, color = DeepPink, fontWeight = FontWeight.SemiBold)
            Text("أهلاً بكِ يا جميلة!", fontSize = 27.sp, color = Ink, fontWeight = FontWeight.Bold)
            Text("خلي يومك مليان إنجازات لطيفة.", color = Ink.copy(alpha = .7f))
        }
        item {
            CuteCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("إنجازات اليوم", color = Ink, fontWeight = FontWeight.Bold)
                    Text("${if (total == 0) 0 else done * 100 / total}%", color = DeepPink, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { if (total == 0) 0f else done.toFloat() / total },
                    modifier = Modifier.fillMaxWidth().height(9.dp),
                    color = DeepPink,
                    trackColor = PalePink
                )
                Text("$done من $total عادات مكتملة — فخورة بيكِ! 🐰", color = Ink.copy(alpha = .7f), fontSize = 12.sp)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryTile("📚", "كتبك", "$bookCount كتاب", Modifier.weight(1f)) { onNavigate("مكتبتي") }
                SummaryTile("📖", "الورد القرآني", "$qDone / $qGoal صفحة", Modifier.weight(1f)) { onNavigate("وردي") }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryTile("💧", "الماء", "$water أكواب", Modifier.weight(1f)) { onNavigate("عاداتي") }
                SummaryTile("🌸", "العادات", "$done / $total", Modifier.weight(1f)) { onNavigate("عاداتي") }
            }
        }
        item {
            CuteCard {
                Text("رسالة اليوم 💌", fontWeight = FontWeight.Bold, color = Ink)
                Text("لا يلزم أن يكون يومك مثالياً؛ يكفي أنكِ تحاولين.", color = Ink.copy(alpha = .75f))
                Text("♡", color = DeepPink, fontSize = 24.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
            }
        }
        item { Text("اختصاراتك", color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("مكتبتي", "وردي", "عاداتي", "يومياتي").forEach {
                    AssistChip(
                        onClick = { onNavigate(it) },
                        label = { Text(it) },
                        colors = AssistChipDefaults.assistChipColors(containerColor = PalePink, labelColor = Ink)
                    )
                }
            }
        }
    }
}

@Composable
fun SummaryTile(emoji: String, title: String, value: String, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(emoji, fontSize = 25.sp)
            Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(value, color = DeepPink, fontSize = 12.sp)
        }
    }
}

@Composable
fun LibraryScreen(
    books: List<Book>,
    onAdd: (String, String, Int) -> Unit,
    onProgress: (Int, Int) -> Unit,
    onDelete: (Int) -> Unit
) {
    var show by remember { mutableStateOf(false) }
    Header("مكتبتي 📚", "كل صفحة تقرئينها تقربك من النهاية الجميلة")
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Button(
            onClick = { show = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = DeepPink),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.Add, null)
            Spacer(Modifier.width(6.dp))
            Text("أضيفي كتاباً")
        }
        Spacer(Modifier.height(12.dp))
        if (books.isEmpty()) EmptyState("📚", "مكتبتك تنتظرك!", "أضيفي أول كتاب تبدئين رحلتك معه.")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(books.size) { i ->
                val b = books[i]
                CuteCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(b.title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Text(b.author.ifBlank { "اسم المؤلف غير محدد" }, color = Ink.copy(alpha = .6f), fontSize = 12.sp)
                        }
                        Text("🌷", fontSize = 24.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { if (b.total == 0) 0f else b.read.toFloat() / b.total },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = DeepPink,
                        trackColor = PalePink
                    )
                    Text(
                        "${b.read} من ${b.total} صفحة • ${if (b.total == 0) 0 else b.read * 100 / b.total}%",
                        color = DeepPink,
                        fontSize = 12.sp
                    )
                    var page by remember(b.read) { mutableIntStateOf(b.read) }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("وصلتِ لصفحة", color = Ink, fontSize = 12.sp)
                        Spacer(Modifier.width(6.dp))
                        OutlinedTextField(page.toString(), { page = it.toIntOrNull() ?: 0 }, Modifier.weight(1f), singleLine = true)
                        TextButton(onClick = { onProgress(i, page) }) { Text("حفظ") }
                        IconButton(onClick = { onDelete(i) }) { Icon(Icons.Default.DeleteOutline, null, tint = DeepPink) }
                    }
                }
            }
        }
    }
    if (show) AddBookDialog(
        onSave = { title, author, total -> onAdd(title, author, total); show = false },
        onDismiss = { show = false }
    )
}

@Composable
fun AddBookDialog(onSave: (String, String, Int) -> Unit, onDismiss: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var total by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("كتاب جديد 📖") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("اسم الكتاب") }, singleLine = true)
                OutlinedTextField(author, { author = it }, label = { Text("المؤلف") }, singleLine = true)
                OutlinedTextField(total, { total = it }, label = { Text("عدد الصفحات") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = { if (title.isNotBlank()) onSave(title, author, total.toIntOrNull() ?: 0) }) { Text("إضافة") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } },
        containerColor = White
    )
}

@Composable
fun QuranScreen(goal: Int, done: Int, onGoal: (Int) -> Unit, onDone: (Int) -> Unit) {
    var goalText by remember(goal) { mutableStateOf(goal.toString()) }
    Header("وردي القرآني 📖", "نور يومك بآيات من القرآن")
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        CuteCard {
            Text("ورد اليوم", color = Ink, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Text("اللهم اجعل القرآن ربيع قلوبنا 🤍", color = DeepPink)
            Spacer(Modifier.height(14.dp))
            Text("$done / $goal صفحة", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            LinearProgressIndicator(
                progress = { if (goal == 0) 0f else (done.toFloat() / goal).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(10.dp),
                color = DeepPink,
                trackColor = PalePink
            )
            Text("${if (goal == 0) 0 else (done * 100 / goal).coerceAtMost(100)}% من وردك اليومي", color = DeepPink, fontSize = 12.sp)
        }
        CuteCard {
            Text("تحديث القراءة", color = Ink, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { onDone((done - 1).coerceAtLeast(0)) }) { Text("−") }
                Text("$done صفحة", Modifier.weight(1f), textAlign = TextAlign.Center, color = Ink, fontSize = 18.sp)
                Button(onClick = { onDone(done + 1) }, colors = ButtonDefaults.buttonColors(containerColor = DeepPink)) { Text("+ صفحة") }
            }
        }
        CuteCard {
            Text("هدفي اليومي", color = Ink, fontWeight = FontWeight.Bold)
            OutlinedTextField(goalText, { goalText = it }, label = { Text("عدد الصفحات") }, singleLine = true)
            Button(
                onClick = { onGoal((goalText.toIntOrNull() ?: goal).coerceAtLeast(1)) },
                colors = ButtonDefaults.buttonColors(containerColor = DeepPink)
            ) { Text("حفظ الهدف") }
        }
        Text("تذكير لطيف: القليل الدائم خير من الكثير المنقطع 🌸", color = DeepPink)
    }
}

@Composable
fun HabitsScreen(habits: List<String>, checked: Set<String>, onToggle: (String) -> Unit, onAdd: (String) -> Unit) {
    var newHabit by remember { mutableStateOf("") }
    Header("عاداتي الجميلة 🌸", "كل عادة صغيرة تصنع فرقاً")
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        CuteCard {
            Text("إنجاز اليوم: ${checked.size} / ${habits.size}", color = Ink, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            habits.forEach { habit ->
                Row(
                    Modifier.fillMaxWidth().clickable { onToggle(habit) }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = habit in checked,
                        onCheckedChange = { onToggle(habit) },
                        colors = CheckboxDefaults.colors(checkedColor = DeepPink)
                    )
                    Text(habit, Modifier.weight(1f), color = Ink)
                    if (habit in checked) Text("✨", fontSize = 18.sp)
                }
                HorizontalDivider(color = PalePink)
            }
        }
        Spacer(Modifier.height(12.dp))
        CuteCard {
            Text("أضيفي عادة جديدة", color = Ink, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                newHabit,
                { newHabit = it },
                Modifier.fillMaxWidth(),
                placeholder = { Text("مثلاً: 20 دقيقة قراءة") },
                singleLine = true
            )
            Button(
                onClick = { if (newHabit.isNotBlank()) { onAdd(newHabit.trim()); newHabit = "" } },
                colors = ButtonDefaults.buttonColors(containerColor = DeepPink)
            ) { Text("إضافة العادة") }
        }
    }
}

@Composable
fun DiaryScreen(notes: List<Note>, onAdd: (String, String) -> Unit, onDelete: (Int) -> Unit) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    Header("يومياتي 💌", "مساحتك الصغيرة لكل ما بداخلك")
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CuteCard {
            Text("كيف كان يومك؟ 🌷", color = Ink, fontWeight = FontWeight.Bold)
            OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), label = { Text("عنوان اليوم") }, singleLine = true)
            OutlinedTextField(body, { body = it }, Modifier.fillMaxWidth(), label = { Text("اكتبي ما تشعرين به...") }, minLines = 3)
            Button(
                onClick = { if (body.isNotBlank()) { onAdd(title.ifBlank { "يوم جميل" }, body); title = ""; body = "" } },
                colors = ButtonDefaults.buttonColors(containerColor = DeepPink),
                modifier = Modifier.fillMaxWidth()
            ) { Text("احفظي يومياتك ♡") }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(notes.size) { i ->
                CuteCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(notes[i].title, Modifier.weight(1f), color = Ink, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { onDelete(i) }) { Icon(Icons.Default.DeleteOutline, null, tint = DeepPink) }
                    }
                    Text(notes[i].body, color = Ink.copy(alpha = .8f))
                }
            }
        }
    }
}

@Composable
fun EmptyState(emoji: String, title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, fontSize = 42.sp)
        Text(title, color = Ink, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Ink.copy(alpha = .65f), textAlign = TextAlign.Center, fontSize = 12.sp)
    }
}

fun loadBooks(prefs: SharedPreferences): List<Book> = try {
    val a = JSONArray(prefs.getString("books", "[]"))
    (0 until a.length()).map {
        val o = a.getJSONObject(it)
        Book(o.optString("t"), o.optString("a"), o.optInt("n"), o.optInt("r"))
    }
} catch (_: Exception) {
    emptyList()
}

fun saveBooks(prefs: SharedPreferences, books: List<Book>) {
    val a = JSONArray()
    books.forEach { a.put(JSONObject().put("t", it.title).put("a", it.author).put("n", it.total).put("r", it.read)) }
    prefs.edit().putString("books", a.toString()).apply()
}

fun loadNotes(prefs: SharedPreferences): List<Note> = try {
    val a = JSONArray(prefs.getString("notes", "[]"))
    (0 until a.length()).map {
        val o = a.getJSONObject(it)
        Note(o.optString("t"), o.optString("b"))
    }
} catch (_: Exception) {
    emptyList()
}

fun saveNotes(prefs: SharedPreferences, notes: List<Note>) {
    val a = JSONArray()
    notes.forEach { a.put(JSONObject().put("t", it.title).put("b", it.body)) }
    prefs.edit().putString("notes", a.toString()).apply()
}
