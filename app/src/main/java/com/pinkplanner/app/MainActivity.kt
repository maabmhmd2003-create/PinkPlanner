fun DiaryScreen(notes: List<Note>, onAdd: (String, String) -> Unit, onDelete: (Int) -> Unit) {
    var title by remember { mutableStateOf("") }; var body by remember { mutableStateOf("") }
    Header("يومياتي 💌", "مساحتك الصغيرة لكل ما بداخلك")
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CuteCard {
            Text("كيف كان يومك؟ 🌷", color = Ink, fontWeight = FontWeight.Bold)
            OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), label = { Text("عنوان اليوم") }, singleLine = true)
            OutlinedTextField(body, { body = it }, Modifier.fillMaxWidth(), label = { Text("اكتبي ما تشعرين به...") }, minLines = 3)
            Button(onClick = { if (body.isNotBlank()) { onAdd(title.ifBlank { "يوم جميل" }, body); title = ""; body = "" } },
                colors = ButtonDefaults.buttonColors(containerColor = DeepPink), modifier = Modifier.fillMaxWidth()) { Text("احفظي يومياتك ♡") }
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
        Text(emoji, fontSize = 42.sp); Text(title, color = Ink, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Ink.copy(alpha = .65f), textAlign = TextAlign.Center, fontSize = 12.sp)
    }
}

fun loadBooks(prefs: android.content.SharedPreferences): List<Book> = try {
    val a = JSONArray(prefs.getString("books", "[]"))
    (0 until a.length()).map { val o = a.getJSONObject(it); Book(o.optString("t"), o.optString("a"), o.optInt("n"), o.optInt("r")) }
} catch (_: Exception) { emptyList() }

fun saveBooks(prefs: android.content.SharedPreferences, books: List<Book>) {
    val a = JSONArray()
    books.forEach { a.put(JSONObject().put("t", it.title).put("a", it.author).put("n", it.total).put("r", it.read)) }
    prefs.edit().putString("books", a.toString()).apply()
}
fun loadNotes(prefs: android.content.SharedPreferences): List<Note> = try {
    val a = JSONArray(prefs.getString("notes", "[]"))
    (0 until a.length()).map { val o = a.getJSONObject(it); Note(o.optString("t"), o.optString("b")) }
} catch (_: Exception) { emptyList() }
fun saveNotes(prefs: android.content.SharedPreferences, notes: List<Note>) {
    val a = JSONArray()
    notes.forEach { a.put(JSONObject().put("t", it.title).put("b", it.body)) }
    prefs.edit().putString("notes", a.toString()).apply()
}
