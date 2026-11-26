package com.example.tienda_virtual.comprador

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.tienda_virtual.ui.theme.AzulOscuro
import com.example.tienda_virtual.ui.theme.DoradoAndino
import com.example.tienda_virtual.ui.theme.NaranjaAmbar
import com.example.tienda_virtual.ui.theme.TarjetaProductoFondo
import com.example.tienda_virtual.ui.theme.VerdeEsmeralda
import com.example.tienda_virtual.ui.theme.VerdeMentaClaro
import com.example.tienda_virtual.ui.theme.VerdePetroleo
import coil3.compose.AsyncImage
import com.example.tienda_virtual.navigation.Routes
import com.example.tienda_virtual.viewmodel.TiendaViewModel
import kotlinx.coroutines.delay
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompradorHomeScreen(
    viewModel: TiendaViewModel,
    navController: NavController
) {
    var textoBusqueda by remember { mutableStateOf("") }
    var categoriaSeleccionada by remember { mutableStateOf("Todas") }
    var mostrarNotificaciones by remember { mutableStateOf(false) }
    var filtroTalla by remember { mutableStateOf("") }
    var filtroColor by remember { mutableStateOf("") }
    var filtroRegion by remember { mutableStateOf("") }
    var filtroTipoDanza by remember { mutableStateOf("") }
    var soloFavoritos by remember { mutableStateOf(false) }
    var mostrarFiltrosAvanzados by remember { mutableStateOf(false) }

    val productosFiltrados = viewModel.productos.filter { prod ->
        val coincideBusqueda = prod.nombre.contains(textoBusqueda, ignoreCase = true) ||
                prod.categoria.contains(textoBusqueda, ignoreCase = true) ||
                prod.region.contains(textoBusqueda, ignoreCase = true) ||
                prod.tipoDanza.contains(textoBusqueda, ignoreCase = true)

        val coincideCategoria = if (categoriaSeleccionada == "Todas") true
        else prod.categoria.equals(categoriaSeleccionada, ignoreCase = true)

        val coincideTalla = filtroTalla.isBlank() || prod.talla.contains(filtroTalla, ignoreCase = true)
        val coincideColor = filtroColor.isBlank() || prod.color.contains(filtroColor, ignoreCase = true)
        val coincideRegion = filtroRegion.isBlank() || prod.region.contains(filtroRegion, ignoreCase = true)
        val coincideDanza = filtroTipoDanza.isBlank() || prod.tipoDanza.contains(filtroTipoDanza, ignoreCase = true)

        val coincideFavorito = !soloFavoritos || viewModel.esFavorito(prod.id)

        coincideBusqueda && coincideCategoria && coincideTalla && coincideColor && coincideRegion && coincideDanza && coincideFavorito
    }

    // Buyer Notifications Dialog (Text in Black)
    if (mostrarNotificaciones) {
        AlertDialog(
            onDismissRequest = {
                mostrarNotificaciones = false
                viewModel.marcarNotificacionesCompradorLeidas()
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    tint = NaranjaAmbar,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = { Text("Notificaciones de Compras", fontWeight = FontWeight.Bold, color = Color.Black) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (viewModel.notificacionesComprador.isEmpty()) {
                        Text(
                            "No tienes actualizaciones de pedidos recientes.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.DarkGray
                        )
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(viewModel.notificacionesComprador) { notif ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        notif,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.Black,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarNotificaciones = false
                        viewModel.marcarNotificacionesCompradorLeidas()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NaranjaAmbar)
                ) {
                    Text("Entendido", color = Color.White)
                }
            }
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = VerdeMentaClaro,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingBag,
                                    contentDescription = null,
                                    tint = VerdePetroleo,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Column {
                            Text(
                                "AndiModa",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = { viewModel.toggleModoOscuro() }) {
                        Icon(
                            imageVector = if (viewModel.esModoOscuro) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Cambiar Modo Claro/Oscuro",
                            tint = Color.White
                        )
                    }

                    IconButton(
                        onClick = {
                            mostrarNotificaciones = true
                            viewModel.marcarNotificacionesCompradorLeidas()
                        }
                    ) {
                        if (viewModel.notificacionesCompradorNoLeidas > 0) {
                            BadgedBox(
                                badge = {
                                    Badge {
                                        Text(viewModel.notificacionesCompradorNoLeidas.toString())
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Notificaciones",
                                    tint = Color.White
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notificaciones",
                                tint = Color.White
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (viewModel.cantidadCarrito() > 0) {
                BadgedBox(
                    badge = {
                        Badge(containerColor = Color.Red, contentColor = Color.White) {
                            Text(viewModel.cantidadCarrito().toString(), fontWeight = FontWeight.Bold)
                        }
                    }
                ) {
                    FloatingActionButton(
                        onClick = { navController.navigate(Routes.CARRITO) },
                        containerColor = VerdePetroleo,
                        contentColor = Color.White,
                        shape = CircleShape,
                        modifier = Modifier.size(60.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "Carrito",
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    ) { padding ->
        // Entire screen scrollable as one unified LazyColumn
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                // Search Bar & Filter / Favorites Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = textoBusqueda,
                        onValueChange = { textoBusqueda = it },
                        placeholder = { Text("Buscar en AndiModa...", color = Color.White.copy(alpha = 0.7f)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Buscar",
                                tint = Color.White.copy(alpha = 0.8f)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White.copy(alpha = 0.2f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.15f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = DoradoAndino,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
                            cursorColor = Color.White
                        )
                    )

                    IconButton(
                        onClick = { mostrarFiltrosAvanzados = true },
                        modifier = Modifier
                            .size(52.dp)
                            .background(DoradoAndino, RoundedCornerShape(16.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Filtros",
                            tint = Color.White
                        )
                    }

                    FilterChip(
                        selected = soloFavoritos,
                        onClick = { soloFavoritos = !soloFavoritos },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Favorite, contentDescription = null, tint = Color.Red, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("")
                            }
                        }
                    )
                }

                // Advanced Filters Dialog
                if (mostrarFiltrosAvanzados) {
                    AlertDialog(
                        onDismissRequest = { mostrarFiltrosAvanzados = false },
                        title = { Text("Filtrar productos", fontWeight = FontWeight.Bold, color = Color.Black) },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = filtroTalla,
                                    onValueChange = { filtroTalla = it },
                                    label = { Text("Talla (ej. S, M, L)") },
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = filtroColor,
                                    onValueChange = { filtroColor = it },
                                    label = { Text("Color (ej. Rojo, Azul)") },
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = filtroRegion,
                                    onValueChange = { filtroRegion = it },
                                    label = { Text("Región (ej. Andina, Caribe)") },
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = filtroTipoDanza,
                                    onValueChange = { filtroTipoDanza = it },
                                    label = { Text("Tipo de Danza (ej. Cumbia)") },
                                    singleLine = true
                                )
                            }
                        },
                        confirmButton = {
                            Button(onClick = { mostrarFiltrosAvanzados = false }, colors = ButtonDefaults.buttonColors(containerColor = VerdePetroleo)) {
                                Text("Aplicar Filtros", color = Color.White)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = {
                                filtroTalla = ""
                                filtroColor = ""
                                filtroRegion = ""
                                filtroTipoDanza = ""
                                mostrarFiltrosAvanzados = false
                            }) {
                                Text("Limpiar")
                            }
                        }
                    )
                }
            }

            // Promotional Carousel Banner
            item {
                val pagerState = rememberPagerState(pageCount = { 3 })
                
                LaunchedEffect(Unit) {
                    while (true) {
                        delay(4500)
                        val nextPage = (pagerState.currentPage + 1) % 3
                        pagerState.animateScrollToPage(nextPage)
                    }
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                    ) { page ->
                        val (badgeText, titleText, subtitleText) = when (page) {
                            0 -> Triple("ESPECIAL FESTIVO", "Carnaval 2027: Trajes\ny Accesorios Exclusivos", "Descubre la magia del folclore y la tradición")
                            1 -> Triple("HECHO A MANO", "Ruanas y Sombreros\nArtesanales Andinos", "Abrígate con autenticidad e historia")
                            else -> Triple("100% ARTESANAL", "Máscaras y Danzas\nTradicionales de Región", "Indumentaria exclusiva para festividades")
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 2.dp)
                                .height(125.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = VerdePetroleo)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Column(verticalArrangement = Arrangement.Center) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = DoradoAndino
                                    ) {
                                        Text(
                                            badgeText,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        titleText,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        subtitleText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFFFECB3)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        repeat(3) { iteration ->
                            val color = if (pagerState.currentPage == iteration) DoradoAndino else Color.White.copy(alpha = 0.5f)
                            Box(
                                modifier = Modifier
                                    .padding(2.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .size(if (pagerState.currentPage == iteration) 8.dp else 6.dp)
                            )
                        }
                    }
                }
            }

            // Explorar Categorías (Circular Categories Row with WHITE text)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Explorar Categorías",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    TextButton(onClick = { categoriaSeleccionada = "Todas" }) {
                        Text(
                            "VER TODO",
                            color = DoradoAndino,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    val categoriasRef = listOf(
                        Triple("Todas", Icons.Default.GridView, VerdePetroleo),
                        Triple("Folclorico", Icons.Default.Star, Color(0xFFE9A23B)),
                        Triple("Carnavales", Icons.Default.Celebration, Color(0xFFD95D50)),
                        Triple("Tradicionales", Icons.Default.HistoryEdu, Color(0xFF0D5960)),
                        Triple("Regionales", Icons.Default.Map, Color(0xFF8C2D44)),
                        Triple("Artistico", Icons.Default.Palette, Color(0xFF7B1FA2)),
                        Triple("Infantil", Icons.Default.ChildCare, Color(0xFF00897B)),
                        Triple("Accesorios", Icons.Default.Checkroom, Color(0xFFF57F17))
                    )
                    items(categoriasRef.size) { index ->
                        val (catNombre, iconVec, bgCol) = categoriasRef[index]
                        val esSel = categoriaSeleccionada.equals(catNombre, ignoreCase = true) || (catNombre == "Todas" && categoriaSeleccionada == "Todas")

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { categoriaSeleccionada = catNombre }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(if (esSel) DoradoAndino else bgCol.copy(alpha = 0.85f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = iconVec,
                                    contentDescription = catNombre,
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = catNombre,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White // LETRA BLANCA
                            )
                        }
                    }
                }
            }

            // Productos Destacados Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Productos Destacados",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = VerdeEsmeralda.copy(alpha = 0.2f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = VerdeEsmeralda,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "100% Confiables",
                                color = VerdeEsmeralda,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            // Products Grid in LazyColumn (chunked into pairs of 2 items per row)
            if (productosFiltrados.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No hay productos en esta categoría.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }
                }
            } else {
                val chunkedProducts = productosFiltrados.chunked(2)
                items(chunkedProducts.size) { rowIndex ->
                    val rowProducts = chunkedProducts[rowIndex]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowProducts.forEach { prod ->
                            Box(modifier = Modifier.weight(1f)) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            navController.navigate("producto_detalle/${prod.id}")
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                    colors = CardDefaults.cardColors(containerColor = TarjetaProductoFondo)
                                ) {
                                    Column {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(130.dp)
                                                .background(TarjetaProductoFondo),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (prod.foto.isNotBlank()) {
                                                AsyncImage(
                                                    model = prod.foto,
                                                    contentDescription = prod.nombre,
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Default.ShoppingBag,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(44.dp),
                                                    tint = VerdePetroleo
                                                )
                                            }

                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = Color.White.copy(alpha = 0.9f),
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(6.dp)
                                            ) {
                                                Text(
                                                    text = prod.categoria,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }

                                            Surface(
                                                shape = CircleShape,
                                                color = Color.White.copy(alpha = 0.9f),
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(6.dp)
                                                    .size(30.dp)
                                            ) {
                                                IconButton(
                                                    onClick = { viewModel.toggleFavorito(prod.id) }
                                                ) {
                                                    Icon(
                                                        imageVector = if (viewModel.esFavorito(prod.id)) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                        contentDescription = null,
                                                        tint = if (viewModel.esFavorito(prod.id)) Color.Red else Color.Gray,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Column(
                                            modifier = Modifier.padding(10.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    prod.vendedorNombre,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = VerdeEsmeralda,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(2.dp))

                                            Text(
                                                prod.nombre,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                color = Color.Black
                                            )

                                            Spacer(modifier = Modifier.height(2.dp))

                                            Text(
                                                "⭐ 4.9 (142)",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.DarkGray
                                            )

                                            Spacer(modifier = Modifier.height(6.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    "$${String.format(Locale.US, "%.2f", prod.precio)}",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = AzulOscuro
                                                )

                                                Surface(
                                                    shape = CircleShape,
                                                    color = NaranjaAmbar,
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    IconButton(
                                                        onClick = { viewModel.agregarAlCarrito(prod) }
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.AddShoppingCart,
                                                            contentDescription = "Agregar",
                                                            tint = Color.White,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (rowProducts.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
