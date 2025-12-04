package com.yourapp.core.tca

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

/**
 * A Store is the runtime that powers your feature.
 * 
 * It holds the current state, processes actions through the reducer,
 * and executes effects. The UI observes the state and sends actions to the store.
 *
 * @param State The type representing the state
 * @param Action The type representing actions
 * @param initialState The starting state of the store
 * @param reducer The reducer that processes actions
 * @param coroutineContext The coroutine context for executing effects (defaults to Main)
 */
class Store<State, Action>(
    initialState: State,
    private val reducer: Reducer<State, Action>,
    coroutineContext: CoroutineContext = Dispatchers.Main + SupervisorJob()
) {
    private val scope = CoroutineScope(coroutineContext)
    
    private val _state = MutableStateFlow(initialState)
    
    /**
     * A StateFlow of the current state that can be observed by the UI
     */
    val state: StateFlow<State> = _state.asStateFlow()
    
    /**
     * The current state value
     */
    val currentState: State
        get() = _state.value
    
    private val actionQueue = ArrayDeque<Action>()
    private var isProcessing = false
    
    /**
     * Sends an action to the store.
     * 
     * The action will be processed by the reducer, updating the state
     * and potentially triggering effects.
     *
     * @param action The action to send
     */
    fun send(action: Action) {
        actionQueue.add(action)
        processNextAction()
    }
    
    private fun processNextAction() {
        if (isProcessing || actionQueue.isEmpty()) return
        
        isProcessing = true
        
        scope.launch {
            while (actionQueue.isNotEmpty()) {
                val action = actionQueue.removeFirst()
                val result = reducer.reduce(_state.value, action)
                
                _state.value = result.state
                
                // Launch effects
                result.effects.forEach { effect ->
                    launch {
                        effect.collect { actionFromEffect ->
                            send(actionFromEffect)
                        }
                    }
                }
            }
            
            isProcessing = false
        }
    }
    
    /**
     * Cancels all ongoing operations in this store
     */
    fun cancel() {
        scope.cancel()
    }
    
    /**
     * Creates a scoped view of this store for a child feature.
     * This allows parent features to embed child features.
     */
    fun <LocalState, LocalAction> scope(
        toLocalState: (State) -> LocalState,
        fromLocalAction: (LocalAction) -> Action
    ): Store<LocalState, LocalAction> {
        return ScopedStore(
            parentStore = this,
            toLocalState = toLocalState,
            fromLocalAction = fromLocalAction,
            scope = scope
        )
    }
}

/**
 * A scoped store that represents a view into a parent store.
 * Used for composing child features within parent features.
 */
private class ScopedStore<ParentState, ParentAction, LocalState, LocalAction>(
    private val parentStore: Store<ParentState, ParentAction>,
    private val toLocalState: (ParentState) -> LocalState,
    private val fromLocalAction: (LocalAction) -> ParentAction,
    private val scope: CoroutineScope
) : Store<LocalState, LocalAction>(
    initialState = toLocalState(parentStore.currentState),
    reducer = object : Reducer<LocalState, LocalAction> {
        override fun reduce(
            state: LocalState,
            action: LocalAction
        ): ReducerResult<LocalState, LocalAction> {
            // This reducer is never actually called; actions are forwarded to parent
            return ReducerResult.state(state)
        }
    }
) {
    init {
        scope.launch {
            parentStore.state.collect { parentState ->
                _state.value = toLocalState(parentState)
            }
        }
    }
    
    override fun send(action: LocalAction) {
        parentStore.send(fromLocalAction(action))
    }
}

/**
 * Helper class for testing stores.
 * Provides utilities for asserting state changes and testing effects.
 */
class TestStore<State, Action>(
    initialState: State,
    reducer: Reducer<State, Action>
) {
    private val store = Store(initialState, reducer)
    
    val state: State
        get() = store.currentState
    
    suspend fun send(action: Action) {
        store.send(action)
        // Give effects time to complete
        kotlinx.coroutines.delay(100)
    }
    
    fun assertState(expected: State) {
        require(store.currentState == expected) {
            "Expected state: $expected\nActual state: ${store.currentState}"
        }
    }
}
