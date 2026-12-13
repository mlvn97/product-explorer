package com.example.productexplorer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.productexplorer.ui.theme.ProductExplorerTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      ProductExplorerTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
          ProductCatalogContainer(
            onProductClick = {},
            modifier = Modifier.padding(innerPadding)
          )
        }
      }
    }
  }
}

data class ProductUI(
  val id: Int,
  val title: String,
  val brand: String,
  val category: String,
  val description: String,
  val price: Double,
  val discountPercentage: Double,
  val rating: Double,
  val stock: Int,
  val warrantyInformation: String,
  val shippingInformation: String
)

@Composable
fun HomeHeader(modifier: Modifier = Modifier) {
  Column(modifier = modifier) {
    Text(
      text = "Product Explorer",
      style = MaterialTheme.typography.headlineMedium
    )
    Text(
      text = "Découvrez les produits du moment",
      style = MaterialTheme.typography.bodyMedium
    )
  }
}

@Composable
fun SearchPreviewBar(modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    tonalElevation = 2.dp
  ) {
    Text(
      text = "Rechercher un produit...",
      modifier = Modifier.padding(16.dp),
      style = MaterialTheme.typography.bodyMedium
    )
  }
}

@Composable
fun FeaturedProductSection(product: ProductUI, onClick: () -> Unit, modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    tonalElevation = 4.dp
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(
        text = "Produit mis en avant",
        style = MaterialTheme.typography.titleMedium
      )
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = product.title,
        style = MaterialTheme.typography.headlineSmall
      )
      Text(
        text = product.brand,
        style = MaterialTheme.typography.bodyMedium
      )
      Spacer(modifier = Modifier.height(12.dp))
      ProductQuickInfoRow(
        product.price,
        product.rating,
        product.stock
      )
      Button(onClick = onClick) {
        Text(text = "Voir le produit")
      }
    }
  }
}

@Composable
fun ProductQuickInfoRow(
  price: Double,
  rating: Double,
  stock: Int,
  modifier: Modifier = Modifier
) {
  Row(modifier = modifier.fillMaxWidth()) {
    Text(
      text = "$price €",
      modifier = Modifier.weight(1f)
    )
    Text(
      text = "★ $rating",
      modifier = Modifier.weight(1f)
    )
    Text(
      text = "$stock en stock",
      modifier = Modifier.weight(1f)
    )
  }
}

@Composable
fun CategoryChip(label: String, modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.extraLarge,
    color = MaterialTheme.colorScheme.secondary,
    contentColor = MaterialTheme.colorScheme.onPrimary
  ) {
    Text(
      text = label,
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
      style = MaterialTheme.typography.labelLarge
    )
  }
}

@Composable
fun CategoriesSection(modifier: Modifier = Modifier) {
  Column(modifier = modifier) {
    Text(
      text = "Catégories",
      style = MaterialTheme.typography.titleMedium
    )
    Spacer(modifier = Modifier.height(8.dp))
    Row {
      CategoryChip(label = "Smartphones")
      Spacer(modifier = Modifier.weight(1f))
      CategoryChip(label = "Audio")
      Spacer(modifier = Modifier.weight(1f))
      CategoryChip(label = "Maison")
    }
  }
}

@Composable
fun DailyOfferBox(modifier: Modifier = Modifier) {
  Box(modifier = modifier) {
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = MaterialTheme.shapes.medium,
      tonalElevation = 2.dp
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Text(
          text = "Offre du jour",
          style = MaterialTheme.typography.titleMedium
        )
        Text(
          text = "Jusqu’à -20 % sur une sélection de produits",
          style = MaterialTheme.typography.bodyMedium
        )
      }
    }
    Surface(
      modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
      shape = MaterialTheme.shapes.small,
      tonalElevation = 6.dp
    ) {
      Text(
        text = "Nouveau",
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        style = MaterialTheme.typography.labelMedium
      )
    }
  }
}

@Composable
fun ProductHomeScreen(
  featuredProduct: ProductUI,
  onFeaturedProductClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
    HomeHeader()
    Spacer(modifier = Modifier.height(24.dp))
    SearchPreviewBar()
    Spacer(modifier = Modifier.height(24.dp))
    FeaturedProductSection(
      product = featuredProduct,
      onClick = onFeaturedProductClick
    )
    Spacer(modifier = Modifier.height(24.dp))
    CategoriesSection()
    Spacer(modifier = Modifier.height(24.dp))
    DailyOfferBox()
  }
}

fun sampleProduct(): ProductUI {
  return ProductUI(
    id = 1,
    title = "Smartphone Toto X",
    brand = "TotoTech",
    category = "Smartphones",
    description = "Un smartphone léger avec un écran lumineux, une bonne autonomie et un design moderne.",
    price = 699.99,
    discountPercentage = 12.5,
    rating = 4.6,
    stock = 34,
    warrantyInformation = "Garantie constructeur : 2 ans",
    shippingInformation = "Livraison estimée : 3 à 5 jours ouvrés"
  )
}

@Composable
fun ProductHeader(
  title: String,
  brand: String,
  category: String,
  modifier: Modifier = Modifier
) {
  Column(modifier = modifier) {
    Text(text = title, style = MaterialTheme.typography.headlineSmall)
    Text(text = brand, style = MaterialTheme.typography.titleMedium)
    Text(text = category, style = MaterialTheme.typography.bodyMedium)
  }
}

@Composable
fun ProductPriceCard(
  price: Double,
  discountPercentage: Double,
  modifier: Modifier = Modifier
) {
  Card(modifier = modifier) {
    Column(modifier = modifier.padding(16.dp)) {
      Text(text = "$price €", style = MaterialTheme.typography.headlineSmall)
      Text(text = "Remise: $discountPercentage %", style = MaterialTheme.typography.bodyMedium)
    }
  }
}

@Composable
fun ProductImage(
  productTitle: String,
  modifier: Modifier = Modifier
) {
  Image(
    painter = painterResource(id = android.R.drawable.ic_menu_gallery),
    contentDescription = "Image du produit $productTitle",
    modifier = modifier
  )
}

@Composable
fun ProductRating(
  rating: Double,
  modifier: Modifier = Modifier
) {
  Row(modifier = modifier) {
    Icon(imageVector = Icons.Default.Star, contentDescription = "Note du produit")
    Text(text = "$rating / 5", modifier = modifier.padding(start = 8.dp))
  }
}

@Composable
fun ProductAvailabilityCard(
  stock: Int,
  shippingInformation: String,
  modifier: Modifier = Modifier
) {
  Card(modifier = modifier) {
    Column(modifier = modifier.padding(16.dp)) {
      Text(text = "Disponibilités", style = MaterialTheme.typography.titleMedium)
      Text(text = "Stock: $stock unités", style = MaterialTheme.typography.bodyMedium)
      Text(text = shippingInformation, style = MaterialTheme.typography.bodyMedium)
    }
  }
}

@Composable
fun ProductDescription(
  description: String,
  modifier: Modifier = Modifier
) {
  Column(modifier = modifier) {
    Text(text = "Description", style = MaterialTheme.typography.titleMedium)
    Text(text = description, style = MaterialTheme.typography.bodyMedium, modifier = modifier.padding(top = 4.dp))
  }
}

@Composable
fun ProductWarrantyField(
  warrantyInformation: String,
  modifier: Modifier = Modifier
) {
  OutlinedTextField(
    value = warrantyInformation,
    onValueChange = {},
    readOnly = true,
    label = {Text(text = "Garantie")},
    modifier = modifier
  )
}

@Composable
fun AddToCartButton(onClick: () -> Unit, modifier: Modifier) {
  Button(onClick = onClick, modifier = modifier) {
    Text(text = "Ajouter au panier")
  }
}

@Composable
fun ProductDetailScreen(
  product: ProductUI,
  onAddToCartClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
    ProductImage(
      productTitle = product.title,
      modifier = modifier.fillMaxWidth().padding(bottom = 16.dp)
    )

    ProductHeader(
      title = product.title,
      brand = product.brand,
      category = product.category
    )

    ProductPriceCard(
      price = product.price,
      discountPercentage = product.discountPercentage,
      modifier = modifier.fillMaxWidth().padding(top = 16.dp)
    )

    ProductRating(
      rating = product.rating,
      modifier = modifier.padding(top = 16.dp)
    )

    ProductAvailabilityCard(
      stock = product.stock,
      shippingInformation = product.shippingInformation,
      modifier = modifier.fillMaxWidth().padding(top = 16.dp)
    )

    ProductDescription(
      description = product.description,
      modifier = modifier.padding(top = 16.dp)
    )

    ProductWarrantyField(
      warrantyInformation = product.warrantyInformation,
      modifier = modifier.fillMaxWidth().padding(top = 16.dp)
    )

    AddToCartButton(
      onClick = onAddToCartClick,
      modifier = modifier.fillMaxWidth().padding(top = 16.dp)
    )
  }
}

@Composable
fun ProductListItem(
  product: ProductUI,
  isFavorite: Boolean,
  onFavoriteClick: () -> Unit,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(
        text = product.title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = product.brand,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.secondary
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = "${product.price} € • ★ ${product.rating}",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary
      )
      Spacer(modifier = Modifier.height(8.dp))
      Button(onClick = onClick) {
        Text(text = "Voir le produit")
      }
      Button(onClick = onFavoriteClick) {
        Text(text = if (isFavorite) "Retirer des favoris" else "Ajouter aux favoris")
      }
    }
  }
}

fun sampleCategories(): List<String> {
  return listOf("Smartphones", "Audio", "Wearables", "Maison")
}

@Composable
fun CategoryRow(
  categories: List<String>,
  modifier: Modifier = Modifier
) {
  LazyRow(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    items(categories) { category ->
      CategoryChip(label = category)
    }
  }
}

@Composable
fun ProductCatalogContainer(
  modifier: Modifier = Modifier,
  onProductClick: (ProductUI) -> Unit,
  viewModel: ProductCatalogViewModel = viewModel()
) {
  val uiState by viewModel.uiState.collectAsState()
  ProductCatalogScreen(
    products = uiState.products,
    categories = uiState.categories,
    searchQuery = uiState.searchQuery,
    onSearchQueryChange = viewModel::onSearchQueryChange,
    showOnlyInStock = uiState.showOnlyInStock,
    onToggleStockFilter = viewModel::onToggleStockFilter,
    favoriteProductIds = uiState.favoriteProductIds,
    onFavoriteClick = viewModel::onFavoriteClick,
    onProductClick = onProductClick,
    modifier = modifier
  )
}

@Composable
fun ProductCatalogScreen(
  products: List<ProductUI>,
  categories: List<String>,
  searchQuery: String,
  onSearchQueryChange: (String) -> Unit,
  showOnlyInStock: Boolean,
  onToggleStockFilter: () -> Unit,
  favoriteProductIds: List<Int>,
  onFavoriteClick: (Int) -> Unit,
  onProductClick: (ProductUI) -> Unit,
  modifier: Modifier = Modifier
) {
  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp), // Ajoute une marge intérieure autour du contenu de la liste
    verticalArrangement = Arrangement.spacedBy(16.dp) // Ajoute un espace vertical entre les éléments de la liste.
  ) {
    item {
      Text(
        text = "Catalogue produits",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.primary
      )
    }

    item {
      Text(
        text = "Explorez une sélection de produits disponibles localement.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface
      )
    }

    item {
      CategoryRow(categories = categories)
    }

    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        label = {
          Text(text = "Rechercher un produit")
        },
        modifier = Modifier.fillMaxWidth()
      )
    }

    item {
      Button(onClick = onToggleStockFilter) {
        Text(
          text = if (showOnlyInStock)
            "Afficher tous les produits" else "Afficher uniquement les produits en stock"
        )
      }
    }

    item {
      Text(
        text = "${products.size} produit(s) affiché(s)",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface
      )
    }

    items(items = products, key = {product -> product.id}) {product ->
      ProductListItem(
        product = product,
        isFavorite = favoriteProductIds.contains(product.id),
        onFavoriteClick = { onFavoriteClick(product.id) },
        onClick = { onProductClick(product)} )
    }
  }
}

class ProductCatalogViewModel: ViewModel() {
  private val allProducts: List<ProductUI> = sampleProducts()
  val allCategories: List<String> = sampleCategories()
  private val _uiState = MutableStateFlow(
    ProductCatalogUiState(
      products = allProducts,
      categories = allCategories
    )
  )

  val uiState: StateFlow<ProductCatalogUiState> = _uiState.asStateFlow()

  private fun filterProducts(searchQuery: String, showOnlyInStock: Boolean): List<ProductUI> {
    return allProducts.filter { product ->
      val matchesSearch = product.title.contains(searchQuery, ignoreCase = true) ||
                          product.brand.contains(searchQuery, ignoreCase = true) ||
                          product.category.contains(searchQuery, ignoreCase = true)
      val matchesStock = !showOnlyInStock || product.stock > 0
      matchesSearch && matchesStock
    }
  }

  fun onSearchQueryChange(newValue: String) {
    _uiState.update { currentState ->
      currentState.copy(
        searchQuery = newValue,
        products = filterProducts(
          searchQuery = newValue,
          showOnlyInStock = currentState.showOnlyInStock
        )
      )
    }
  }

  fun onToggleStockFilter() {
    _uiState.update { currentState ->
      val newShowOnlyInStock = !currentState.showOnlyInStock
      currentState.copy(
        showOnlyInStock = newShowOnlyInStock,
        products = filterProducts(
          searchQuery = currentState.searchQuery,
          showOnlyInStock = newShowOnlyInStock
        )
      )
    }
  }

  fun onFavoriteClick(productId: Int) {
    _uiState.update { currentState ->
      val newFavoriteIds =
        if (currentState.favoriteProductIds.contains(productId))
          currentState.favoriteProductIds - productId
        else
          currentState.favoriteProductIds + productId
      currentState.copy(favoriteProductIds = newFavoriteIds)
    }
  }
}

data class ProductCatalogUiState(
  val products: List<ProductUI> = emptyList(),
  val categories: List<String> = emptyList(),
  val searchQuery: String = "",
  val showOnlyInStock: Boolean = false,
  val favoriteProductIds: List<Int> = emptyList()
)

fun sampleProductOutOfStock(): ProductUI {
  return ProductUI(
    id = 1,
    title = "Casque Audio Pulse",
    brand = "SoundPeak",
    category = "Audio",
    description = "Un casque confortable conçu pour écouter de la musique, " +
        "suivre des cours en ligne et travailler dans de bonnes conditions.",
    price = 129.99,
    discountPercentage = 8.0,
    rating = 4.2,
    stock = 0,
    warrantyInformation = "Garantie constructeur : 1 an",
    shippingInformation = "Produit temporairement indisponible"
  )
}

fun sampleProducts(): List<ProductUI> {
  return listOf(
    sampleProduct(),
    ProductUI(
      id = 2,
      title = "Casque Audio Pulse",
      brand = "SoundPeak",
      category = "Audio",
      description = "Un casque confortable pour écouter de la musique et travailler dans de bonnes conditions.",
      price = 129.99,
      discountPercentage = 8.0,
      rating = 4.2,
      stock = 0,
      warrantyInformation = "Garantie constructeur : 1 an",
      shippingInformation = "Produit temporairement indisponible"
    ),
    ProductUI(
      id = 3,
      title = "Montre Connectée FitTime",
      brand = "FitTime",
      category = "Wearables",
      description = "Une montre connectée simple pour suivre l’activité quotidienne.",
      price = 89.99,
      discountPercentage = 15.0,
      rating = 4.4,
      stock = 18,
      warrantyInformation = "Garantie constructeur : 2 ans",
      shippingInformation = "Livraison estimée : 2 à 4 jours ouvrés"
    ),
    ProductUI(
      id = 4,
      title = "Enceinte Mini Boom",
      brand = "BoomSound",
      category = "Audio",
      description = "Une enceinte compacte pour écouter de la musique à la maison ou en déplacement.",
      price = 59.99,
      discountPercentage = 5.0,
      rating = 4.1,
      stock = 52,
      warrantyInformation = "Garantie constructeur : 1 an",
      shippingInformation = "Livraison estimée : 3 jours ouvrés"
    )
  )
}

@Preview(showBackground = true, name = "Catalogue - Light Theme")
@Composable
fun ProductCatalogContainerLightPreview() {
  ProductExplorerTheme(darkTheme = false) {
    ProductCatalogScreen(
      products = sampleProducts(),
      categories = sampleCategories(),
      searchQuery = "",
      onSearchQueryChange = {},
      showOnlyInStock = false,
      onToggleStockFilter = {},
      favoriteProductIds = listOf(1),
      onFavoriteClick = {},
      onProductClick = {}

    )
  }
}

@Preview(showBackground = true, name = "Catalogue - Dark Theme")
@Composable
fun ProductCatalogContainerDarkPreview() {
  ProductExplorerTheme(darkTheme = true) {
    ProductCatalogScreen(
      products = sampleProducts(),
      categories = sampleCategories(),
      searchQuery = "audio",
      onSearchQueryChange = {},
      showOnlyInStock = true,
      onToggleStockFilter = {},
      favoriteProductIds = listOf(2),
      onFavoriteClick = {},
      onProductClick = {}
    )
  }
}