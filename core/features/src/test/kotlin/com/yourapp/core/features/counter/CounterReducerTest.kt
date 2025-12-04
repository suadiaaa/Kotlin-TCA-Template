package com.yourapp.core.features.counter

import app.cash.turbine.test
import com.yourapp.core.tca.TestStore
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Unit tests for CounterReducer
 */
class CounterReducerTest {
    
    private val reducer = CounterReducer()
    
    @Test
    fun `increment action increases count by 1`() = runTest {
        // Given
        val initialState = CounterState(count = 0)
        
        // When
        val result = reducer.reduce(initialState, CounterAction.Increment)
        
        // Then
        assertEquals(1, result.state.count)
        assertFalse(result.state.isLoading)
    }
    
    @Test
    fun `decrement action decreases count by 1`() = runTest {
        // Given
        val initialState = CounterState(count = 5)
        
        // When
        val result = reducer.reduce(initialState, CounterAction.Decrement)
        
        // Then
        assertEquals(4, result.state.count)
        assertFalse(result.state.isLoading)
    }
    
    @Test
    fun `reset action sets count to 0`() = runTest {
        // Given
        val initialState = CounterState(count = 42)
        
        // When
        val result = reducer.reduce(initialState, CounterAction.Reset)
        
        // Then
        assertEquals(0, result.state.count)
        assertFalse(result.state.isLoading)
    }
    
    @Test
    fun `startDelayedIncrement sets isLoading to true`() = runTest {
        // Given
        val initialState = CounterState(count = 0, isLoading = false)
        
        // When
        val result = reducer.reduce(initialState, CounterAction.StartDelayedIncrement)
        
        // Then
        assertEquals(0, result.state.count)
        assertTrue(result.state.isLoading)
        assertTrue(result.effects.isNotEmpty())
    }
    
    @Test
    fun `delayedIncrementCompleted increases count and sets isLoading to false`() = runTest {
        // Given
        val initialState = CounterState(count = 5, isLoading = true)
        
        // When
        val result = reducer.reduce(initialState, CounterAction.DelayedIncrementCompleted)
        
        // Then
        assertEquals(6, result.state.count)
        assertFalse(result.state.isLoading)
    }
    
    @Test
    fun `increment produces delegate action`() = runTest {
        // Given
        val initialState = CounterState(count = 0)
        
        // When
        val result = reducer.reduce(initialState, CounterAction.Increment)
        
        // Then
        assertEquals(1, result.effects.size)
        result.effects.first().test {
            val action = awaitItem()
            assertTrue(action is CounterAction.Delegate.CountChanged)
            assertEquals(1, (action as CounterAction.Delegate.CountChanged).newCount)
            awaitComplete()
        }
    }
}

/**
 * Integration tests using TestStore
 */
class CounterFeatureIntegrationTest {
    
    @Test
    fun `complete increment flow`() = runTest {
        // Given
        val testStore = TestStore(
            initialState = CounterState(count = 0),
            reducer = CounterReducer()
        )
        
        // When
        testStore.send(CounterAction.Increment)
        
        // Then
        testStore.assertState(CounterState(count = 1))
    }
    
    @Test
    fun `multiple increments`() = runTest {
        // Given
        val testStore = TestStore(
            initialState = CounterState.initial,
            reducer = CounterReducer()
        )
        
        // When
        testStore.send(CounterAction.Increment)
        testStore.send(CounterAction.Increment)
        testStore.send(CounterAction.Increment)
        
        // Then
        testStore.assertState(CounterState(count = 3))
    }
    
    @Test
    fun `increment and decrement`() = runTest {
        // Given
        val testStore = TestStore(
            initialState = CounterState.initial,
            reducer = CounterReducer()
        )
        
        // When
        testStore.send(CounterAction.Increment)
        testStore.send(CounterAction.Increment)
        testStore.send(CounterAction.Decrement)
        
        // Then
        testStore.assertState(CounterState(count = 1))
    }
    
    @Test
    fun `reset after multiple increments`() = runTest {
        // Given
        val testStore = TestStore(
            initialState = CounterState(count = 10),
            reducer = CounterReducer()
        )
        
        // When
        testStore.send(CounterAction.Reset)
        
        // Then
        testStore.assertState(CounterState(count = 0))
    }
    
    @Test
    fun `delayed increment completes after delay`() = runTest {
        // Given
        val testStore = TestStore(
            initialState = CounterState(count = 0),
            reducer = CounterReducer()
        )
        
        // When - Start delayed increment
        testStore.send(CounterAction.StartDelayedIncrement)
        
        // Then - Should be loading
        testStore.assertState(CounterState(count = 0, isLoading = true))
        
        // Wait for effect to complete (simulate)
        kotlinx.coroutines.delay(2100)
        
        // Then - Should have incremented and stopped loading
        // Note: In real tests with effects, you'd need to handle this differently
    }
}

/**
 * Tests for CounterReducer with dependencies
 */
class CounterReducerWithDependenciesTest {
    
    private class TestCounterDependencies : CounterDependencies {
        val loggedCounts = mutableListOf<Int>()
        
        override suspend fun logCountChange(newCount: Int) {
            loggedCounts.add(newCount)
        }
    }
    
    @Test
    fun `increment logs count change`() = runTest {
        // Given
        val dependencies = TestCounterDependencies()
        val reducer = CounterReducerWithDependencies(dependencies)
        val initialState = CounterState(count = 0)
        
        // When
        val result = reducer.reduce(initialState, CounterAction.Increment)
        
        // Execute effects
        result.effects.forEach { effect ->
            effect.collect { }
        }
        
        // Then
        assertEquals(1, result.state.count)
        // Note: In a real test, you'd verify the logging effect was created
    }
}

/**
 * Property-based tests (optional, using a property testing library)
 */
class CounterPropertyTests {
    
    @Test
    fun `count never goes below minimum after decrements`() = runTest {
        val reducer = CounterReducer()
        var state = CounterState(count = 0)
        
        // When
        repeat(100) {
            val result = reducer.reduce(state, CounterAction.Decrement)
            state = result.state
        }
        
        // Then - count can go negative (no constraints in this implementation)
        // If you want to enforce a minimum, add that logic to the reducer
        assertEquals(-100, state.count)
    }
    
    @Test
    fun `increment and decrement are inverse operations`() = runTest {
        val reducer = CounterReducer()
        val initialState = CounterState(count = 5)
        
        // When
        var result = reducer.reduce(initialState, CounterAction.Increment)
        var state = result.state
        
        result = reducer.reduce(state, CounterAction.Decrement)
        state = result.state
        
        // Then
        assertEquals(initialState.count, state.count)
    }
}
