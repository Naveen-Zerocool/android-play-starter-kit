package {{PACKAGE}}.core.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import {{PACKAGE}}.core.designsystem.theme.Dimens
import {{PACKAGE}}.core.model.Item

/** Renders a domain [Item]. Lives in core:ui because it knows domain models (designsystem must not). */
@Composable
fun ItemListItem(item: Item, modifier: Modifier = Modifier) {
    ListItem(
        supportingContent = item.description.takeIf { it.isNotBlank() }?.let { { Text(it) } },
        modifier = modifier.padding(horizontal = Dimens.SpaceXs),
    ) {
        Text(item.title)
    }
}
