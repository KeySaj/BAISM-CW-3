
package com.example.baism_cw_3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.json.JSONObject
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import kotlin.concurrent.thread

class MainActivity : ComponentActivity() {

    private val baseUrl =
        "https://rickandmortyapi.com/api/character"

    private fun request(address: String): JSONObject {
        val connection =
            URL(address).openConnection() as HttpsURLConnection

        connection.requestMethod = "GET"
        connection.connectTimeout = 15000
        connection.readTimeout = 15000
        connection.setRequestProperty("Accept", "application/json")

        return try {
            val code = connection.responseCode

            if (code != 200) {
                throw Exception("HTTP $code")
            }

            JSONObject(
                connection.inputStream.bufferedReader()
                    .use { it.readText() }
            )
        } finally {
            connection.disconnect()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                var characterId by remember {
                    mutableStateOf("1")
                }
                var characters by remember {
                    mutableStateOf(listOf<String>())
                }
                var details by remember {
                    mutableStateOf("")
                }
                var status by remember {
                    mutableStateOf("Gotowy")
                }
                var loading by remember {
                    mutableStateOf(false)
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding()
                        .padding(20.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Rick & Morty API",
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Text("BAISM - Ćwiczenie 3")

                    Button(
                        enabled = !loading,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            loading = true
                            characters = emptyList()
                            details = ""
                            status = "Pobieranie postaci..."

                            thread {
                                try {
                                    var next: String? = baseUrl
                                    val result = mutableListOf<String>()

                                    while (next != null) {
                                        Thread.sleep(1500)
                                        val json = request(next)
                                        val array =
                                            json.getJSONArray("results")

                                        for (i in 0 until array.length()) {
                                            val item =
                                                array.getJSONObject(i)

                                            result.add(
                                                "${item.getInt("id")}. " +
                                                        item.getString("name")
                                            )
                                        }

                                        val snapshot = result.toList()
                                        runOnUiThread {
                                            characters = snapshot
                                            status =
                                                "Pobrano: ${snapshot.size}"
                                        }

                                        val info =
                                            json.getJSONObject("info")

                                        next = if (info.isNull("next")) {
                                            null
                                        } else {
                                            info.getString("next")
                                        }
                                    }

                                    runOnUiThread {
                                        loading = false
                                    }

                                } catch (e: Exception) {
                                    runOnUiThread {
                                        status = "Błąd: ${e.message}"
                                        loading = false
                                    }
                                }
                            }
                        }
                    ) {
                        Text("Pobierz wszystkie postacie")
                    }

                    OutlinedTextField(
                        value = characterId,
                        onValueChange = { characterId = it },
                        label = { Text("ID postaci") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Button(
                        enabled = !loading,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val id = characterId.toIntOrNull()

                            if (id == null || id <= 0) {
                                status = "Nieprawidłowe ID"
                            } else {
                                loading = true
                                details = ""
                                status = "Pobieranie postaci..."

                                thread {
                                    try {
                                        val json =
                                            request("$baseUrl/$id")

                                        val result = """
                                            ID: ${json.getInt("id")}
                                            Nazwa: ${json.getString("name")}
                                            Status: ${json.getString("status")}
                                            Gatunek: ${json.getString("species")}
                                            Płeć: ${json.getString("gender")}
                                        """.trimIndent()

                                        runOnUiThread {
                                            details = result
                                            status = "HTTP - sukces"
                                            loading = false
                                        }
                                    } catch (e: Exception) {
                                        runOnUiThread {
                                            status = "Błąd: ${e.message}"
                                            loading = false
                                        }
                                    }
                                }
                            }
                        }
                    ) {
                        Text("Pobierz postać po ID")
                    }

                    Text(status)

                    if (details.isNotEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                details,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f)
                    ) {
                        items(characters) { character ->
                            Text(
                                character,
                                modifier = Modifier.padding(8.dp)
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}
