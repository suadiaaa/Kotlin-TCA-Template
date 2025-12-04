# Kotlin-TCA-Template

A template project for building Android apps with Jetpack Compose and The Composable Architecture (TCA) pattern, featuring a modular structure for better maintainability and scalability.

## Features

- 📦 Multi-module Gradle project with modular architecture
- 🏗️ The Composable Architecture (TCA) pattern implementation
- 🎯 Android 14 (API 34) support with Material 3
- ✅ Includes test target setup
- 📱 Ready-to-use app structure
- 🔄 Kotlin Coroutines & Flow for reactive programming

## Architecture Overview

The template uses a modular architecture with clear separation of concerns:

```
┌─────────────────────────────────────────┐
│         External Dependencies           │
│  Compose, Coroutines, Koin, etc.       │
└─────────────────────────────────────────┘
                    ▼
┌─────────────────────────────────────────┐
│          Local Modules                  │
│                                         │
│  ┌──────────────────────────────────┐  │
│  │         :app                      │  │
│  └──────────────────────────────────┘  │
│              ▲                          │
│              │                          │
│  ┌───────────┴──────────────────────┐  │
│  │   :core:models                   │  │
│  │   :core:features                 │  │
│  │   :core:ui                       │  │
│  │   :core:dependencies             │  │
│  │   :core:dependencies-impl        │  │
│  └──────────────────────────────────┘  │
└─────────────────────────────────────────┘
```

### Module Structure

- **:app** - Main application module that ties everything together
- **:core:models** - Core data models and business logic
- **:core:features** - TCA features/reducers implementation
- **:core:ui** - Compose UI components and screens
- **:core:dependencies** - Dependency interfaces (similar to DependencyClients)
- **:core:dependencies-impl** - Live implementations of dependencies

## TCA Core Concepts (Kotlin)

### State
```kotlin
data class CounterState(
    val count: Int = 0,
    val isLoading: Boolean = false
)
```

### Action
```kotlin
sealed interface CounterAction {
    data object Increment : CounterAction
    data object Decrement : CounterAction
    data object Reset : CounterAction
}
```

### Reducer
```kotlin
class CounterReducer : Reducer<CounterState, CounterAction> {
    override fun reduce(
        state: CounterState,
        action: CounterAction
    ): ReducerResult<CounterState, CounterAction> {
        return when (action) {
            is CounterAction.Increment -> ReducerResult(
                state = state.copy(count = state.count + 1)
            )
            is CounterAction.Decrement -> ReducerResult(
                state = state.copy(count = state.count - 1)
            )
            is CounterAction.Reset -> ReducerResult(
                state = state.copy(count = 0)
            )
        }
    }
}
```

### Store
```kotlin
class Store<State, Action>(
    initialState: State,
    private val reducer: Reducer<State, Action>,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Main)
) {
    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<State> = _state.asStateFlow()
    
    fun send(action: Action) {
        scope.launch {
            val result = reducer.reduce(_state.value, action)
            _state.value = result.state
            result.effects.forEach { effect ->
                launch { effect.collect { send(it) } }
            }
        }
    }
}
```

## Getting Started

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- JDK 17 or later
- Android SDK 34
- Kotlin 1.9.0+

### Installation

1. Clone this template repository
2. Update `applicationId` in `app/build.gradle.kts`
3. Sync Gradle to fetch dependencies
4. Build and run the project

### Development Workflow

1. **Create an Android project** in Android Studio using this template
2. **Develop your app** with code organized as modules
3. **When adding a new feature**:
   - Create a new reducer in the `:core:features` module
   - Write tests in the corresponding test directory
   - You can build and test the features module independently
4. **When developing a new screen**:
   - Create a new Composable in the `:core:ui` module
   - Use `@Preview` to iterate on the UI without building the whole app

## Project Structure

```
kotlin-tca-template/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── AndroidManifest.xml
│   │   │   └── kotlin/
│   │   │       └── com/yourapp/
│   │   │           └── MainActivity.kt
│   │   └── test/
│   └── build.gradle.kts
├── core/
│   ├── models/
│   │   ├── src/main/kotlin/
│   │   └── build.gradle.kts
│   ├── features/
│   │   ├── src/
│   │   │   ├── main/kotlin/
│   │   │   └── test/kotlin/
│   │   └── build.gradle.kts
│   ├── ui/
│   │   ├── src/main/kotlin/
│   │   └── build.gradle.kts
│   ├── dependencies/
│   │   ├── src/main/kotlin/
│   │   └── build.gradle.kts
│   └── dependencies-impl/
│       ├── src/main/kotlin/
│       └── build.gradle.kts
├── gradle/
├── build.gradle.kts
└── settings.gradle.kts
```

## Testing

The template includes comprehensive testing support:

```kotlin
class CounterReducerTest {
    @Test
    fun `increment action increases count`() = runTest {
        val initialState = CounterState(count = 0)
        val reducer = CounterReducer()
        
        val result = reducer.reduce(initialState, CounterAction.Increment)
        
        assertEquals(1, result.state.count)
    }
}
```

## Dependencies

- **Jetpack Compose** - Modern UI toolkit
- **Kotlin Coroutines** - Asynchronous programming
- **Kotlin Flow** - Reactive streams
- **Koin** - Dependency injection
- **Compose Navigation** - Navigation component
- **Material 3** - Material Design components
- **JUnit 5** - Testing framework
- **Turbine** - Flow testing library

## Examples

Check out the `:app` module for example implementations:
- Counter feature with increment/decrement
- List feature with loading states
- Navigation between features
- Dependency injection setup

## Requirements

- Android 8.0 (API 26) or higher
- Kotlin 1.9.0+
- Gradle 8.0+

## License

MIT License - feel free to use this template for your projects!

## Acknowledgments

This template is inspired by:
- [SwiftUI-TCA-Template](https://github.com/suadiaaa/SwiftUI-TCA-Template) by suadiaaa
- [Swift Composable Architecture](https://github.com/pointfreeco/swift-composable-architecture) by Point-Free
- Kotlin Multiplatform architecture patterns

---

## 繁體中文

這是一個用於建立 Android 應用程式的專案模板，使用 Jetpack Compose 和 The Composable Architecture (TCA) 模式，具有模組化結構，提供更好的可維護性和擴充性。

### 功能特色

- 📦 具有模組化架構的多模組 Gradle 專案
- 🏗️ 實作 The Composable Architecture (TCA) 模式
- 🎯 支援 Android 14 (API 34) 與 Material 3
- ✅ 包含測試目標的設定
- 📱 可立即使用的應用程式結構
- 🔄 使用 Kotlin Coroutines 與 Flow 進行響應式編程

### 快速開始

1. 複製此模板專案
2. 在 `app/build.gradle.kts` 中更新 `applicationId`
3. 同步 Gradle 下載相依套件
4. 建置並執行專案

### 開發流程

1. **建立 Android 專案**：使用此模板在 Android Studio 中建立專案
2. **開發應用程式**：以模組方式組織程式碼
3. **新增功能時**：
   - 在 `:core:features` 模組中建立新的 reducer
   - 在對應的測試目錄中撰寫測試
   - 可以獨立建置和測試功能模組
4. **開發新畫面時**：
   - 在 `:core:ui` 模組中建立新的 Composable
   - 使用 `@Preview` 來反覆開發 UI，無需建置整個應用程式

### 系統需求

- Android 8.0 (API 26) 或更高版本
- Kotlin 1.9.0+
- Gradle 8.0+
