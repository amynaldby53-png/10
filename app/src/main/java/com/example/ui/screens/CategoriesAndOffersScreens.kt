package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Sanitizer
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Category
import com.example.data.model.CurrencyCode
import com.example.data.model.Product
import com.example.data.model.StoreSettings
import com.example.ui.components.EmptyStateView
import com.example.ui.components.LuxuryProductCard
import com.example.ui.components.ProductArtwork
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonSale
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlayfairDisplayFontFamily

fun categoryVectorIcon(iconKey: String): ImageVector = when (iconKey.lowercase()) {
    "perfume_men", "perfume_women" -> Icons.Filled.AutoAwesome
    "cosmetics", "personal_care" -> Icons.Filled.Spa
    "watch_men", "watch_women" -> Icons.Filled.Watch
    "electronics" -> Icons.Filled.Devices
    "appliances" -> Icons.Filled.Kitchen
    "soap" -> Icons.Filled.Sanitizer
    else -> Icons.Filled.Category
}

@Composable
fun CategoriesScreen(
    categories: List<Category>,
    products: List<Product>,
    onCategorySelected: (Category) -> Unit,
    onViewAllProducts: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeCategories = categories.filter { it.active }
    val activeProducts = products.filter { it.active }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "تصنيفات المتجر",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "اختر القسم لتصفح المنتجات الفاخرة",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                onClick = onViewAllProducts,
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("categories_all_products_btn")
            ) {
                Text(
                    text = "كل المنتجات",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = ObsidianBlack,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                )
            }
        }

        if (activeCategories.isEmpty()) {
            EmptyStateView(
                icon = Icons.Filled.Category,
                title = "لا توجد تصنيفات متاحة حالياً",
                subtitle = "سيتم عرض أقسام المتجر فور إضافتها من لوحة التحكم."
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(activeCategories, key = { it.id }) { category ->
                    val count = activeProducts.count { it.categoryId == category.id }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(172.dp)
                            .clickable { onCategorySelected(category) }
                            .testTag("category_card_${category.id}"),
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            ProductArtwork(
                                imageKey = category.imageKey,
                                imageDataBase64 = null,
                                contentDescription = category.nameAr,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                ObsidianBlack.copy(alpha = 0.25f),
                                                ObsidianBlack.copy(alpha = 0.85f)
                                            )
                                        )
                                    )
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ObsidianBlack.copy(alpha = 0.72f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = categoryVectorIcon(category.iconKey),
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = category.nameAr,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (category.nameEn.isNotBlank()) {
                                    Text(
                                        text = category.nameEn,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = PlayfairDisplayFontFamily),
                                        color = ChampagneGold,
                                        maxLines = 1
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "$count منتج",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFE5DDD0)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OffersScreen(
    products: List<Product>,
    favoriteIds: Set<String>,
    selectedCurrency: CurrencyCode,
    storeSettings: StoreSettings,
    onProductClick: (Product) -> Unit,
    onToggleFavorite: (Product) -> Unit,
    onQuickAddToCart: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    var highToLow by remember { mutableStateOf(true) }

    val discountedProducts = remember(products, highToLow) {
        val list = products.filter { it.active && it.hasDiscount }
        if (highToLow) list.sortedByDescending { it.effectiveDiscountPercent }
        else list.sortedBy { it.effectiveDiscountPercent }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalOffer,
                        contentDescription = null,
                        tint = ChampagneGold
                    )
                    Text(
                        text = "العروض والتخفيضات الحصرية",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                }
                Text(
                    text = "${discountedProducts.size} منتج بأسعار مخفضة لفترة محدودة",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFD5CCB9)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = highToLow,
                        onClick = { highToLow = true },
                        label = { Text("الأعلى تخفيضاً") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChampagneGold,
                            selectedLabelColor = ObsidianBlack,
                            containerColor = Color(0xFF28241E),
                            labelColor = Color.White
                        ),
                        modifier = Modifier.testTag("offers_sort_high")
                    )
                    FilterChip(
                        selected = !highToLow,
                        onClick = { highToLow = false },
                        label = { Text("الأقل تخفيضاً") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChampagneGold,
                            selectedLabelColor = ObsidianBlack,
                            containerColor = Color(0xFF28241E),
                            labelColor = Color.White
                        ),
                        modifier = Modifier.testTag("offers_sort_low")
                    )
                }
            }
        }

        if (discountedProducts.isEmpty()) {
            EmptyStateView(
                icon = Icons.Filled.LocalOffer,
                title = "لا توجد عروض نشطة حالياً",
                subtitle = "تابعنا قريباً لأحدث التخفيضات والخصومات الحصرية من أمين الدبعي."
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 165.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(discountedProducts, key = { it.id }) { product ->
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
}
