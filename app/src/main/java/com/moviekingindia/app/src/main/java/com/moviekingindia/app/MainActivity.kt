
package com.moviekingindia.app

import android.os.Bundle
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)

        setContent {
            MovieKingApp()
        }
    }
}

@Composable
fun MovieKingApp() {
    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }
    val storage = remember { FirebaseStorage.getInstance() }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var video by remember { mutableStateOf<Uri?>(null) }
    var poster by remember { mutableStateOf<Uri?>(null) }
    var message by remember { mutableStateOf("") }
    var movies by remember { mutableStateOf(listOf<Pair<String, String>>()) }
    var loading by remember { mutableStateOf(false) }

    val videoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { video = it }

    val posterPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { poster = it }

    LaunchedEffect(auth.currentUser?.uid) {
        db.collection("movies").addSnapshotListener { result, _ ->
            movies = result?.documents?.map {
                (it.getString("title") ?: "Movie") to
                (it.getString("poster") ?: "")
            } ?: emptyList()
        }
    }

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("🎬 Movie King India",
                style = MaterialTheme.typography.headlineMedium)

            if (auth.currentUser == null) {
                Text("Admin Login")

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Admin Email") }
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") }
                )

                Button(onClick = {
                    auth.signInWithEmailAndPassword(email, password)
                        .addOnSuccessListener {
                            message = "Admin Login सफल!"
                        }
                        .addOnFailureListener {
                            message = it.message ?: "Login Failed"
                        }
                }) {
                    Text("Admin Login")
                }

            } else {
                Text("Admin Panel")

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("मूवी का नाम") }
                )

                Button(onClick = {
                    videoPicker.launch("video/*")
                }) {
                    Text("वीडियो चुनें")
                }

                Button(onClick = {
                    posterPicker.launch("image/*")
                }) {
                    Text("पोस्टर चुनें")
                }

                Text(if (video != null) "वीडियो चुना गया" else "वीडियो नहीं चुना")
                Text(if (poster != null) "पोस्टर चुना गया" else "पोस्टर नहीं चुना")

                Button(
                    enabled = !loading &&
                        title.isNotBlank() &&
                        video != null &&
                        poster != null,
                    onClick = {
                        loading = true
                        val videoUri = video!!
                        val posterUri = poster!!

                        val videoRef = storage.reference
                            .child("movies/${System.currentTimeMillis()}.mp4")

                        videoRef.putFile(videoUri)
                            .continueWithTask { task ->
                                if (!task.isSuccessful) {
                                    throw task.exception ?: Exception("Video upload failed")
                                }
                                videoRef.downloadUrl
                            }
                            .addOnSuccessListener { videoUrl ->
                                val posterRef = storage.reference
                                    .child("posters/${System.currentTimeMillis()}.jpg")

                                posterRef.putFile(posterUri)
                                    .continueWithTask { task ->
                                        if (!task.isSuccessful) {
                                            throw task.exception ?: Exception("Poster upload failed")
                                        }
                                        posterRef.downloadUrl
                                    }
                                    .addOnSuccessListener { posterUrl ->
                                        db.collection("movies")
                                            .add(
                                                hashMapOf(
                                                    "title" to title,
                                                    "video" to videoUrl.toString(),
                                                    "poster" to posterUrl.toString()
                                                )
                                            )
                                            .addOnSuccessListener {
                                                message = "मूवी अपलोड सफल!"
                                                title = ""
                                                video = null
                                                poster = null
                                                loading = false
                                            }
                                            .addOnFailureListener {
                                                message = it.message ?: "Database error"
                                                loading = false
                                            }
                                    }
                                    .addOnFailureListener {
                                        message = it.message ?: "Poster upload failed"
                                        loading = false
                                    }
                            }
                            .addOnFailureListener {
                                message = it.message ?: "Video upload failed"
                                loading = false
                            }
                    }
                }) {
                    Text(if (loading) "अपलोड हो रहा है..." else "मूवी अपलोड करें")
                }

                Button(onClick = {
                    auth.signOut()
                }) {
                    Text("Logout")
                }
            }

            Text(message)

            HorizontalDivider()

            Text("मूवी लिस्ट",
                style = MaterialTheme.typography.titleLarge)

            LazyColumn {
                items(movies) { movie ->
                    Text("🎬 ${movie.first}")
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application
        android:theme="@android:style/Theme.Material.Light.NoActionBar"
        android:label="Movie King India">
        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN"/>
                <category android:name="android.intent.category.LAUNCHER"/>
            </intent-filter>
        </activity>
    </application>
</manifest>
