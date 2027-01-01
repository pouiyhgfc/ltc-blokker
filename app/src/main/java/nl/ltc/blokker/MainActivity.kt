package nl.ltc.blokker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import nl.ltc.blokker.ui.LtcApp
import nl.ltc.blokker.ui.theme.LtcTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { LtcTheme { LtcApp() } }
    }
}
