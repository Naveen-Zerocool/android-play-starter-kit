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
  `src/test/.../fake` for single-module) that is backed by a `MutableStateFlow`. Use MockK only for things you cannot fake.
- Inject dispatchers, and replace `Dispatchers.Main` with `MainDispatcherRule` (a `UnconfinedTestDispatcher`).
- Test the ViewModel's `uiState` with Turbine (`viewModel.uiState.test { ... }`) or with `backgroundScope.launch { collect }`
  plus `runTest`.
- Test the stateless `Screen` composables, not the Routes: set the state, then assert on nodes using `onNodeWithText`
  and `onNodeWithContentDescription`.
- Test Room DAOs with `Room.inMemoryDatabaseBuilder` (instrumented, or Robolectric).
- Name tests `` `given X when Y then Z`() `` or `methodName_condition_expectedResult`.
- Every bug fix comes with a regression test.

## Example

```kotlin
class HomeViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()
    private val repository = FakeItemRepository()

    @Test
    fun `emits items from repository`() = runTest {
        val viewModel = HomeViewModel(repository)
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
