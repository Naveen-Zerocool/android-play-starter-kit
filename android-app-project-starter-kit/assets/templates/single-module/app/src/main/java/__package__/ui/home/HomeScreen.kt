package {{PACKAGE}}.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import {{PACKAGE}}.R
import {{PACKAGE}}.domain.model.Item
import {{PACKAGE}}.ui.components.EmptyState
import {{PACKAGE}}.ui.theme.AppTheme
import {{PACKAGE}}.ui.theme.Dimens

/** Stateful entry point: obtains the ViewModel and collects its state. */
@Composable
fun HomeScreen(modifier: Modifier = Modifier, viewModel: HomeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        uiState = uiState,
        onAddItem = viewModel::onAddItem,
        onRefresh = viewModel::onRefresh,
        onErrorDismiss = viewModel::onErrorDismiss,
        modifier = modifier,
    )
}

/** Stateless screen: render [uiState], report events through callbacks. Preview and test this one. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onAddItem: (String) -> Unit,
    onRefresh: () -> Unit,
    onErrorDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val errorMessage = stringResource(R.string.home_error_generic)
    val currentOnErrorDismiss by rememberUpdatedState(onErrorDismiss)
    LaunchedEffect(uiState.showError) {
        if (uiState.showError) {
            snackbarHostState.showSnackbar(errorMessage)
            currentOnErrorDismiss()
        }
    }
    val newItemTitle = stringResource(R.string.home_new_item_title, uiState.items.size + 1)

    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.home_title)) },
                actions = {
                    IconButton(onClick = onRefresh, enabled = !uiState.isRefreshing) {
                        Icon(Icons.Filled.Refresh, contentDescription = stringResource(R.string.home_refresh))
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onAddItem(newItemTitle) }) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.home_add_item))
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        HomeContent(uiState = uiState, contentPadding = padding)
    }
}

@Composable
private fun HomeContent(uiState: HomeUiState, contentPadding: PaddingValues, modifier: Modifier = Modifier) {
    when {
        uiState.isLoading -> Box(modifier.fillMaxSize().padding(contentPadding), Alignment.Center) {
            CircularProgressIndicator()
        }

        uiState.items.isEmpty() -> EmptyState(
            message = stringResource(R.string.home_empty),
            modifier = modifier.padding(contentPadding),
        )

        else -> LazyColumn(modifier = modifier.fillMaxSize(), contentPadding = contentPadding) {
            items(uiState.items, key = { it.id }) { item ->
                ListItem(
                    supportingContent = item.description.takeIf { it.isNotBlank() }?.let { { Text(it) } },
                    modifier = Modifier.padding(horizontal = Dimens.SpaceXs),
                ) {
                    Text(item.title)
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun HomeScreenPreview() {
    AppTheme(dynamicColor = false) {
        HomeScreen(
            uiState = HomeUiState(
                isLoading = false,
                items = listOf(Item("1", "First item", "Description"), Item("2", "Second item", "")),
            ),
            onAddItem = {},
            onRefresh = {},
            onErrorDismiss = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun HomeScreenEmptyPreview() {
    AppTheme(dynamicColor = false) {
        HomeScreen(
            uiState = HomeUiState(isLoading = false),
            onAddItem = {},
            onRefresh = {},
            onErrorDismiss = {},
        )
    }
}
