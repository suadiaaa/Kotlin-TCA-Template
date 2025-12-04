package com.yourapp.core.features.counter

import com.yourapp.core.tca.Effect
import com.yourapp.core.tca.Reducer
import com.yourapp.core.tca.ReducerResult
import com.yourapp.core.tca.noEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow

/**
 * State for the Counter feature
 */
data class CounterState(
    val count: Int = 0,
    val isLoading: Boolean = false
) {
    companion object {
        val initial = CounterState()
    }
}

/**
 * Actions for the Counter feature
 */
sealed interface CounterAction {
    data object Increment : CounterAction
    data object Decrement : CounterAction
    data object Reset : CounterAction
    
    // Async actions
    data object StartDelayedIncrement : CounterAction
    data object DelayedIncrementCompleted : CounterAction
    
    // Delegate actions (for parent features)
    sealed interface Delegate : CounterAction {
        data class CountChanged(val newCount: Int) : Delegate
    }
}

/**
 * Reducer for the Counter feature
 */
class CounterReducer : Reducer<CounterState, CounterAction> {
    
    override fun reduce(
        state: CounterState,
        action: CounterAction
    ): ReducerResult<CounterState, CounterAction> {
        return when (action) {
            CounterAction.Increment -> {
                val newState = state.copy(count = state.count + 1)
                ReducerResult.stateAndEffect(
                    state = newState,
                    effect = delegateEffect(newState.count)
                )
            }
            
            CounterAction.Decrement -> {
                val newState = state.copy(count = state.count - 1)
                ReducerResult.stateAndEffect(
                    state = newState,
                    effect = delegateEffect(newState.count)
                )
            }
            
            CounterAction.Reset -> {
                ReducerResult.stateAndEffect(
                    state = state.copy(count = 0),
                    effect = delegateEffect(0)
                )
            }
            
            CounterAction.StartDelayedIncrement -> {
                ReducerResult.stateAndEffect(
                    state = state.copy(isLoading = true),
                    effect = delayedIncrementEffect()
                )
            }
            
            CounterAction.DelayedIncrementCompleted -> {
                val newState = state.copy(
                    count = state.count + 1,
                    isLoading = false
                )
                ReducerResult.stateAndEffect(
                    state = newState,
                    effect = delegateEffect(newState.count)
                )
            }
            
            is CounterAction.Delegate -> {
                // Delegate actions don't modify state
                ReducerResult.state(state)
            }
        }
    }
    
    private fun delayedIncrementEffect(): Effect<CounterAction> = flow {
        delay(2000) // Simulate async work
        emit(CounterAction.DelayedIncrementCompleted)
    }
    
    private fun delegateEffect(newCount: Int): Effect<CounterAction> = flow {
        emit(CounterAction.Delegate.CountChanged(newCount))
    }
}

/**
 * Dependencies for the Counter feature (if needed)
 */
interface CounterDependencies {
    // Add any dependencies here, e.g., analytics, preferences
    suspend fun logCountChange(newCount: Int)
}

/**
 * Enhanced reducer with dependencies
 */
class CounterReducerWithDependencies(
    private val dependencies: CounterDependencies
) : Reducer<CounterState, CounterAction> {
    
    private val baseReducer = CounterReducer()
    
    override fun reduce(
        state: CounterState,
        action: CounterAction
    ): ReducerResult<CounterState, CounterAction> {
        val result = baseReducer.reduce(state, action)
        
        // Add side effects for logging
        when (action) {
            CounterAction.Increment,
            CounterAction.Decrement,
            CounterAction.Reset,
            CounterAction.DelayedIncrementCompleted -> {
                val loggingEffect = flow<CounterAction> {
                    dependencies.logCountChange(result.state.count)
                }
                return result.copy(effects = result.effects + loggingEffect)
            }
            else -> return result
        }
    }
}
