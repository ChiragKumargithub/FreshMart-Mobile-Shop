package com.example.freshmartshop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.freshmartshop.ui.theme.MobileShopTheme
import java.text.NumberFormat
import java.util.Locale

data class Product(
    val id: Int,
    val name: String,
    val description: String,
    val price: Double,
    val imageRes: Int
)

private val shopProducts = listOf(
    Product(1, "Organic Apples", "1 kg fresh red apples", 4.99, R.drawable.product_apples),
    Product(2, "Whole Grain Bread", "Soft bakery bread loaf", 3.49, R.drawable.product_bread),
    Product(3, "Fresh Milk", "2 L calcium-rich milk", 5.29, R.drawable.product_milk),
    Product(4, "Coffee Beans", "Premium roasted beans", 8.99, R.drawable.product_coffee),
    Product(5, "Chocolate Box", "Assorted gift chocolates", 7.49, R.drawable.product_chocolate),
    Product(6, "Orange Juice", "No-pulp breakfast juice", 4.29, R.drawable.product_juice)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MobileShopTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MobileShopApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MobileShopApp() {
    val cart = remember { mutableStateMapOf<Int, Int>() }
    val selectedScreen = remember { androidx.compose.runtime.mutableIntStateOf(0) }
    val money = remember { NumberFormat.getCurrencyInstance(Locale.CANADA) }

    val cartCount = cart.values.sum()
    val subtotal = shopProducts.sumOf { product -> product.price * (cart[product.id] ?: 0) }
    val tax = subtotal * 0.13
    val total = subtotal + tax

    fun addProduct(productId: Int) {
        cart[productId] = (cart[productId] ?: 0) + 1
    }

    fun removeProduct(productId: Int) {
        val currentQuantity = cart[productId] ?: 0
        if (currentQuantity <= 1) {
            cart.remove(productId)
        } else {
            cart[productId] = currentQuantity - 1
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("FreshMart Mobile Shop", fontWeight = FontWeight.Bold)
                        Text(
                            text = "Pick items and check your bag total",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedScreen.intValue == 0,
                    onClick = { selectedScreen.intValue = 0 },
                    icon = { Text("🛍️") },
                    label = { Text("Shop") }
                )
                NavigationBarItem(
                    selected = selectedScreen.intValue == 1,
                    onClick = { selectedScreen.intValue = 1 },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (cartCount > 0) {
                                    Badge { Text(cartCount.toString()) }
                                }
                            }
                        ) {
                            Text("🧺")
                        }
                    },
                    label = { Text("Bag") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            if (selectedScreen.intValue == 0) {
                ShopScreen(
                    products = shopProducts,
                    cart = cart,
                    money = money,
                    subtotal = subtotal,
                    onAdd = ::addProduct,
                    onRemove = ::removeProduct,
                    onViewBag = { selectedScreen.intValue = 1 }
                )
            } else {
                BagScreen(
                    products = shopProducts,
                    cart = cart,
                    money = money,
                    subtotal = subtotal,
                    tax = tax,
                    total = total,
                    onAdd = ::addProduct,
                    onRemove = ::removeProduct,
                    onContinueShopping = { selectedScreen.intValue = 0 },
                    onClearBag = { cart.clear() }
                )
            }
        }
    }
}

@Composable
fun ShopScreen(
    products: List<Product>,
    cart: Map<Int, Int>,
    money: NumberFormat,
    subtotal: Double,
    onAdd: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onViewBag: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 170.dp),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(products, key = { it.id }) { product ->
                ProductCard(
                    product = product,
                    quantity = cart[product.id] ?: 0,
                    money = money,
                    onAdd = { onAdd(product.id) },
                    onRemove = { onRemove(product.id) }
                )
            }
        }

        BagSummaryBar(
            itemCount = cart.values.sum(),
            subtotal = subtotal,
            money = money,
            onViewBag = onViewBag
        )
    }
}

@Composable
fun ProductCard(
    product: Product,
    quantity: Int,
    money: NumberFormat,
    onAdd: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Image(
                painter = painterResource(product.imageRes),
                contentDescription = product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
                    .clip(RoundedCornerShape(18.dp))
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = product.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = product.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = money.format(product.price),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                QuantitySelector(quantity = quantity, onAdd = onAdd, onRemove = onRemove)
            }
        }
    }
}

@Composable
fun QuantitySelector(
    quantity: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        FilledTonalButton(
            onClick = onRemove,
            enabled = quantity > 0,
            modifier = Modifier.size(38.dp),
            contentPadding = PaddingValues(0.dp),
            shape = CircleShape
        ) { Text("-") }

        Text(
            text = quantity.toString(),
            modifier = Modifier.width(32.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Button(
            onClick = onAdd,
            modifier = Modifier.size(38.dp),
            contentPadding = PaddingValues(0.dp),
            shape = CircleShape
        ) { Text("+") }
    }
}

@Composable
fun BagSummaryBar(
    itemCount: Int,
    subtotal: Double,
    money: NumberFormat,
    onViewBag: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Shopping Bag", fontWeight = FontWeight.Bold)
                Text("$itemCount item(s) | ${money.format(subtotal)} subtotal")
            }
            Button(onClick = onViewBag, enabled = itemCount > 0) {
                Text("View Bag")
            }
        }
    }
}

@Composable
fun BagScreen(
    products: List<Product>,
    cart: Map<Int, Int>,
    money: NumberFormat,
    subtotal: Double,
    tax: Double,
    total: Double,
    onAdd: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onContinueShopping: () -> Unit,
    onClearBag: () -> Unit
) {
    val bagProducts = products.filter { (cart[it.id] ?: 0) > 0 }

    if (bagProducts.isEmpty()) {
        EmptyBagScreen(onContinueShopping = onContinueShopping)
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Your Shopping Bag",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(bagProducts, key = { it.id }) { product ->
                val quantity = cart[product.id] ?: 0
                BagItemRow(
                    product = product,
                    quantity = quantity,
                    money = money,
                    onAdd = { onAdd(product.id) },
                    onRemove = { onRemove(product.id) }
                )
            }
        }

        TotalCard(
            subtotal = subtotal,
            tax = tax,
            total = total,
            money = money,
            onClearBag = onClearBag
        )
    }
}

@Composable
fun BagItemRow(
    product: Product,
    quantity: Int,
    money: NumberFormat,
    onAdd: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(product.imageRes),
                contentDescription = product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(78.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, fontWeight = FontWeight.Bold)
                Text("${money.format(product.price)} each", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "Line total: ${money.format(product.price * quantity)}",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            QuantitySelector(quantity = quantity, onAdd = onAdd, onRemove = onRemove)
        }
    }
}

@Composable
fun TotalCard(
    subtotal: Double,
    tax: Double,
    total: Double,
    money: NumberFormat,
    onClearBag: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        shape = RoundedCornerShape(26.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            PriceLine(label = "Subtotal", value = money.format(subtotal), lightText = true)
            PriceLine(label = "Estimated HST 13%", value = money.format(tax), lightText = true)
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.25f)
            )
            PriceLine(label = "Bag Total", value = money.format(total), large = true, lightText = true)
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onClearBag,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onPrimary,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("Clear Bag")
            }
        }
    }
}

@Composable
fun PriceLine(label: String, value: String, large: Boolean = false, lightText: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val color = if (lightText) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
        Text(
            text = label,
            color = color,
            style = if (large) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge,
            fontWeight = if (large) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = value,
            color = color,
            style = if (large) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun EmptyBagScreen(onContinueShopping: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🧺", style = MaterialTheme.typography.displayLarge)
        Spacer(modifier = Modifier.height(12.dp))
        Text("Your bag is empty", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Add some items from the shop screen.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(18.dp))
        Button(onClick = onContinueShopping) {
            Text("Continue Shopping")
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MobileShopPreview() {
    MobileShopTheme {
        MobileShopApp()
    }
}
