package com.example.tienda_virtual.vendedor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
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
import com.example.tienda_virtual.ui.theme.GrisRosado
import com.example.tienda_virtual.ui.theme.NaranjaAmbar
import com.example.tienda_virtual.ui.theme.TarjetaProductoFondo
import com.example.tienda_virtual.ui.theme.VerdeEsmeralda
import com.example.tienda_virtual.ui.theme.VerdeMentaClaro
import com.example.tienda_virtual.ui.theme.VerdePetroleo
import coil3.compose.AsyncImage
import com.example.tienda_virtual.archivos.Producto
import com.example.tienda_virtual.navigation.Routes
import com.example.tienda_virtual.viewmodel.TiendaViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendedorHomeScreen(
    viewModel: TiendaViewModel,
    navController: NavController
) {
    var textoBusqueda by remember { mutableStateOf("") }
    var filtroSeleccionado by remember { mutableIntStateOf(0) }
    var productoAEditar by remember { mutableStateOf<Producto?>(null) }
    var mostrarNotificaciones by remember { mutableStateOf(false) }

    val usuario = viewModel.usuarioActual

    // Multi-Vendor Product Isolation
    val productosFiltrados = viewModel.productos.filter { prod ->
        val esDeEsteVendedor = if (usuario != null && usuario.correo.isNotBlank()) {
            prod.vendedorCorreo.equals(usuario.correo, ignoreCase = true) ||
                    (prod.vendedorCorreo.isBlank() && usuario.correo.equals("vendedor@jas.com", ignoreCase = true))
        } else {
            false
        }

        val coincideBusqueda = prod.nombre.contains(textoBusqueda, ignoreCase = true) ||
                prod.categoria.contains(textoBusqueda, ignoreCase = true)

        val coincideFiltro = when (filtroSeleccionado) {
            1 -> prod.stock > 3
            2 -> prod.stock in 1..3
            else -> true
        }

        esDeEsteVendedor && coincideBusqueda && coincideFiltro
    }

    // Filter notifications EXCLUSIVELY for this seller account
    val misNotificaciones = viewModel.notificacionesVendedorList.filter { notif ->
        if (usuario != null && usuario.correo.isNotBlank()) {
            notif.vendedorCorreo.equals(usuario.correo, ignoreCase = true) ||
                    (notif.vendedorCorreo.isBlank() && usuario.correo.equals("vendedor@gmail.com", ignoreCase = true))
        } else false
    }

    // Total sales EXCLUSIVELY from products owned by this seller
    val totalVentasDelVendedor = viewModel.pedidos.sumOf { pedido ->
        pedido.productos.filter { item ->
            if (usuario != null && usuario.correo.isNotBlank()) {
                item.producto.vendedorCorreo.equals(usuario.correo, ignoreCase = true) ||
                        (item.producto.vendedorCorreo.isBlank() && usuario.correo.equals("vendedor@gmail.com", ignoreCase = true))
            } else false
        }.sumOf { it.producto.precio * it.cantidad }
    }

    val misPedidosCount = viewModel.pedidos.count { pedido ->
        pedido.productos.any { item ->
            if (usuario != null && usuario.correo.isNotBlank()) {
                item.producto.vendedorCorreo.equals(usuario.correo, ignoreCase = true) ||
                        (item.producto.vendedorCorreo.isBlank() && usuario.correo.equals("vendedor@gmail.com", ignoreCase = true))
            } else false
        }
    }

    // Notifications Dialog (Text in Black)
    if (mostrarNotificaciones) {
        AlertDialog(
            onDismissRequest = {
                mostrarNotificaciones = false
                viewModel.marcarNotificacionesLeidas()
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    tint = NaranjaAmbar,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = { Text("Notificaciones de tus Ventas", fontWeight = FontWeight.Bold, color = Color.Black) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (misNotificaciones.isEmpty()) {
                        Text(
                            "No tienes notificaciones de ventas recientes.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.DarkGray
                        )
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(misNotificaciones) { notif ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        notif.mensaje,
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
                        viewModel.marcarNotificacionesLeidas()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NaranjaAmbar)
                ) {
                    Text("Entendido", color = Color.White)
                }
            }
        )
    }

    // Dialog to edit product
    if (productoAEditar != null) {
        val prod = productoAEditar!!
        var nombreEdit by remember { mutableStateOf(prod.nombre) }
        var precioEdit by remember { mutableStateOf(prod.precio.toString()) }
        var stockEdit by remember { mutableStateOf(prod.stock.toString()) }

        AlertDialog(
            onDismissRequest = { productoAEditar = null },
            title = { Text("Editar Producto", fontWeight = FontWeight.Bold, color = Color.Black) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nombreEdit,
                        onValueChange = { nombreEdit = it },
                        label = { Text("Nombre") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = precioEdit,
                        onValueChange = { precioEdit = it },
                        label = { Text("Precio ($)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = stockEdit,
                        onValueChange = { stockEdit = it },
                        label = { Text("Stock Disponible") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val p = precioEdit.toDoubleOrNull() ?: prod.precio
                        val s = stockEdit.toIntOrNull() ?: prod.stock
                        prod.nombre = nombreEdit
                        prod.precio = p
                        prod.stock = s
                        viewModel.actualizarProducto(prod)
                        productoAEditar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NaranjaAmbar)
                ) {
                    Text("Guardar Cambios", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { productoAEditar = null }) {
                    Text("Cancelar")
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
                                    imageVector = Icons.Default.Store,
                                    contentDescription = null,
                                    tint = VerdePetroleo,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Column {
                            Text(
                                "Perfil de vendedor",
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
                            viewModel.marcarNotificacionesLeidas()
                        }
                    ) {
                        if (misNotificaciones.isNotEmpty() && viewModel.notificacionesNoLeidas > 0) {
                            BadgedBox(
                                badge = {
                                    Badge {
                                        Text(misNotificaciones.size.toString())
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
        }
    ) { padding ->
        // Entire seller screen scrollable as one unified LazyColumn
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = VerdeEsmeralda,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "TIENDA VERIFICADA (${usuario?.nombre ?: "Vendedor"})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = VerdeEsmeralda
                            )
                        }
                        Text(
                            "Mis Productos",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Button(
                        onClick = { navController.navigate(Routes.AGREGAR_PRODUCTO) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NaranjaAmbar
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Nuevo", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            // Metrics exclusive for this seller
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = GrisRosado.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Mis Productos Activos",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.DarkGray
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = VerdeMentaClaro,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Inventory2,
                                            contentDescription = null,
                                            tint = VerdePetroleo,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                productosFiltrados.size.toString(),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                            Text(
                                "↗ 100% disponibles",
                                style = MaterialTheme.typography.labelSmall,
                                color = VerdeEsmeralda,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = GrisRosado.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Mis Ventas Totales",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.DarkGray
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = VerdeMentaClaro,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                            contentDescription = null,
                                            tint = VerdePetroleo,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                "$${String.format(Locale.US, "%.2f", totalVentasDelVendedor)}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                            Text(
                                "↑ $misPedidosCount pedidos recibidos",
                                style = MaterialTheme.typography.labelSmall,
                                color = VerdeEsmeralda,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Search Bar & Filter Chips
            item {
                OutlinedTextField(
                    value = textoBusqueda,
                    onValueChange = { textoBusqueda = it },
                    placeholder = { Text("Buscar por nombre, categoría...", color = Color.White.copy(alpha = 0.7f)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Buscar",
                            tint = Color.White.copy(alpha = 0.8f)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White.copy(alpha = 0.2f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.15f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = NaranjaAmbar,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
                        cursorColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = filtroSeleccionado == 0,
                        onClick = { filtroSeleccionado = 0 },
                        label = { Text("Todos (${productosFiltrados.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NaranjaAmbar,
                            selectedLabelColor = Color.White
                        )
                    )

                    FilterChip(
                        selected = filtroSeleccionado == 1,
                        onClick = { filtroSeleccionado = 1 },
                        label = { Text("Activos (${productosFiltrados.count { it.stock > 3 }})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NaranjaAmbar,
                            selectedLabelColor = Color.White
                        )
                    )

                    FilterChip(
                        selected = filtroSeleccionado == 2,
                        onClick = { filtroSeleccionado = 2 },
                        label = { Text("Bajo Stock (${productosFiltrados.count { it.stock in 1..3 }})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NaranjaAmbar,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            if (productosFiltrados.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No has publicado productos en este catálogo.\n¡Toca '+ Nuevo' para publicar uno!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }
                }
            } else {
                items(
                    items = productosFiltrados,
                    key = { it.id }
                ) { prod ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        colors = CardDefaults.cardColors(containerColor = TarjetaProductoFondo)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(90.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(VerdeMentaClaro),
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
                                            modifier = Modifier.size(40.dp),
                                            tint = VerdePetroleo
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color.White.copy(alpha = 0.9f),
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(4.dp)
                                    ) {
                                        Text(
                                            text = prod.categoria.take(6),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            prod.categoria.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VerdeEsmeralda,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (prod.stock > 3) Color(0xFFD4EDDA) else Color(0xFFFFF3CD)
                                        ) {
                                            Text(
                                                text = if (prod.stock > 3) "● Activo" else "● Bajo Stock",
                                                color = if (prod.stock > 3) Color(0xFF155724) else Color(0xFF856404),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        prod.nombre,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )

                                    Text(
                                        "Vendido por: ${prod.vendedorNombre}",
                                        style = MaterialTheme.typography.bodySmall,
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
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = AzulOscuro
                                        )

                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xFFF6E8E5)
                                        ) {
                                            Text(
                                                text = "📦 ${prod.stock} uds disp.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.Black,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { productoAEditar = prod },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Editar")
                                }

                                Button(
                                    onClick = { viewModel.eliminarProducto(prod) },
                                    modifier = Modifier
                                        .height(42.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD9534F))
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Eliminar",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
