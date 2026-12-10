package com.example.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.CurrencyCode
import com.example.data.model.CurrencyFormatter
import com.example.data.model.OrderStatus
import com.example.data.model.Product
import com.example.data.model.StoreSettings
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamSurfaceAlt
import com.example.ui.theme.CrimsonSale
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.DeepBronzeGold
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.SoftGoldContainer

@Composable
fun AldabaiMonogramCrest(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    darkBackdrop: Boolean = true
) {
    val bgColor = if (darkBackdrop) ObsidianBlack else SoftGoldContainer
    val goldBrush = Brush.linearGradient(
        colors = listOf(Color(0xFFE7CA8B), ChampagneGold, DeepBronzeGold)
    )
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(bgColor)
            .border(1.2.dp, ChampagneGold.copy(alpha = 0.7f), RoundedCornerShape(size * 0.28f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.16f)) {
            val w = this.size.width
            val h = this.size.height
            val strokeWidth = w * 0.09f

            // Diamond 4-point star accent at top center
            val starCx = w * 0.5f
            val starCy = h * 0.13f
            val starR = w * 0.08f
            val starPath = Path().apply {
                moveTo(starCx, starCy - starR)
                lineTo(starCx + starR * 0.38f, starCy - starR * 0.38f)
                lineTo(starCx + starR, starCy)
                lineTo(starCx + starR * 0.38f, starCy + starR * 0.38f)
                lineTo(starCx, starCy + starR)
                lineTo(starCx - starR * 0.38f, starCy + starR * 0.38f)
                lineTo(starCx - starR, starCy)
                lineTo(starCx - starR * 0.38f, starCy - starR * 0.38f)
                close()
            }
            drawPath(starPath, brush = goldBrush)

            // Stylized interlocking 'A' on left
            val aPath = Path().apply {
                moveTo(w * 0.10f, h * 0.86f)
                lineTo(w * 0.34f, h * 0.28f)
                lineTo(w * 0.58f, h * 0.86f)
            }
            drawPath(
                path = aPath,
                brush = goldBrush,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Flowing gold ribbon bridge across A into D
            val ribbon = Path().apply {
                moveTo(w * 0.17f, h * 0.66f)
                cubicTo(w * 0.34f, h * 0.56f, w * 0.45f, h * 0.78f, w * 0.60f, h * 0.62f)
            }
            drawPath(
                path = ribbon,
                brush = goldBrush,
                style = Stroke(width = strokeWidth * 0.85f, cap = StrokeCap.Round)
            )

            // Stylized 'D' on right
            val dPath = Path().apply {
                moveTo(w * 0.56f, h * 0.29f)
                lineTo(w * 0.56f, h * 0.85f)
                cubicTo(w * 0.94f, h * 0.85f, w * 0.94f, h * 0.29f, w * 0.56f, h * 0.29f)
            }
            drawPath(
                path = dPath,
                brush = goldBrush,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Subtle base underline accent
            drawLine(
                brush = goldBrush,
                start = Offset(w * 0.24f, h * 0.94f),
                end = Offset(w * 0.76f, h * 0.94f),
                strokeWidth = strokeWidth * 0.45f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun AldabaiBrandWordmark(
    modifier: Modifier = Modifier,
    crestSize: Dp = 42.dp,
    centered: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (centered) Arrangement.Center else Arrangement.Start
    ) {
        AldabaiMonogramCrest(size = crestSize)
        Spacer(modifier = Modifier.width(10.dp))
        Column(
            horizontalAlignment = if (centered) Alignment.Start else Alignment.Start
        ) {
            Text(
                text = "أمين الدبعي",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )
            Text(
                text = "AMEEN ALDABAI",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.6.sp,
                    fontSize = 10.sp
                ),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
        }
    }
}

fun resolveLocalDrawableRes(imageKey: String): Int {
    return when (imageKey.lowercase()) {
        "banner_watches", "watch_men", "watch_women" -> R.drawable.img_banner_watches_1796778008921
        "luxury_cosmetics", "cosmetics", "personal_care", "soap" -> R.drawable.img_luxury_cosmetics_1796778008608
        "luxury_appliances", "electronics", "appliances" -> R.drawable.img_luxury_appliances_1796778009829
        else -> R.drawable.img_banner_perfumes_1796778008203
    }
}

@Composable
fun ProductArtwork(
    imageKey: String,
    imageDataBase64: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val decodedBitmap = remember(imageDataBase64) {
        if (!imageDataBase64.isNullOrBlank()) {
            try {
                val bytes = Base64.decode(imageDataBase64, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            } catch (_: Exception) {
                null
            }
        } else null
    }

    when {
        decodedBitmap != null -> {
            Image(
                bitmap = decodedBitmap,
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale
            )
        }
        imageKey.startsWith("http://") || imageKey.startsWith("https://") -> {
            AsyncImage(
                model = imageKey,
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale,
                error = painterResource(id = R.drawable.img_banner_perfumes_1796778008203),
                placeholder = painterResource(id = R.drawable.img_banner_perfumes_1796778008203)
            )
        }
        else -> {
            Image(
                painter = painterResource(id = resolveLocalDrawableRes(imageKey)),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale
            )
        }
    }
}

@Composable
fun LuxuryProductCard(
    product: Product,
    currency: CurrencyCode,
    settings: StoreSettings,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onQuickAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.05f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                ProductArtwork(
                    imageKey = product.imageKey,
                    imageDataBase64 = product.imageDataBase64,
                    contentDescription = product.nameAr,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                if (product.hasDiscount) {
                    Surface(
                        color = CrimsonSale,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "-${product.effectiveDiscountPercent}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.88f))
                        .testTag("favorite_btn_${product.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isFavorite) "إزالة من المفضلة" else "إضافة إلى المفضلة",
                        tint = if (isFavorite) CrimsonSale else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = product.brand,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = PlayfairDisplayFontFamily,
                    letterSpacing = 0.8.sp
                ),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = product.nameAr,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(40.dp)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = ChampagneGold,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = String.format(java.util.Locale.US, "%.1f", product.rating),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (product.stock <= 0L) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "• نفد",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrimsonSale
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = CurrencyFormatter.format(product.priceSar, currency, settings),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (product.oldPriceSar != null && product.oldPriceSar > product.priceSar) {
                        Text(
                            text = CurrencyFormatter.format(product.oldPriceSar, currency, settings),
                            style = MaterialTheme.typography.labelSmall.copy(
                                textDecoration = TextDecoration.LineThrough
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    } else {
                        Spacer(modifier = Modifier.height(14.dp))
                    }
                }

                Surface(
                    onClick = onQuickAdd,
                    enabled = product.stock > 0L,
                    shape = CircleShape,
                    color = if (product.stock > 0L) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(38.dp)
                        .testTag("add_cart_btn_${product.id}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "إضافة إلى السلة",
                            tint = if (product.stock > 0L) ObsidianBlack else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CurrencyPillBar(
    selected: CurrencyCode,
    onSelect: (CurrencyCode) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CurrencyCode.entries.forEach { code ->
            val isSelected = code == selected
            Surface(
                onClick = { onSelect(code) },
                shape = RoundedCornerShape(50),
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.testTag("currency_chip_${code.code}")
            ) {
                Text(
                    text = "${code.code} (${code.symbolAr})",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (isSelected) ObsidianBlack else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
fun OrderStatusPill(statusCode: String, modifier: Modifier = Modifier) {
    val status = OrderStatus.fromCode(statusCode)
    val (bg, fg) = when (status) {
        OrderStatus.PENDING -> Color(0xFF332610) to AmberWarning
        OrderStatus.CONFIRMED -> SoftGoldContainer to ChampagneGold
        OrderStatus.PREPARING -> Color(0xFF17273D) to Color(0xFF7CB4FA)
        OrderStatus.SHIPPED -> Color(0xFF132D3B) to Color(0xFF64D2FF)
        OrderStatus.DELIVERED -> EmeraldSoft to EmeraldSuccess
        OrderStatus.CANCELLED -> CrimsonSoft to CrimsonSale
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Text(
            text = status.labelAr,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = fg,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = ObsidianBlack
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(actionLabel, fontWeight = FontWeight.Bold)
            }
        }
    }
}
