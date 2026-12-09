package io.github.kstvmx.pinset

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

private data class Section(val cat: Node, val leaves: List<Node>)

@Composable
fun PinsetApp(
    roots: List<Node>,
    pinned: Set<String>,
    statusSupported: Boolean,
    onPin: (Node) -> Unit,
) {
    var showAbout by rememberSaveable { mutableStateOf(false) }
    if (showAbout) {
        BackHandler { showAbout = false }
        AboutScreen(itemCount = roots.sumOf { it.children.size }, onBack = { showAbout = false })
    } else {
        HomeScreen(roots, pinned, statusSupported, onPin, onAbout = { showAbout = true })
    }
}

@Composable
private fun HomeScreen(
    roots: List<Node>,
    pinned: Set<String>,
    statusSupported: Boolean,
    onPin: (Node) -> Unit,
    onAbout: () -> Unit,
) {
    val ctx = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    var onlyPinned by rememberSaveable { mutableStateOf(false) }
    val expanded: SnapshotStateList<String> = rememberSaveable(
        saver = listSaver<SnapshotStateList<String>, String>(save = { it.toList() }, restore = { it.toMutableStateList() })
    ) { mutableStateListOf() }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val hint = stringResource(R.string.remove_hint)

    val q = query.trim()
    val filtering = q.isNotEmpty() || onlyPinned
    val sections = roots.mapNotNull { cat ->
        val leaves = cat.children.filter { it.matches(q) && (!onlyPinned || it.id in pinned) }
        if (leaves.isEmpty()) null else Section(cat, leaves)
    }
    val pinnedCount = roots.sumOf { cat -> cat.children.count { it.id in pinned } }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        ) {
            item(key = "header") { Header(onAbout) }
            item(key = "search") {
                SearchField(query, onChange = { query = it })
            }
            if (statusSupported) {
                item(key = "chips") {
                    Row(Modifier.padding(top = 12.dp, bottom = 8.dp)) {
                        FilterChip(
                            selected = !onlyPinned,
                            onClick = { onlyPinned = false },
                            label = { Text(stringResource(R.string.tab_all)) },
                        )
                        Spacer(Modifier.width(8.dp))
                        FilterChip(
                            selected = onlyPinned,
                            onClick = { onlyPinned = true },
                            label = { Text(stringResource(R.string.tab_pinned, pinnedCount)) },
                        )
                    }
                }
            }
            if (sections.isEmpty()) {
                item(key = "empty") {
                    Text(
                        stringResource(R.string.nothing_found),
                        modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            items(sections, key = { it.cat.id }) { s ->
                CategoryCard(
                    cat = s.cat,
                    leaves = s.leaves,
                    open = filtering || s.cat.id in expanded,
                    pinned = pinned,
                    onToggle = {
                        if (s.cat.id in expanded) expanded.remove(s.cat.id) else expanded.add(s.cat.id)
                    },
                    onPin = onPin,
                    onOpen = { Shortcuts.open(ctx, it) },
                    onPinnedTap = {
                        scope.launch {
                            snackbar.currentSnackbarData?.dismiss()
                            snackbar.showSnackbar(hint)
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun Header(onAbout: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.app_name),
            modifier = Modifier.weight(1f).padding(start = 4.dp),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Box {
            IconButton(onClick = { menu = true }) {
                Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.menu_more))
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_about)) },
                    onClick = { menu = false; onAbout() },
                )
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onChange: (String) -> Unit) {
    val container = MaterialTheme.colorScheme.surfaceVariant
    TextField(
        value = query,
        onValueChange = onChange,
        singleLine = true,
        placeholder = { Text(stringResource(R.string.search_hint)) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.clear))
                }
            }
        },
        shape = RoundedCornerShape(24.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = container,
            unfocusedContainerColor = container,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun CategoryCard(
    cat: Node,
    leaves: List<Node>,
    open: Boolean,
    pinned: Set<String>,
    onToggle: () -> Unit,
    onPin: (Node) -> Unit,
    onOpen: (Node) -> Unit,
    onPinnedTap: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val count = ctx.resources.getQuantityString(R.plurals.items_count, leaves.size, leaves.size)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = scheme.surface,
        border = BorderStroke(0.5.dp, scheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp).animateContentSize(),
    ) {
        Column {
            Row(
                Modifier.fillMaxWidth().clickable(onClick = onToggle).padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(painterResource(cat.icon), contentDescription = null, modifier = Modifier.size(40.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(cat.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                    Text(count, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                }
                Icon(
                    if (open) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = scheme.onSurfaceVariant,
                )
            }
            if (open) {
                leaves.forEach { leaf ->
                    HorizontalDivider(thickness = 0.5.dp, color = scheme.outlineVariant)
                    LeafRow(
                        leaf = leaf,
                        isPinned = leaf.id in pinned,
                        onOpen = { onOpen(leaf) },
                        onPin = { onPin(leaf) },
                        onPinnedTap = onPinnedTap,
                    )
                }
            }
        }
    }
}

/** Пункты без значка: название выровнено по названию категории (14 + 40 + 12 = 66 dp). */
@Composable
private fun LeafRow(
    leaf: Node,
    isPinned: Boolean,
    onOpen: () -> Unit,
    onPin: () -> Unit,
    onPinnedTap: () -> Unit,
) {
    val success = successColor()
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onOpen).heightIn(min = 52.dp).padding(start = 66.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
            Text(leaf.title, style = MaterialTheme.typography.bodyLarge)
            if (isPinned) {
                Text(stringResource(R.string.pinned_status), style = MaterialTheme.typography.bodySmall, color = success)
            }
        }
        if (isPinned) {
            FilledTonalIconButton(
                onClick = onPinnedTap,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = success.copy(alpha = 0.16f),
                    contentColor = success,
                ),
            ) {
                Icon(Icons.Default.Check, contentDescription = stringResource(R.string.pinned_desc))
            }
        } else {
            FilledTonalIconButton(onClick = onPin) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.pin_desc))
            }
        }
    }
}
