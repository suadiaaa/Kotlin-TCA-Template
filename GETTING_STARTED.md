# Getting Started with Kotlin TCA Template

## Prerequisites

- **Android Studio Hedgehog (2023.1.1)** or later
- **JDK 17** or later
- **Android SDK 34**
- **Kotlin 1.9.0+**

## Installation Steps

### 1. Clone or Download the Repository

```bash
git clone https://github.com/suadiaaa/Kotlin-TCA-Template.git
cd Kotlin-TCA-Template
```

### 2. Open in Android Studio

1. Open Android Studio
2. Select **"Open"** from the welcome screen
3. Navigate to the cloned `Kotlin-TCA-Template` folder
4. Click **"OK"**

### 3. Sync Gradle

Android Studio should automatically start syncing Gradle. If not:
- Click **"File" → "Sync Project with Gradle Files"**
- Or click the elephant icon (🐘) in the toolbar

### 4. Update Package Name (Optional but Recommended)

Replace `com.yourapp` with your actual package name:

1. In Android Studio, right-click on the `com.yourapp` package
2. Select **"Refactor" → "Rename"**
3. Choose **"Rename Package"**
4. Enter your new package name (e.g., `com.mycompany.myapp`)
5. Click **"Refactor"**

Also update in these files:
- `app/build.gradle.kts` - change `namespace`
- `AndroidManifest.xml` - update package if needed

### 5. Build the Project

```bash
./gradlew build
```

Or in Android Studio:
- Click **"Build" → "Make Project"** (Ctrl+F9 / Cmd+F9)

### 6. Run the App

1. Connect an Android device or start an emulator
2. Click the **"Run"** button (▶️) or press Shift+F10
3. Select your device
4. The app should launch with the Counter example

## Project Structure Overview

```
Kotlin-TCA-Template/
├── app/                          # Main application module
│   ├── src/main/
│   │   ├── kotlin/com/yourapp/
│   │   │   ├── MainActivity.kt
│   │   │   └── ui/theme/        # Material 3 theming
│   │   ├── AndroidManifest.xml
│   │   └── res/                 # Resources
│   └── build.gradle.kts
│
├── core/
│   ├── tca/                     # TCA framework core
│   │   └── src/main/kotlin/.../tca/
│   │       ├── Reducer.kt
│   │       ├── Store.kt
│   │       └── compose/
│   │           └── ComposeIntegration.kt
│   │
│   ├── models/                  # Domain models
│   │   └── src/main/kotlin/.../models/
│   │       └── Task.kt
│   │
│   ├── features/                # Business logic (Reducers)
│   │   └── src/
│   │       ├── main/kotlin/.../features/
│   │       │   ├── counter/
│   │       │   │   └── CounterFeature.kt
│   │       │   └── list/
│   │       │       └── ListFeature.kt
│   │       └── test/            # Unit tests
│   │
│   ├── ui/                      # Compose UI components
│   │   └── src/main/kotlin/.../ui/
│   │       └── counter/
│   │           └── CounterScreen.kt
│   │
│   ├── dependencies/            # Dependency interfaces
│   └── dependencies-impl/       # Dependency implementations
│
├── gradle/
│   └── libs.versions.toml      # Version catalog
├── build.gradle.kts            # Root build file
├── settings.gradle.kts         # Module configuration
└── gradle.properties           # Gradle properties
```

## Quick Start: Creating Your First Feature

### Step 1: Define State and Actions

Create a new file in `core/features/src/main/kotlin/.../features/myfeature/`:

```kotlin
package com.yourapp.core.features.myfeature

data class MyFeatureState(
    val data: String = "",
    val isLoading: Boolean = false
)

sealed interface MyFeatureAction {
    data object LoadData : MyFeatureAction
    data class DataLoaded(val data: String) : MyFeatureAction
}
```

### Step 2: Create a Reducer

```kotlin
class MyFeatureReducer : Reducer<MyFeatureState, MyFeatureAction> {
    override fun reduce(
        state: MyFeatureState,
        action: MyFeatureAction
    ): ReducerResult<MyFeatureState, MyFeatureAction> {
        return when (action) {
            MyFeatureAction.LoadData -> ReducerResult.stateAndEffect(
                state = state.copy(isLoading = true),
                effect = loadDataEffect()
            )
            is MyFeatureAction.DataLoaded -> ReducerResult.state(
                state.copy(data = action.data, isLoading = false)
            )
        }
    }
    
    private fun loadDataEffect(): Effect<MyFeatureAction> = flow {
        delay(1000)
        emit(MyFeatureAction.DataLoaded("Hello TCA!"))
    }
}
```

### Step 3: Create the UI

Create in `core/ui/src/main/kotlin/.../ui/myfeature/`:

```kotlin
@Composable
fun MyFeatureScreen(store: Store<MyFeatureState, MyFeatureAction>) {
    val (state, send) = observeStore(store)
    
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (state.isLoading) {
            CircularProgressIndicator()
        } else {
            Text(state.data)
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(onClick = { send(MyFeatureAction.LoadData) }) {
            Text("Load Data")
        }
    }
}
```

### Step 4: Add to MainActivity

```kotlin
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val myFeatureStore = Store(
            initialState = MyFeatureState(),
            reducer = MyFeatureReducer()
        )
        
        setContent {
            KotlinTCATemplateTheme {
                MyFeatureScreen(store = myFeatureStore)
            }
        }
    }
}
```

## Testing Your Feature

Create a test file in `core/features/src/test/kotlin/.../features/myfeature/`:

```kotlin
class MyFeatureReducerTest {
    
    @Test
    fun `loadData sets isLoading to true`() = runTest {
        val initialState = MyFeatureState()
        val reducer = MyFeatureReducer()
        
        val result = reducer.reduce(initialState, MyFeatureAction.LoadData)
        
        assertTrue(result.state.isLoading)
    }
}
```

Run tests:
```bash
./gradlew test
```

## Common Tasks

### Build and Install

```bash
# Debug build
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug

# Build and install
./gradlew installDebug
```

### Run Tests

```bash
# All tests
./gradlew test

# Specific module
./gradlew :core:features:test
```

### Clean Build

```bash
./gradlew clean build
```

## Troubleshooting

### Gradle Sync Fails

1. Check your internet connection
2. Try **"File" → "Invalidate Caches / Restart"**
3. Delete `.gradle` and `.idea` folders, then reopen project

### Build Errors

1. Make sure you have JDK 17
2. Check Android SDK is installed (SDK 34)
3. Update Gradle wrapper: `./gradlew wrapper --gradle-version=8.0`

### Import Errors in Kotlin Files

1. Sync Gradle again
2. **"File" → "Sync Project with Gradle Files"**
3. Rebuild: **"Build" → "Rebuild Project"**

## Next Steps

1. Read the [IMPLEMENTATION_GUIDE.md](IMPLEMENTATION_GUIDE.md) for detailed patterns
2. Check [PROJECT_STRUCTURE.md](PROJECT_STRUCTURE.md) for architecture details
3. Explore the example Counter and List features
4. Start building your own features!

## Resources

- [Official Kotlin Documentation](https://kotlinlang.org/docs/home.html)
- [Jetpack Compose Documentation](https://developer.android.com/jetpack/compose)
- [Swift TCA (Original)](https://github.com/pointfreeco/swift-composable-architecture)
- [Kotlin Coroutines Guide](https://kotlinlang.org/docs/coroutines-guide.html)

## Need Help?

- Open an issue on GitHub
- Check existing issues for solutions
- Review the example implementations in the template

Happy coding! 🚀
