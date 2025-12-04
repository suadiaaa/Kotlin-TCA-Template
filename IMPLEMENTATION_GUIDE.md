# Kotlin TCA Template - Implementation Guide

## Quick Start

### 1. Setting Up Your Project

1. **Create a new Android Studio project** or clone this template
2. **Copy all files** from this template to your project directory
3. **Update package names**: Replace `com.yourapp` with your actual package name in all files
4. **Sync Gradle**: Run `./gradlew build` or sync in Android Studio

### 2. Understanding the Architecture

The Kotlin TCA Template follows the same principles as Swift's TCA:

#### Core Components

```kotlin
// 1. State - What data your feature needs
data class FeatureState(
    val data: String = "",
    val isLoading: Boolean = false
)

// 2. Action - Events that can happen
sealed interface FeatureAction {
    data object ButtonTapped : FeatureAction
    data class DataLoaded(val data: String) : FeatureAction
}

// 3. Reducer - How state changes in response to actions
class FeatureReducer : Reducer<FeatureState, FeatureAction> {
    override fun reduce(
        state: FeatureState,
        action: FeatureAction
    ): ReducerResult<FeatureState, FeatureAction> {
        return when (action) {
            FeatureAction.ButtonTapped -> ReducerResult.state(
                state.copy(isLoading = true)
            )
            is FeatureAction.DataLoaded -> ReducerResult.state(
                state.copy(data = action.data, isLoading = false)
            )
        }
    }
}

// 4. Store - Runtime that powers the feature
val store = Store(
    initialState = FeatureState(),
    reducer = FeatureReducer()
)
```

## Comparison: Swift TCA vs Kotlin TCA

### State Definition

**Swift TCA:**
```swift
struct CounterState: Equatable {
    var count = 0
    var isLoading = false
}
```

**Kotlin TCA:**
```kotlin
data class CounterState(
    val count: Int = 0,
    val isLoading: Boolean = false
)
```

### Action Definition

**Swift TCA:**
```swift
enum CounterAction {
    case increment
    case decrement
    case reset
}
```

**Kotlin TCA:**
```kotlin
sealed interface CounterAction {
    data object Increment : CounterAction
    data object Decrement : CounterAction
    data object Reset : CounterAction
}
```

### Reducer Definition

**Swift TCA:**
```swift
struct CounterReducer: Reducer {
    func reduce(
        into state: inout CounterState,
        action: CounterAction
    ) -> Effect<CounterAction> {
        switch action {
        case .increment:
            state.count += 1
            return .none
        case .decrement:
            state.count -= 1
            return .none
        case .reset:
            state.count = 0
            return .none
        }
    }
}
```

**Kotlin TCA:**
```kotlin
class CounterReducer : Reducer<CounterState, CounterAction> {
    override fun reduce(
        state: CounterState,
        action: CounterAction
    ): ReducerResult<CounterState, CounterAction> {
        return when (action) {
            CounterAction.Increment -> ReducerResult.state(
                state.copy(count = state.count + 1)
            )
            CounterAction.Decrement -> ReducerResult.state(
                state.copy(count = state.count - 1)
            )
            CounterAction.Reset -> ReducerResult.state(
                state.copy(count = 0)
            )
        }
    }
}
```

### View/UI Definition

**Swift TCA (SwiftUI):**
```swift
struct CounterView: View {
    let store: StoreOf<CounterReducer>
    
    var body: some View {
        WithViewStore(store, observe: { $0 }) { viewStore in
            VStack {
                Text("\\(viewStore.count)")
                Button("Increment") {
                    viewStore.send(.increment)
                }
            }
        }
    }
}
```

**Kotlin TCA (Jetpack Compose):**
```kotlin
@Composable
fun CounterScreen(store: Store<CounterState, CounterAction>) {
    val (state, send) = observeStore(store)
    
    Column {
        Text("${state.count}")
        Button(onClick = { send(CounterAction.Increment) }) {
            Text("Increment")
        }
    }
}
```

## Advanced Patterns

### 1. Handling Side Effects (Async Operations)

**Swift TCA:**
```swift
case .loadData:
    return .run { send in
        let data = try await apiClient.fetchData()
        await send(.dataLoaded(data))
    }
```

**Kotlin TCA:**
```kotlin
ListAction.LoadData -> ReducerResult.stateAndEffect(
    state = state.copy(isLoading = true),
    effect = flow {
        val data = apiClient.fetchData()
        emit(ListAction.DataLoaded(data))
    }
)
```

### 2. Composing Features

**Swift TCA:**
```swift
struct AppState {
    var counter: CounterState
    var list: ListState
}

enum AppAction {
    case counter(CounterAction)
    case list(ListAction)
}

struct AppReducer: Reducer {
    var body: some ReducerOf<Self> {
        Scope(state: \\.counter, action: /AppAction.counter) {
            CounterReducer()
        }
        Scope(state: \\.list, action: /AppAction.list) {
            ListReducer()
        }
    }
}
```

**Kotlin TCA:**
```kotlin
data class AppState(
    val counter: CounterState = CounterState.initial,
    val list: ListState = ListState.initial
)

sealed interface AppAction {
    data class Counter(val action: CounterAction) : AppAction
    data class List(val action: ListAction) : AppAction
}

class AppReducer : Reducer<AppState, AppAction> {
    private val counterReducer = CounterReducer()
    private val listReducer = ListReducer()
    
    override fun reduce(
        state: AppState,
        action: AppAction
    ): ReducerResult<AppState, AppAction> {
        return when (action) {
            is AppAction.Counter -> {
                val result = counterReducer.reduce(state.counter, action.action)
                ReducerResult(
                    state = state.copy(counter = result.state),
                    effects = result.effects.map { it.map { AppAction.Counter(it) } }
                )
            }
            is AppAction.List -> {
                val result = listReducer.reduce(state.list, action.action)
                ReducerResult(
                    state = state.copy(list = result.state),
                    effects = result.effects.map { it.map { AppAction.List(it) } }
                )
            }
        }
    }
}
```

### 3. Testing

**Swift TCA:**
```swift
@Test func incrementFlow() async {
    let store = TestStore(initialState: CounterState()) {
        CounterReducer()
    }
    
    await store.send(.increment) {
        $0.count = 1
    }
}
```

**Kotlin TCA:**
```kotlin
@Test
fun `increment flow`() = runTest {
    val testStore = TestStore(
        initialState = CounterState(),
        reducer = CounterReducer()
    )
    
    testStore.send(CounterAction.Increment)
    testStore.assertState(CounterState(count = 1))
}
```

## Module Organization

### Recommended Structure

```
Your Android App
├── :app                      (Main app module)
├── :core:tca                 (TCA framework)
├── :core:models              (Domain models)
├── :core:features            (Business logic / Reducers)
│   ├── counter/
│   ├── list/
│   └── auth/
├── :core:ui                  (Compose UI components)
│   ├── counter/
│   ├── list/
│   └── auth/
├── :core:dependencies        (Dependency interfaces)
└── :core:dependencies-impl   (Dependency implementations)
```

### Benefits of Modular Structure

1. **Isolation**: Each feature can be developed independently
2. **Testing**: Test features without building the entire app
3. **Reusability**: Share features across different apps
4. **Build Time**: Parallel builds and incremental compilation
5. **Clear Dependencies**: Explicit module dependencies

## Best Practices

### 1. State Design
- Keep state immutable (use `data class` with `val`)
- Use `copy()` to create new states
- Group related state in nested data classes

### 2. Action Design
- Use `sealed interface` for exhaustive when expressions
- Include data with actions using `data class`
- Separate user actions from system actions

### 3. Reducer Design
- Keep reducers pure (no side effects in reduce function)
- Return effects for async operations
- Use separate reducers for different concerns

### 4. Effect Management
- Use Kotlin Flow for effects
- Handle errors within effects
- Cancel ongoing effects when appropriate

### 5. Testing Strategy
- Test reducers in isolation (pure functions)
- Use TestStore for integration tests
- Mock dependencies for unit tests

## Migration from Swift TCA

If you're migrating from Swift TCA:

1. **States**: `struct` → `data class`
2. **Actions**: `enum` → `sealed interface`
3. **Reducers**: `Reducer protocol` → `Reducer<State, Action> interface`
4. **Effects**: `Effect<Action>` → `Flow<Action>`
5. **Store**: `Store<State, Action>` → `Store<State, Action>`
6. **Views**: `SwiftUI` → `Jetpack Compose`

## Common Patterns

### Loading States
```kotlin
data class FeatureState(
    val data: List<Item>? = null,
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val isEmpty: Boolean get() = data?.isEmpty() == true
    val hasError: Boolean get() = error != null
}
```

### Navigation
```kotlin
sealed interface FeatureAction {
    sealed interface Delegate : FeatureAction {
        data class NavigateTo(val destination: Screen) : Delegate
    }
}
```

### Pagination
```kotlin
data class ListState(
    val items: List<Item> = emptyList(),
    val page: Int = 0,
    val hasMore: Boolean = true,
    val isLoadingMore: Boolean = false
)
```

## Resources

- [Original Swift TCA](https://github.com/pointfreeco/swift-composable-architecture)
- [Point-Free Videos](https://www.pointfree.co)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)

## Support

For questions and discussions:
- Open an issue on GitHub
- Check the examples in the `:app` module
- Review the test files for usage patterns
