
package com.moviekingindia.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Movie(val name: String, val category: String)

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

    val movies = remember {
        mutableStateListOf(
            Movie("Movie King India", "Featured Movies")
        )
    }

    val gold = Color(0xFFFFC928)

    MaterialTheme(
        colorScheme = darkColorScheme(primary = gold)
    ) {
        Scaffold(
            containerColor = Color(0xFF090909),
            bottomBar = {
                NavigationBar {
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
                }
            }
        ) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding).padding(18.dp)
            ) {
                Text(
                    "👑 MOVIE KING INDIA",
                    color = gold,
                    fontSize = 25.sp
                )

                Spacer(Modifier.height(20.dp))

                if (page == 0) {
                    Text(
                        "Welcome to Cinema",
                        color = Color.White,
                        fontSize = 22.sp
                    )
                    Text(
                        "Your Movie Collection",
                        color = gold
                    )
                } else {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        label = { Text("Search Movies") }
                    )
                }

                Spacer(Modifier.height(20.dp))

                LazyColumn {
                    items(movies.filter {
                        it.name.contains(search, ignoreCase = true)
                    }) { movie ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        ) {
                            Column(Modifier.padding(18.dp)) {
                                Icon(
                                    Icons.Default.Movie,
                                    contentDescription = null,
                                    tint = gold
                                )
                                Text(movie.name)
                                Text(movie.category, color = gold)
                            }
                        }
                    }
                }
            }
        }
    }
}
