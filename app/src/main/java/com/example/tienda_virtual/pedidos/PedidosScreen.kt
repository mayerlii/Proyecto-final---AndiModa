package com.example.tienda_virtual.pedidos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.example.tienda_virtual.archivos.EstadoPedido
import com.example.tienda_virtual.archivos.Rol
import com.example.tienda_virtual.ui.theme.AzulOscuro
import com.example.tienda_virtual.ui.theme.DoradoAndino
import com.example.tienda_virtual.ui.theme.GrisRosado
import com.example.tienda_virtual.ui.theme.NaranjaAmbar
import com.example.tienda_virtual.ui.theme.RojoFestivo
import com.example.tienda_virtual.ui.theme.VerdeMentaSuave
import com.example.tienda_virtual.ui.theme.VerdePetroleo
import com.example.tienda_virtual.viewmodel.TiendaViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedidosScreen(
    viewModel: TiendaViewModel,
    navController: NavController
) {
    val usuario = viewModel.usuarioActual
    val esVendedor = usuario?.rol == Rol.VENDEDOR

    // Filter orders to ONLY show orders belonging to this seller/buyer
    val pedidosFiltrados = if (esVendedor) {
        viewModel.pedidos.filter { pedido ->
            pedido.productos.any { item ->
                if (usuario != null && usuario.correo.isNotBlank()) {
                    item.producto.vendedorCorreo.equals(usuario.correo, ignoreCase = true) ||
                            (item.producto.vendedorCorreo.isBlank() && usuario.correo.equals("vendedor@jas.com", ignoreCase = true))
                } else false
            }
        }
    } else {
        viewModel.pedidos.filter { it.compradorId == (usuario?.id ?: 0) }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text(if (esVendedor) "Pedidos Generados por Clientes" else "Mis Pedidos", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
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
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            if (pedidosFiltrados.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (esVendedor) "Aún no has recibido pedidos de tus productos."
                        else "No has realizado ningún pedido aún.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(
                        items = pedidosFiltrados,
                        key = { it.id }
                    ) { pedido ->
                        val productosDelPedido = if (esVendedor) {
                            pedido.productos.filter { item ->
                                if (usuario != null && usuario.correo.isNotBlank()) {
                                    item.producto.vendedorCorreo.equals(usuario.correo, ignoreCase = true) ||
                                            (item.producto.vendedorCorreo.isBlank() && usuario.correo.equals("vendedor@jas.com", ignoreCase = true))
                                } else false
                            }
                        } else {
                            pedido.productos
                        }

                        val totalDelVendedor = productosDelPedido.sumOf { it.producto.precio * it.cantidad }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            colors = CardDefaults.cardColors(containerColor = GrisRosado.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            "Pedido #${pedido.id}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Black
                                        )
                                        Text(
                                            if (esVendedor) "Estado actual del pedido:" else "Estado fijado por Vendedor:",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.DarkGray
                                        )
                                    }

                                    EstadoBadge(estado = pedido.estado)
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = Color.Gray.copy(alpha = 0.3f))
                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    if (esVendedor) "Tus Productos en este Pedido:" else "Detalle de Productos Comprados:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                productosDelPedido.forEach { item ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = Color.White.copy(alpha = 0.6f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(65.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(Color.White),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (item.producto.foto.isNotBlank()) {
                                                    AsyncImage(
                                                        model = item.producto.foto,
                                                        contentDescription = item.producto.nombre,
                                                        modifier = Modifier.fillMaxSize(),
                                                        contentScale = ContentScale.Crop
                                                    )
                                                } else {
                                                    Icon(
                                                        imageVector = Icons.Default.ShoppingBag,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(28.dp),
                                                        tint = VerdePetroleo
                                                    )
                                                }
                                            }

                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    item.producto.nombre,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.Black
                                                )

                                                if (item.producto.descripcion.isNotBlank()) {
                                                    Text(
                                                        item.producto.descripcion,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color.DarkGray,
                                                        maxLines = 2
                                                    )
                                                }

                                                Spacer(modifier = Modifier.height(4.dp))

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        "Precio: $${String.format(Locale.US, "%.2f", item.producto.precio)} x${item.cantidad}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color.Black
                                                    )

                                                    Text(
                                                        "Subtotal: $${String.format(Locale.US, "%.2f", item.producto.precio * item.cantidad)}",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.Black
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = Color.Gray.copy(alpha = 0.3f))
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        if (esVendedor) "Total de tus Productos:" else "Precio Total del Pedido:",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )

                                    Text(
                                        "$${String.format(Locale.US, "%.2f", if (esVendedor) totalDelVendedor else pedido.total)}",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = VerdePetroleo
                                    )
                                }

                                if (esVendedor) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        "Modificar estado para el comprador:",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            FilterChip(
                                                selected = pedido.estado == EstadoPedido.SOLICITUD_RECIBIDA,
                                                onClick = { viewModel.cambiarEstadoPedido(pedido, EstadoPedido.SOLICITUD_RECIBIDA) },
                                                label = { Text("Solicitud Recibida") },
                                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NaranjaAmbar, selectedLabelColor = Color.White)
                                            )

                                            FilterChip(
                                                selected = pedido.estado == EstadoPedido.EN_PREPARACION,
                                                onClick = { viewModel.cambiarEstadoPedido(pedido, EstadoPedido.EN_PREPARACION) },
                                                label = { Text("En Preparación") },
                                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NaranjaAmbar, selectedLabelColor = Color.White)
                                            )
                                        }

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            FilterChip(
                                                selected = pedido.estado == EstadoPedido.ENTREGADO,
                                                onClick = { viewModel.cambiarEstadoPedido(pedido, EstadoPedido.ENTREGADO) },
                                                label = { Text("Entregado") },
                                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = VerdePetroleo, selectedLabelColor = Color.White)
                                            )

                                            FilterChip(
                                                selected = pedido.estado == EstadoPedido.CANCELADO,
                                                onClick = { viewModel.cambiarEstadoPedido(pedido, EstadoPedido.CANCELADO) },
                                                label = { Text("Cancelado") },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = Color(0xFFD95D50)
                                                )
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
    }
}

@Composable
fun EstadoBadge(estado: EstadoPedido) {
    val (texto, colorFondo, colorTexto) = when (estado) {
        EstadoPedido.SOLICITUD_RECIBIDA -> Triple("Solicitud Recibida", VerdeMentaSuave, VerdePetroleo)
        EstadoPedido.EN_PREPARACION -> Triple("En Preparación", DoradoAndino.copy(alpha = 0.25f), AzulOscuro)
        EstadoPedido.ENTREGADO -> Triple("Entregado", VerdeMentaSuave, VerdePetroleo)
        EstadoPedido.CANCELADO -> Triple("Cancelado", RojoFestivo.copy(alpha = 0.2f), RojoFestivo)
    }

    Surface(
        color = colorFondo,
        contentColor = colorTexto,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = texto,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}
