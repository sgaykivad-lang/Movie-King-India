
package com.moviekingindia.app

import android.os.Bundle
import android.net.Uri
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Movie(
    val name: String,
    val category: String,
    val videoUri: Uri? = null
)

class MainActivity : ComponentActivity() {

    private val videoPicker =
        registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) {}
                selectedVideo = uri
            }
        }

    private var selectedVideo by mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MovieApp(
                selectedVideo = selectedVideo,
                onPickVideo = {
                    videoPicker.launch(arrayOf("video/*"))
                }
            )
        }
    }
}

@Composable
fun MovieApp(
    selectedVideo: Uri?,
    onPickVideo: () -> Unit
) {
    val gold = Color(0xFFFFC928)

    var page by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    var isAdmin by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var movieName by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Action") }

    val movies = remember {
        mutableStateListOf(
            Movie("Monster Island", "Adventure"),
            Movie("Action Movie", "Action"),
            Movie("Comedy Movie", "Comedy"),
            Movie("Hindi Movie", "Drama"),
            Movie("Hollywood Movie", "Hollywood"),
            Movie("South Indian Movie", "South Indian"),
            Movie("Bollywood Movie", "Bollywood")
        )
    }

    MaterialTheme(
        colorScheme = darkColorScheme(primary = gold)
    ) {
        Scaffold(
            containerColor = Color(0xFF090909),
            bottomBar = {
                NavigationBar(
                    containerColor = Color(0xFF171717)
                ) {
                    NavigationBarItem(
                        selected = page == 0,
                        onClick = { page = 0 },
                        icon = { Icon(Icons.Default.Home, null) },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = page == 1,
                        onClick = { page = 1 },
                        icon = { Icon(Icons.Default.Search, null) },
                        label = { Text("Search") }
                    )
                    NavigationBarItem(
                        selected = page == 2,
                        onClick = { page = 2 },
                        icon = { Icon(Icons.Default.AdminPanelSettings, null) },
                        label = { Text("Admin") }
                    )
                }
            }
        ) { padding ->

            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {

                Text(
                    "👑 MOVIE KING INDIA",
                    color = gold,
                    fontSize = 25.sp
                )

                Spacer(Modifier.height(20.dp))

                when (page) {

                    0 -> {
                        Text(
                            "Welcome to Cinema 🎬",
                            color = Color.White,
                            fontSize = 22.sp
                        )

                        Spacer(Modifier.height(15.dp))
                        Text("All Movies 🎬", color = gold)

                        MovieList(movies, isAdmin) {
                            movies.removeAt(it)
                        }
                    }

                    1 -> {
                        Text(
                            "Search Movies 🔍",
                            color = Color.White,
                            fontSize = 22.sp
                        )

                        OutlinedTextField(
                            value = search,
                            onValueChange = { search = it },
                            label = { Text("Movie Name Search") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        val filtered = movies.filter {
                            it.name.contains(search, true) ||
                            it.category.contains(search, true)
                        }

                        MovieList(filtered, isAdmin) {
                            val movie = filtered[it]
                            movies.remove(movie)
                        }
                    }

                    2 -> {
                        if (!isAdmin) {
                            Text(
                                "Admin Login 🔐",
                                color = gold,
                                fontSize = 23.sp
                            )

                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Admin Password") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = {
                                    // Demo only: replace with secure server authentication
                                    if (password == "CHANGE_ME") {
                                        isAdmin = true
                                        password = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Login")
                            }

                            Text(
                                "सुरक्षा के लिए सर्वर पर Admin authentication लगाएँ।",
                                color = Color.LightGray
                            )

                        } else {
                            Text(
                                "Admin Dashboard 👑",
                                color = gold,
                                fontSize = 23.sp
                            )

                            OutlinedTextField(
                                value = movieName,
                                onValueChange = { movieName = it },
                                label = { Text("Movie Name") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(Modifier.height(10.dp))

                            OutlinedTextField(
                                value = category,
                                onValueChange = { category = it },
                                label = { Text("Category") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(Modifier.height(12.dp))

                            Button(
                                onClick = onPickVideo,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.VideoLibrary, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Select Movie Video")
                            }

                            Text(
                                selectedVideo?.lastPathSegment
                                    ?: "No video selected",
                                color = Color.White
                            )

                            Spacer(Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    if (movieName.isNotBlank() &&
                                        selectedVideo != null
                                    ) {
                                        movies.add(
                                            Movie(
                                                movieName.trim(),
                                                category.trim(),
                                                selectedVideo
                                            )
                                        )
                                        movieName = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Add Movie")
                            }

                            TextButton(
                                onClick = { isAdmin = false }
                            ) {
                                Text("Logout")
                            }

                            MovieList(movies, true) {
                                movies.removeAt(it)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MovieList(
    movies: List<Movie>,
    isAdmin: Boolean,
    onDelete: (Int) -> Unit
) {
    val gold = Color(0xFFFFC928)

    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(movies) { index, movie ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF202020)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Icon(
                        Icons.Default.Movie,
                        null,
                        tint = gold,
                        modifier = Modifier.size(35.dp)
                    )

                    Spacer(Modifier.width(12.dp))

                    Column(Modifier.weight(1f)) {
                        Text(movie.name, color = Color.White)
                        Text(movie.category, color = gold)
                        if (movie.videoUri != null) {
                            Text("Video selected", color = Color.Green)
                        }
                    }

                    if (isAdmin) {
                        IconButton(
                            onClick = { onDelete(index) }
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                null,
                                tint = Color.Red
                            )
                        }
                    }
                }
            }
        }
    }
}
