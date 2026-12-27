package com.northfield.turflogic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.northfield.turflogic.ui.TurfDestination
import com.northfield.turflogic.ui.TurfLogicApp
import com.northfield.turflogic.ui.TurfLogicViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: TurfLogicViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialRoute = when (intent?.action) {
            "com.northfield.turflogic.ACTION_QUICK_NPK" -> TurfDestination.DIAL.route
            else -> TurfDestination.DIAL.route
        }
        setContent {
            TurfLogicApp(
                viewModel = viewModel,
                initialRoute = initialRoute,
            )
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResume()
    }
}
