# Kotlin TCA Template - Project Structure Guide

## Complete File Structure

```
kotlin-tca-template/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── kotlin/com/yourapp/
│   │   │   │   ├── MainActivity.kt
│   │   │   │   ├── Application.kt (optional - for Koin setup)
│   │   │   │   └── ui/theme/
│   │   │   │       ├── Theme.kt
│   │   │   │       ├── Type.kt
│   │   │   │       └── Color.kt
│   │   │   ├── AndroidManifest.xml
│   │   │   └── res/
│   │   └── test/
│   ├── build.gradle.kts
│   └── proguard-rules.pro
│
├── core/
│   ├── tca/
│   │   ├── src/
│   │   │   ├── main/kotlin/com/yourapp/core/tca/
│   │   │   │   ├── Reducer.kt
│   │   │   │   ├── Store.kt
│   │   │   │   └── compose/
│   │   │   │       └── ComposeIntegration.kt
│   │   │   └── test/kotlin/com/yourapp/core/tca/
│   │   │       ├── ReducerTest.kt
│   │   │       └── StoreTest.kt
│   │   └── build.gradle.kts
│   │
│   ├── models/
│   │   ├── src/
│   │   │   ├── main/kotlin/com/yourapp/core/models/
│   │   │   │   ├── User.kt
│   │   │   │   ├── Task.kt
│   │   │   │   └── Result.kt
│   │   │   └── test/kotlin/
│   │   └── build.gradle.kts
│   │
│   ├── features/
│   │   ├── src/
│   │   │   ├── main/kotlin/com/yourapp/core/features/
│   │   │   │   ├── counter/
│   │   │   │   │   ├── CounterFeature.kt
│   │   │   │   │   └── CounterAction.kt
│   │   │   │   ├── list/
│   │   │   │   │   └── ListFeature.kt
│   │   │   │   └── app/
│   │   │   │       └── AppFeature.kt
│   │   │   └── test/kotlin/com/yourapp/core/features/
│   │   │       └── counter/
│   │   │           └── CounterReducerTest.kt
│   │   └── build.gradle.kts
│   │
│   ├── ui/
│   │   ├── src/
│   │   │   ├── main/kotlin/com/yourapp/core/ui/
│   │   │   │   ├── counter/
│   │   │   │   │   └── CounterScreen.kt
│   │   │   │   ├── list/
│   │   │   │   │   └── ListScreen.kt
│   │   │   │   └── components/
│   │   │   │       ├── Button.kt
│   │   │   │       └── Card.kt
│   │   │   └── test/kotlin/
│   │   └── build.gradle.kts
│   │
│   ├── dependencies/
│   │   ├── src/
│   │   │   └── main/kotlin/com/yourapp/core/dependencies/
│   │   │       ├── ApiClient.kt
│   │   │       ├── Storage.kt
│   │   │       └── Analytics.kt
│   │   └── build.gradle.kts
│   │
│   └── dependencies-impl/
│       ├── src/
│       │   ├── main/kotlin/com/yourapp/core/dependencies/impl/
│       │   │   ├── ApiClientLive.kt
│       │   │   ├── StorageLive.kt
│       │   │   └── AnalyticsLive.kt
│       │   └── test/kotlin/
│       └── build.gradle.kts
│
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
│
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── .gitignore
└── README.md
```

## Module Dependencies Flow

```
app
 ├─> core:tca
 ├─> core:models
 ├─> core:features
 │    ├─> core:tca
 │    ├─> core:models
 │    └─> core:dependencies
 ├─> core:ui
 │    ├─> core:tca
 │    ├─> core:models
 │    └─> core:features
 ├─> core:dependencies
 └─> core:dependencies-impl
      ├─> core:dependencies
      └─> core:models
```

## Key Files to Create

### 1. Core TCA Files (Already Created)
- ✅ `Reducer.kt` - Core TCA reducer interface
- ✅ `Store.kt` - Store implementation
- ✅ `ComposeIntegration.kt` - Jetpack Compose integration

### 2. Example Feature (Already Created)
- ✅ `CounterFeature.kt` - Counter state, actions, and reducer
- ✅ `CounterScreen.kt` - Counter UI with Compose
- ✅ `CounterReducerTest.kt` - Tests for counter feature

### 3. App Files (Already Created)
- ✅ `MainActivity.kt` - Main activity
- ✅ `Theme.kt` - Material 3 theme
- ✅ `Type.kt` - Typography

### 4. Build Configuration (Already Created)
- ✅ `build.gradle.kts` (root)
- ✅ `settings.gradle.kts`
- ✅ `gradle.properties`
- ✅ `libs.versions.toml`
- ✅ `app/build.gradle.kts`
- ✅ `core/tca/build.gradle.kts`
- ✅ `core/features/build.gradle.kts`
- ✅ `core/ui/build.gradle.kts`
- ✅ `core/models/build.gradle.kts`

### 5. Additional Files Needed

#### AndroidManifest.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:theme="@style/Theme.KotlinTCATemplate">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:theme="@style/Theme.KotlinTCATemplate">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

#### .gitignore
```
# Built application files
*.apk
*.aar
*.ap_
*.aab

# Files for the ART/Dalvik VM
*.dex

# Java class files
*.class

# Generated files
bin/
gen/
out/
build/
.gradle/

# Gradle files
.gradle/
build/

# Local configuration file
local.properties

# IntelliJ
*.iml
.idea/
misc.xml
deploymentTargetDropDown.xml
render.experimental.xml

# Keystore files
*.jks
*.keystore

# Android Studio
.idea
.DS_Store
/captures
.externalNativeBuild
.cxx
```

## Getting Started Checklist

1. ✅ Clone/create project structure
2. ✅ Set up Gradle configuration
3. ✅ Create core TCA module
4. ✅ Implement example Counter feature
5. ⬜ Create AndroidManifest.xml
6. ⬜ Add app resources (icons, strings, themes)
7. ⬜ Sync Gradle
8. ⬜ Build and run

## Next Steps

### To add a new feature:

1. **Create Feature File** in `core/features/yourfeature/`
   ```kotlin
   data class YourState(...)
   sealed interface YourAction { ... }
   class YourReducer : Reducer<YourState, YourAction> { ... }
   ```

2. **Create UI File** in `core/ui/yourfeature/`
   ```kotlin
   @Composable
   fun YourScreen(store: Store<YourState, YourAction>) { ... }
   ```

3. **Write Tests** in `core/features/src/test/`
   ```kotlin
   class YourReducerTest { ... }
   ```

4. **Integrate in App**
   ```kotlin
   val store = Store(YourState.initial, YourReducer())
   YourScreen(store)
   ```

## Build Commands

```bash
# Build all modules
./gradlew build

# Run tests
./gradlew test

# Run specific module tests
./gradlew :core:features:test

# Install on device
./gradlew installDebug

# Clean build
./gradlew clean build
```

## Architecture Benefits

1. **Modularity**: Each module has a single responsibility
2. **Testability**: Pure reducers are easy to test
3. **Composability**: Features can be combined hierarchically
4. **Type Safety**: Strong typing catches errors at compile time
5. **Predictability**: Unidirectional data flow is easy to reason about
6. **Scalability**: Add new features without affecting existing code
