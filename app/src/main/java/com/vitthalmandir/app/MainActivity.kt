package com.vitthalmandir.app

import android.content.ContentValues
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Member(val id: String, val name: String, val response: String = "", val markedBy: String = "")

class MainActivity : ComponentActivity() {
    private val prefs by lazy { getSharedPreferences("vitthal_demo", MODE_PRIVATE) }
    private val sample = listOf(
        Member("1597","अंजली गोपाळ खडके"), Member("361","अक्षय सतीश खडके"),
        Member("938","अखिल रविंद्र खडके"), Member("2041","अजय विनय खडके"),
        Member("497","अनिता प्रशांत खडके"), Member("1278","अनिल अरुण खडके"),
        Member("335","अनिल एकनाथ खडके"), Member("492","अनिल जगन्नाथ खडके"),
        Member("428","अनिल नामदेव खडके"), Member("1622","अनुजा घनश्याम खडके"),
        Member("1006","अमोल नारायण खडके"), Member("592","अरुण तुकाराम खडके"),
        Member("1801","अरुण रघुनाथ खडके"), Member("867","अर्चना प्रमोद खडके"),
        Member("481","अर्चना रविंद्र खडके"), Member("1918","अर्चना शेखर खडके"),
        Member("1619","अर्चना सचिन खडके"), Member("590","अविनाश सावन खडके"),
        Member("561","अशोक एकनाथ खडके"), Member("470","अशोक कृष्णा खडके"),
        Member("2053","अश्विनी सुनील खडके"), Member("1549","आदिती उदय खडके"),
        Member("1822","आशा गिरधर खडके"), Member("2055","आशा रेवानंद खडके"),
        Member("1212","आशा लीलाधर खडके"), Member("357","आशालता सतीश खडके"),
        Member("1008","आशिष कालिदास खडके"), Member("516","इंदुबाई भाऊ खडके"),
        Member("2014","इंदू अरुण खडके"), Member("1876","उखडू बुलाखी खडके"),
        Member("1307","उद्धव रामकृष्ण खडके"), Member("1403","उर्मिला लीलाधर खडके"),
        Member("856","उषा ज्ञानेश्वर खडके"), Member("1570","उषा विकास खडके"),
        Member("769","उषा विष्णू खडके"), Member("794","ओजेश ज्ञानेश्वर खडके"),
        Member("920","कपिल सुनील खडके"), Member("1210","कमल रामचंद्र खडके"),
        Member("1672","कलावती मधुकर खडके"), Member("1605","कल्पना किरण खडके"),
        Member("591","कविता अविनाश खडके"), Member("1540","कविता घनश्याम खडके")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initial = loadMembers().ifEmpty { sample.also { saveMembers(it) } }
        setContent { MaterialTheme { App(initial) } }
    }

    private fun loadMembers(): List<Member> {
        val raw = prefs.getString("members", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Member(o.optString("id"), o.optString("name"), o.optString("response"), o.optString("markedBy"))
            }
        } catch (_: Exception) { emptyList() }
    }
    private fun saveMembers(list: List<Member>) {
        val arr = JSONArray()
        list.forEach { m -> arr.put(JSONObject().put("id",m.id).put("name",m.name).put("response",m.response).put("markedBy",m.markedBy)) }
        prefs.edit().putString("members", arr.toString()).apply()
    }

    @Composable
    private fun App(start: List<Member>) {
        var members by remember { mutableStateOf(start) }
        var tab by remember { mutableStateOf("Election") }
        var query by remember { mutableStateOf("") }
        var sort by remember { mutableStateOf("First name") }
        var user by remember { mutableStateOf(prefs.getString("user", "") ?: "") }
        var newId by remember { mutableStateOf("") }
        var newName by remember { mutableStateOf("") }
        var adminMode by remember { mutableStateOf(false) }
        var notice by remember { mutableStateOf("") }

        fun update(next: List<Member>) { members = next; saveMembers(next) }

        val exportCsv = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
            if (uri != null) writeText(uri, "ID,Marathi Name,Response,Marked By\n" + members.joinToString("\n") {
                listOf(it.id,it.name,it.response,it.markedBy).joinToString(",") { v -> "\"" + v.replace("\"","\"\"") + "\"" }
            })
        }
        val importCsv = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                val imported = readCsv(uri)
                if (imported.isNotEmpty()) {
                    // Import is a local demo list replacement; duplicate IDs are ignored.
                    val merged = (members + imported).distinctBy { it.id }
                    update(merged); notice = "Imported ${imported.size} rows (duplicate IDs skipped)."
                } else notice = "No valid rows found. Use CSV with ID, Marathi Name columns."
            }
        }
        val exportPdf = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
            if (uri != null) writePdf(uri, members)
        }

        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Text("VITTHAL MANDIR", style = MaterialTheme.typography.headlineSmall, color = Color(0xFF245B49))
            Text("Offline Election Demo", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Election","My Progress","Account","Admin").forEach { item ->
                    FilterChip(selected = tab == item, onClick = { tab = item }, label = { Text(item, maxLines = 1) })
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = { exportPdf.launch("VitthalMandir.pdf") }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) { Text("PDF") }
                OutlinedButton(onClick = { exportCsv.launch("VitthalMandir.csv") }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) { Text("Excel") }
                OutlinedButton(onClick = { importCsv.launch(arrayOf("text/*","application/vnd.ms-excel")) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) { Text("Import") }
            }
            if (notice.isNotBlank()) Text(notice, color = Color(0xFF245B49))
            when (tab) {
                "Election" -> {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(query, { query = it }, Modifier.weight(1f), label = { Text("Search ID or name") }, singleLine = true)
                        Spacer(Modifier.width(6.dp))
                        var expanded by remember { mutableStateOf(false) }
                        Box {
                            TextButton(onClick = { expanded = true }) { Text("Sort") }
                            DropdownMenu(expanded, { expanded = false }) {
                                listOf("First name","Surname").forEach { choice ->
                                    DropdownMenuItem(text = { Text(choice) }, onClick = { sort = choice; expanded = false })
                                }
                            }
                        }
                    }
                    Text("Total ${members.size}  •  YES ${members.count{it.response=="YES"}}  •  NO ${members.count{it.response=="NO"}}", style = MaterialTheme.typography.bodyMedium)
                    val filtered = members.filter { it.id.contains(query, true) || it.name.contains(query) }
                        .let { list -> if (sort == "Surname") list.sortedWith(compareBy<Member>({ it.name.split(" ").lastOrNull() ?: "" }, { it.name })) else list.sortedBy { it.name } }
                    LazyColumn(Modifier.weight(1f)) {
                        items(filtered, key = { it.id }) { m ->
                            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Column(Modifier.padding(10.dp)) {
                                    Text("${m.id}  ${m.name}", style = MaterialTheme.typography.titleMedium)
                                    Text(if (m.response.isBlank()) "Not marked" else "${m.response}  •  Marked By: ${m.markedBy}", style = MaterialTheme.typography.bodySmall)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(onClick = { if (user.isNotBlank()) update(members.map { if(it.id==m.id) it.copy(response="YES", markedBy=user) else it }) else notice="Set your name in Account first." }) { Text("YES") }
                                        OutlinedButton(onClick = { if (user.isNotBlank()) update(members.map { if(it.id==m.id) it.copy(response="NO", markedBy=user) else it }) else notice="Set your name in Account first." }) { Text("NO") }
                                        TextButton(onClick = { update(members.map { if(it.id==m.id) it.copy(response="",markedBy="") else it }) }) { Text("Clear") }
                                    }
                                }
                            }
                        }
                    }
                }
                "My Progress" -> {
                    val mine = members.filter { it.markedBy == user && user.isNotBlank() }
                    Text("Marked by me: ${mine.size} / ${members.size}")
                    Text("YES: ${mine.count{it.response=="YES"}}     NO: ${mine.count{it.response=="NO"}}")
                    Text("Remaining: ${members.size - mine.size}")
                    val pct = if(members.isEmpty()) 0 else mine.size * 100 / members.size
                    LinearProgressIndicator(progress = { pct / 100f }, Modifier.fillMaxWidth())
                    Text("$pct% complete")
                    LazyColumn { items(mine) { Text("${it.id}  ${it.name}  ${it.response}", Modifier.padding(6.dp)) } }
                }
                "Account" -> {
                    Text("Account")
                    OutlinedTextField(user, { user=it; prefs.edit().putString("user",it).apply() }, label={Text("Your name")}, singleLine=true)
                    Text("Your name is used as Marked By in this offline demo.")
                    TextButton(onClick = { user=""; prefs.edit().remove("user").apply() }) { Text("Logout") }
                }
                "Admin" -> {
                    Text("Admin demo controls")
                    Text("This offline demo has no secure admin login.")
                    OutlinedTextField(newId, {newId=it}, label={Text("Member ID")}, singleLine=true)
                    OutlinedTextField(newName, {newName=it}, label={Text("Marathi full name")}, singleLine=true)
                    Button(onClick = {
                        if(newId.isNotBlank() && newName.isNotBlank() && members.none{it.id==newId}) {
                            update(members + Member(newId.trim(),newName.trim())); newId=""; newName=""; notice="Member added."
                        } else notice="Enter a unique ID and member name."
                    }) { Text("Add Member") }
                    LazyColumn { items(members) { m ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
                            Text("${m.id} ${m.name}", Modifier.weight(1f))
                            TextButton(onClick={ update(members.filterNot{it.id==m.id}) }) { Text("Delete") }
                        }
                    } }
                }
            }
        }
    }

    private fun writeText(uri: Uri, content: String) {
        contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(content) }
    }
    private fun readCsv(uri: Uri): List<Member> = try {
        contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.useLines { lines ->
            lines.drop(1).mapNotNull { line ->
                val cols = line.split(",").map { it.trim().trim('"') }
                if (cols.size >= 2 && cols[0].isNotBlank() && cols[1].isNotBlank()) Member(cols[0],cols[1]) else null
            }.toList()
        } ?: emptyList()
    } catch (_: Exception) { emptyList() }

    private fun writePdf(uri: Uri, list: List<Member>) {
        val pdf = PdfDocument()
        val paint = Paint().apply { textSize = 12f }
        var pageNo = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(595,842,pageNo).create())
        var y = 42f
        page.canvas.drawText("Vitthal Mandir - Election List", 40f, y, paint)
        y += 24f
        list.forEach { m ->
            if (y > 800f) {
                pdf.finishPage(page); pageNo++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(595,842,pageNo).create()); y=42f
            }
            // Android's default PDF font may not support Marathi glyphs on every device.
            page.canvas.drawText("${m.id}  ${m.name}  ${m.response}  ${m.markedBy}", 40f, y, paint)
            y += 18f
        }
        pdf.finishPage(page)
        contentResolver.openOutputStream(uri)?.use { pdf.writeTo(it) }
        pdf.close()
    }
}
