package com.yourapp.core.ui.counter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourapp.core.features.counter.CounterAction
import com.yourapp.core.features.counter.CounterReducer
import com.yourapp.core.features.counter.CounterState
import com.yourapp.core.tca.Store
import com.yourapp.core.tca.compose.observeStore
import com.yourapp.core.tca.compose.rememberStore

/**
 * Main Counter screen using TCA pattern
 */
@Composable
fun CounterScreen(
    store: Store<CounterState, CounterAction>
) {
    val (state, send) = observeStore(store)
    
    CounterView(
        state = state,
        onIncrement = { send(CounterAction.Increment) },
        onDecrement = { send(CounterAction.Decrement) },
        onReset = { send(CounterAction.Reset) },
        onDelayedIncrement = { send(CounterAction.StartDelayedIncrement) }
    )
}

/**
 * Stateless Counter view (easier to preview and test)
 */
@Composable
fun CounterView(
    state: CounterState,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onReset: () -> Unit,
    onDelayedIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Title
            Text(
                text = "TCA Counter",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Count display
            if (state.isLoading) {
                CircularProgressIndicator()
            } else {
                Text(
                    text = "${state.count}",
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Increment/Decrement buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Button(
                    onClick = onDecrement,
                    enabled = !state.isLoading,
                    modifier = Modifier.width(120.dp)
                ) {
                    Text("−", fontSize = 32.sp)
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Button(
                    onClick = onIncrement,
                    enabled = !state.isLoading,
                    modifier = Modifier.width(120.dp)
                ) {
                    Text("+", fontSize = 32.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Reset button
            OutlinedButton(
                onClick = onReset,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth(0.7f)
            ) {
                Text("Reset")
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Delayed increment button (demonstrates async effects)
            OutlinedButton(
                onClick = onDelayedIncrement,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth(0.7f)
            ) {
                Text("Delayed Increment (+1 after 2s)")
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // State info
            Text(
                text = if (state.isLoading) "Loading..." else "Ready",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Preview with TCA store
 */
@Preview(showBackground = true)
@Composable
fun CounterScreenPreview() {
    MaterialTheme {
        CounterView(
            state = CounterState(count = 5, isLoading = false),
            onIncrement = {},
            onDecrement = {},
            onReset = {},
            onDelayedIncrement = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CounterScreenLoadingPreview() {
    MaterialTheme {
        CounterView(
            state = CounterState(count = 3, isLoading = true),
            onIncrement = {},
            onDecrement = {},
            onReset = {},
            onDelayedIncrement = {}
        )
    }
}

/**
 * Example of using rememberStore in a composable
 */
@Composable
fun CounterScreenWithRememberStore() {
    val (state, send) = rememberStore(
        initialState = CounterState.initial,
        reducer = CounterReducer()
    )
    
    CounterView(
        state = state,
        onIncrement = { send(CounterAction.Increment) },
        onDecrement = { send(CounterAction.Decrement) },
        onReset = { send(CounterAction.Reset) },
        onDelayedIncrement = { send(CounterAction.StartDelayedIncrement) }
    )
}
