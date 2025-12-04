package com.yourapp.core.tca

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/**
 * The core Reducer interface for TCA pattern.
 * 
 * A Reducer is responsible for transforming the current state into the next state
 * given an action, and can also produce effects (side effects) that may eventually
 * produce more actions.
 *
 * @param State The type representing the state of your feature
 * @param Action The type representing all possible actions in your feature
 */
interface Reducer<State, Action> {
    /**
     * Reduces the current state to a new state given an action.
     * 
     * @param state The current state
     * @param action The action to process
     * @return A ReducerResult containing the new state and any effects to run
     */
    fun reduce(state: State, action: Action): ReducerResult<State, Action>
}

/**
 * The result of a reducer operation.
 *
 * @param state The new state after reduction
 * @param effects A list of effects to execute (which may produce more actions)
 */
data class ReducerResult<State, Action>(
    val state: State,
    val effects: List<Effect<Action>> = emptyList()
) {
    companion object {
        /**
         * Creates a result with just a state change, no effects
         */
        fun <State, Action> state(state: State) = ReducerResult<State, Action>(
            state = state,
            effects = emptyList()
        )
        
        /**
         * Creates a result with state and a single effect
         */
        fun <State, Action> stateAndEffect(
            state: State,
            effect: Effect<Action>
        ) = ReducerResult(
            state = state,
            effects = listOf(effect)
        )
        
        /**
         * Creates a result with state and multiple effects
         */
        fun <State, Action> stateAndEffects(
            state: State,
            effects: List<Effect<Action>>
        ) = ReducerResult(
            state = state,
            effects = effects
        )
    }
}

/**
 * An Effect represents a side effect that can produce actions asynchronously.
 * Effects are executed by the Store and any actions they produce are fed back
 * into the reducer.
 */
typealias Effect<Action> = Flow<Action>

/**
 * Creates an empty effect (no side effects)
 */
fun <Action> noEffect(): Effect<Action> = emptyFlow()

/**
 * Combines multiple reducers into a single reducer.
 * This allows you to compose features together.
 */
fun <State, Action> combineReducers(
    vararg reducers: Reducer<State, Action>
): Reducer<State, Action> = object : Reducer<State, Action> {
    override fun reduce(state: State, action: Action): ReducerResult<State, Action> {
        var currentState = state
        val allEffects = mutableListOf<Effect<Action>>()
        
        reducers.forEach { reducer ->
            val result = reducer.reduce(currentState, action)
            currentState = result.state
            allEffects.addAll(result.effects)
        }
        
        return ReducerResult(currentState, allEffects)
    }
}

/**
 * Creates a scoped reducer that operates on a subset of the parent state.
 * This is useful for breaking down large features into smaller, composable pieces.
 */
fun <GlobalState, LocalState, GlobalAction, LocalAction> Reducer<LocalState, LocalAction>.pullback(
    toLocalState: (GlobalState) -> LocalState,
    toGlobalState: (GlobalState, LocalState) -> GlobalState,
    toLocalAction: (GlobalAction) -> LocalAction?,
    toGlobalAction: (LocalAction) -> GlobalAction
): Reducer<GlobalState, GlobalAction> = object : Reducer<GlobalState, GlobalAction> {
    override fun reduce(
        state: GlobalState,
        action: GlobalAction
    ): ReducerResult<GlobalState, GlobalAction> {
        val localAction = toLocalAction(action) ?: return ReducerResult.state(state)
        val localState = toLocalState(state)
        
        val localResult = this@pullback.reduce(localState, localAction)
        val newGlobalState = toGlobalState(state, localResult.state)
        
        val globalEffects = localResult.effects.map { effect ->
            effect.map { toGlobalAction(it) }
        }
        
        return ReducerResult(newGlobalState, globalEffects)
    }
}

/**
 * Extension function to map effects from one action type to another
 */
fun <A, B> Effect<A>.map(transform: (A) -> B): Effect<B> {
    return kotlinx.coroutines.flow.map { action ->
        transform(action)
    }
}
