
package com.moviekingindia.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Movie(
    val name: String,
    val category: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MovieApp()
        }
    }
}

@Composable
fun MovieApp() {

    var page by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }

    val gold = Color(0xFFFFC928)
    val movies = remember {
        listOf(
            Movie("Monster Island", "Adventure"),
            Movie("Action Movie", "Action"),
            Movie("Comedy Movie", "Comedy"),
            Movie("Hindi Movie", "Drama"),
            Movie("Hollywood Movie", "Hollywood"),
            Movie("South Indian Movie", "South Indian"),
            Movie("Bollywood Movie", "Bollywood")
        )
    }

    val filteredMovies = movies.filter {
        it.name.contains(search.trim(), ignoreCase = true) ||
        it.category.contains(search.trim(), ignoreCase = true)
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
                        onClick = {
                            page = 0
                            search = ""
                        },
                        icon = {
                            Icon(Icons.Default.Home, null)
                        },
                        label = { Text("Home") }
                    )

                    NavigationBarItem(
                        selected = page == 1,
                        onClick = {
                            page = 1
                        },
                        icon = {
                            Icon(Icons.Default.Search, null)
                        },
                        label = { Text("Search") }
                    )
                }
            }

        ) { padding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {

                Text(
                    text = "👑 MOVIE KING INDIA",
                    color = gold,
                    fontSize = 25.sp
                )

                Spacer(Modifier.height(22.dp))

                if (page == 0) {

                    Text(
                        "Welcome to Cinema 🎬",
                        color = Color.White,
                        fontSize = 22.sp
                    )

                    Text(
                        "Your Movie Collection",
                        color = gold
                    )

                } else {

                    Text(
                        "Search Movies 🔍",
                        color = Color.White,
                        fontSize = 22.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = search,
                        onValueChange = {
                            search = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text("Movie Name Search")
                        },
                        placeholder = {
                            Text("Enter movie name...")
                        },
                        singleLine = true,
                        trailingIcon = {
                            if (search.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        search = ""
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Clear,
                                        contentDescription = "Clear"
                                    )
                                }
                            }
                        }
                    )
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    if (page == 0) "All Movies 🎬"
                    else "Search Results",
                    color = gold,
                    fontSize = 20.sp
                )

                Spacer(Modifier.height(12.dp))

                val displayMovies =
                    if (page == 0) movies else filteredMovies

                if (displayMovies.isEmpty()) {
                    Text(
                        "No Movies Found 😔",
                        color = Color.White
                    )
                } else {

                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {

                        items(displayMovies) { movie ->

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFF202020)
                                )
                            ) {

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp)
                                ) {

                                    Icon(
                                        Icons.Default.Movie,
                                        contentDescription = null,
                                        tint = gold,
                                        modifier = Modifier.size(35.dp)
                                    )

                                    Spacer(
                                        Modifier.width(15.dp)
                                    )

                                    Column {

                                        Text(
                                            movie.name,
                                            color = Color.White,
                                            fontSize = 18.sp
                                        )

                                        Text(
                                            movie.category,
                                            color = gold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
