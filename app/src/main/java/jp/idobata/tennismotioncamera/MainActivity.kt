package jp.idobata.tennismotioncamera

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import jp.idobata.tennismotioncamera.core.ui.theme.TennisFormCompareTheme
import jp.idobata.tennismotioncamera.navigation.AppNavGraph

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TennisFormCompareTheme {
                AppNavGraph()
            }
        }
    }
}
