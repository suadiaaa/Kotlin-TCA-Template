package com.yourapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.yourapp.core.features.counter.CounterReducer
import com.yourapp.core.features.counter.CounterState
import com.yourapp.core.tca.Store
import com.yourapp.core.ui.counter.CounterScreen
import com.yourapp.ui.theme.KotlinTCATemplateTheme
import org.koin.android.ext.android.inject

/**
 * Main Activity for the Kotlin TCA Template app
 * 
 * This demonstrates how to:
 * - Set up a Store for a feature
 * - Pass the store to a Composable screen
 * - Use Koin for dependency injection (optional)
 */
class MainActivity : ComponentActivity() {
    
    // Optional: inject dependencies with Koin
    // private val counterDependencies: CounterDependencies by inject()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Create the store for the Counter feature
        val counterStore = Store(
            initialState = CounterState.initial,
            reducer = CounterReducer()
        )
        
        setContent {
            KotlinTCATemplateTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CounterScreen(
                        store = counterStore,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
