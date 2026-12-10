package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Category
import com.example.data.model.CurrencyCode
import com.example.data.model.Product
import com.example.data.model.ProductFilterState
import com.example.data.model.SortOption
import com.example.data.model.StoreSettings
import com.example.ui.components.EmptyStateView
import com.example.ui.components.LuxuryProductCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepBronzeGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SoftGoldContainer

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CatalogScreen(
    allProducts: List<Product>,
    filteredProducts: List<Product>,
    categories: List<Category>,
    favoriteIds: Set<String>,
    searchQuery: String,
    filterState: ProductFilterState,
    sortOption: SortOption,
    selectedCurrency: CurrencyCode,
    storeSettings: StoreSettings,
    onSearchQueryChange: (String) -> Unit,
    onUpdateFilter: (ProductFilterState) -> Unit,
    onClearFilters: () -> Unit,
    onSortChange: (SortOption) -> Unit,
    onProductClick: (Product) -> Unit,
    onToggleFavorite: (Product) -> Unit,
    onQuickAddToCart: (Product) -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var showFilterSheet by remember { mutableStateOf(false) }
    var showSortSheet by remember { mutableStateOf(false) }

    val availableColors = remember(allProducts) {
        allProducts.flatMap { it.colors }.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    }
    val availableSizes = remember(allProducts) {
        allProducts.flatMap { it.sizes }.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header + Search + Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onBack != null) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("catalog_back_btn")) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "رجوع"
                            )
                        }
                    }
                    Text(
                        text = "جميع المنتجات (${filteredProducts.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                if (filterState.activeCount > 0 || searchQuery.isNotBlank()) {
                    TextButton(onClick = {
                        onSearchQueryChange("")
                        onClearFilters()
                    }) {
                        Text("مسح الكل", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("ابحث في جميع المنتجات...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Filled.Close, contentDescription = "مسح البحث")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = ChampagneGold,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("catalog_search_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = { showFilterSheet = true },
                    shape = RoundedCornerShape(14.dp),
                    color = if (filterState.activeCount > 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (filterState.activeCount > 0) ChampagneGold else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_filters_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        BadgedBox(
                            badge = {
                                if (filterState.activeCount > 0) {
                                    Badge(containerColor = MaterialTheme.colorScheme.primary, contentColor = ObsidianBlack) {
                                        Text("${filterState.activeCount}")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FilterList,
                                contentDescription = "تصفية",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "الفلاتر",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }

                Surface(
                    onClick = { showSortSheet = true },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_sort_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Sort,
                            contentDescription = "ترتيب",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = sortOption.labelAr,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        if (filteredProducts.isEmpty()) {
            EmptyStateView(
                icon = Icons.Filled.ShoppingBag,
                title = "لا توجد منتجات مطابقة",
                subtitle = "جرب تعديل كلمات البحث أو إزالة بعض الفلاتر لعرض جميع المنتجات.",
                actionLabel = "إعادة ضبط الفلاتر",
                onAction = {
                    onSearchQueryChange("")
                    onClearFilters()
                }
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 165.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp, top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredProducts, key = { it.id }) { product ->
                    LuxuryProductCard(
                        product = product,
                        currency = selectedCurrency,
                        settings = storeSettings,
                        isFavorite = favoriteIds.contains(product.id),
                        onClick = { onProductClick(product) },
                        onToggleFavorite = { onToggleFavorite(product) },
                        onQuickAdd = { onQuickAddToCart(product) }
                    )
                }
            }
        }
    }

    // Filter Modal Bottom Sheet
    if (showFilterSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var draft by remember(filterState) { mutableStateOf(filterState) }
        var minPriceText by remember(filterState) { mutableStateOf(filterState.minPriceSar?.toInt()?.toString().orEmpty()) }
        var maxPriceText by remember(filterState) { mutableStateOf(filterState.maxPriceSar?.toInt()?.toString().orEmpty()) }

        val previewCount = remember(allProducts, searchQuery, draft, minPriceText, maxPriceText) {
            val minVal = minPriceText.toDoubleOrNull()
            val maxVal = maxPriceText.toDoubleOrNull()
            val candidate = draft.copy(minPriceSar = minVal, maxPriceSar = maxVal)
            val q = searchQuery.trim().lowercase()
            allProducts.count { p ->
                val mq = q.isEmpty() || p.nameAr.lowercase().contains(q) || p.brand.lowercase().contains(q)
                val mc = candidate.categoryId == null || p.categoryId == candidate.categoryId
                val mo = !candidate.offersOnly || p.hasDiscount
                val ms = !candidate.inStockOnly || p.stock > 0L
                val mmin = candidate.minPriceSar == null || p.priceSar >= candidate.minPriceSar
                val mmax = candidate.maxPriceSar == null || p.priceSar <= candidate.maxPriceSar
                val mcol = candidate.selectedColor == null || p.colors.any { it.equals(candidate.selectedColor, true) }
                val msz = candidate.selectedSize == null || p.sizes.any { it.equals(candidate.selectedSize, true) }
                mq && mc && mo && ms && mmin && mmax && mcol && msz
            }
        }

        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("تصفية المنتجات", style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = {
                        draft = ProductFilterState()
                        minPriceText = ""
                        maxPriceText = ""
                    }) {
                        Text("إعادة ضبط", color = MaterialTheme.colorScheme.primary)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("العروض والتخفيضات فقط", style = MaterialTheme.typography.titleSmall)
                    Switch(
                        checked = draft.offersOnly,
                        onCheckedChange = { draft = draft.copy(offersOnly = it) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("المنتجات المتوفرة في المخزون فقط", style = MaterialTheme.typography.titleSmall)
                    Switch(
                        checked = draft.inStockOnly,
                        onCheckedChange = { draft = draft.copy(inStockOnly = it) }
                    )
                }

                Text("نطاق السعر (ر.س)", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = minPriceText,
                        onValueChange = { minPriceText = it.filter { c -> c.isDigit() } },
                        label = { Text("أقل سعر") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxPriceText,
                        onValueChange = { maxPriceText = it.filter { c -> c.isDigit() } },
                        label = { Text("أعلى سعر") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (categories.isNotEmpty()) {
                    Text("التصنيف", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = draft.categoryId == null,
                            onClick = { draft = draft.copy(categoryId = null) },
                            label = { Text("الكل") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                        categories.forEach { cat ->
                            FilterChip(
                                selected = draft.categoryId == cat.id,
                                onClick = {
                                    draft = draft.copy(categoryId = if (draft.categoryId == cat.id) null else cat.id)
                                },
                                label = { Text(cat.nameAr) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = ObsidianBlack
                                )
                            )
                        }
                    }
                }

                if (availableColors.isNotEmpty()) {
                    Text("اللون", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        availableColors.forEach { color ->
                            FilterChip(
                                selected = draft.selectedColor == color,
                                onClick = {
                                    draft = draft.copy(selectedColor = if (draft.selectedColor == color) null else color)
                                },
                                label = { Text(color) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = ObsidianBlack
                                )
                            )
                        }
                    }
                }

                if (availableSizes.isNotEmpty()) {
                    Text("المقاس / الحجم", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        availableSizes.forEach { size ->
                            FilterChip(
                                selected = draft.selectedSize == size,
                                onClick = {
                                    draft = draft.copy(selectedSize = if (draft.selectedSize == size) null else size)
                                },
                                label = { Text(size) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = ObsidianBlack
                                )
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showFilterSheet = false },
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("إلغاء")
                    }
                    Button(
                        onClick = {
                            onUpdateFilter(
                                draft.copy(
                                    minPriceSar = minPriceText.toDoubleOrNull(),
                                    maxPriceSar = maxPriceText.toDoubleOrNull()
                                )
                            )
                            showFilterSheet = false
                        },
                        modifier = Modifier.weight(2f).height(50.dp).testTag("apply_filters_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = ObsidianBlack
                        )
                    ) {
                        Text("تطبيق الفلاتر ($previewCount نتيجة)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Sort Modal Bottom Sheet
    if (showSortSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSortSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "ترتيب المنتجات حسب",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                SortOption.entries.forEach { option ->
                    val selected = option == sortOption
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSortChange(option)
                                showSortSheet = false
                            }
                            .padding(vertical = 14.dp)
                            .testTag("sort_option_${option.name}"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = option.labelAr,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                        if (selected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}
