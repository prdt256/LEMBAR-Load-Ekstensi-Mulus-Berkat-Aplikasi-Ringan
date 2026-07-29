package com.lembar.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.lembar.app.ui.browse.BrowseScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                BrowseScreen(
                    onComicClick = { comic ->
                        Toast.makeText(this, "Kamu memilih: ${comic.title}", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}