package com.yourapp.core.tca.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yourapp.core.tca.Reducer
import com.yourapp.core.tca.Store
import kotlinx.coroutines.Dispatchers

/**
 * A ViewModel wrapper around a TCA Store.
 * This integrates the TCA pattern with Android's ViewModel lifecycle.
 */
class StoreViewModel<State, Action>(
    initialState: State,
    reducer: Reducer<State, Action>
) : ViewModel() {
    
    val store = Store(
        initialState = initialState,
        reducer = reducer,
        coroutineContext = viewModelScope.coroutineContext + Dispatchers.Main
    )
    
    override fun onCleared() {
        super.onCleared()
        store.cancel()
    }
}

/**
 * Creates a factory for StoreViewModel
 */
class StoreViewModelFactory<State, Action>(
    private val initialState: State,
    private val reducer: Reducer<State, Action>
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return StoreViewModel(initialState, reducer) as T
    }
}

/**
 * Composable function to remember and observe a TCA Store.
 * 
 * This creates a store that survives recomposition and provides
 * the current state and a send function to dispatch actions.
 *
 * @param initialState The initial state of the store
 * @param reducer The reducer for processing actions
 * @return Pair of current state and send function
 */
@Composable
fun <State, Action> rememberStore(
    initialState: State,
    reducer: Reducer<State, Action>
): Pair<State, (Action) -> Unit> {
    val viewModel: StoreViewModel<State, Action> = viewModel(
        factory = StoreViewModelFactory(initialState, reducer)
    )
    
    val state by viewModel.store.state.collectAsState()
    
    return state to { action -> viewModel.store.send(action) }
}

/**
 * Composable function to observe an existing Store.
 * 
 * @param store The store to observe
 * @return Pair of current state and send function
 */
@Composable
fun <State, Action> observeStore(
    store: Store<State, Action>
): Pair<State, (Action) -> Unit> {
    val state by store.state.collectAsState()
    return state to { action -> store.send(action) }
}

/**
 * A Composable wrapper that provides a scoped view of a store.
 * Useful for embedding child features in parent features.
 */
@Composable
fun <ParentState, ParentAction, LocalState, LocalAction> StoreScope(
    store: Store<ParentState, ParentAction>,
    toLocalState: (ParentState) -> LocalState,
    fromLocalAction: (LocalAction) -> ParentAction,
    content: @Composable (Store<LocalState, LocalAction>) -> Unit
) {
    val scopedStore = remember(store) {
        store.scope(
            toLocalState = toLocalState,
            fromLocalAction = fromLocalAction
        )
    }
    
    content(scopedStore)
}

/**
 * Effect hook to handle disposable effects in TCA
 */
@Composable
fun <Action> EffectHandler(
    key: Any? = Unit,
    effect: () -> kotlinx.coroutines.flow.Flow<Action>,
    onAction: (Action) -> Unit
) {
    DisposableEffect(key) {
        val job = kotlinx.coroutines.CoroutineScope(Dispatchers.Main).launch {
            effect().collect { action ->
                onAction(action)
            }
        }
        
        onDispose {
            job.cancel()
        }
    }
}

/**
 * Helper composable to create a preview-friendly store
 */
@Composable
fun <State, Action> previewStore(
    initialState: State,
    reducer: Reducer<State, Action>
): Store<State, Action> {
    return remember {
        Store(initialState, reducer)
    }
}
