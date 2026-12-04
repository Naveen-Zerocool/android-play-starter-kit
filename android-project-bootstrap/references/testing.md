# Testing

## Pyramid

| Level | Where | Tools | Covers |
|-------|-------|-------|--------|
| Unit (most) | `src/test` | JUnit 4, coroutines-test, Turbine, Truth | ViewModels, repositories, use cases, mappers |
| JVM UI / Robolectric | `src/test` | Robolectric + Compose UI test | Screen composables without an emulator |
| Instrumented | `src/androidTest` | AndroidX Test, Compose UI test, Hilt testing | Room DAOs, navigation, end-to-end flows |
| Screenshot (optional) | `src/screenshotTest` | Compose Preview Screenshot Testing | Visual regressions |

## Principles

- **Fakes over mocks.** Every repository interface gets a `FakeXxxRepository` (in `core/testing` for multi-module, in
  `app/src/test/.../data/repository/` for single-module) that is backed by a `MutableStateFlow`. Use MockK only for things you cannot fake.
- Inject dispatchers, and replace `Dispatchers.Main` with `MainDispatcherRule` (a `UnconfinedTestDispatcher`).
  **Create the ViewModel in `@Before`, not in a property initializer.** Property initializers run before JUnit rules,
  so `viewModelScope` would silently fall back to a real dispatcher and the tests would become racy.
- Compose tests use `androidx.compose.ui.test.junit4.v2.createComposeRule` (the v1 rule is deprecated). The v2 rule
  uses `StandardTestDispatcher`, so call `waitForIdle()` where effects must run before you assert.
- Test the ViewModel's `uiState` with Turbine (`viewModel.uiState.test { ... }`) or with `backgroundScope.launch { collect }`
  plus `runTest`.
- Test the stateless `XxxScreen(uiState, …)` overload, not the ViewModel-wired one: set the state, then assert on nodes using `onNodeWithText`
  and `onNodeWithContentDescription`.
- Test Room DAOs with `Room.inMemoryDatabaseBuilder` (instrumented, or Robolectric).
- Name tests `` `given X when Y then Z`() `` or `methodName_condition_expectedResult`.
- Every bug fix comes with a regression test.

## Example

```kotlin
class HomeViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()
    private val repository = FakeItemRepository()
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setUp() {
        viewModel = HomeViewModel(repository)
    }

    @Test
    fun `emits items from repository`() = runTest {
        viewModel.uiState.test {
            assertThat(awaitItem().isLoading).isTrue()
            repository.emit(listOf(sampleItem))
            assertThat(awaitItem().items).containsExactly(sampleItem)
        }
    }
}
```

## Commands

```
./gradlew testDebugUnitTest            # all JVM tests
./gradlew connectedDebugAndroidTest    # instrumented (needs device/emulator)
./gradlew :feature:home:testDebugUnitTest   # one module
```

The definition of done for any task is that the relevant tests are added or updated and `testDebugUnitTest` passes.
