# Architecture (Google "Guide to app architecture", applied)

## Layers

```
UI layer        Composable screens  ←  ViewModel (exposes StateFlow<UiState>, receives events)
                                          │
Domain layer    UseCases (optional; only for logic reused by 2+ ViewModels or that combines repositories)
                                          │
Data layer      Repository interfaces → implementations → data sources (Room DAO, Retrofit API, DataStore)
```

- **Dependencies point inward/downward only.** The UI depends on domain/data interfaces, never on DAOs or Retrofit services.
- **The data layer is the single source of truth.** Offline-first: the repository reads from Room as a `Flow` and
  syncs the network into Room. The UI observes the database, not the network response.
- **Models**: network DTOs (`@Serializable`), database entities (`@Entity`) and domain/external models (plain
  immutable `data class`) are separate types, with mapper functions (`fun NetworkX.asEntity()`, `fun XEntity.asExternalModel()`).
  The UI only sees domain models.

## UI layer: unidirectional data flow (UDF)

```kotlin
data class HomeUiState(                     // or a sealed interface: Loading / Success / Error
    val isLoading: Boolean = true,
    val items: List<Item> = emptyList(),
    val errorMessage: String? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(repo: ItemRepository) : ViewModel() {
    val uiState: StateFlow<HomeUiState> = repo.observeItems()
        .map { HomeUiState(isLoading = false, items = it) }
        .catch { emit(HomeUiState(isLoading = false, errorMessage = it.message)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun onItemClick(id: String) { /* launch in viewModelScope */ }
}

@Composable                                              // stateful overload: wires the ViewModel
fun HomeScreen(onOpen: (String) -> Unit, modifier: Modifier = Modifier, viewModel: HomeViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(uiState = state, onItemClick = onOpen, modifier = modifier)
}

@Composable                                              // stateless overload: previewable, testable
fun HomeScreen(uiState: HomeUiState, onItemClick: (String) -> Unit, modifier: Modifier = Modifier) { /* UI */ }
```

Rules:
- Give each screen two overloads: a **stateful** `XxxScreen(viewModel = hiltViewModel())` that collects state, and a
  **stateless** `XxxScreen(uiState, onXxx…)`. Write previews and UI tests against the stateless one. The name
  `XxxRoute` is reserved for the `@Serializable` navigation key.
- The ViewModel exposes **one** `StateFlow<UiState>` and public functions for events. Never expose `MutableStateFlow`.
- Collect with `collectAsStateWithLifecycle()`. Use `stateIn(WhileSubscribed(5_000))`.
- Handle one-off effects (navigation, snackbars) as **state** that the UI consumes and then acknowledges, or as
  callbacks. Avoid `Channel`/`SharedFlow` events unless there is no alternative.
- Never pass a ViewModel down into child composables. Never use `Context` or `Activity` in a ViewModel (use
  `@ApplicationContext` in the data layer if you need it).

## Concurrency

- Use `suspend` for one-shot calls and `Flow` for streams. Main-safety is the responsibility of the data layer:
  data sources switch to an injected dispatcher (`@Dispatcher(IO)`). Never hardcode `Dispatchers.IO` in classes
  under test.
- Use `viewModelScope` in ViewModels. For work that must outlive the screen, use an injected
  `@ApplicationScope CoroutineScope` or WorkManager.
- Never use `GlobalScope`, `runBlocking` (outside tests) or `LiveData` in new code.

## Dependency injection (Hilt)

- Annotate the `Application` with `@HiltAndroidApp` and each Activity with `@AndroidEntryPoint`, and use `@HiltViewModel` for ViewModels.
- Bind interfaces with `@Binds` in `abstract` modules. Use `@Provides` only for third-party builders (Retrofit, Room, OkHttp).
- Install singletons in `SingletonComponent`. Put modules next to what they provide (`data/di`, `database/di`, `network/di`).
- Tests swap implementations with `@TestInstallIn` or by constructing the class with fakes directly (preferred for unit tests).

## Navigation (type-safe Navigation Compose)

```kotlin
@Serializable data object HomeRoute
@Serializable data class DetailRoute(val id: String)

fun NavGraphBuilder.homeScreen(onOpen: (String) -> Unit) = composable<HomeRoute> { HomeScreen(onOpen) }
fun NavController.navigateToDetail(id: String) = navigate(DetailRoute(id))
```

- Each feature keeps its key and extensions in `XxxNavigation.kt`: a `NavGraphBuilder.xxxScreen(...)` extension and a `NavController.navigateToXxx(...)` extension.
  The app module wires them together in `AppNavHost`.
- Pass only IDs in arguments, never whole objects. The destination's ViewModel reads them with `savedStateHandle.toRoute<DetailRoute>()`.

## Error handling

- Repositories either return `Result<T>` or throw domain exceptions that callers catch. Pick one approach per project
  and record it in an ADR. The template uses Kotlin `Result` for one-shot calls and `catch {}` for flows.
- Never swallow `CancellationException`. Rethrow it when you use `runCatching` inside coroutines (see the template's
  `suspendRunCatching`).

## Where to put new code (quick reference)

| Thing | Single-module | Multi-module |
|-------|---------------|--------------|
| Screen + ViewModel | `ui/<feature>/` | `feature/<feature>/` |
| Shared composable | `ui/components/` | `core/ui` (app-aware) or `core/designsystem` (pure UI kit) |
| Theme, colors, type | `ui/theme/` | `core/designsystem/theme/` |
| Domain model | `domain/model/` | `core/model` |
| Use case | `domain/usecase/` | `core/domain` (create it when needed) |
| Repository | `data/repository/` | `core/data` |
| Room entity / DAO | `data/local/` | `core/database` |
| Retrofit API / DTOs | `data/remote/` | `core/network` |
| Preferences | `data/prefs/` | `core/datastore` |
| Test fakes | `src/test/.../fake/` | `core/testing` |
