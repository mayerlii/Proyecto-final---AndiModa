package com.example.tienda_virtual.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.tienda_virtual.archivos.Rol
import com.example.tienda_virtual.ui.theme.BlancoPuro
import com.example.tienda_virtual.ui.theme.MoradoCiruela
import com.example.tienda_virtual.ui.theme.VerdePetroleoOscuro
import com.example.tienda_virtual.viewmodel.TiendaViewModel

data class BottomNavItem(
    val title: String,
    val route: String,
    val icon: ImageVector,
    val badgeCount: Int = 0,
)

@Composable
fun BottomNavigationBar(
    navController: NavController,
    currentRoute: String?,
    viewModel: TiendaViewModel
) {
    val rol = viewModel.usuarioActual?.rol ?: Rol.COMPRADOR

    val items = if (rol == Rol.VENDEDOR) {
        listOf(
            BottomNavItem(
                title = "Mi Tienda",
                route = Routes.VENDEDOR,
                icon = Icons.Default.Store
            ),
            BottomNavItem(
                title = "Agregar",
                route = Routes.AGREGAR_PRODUCTO,
                icon = Icons.Default.AddCircle
            ),
            BottomNavItem(
                title = "Pedidos",
                route = Routes.PEDIDOS,
                icon = Icons.AutoMirrored.Filled.ReceiptLong
            ),
            BottomNavItem(
                title = "Perfil",
                route = Routes.PERFIL,
                icon = Icons.Default.Person
            )
        )
    } else {
        listOf(
            BottomNavItem(
                title = "Inicio",
                route = Routes.COMPRADOR,
                icon = Icons.Default.Home
            ),
            BottomNavItem(
                title = "Carrito",
                route = Routes.CARRITO,
                icon = Icons.Default.ShoppingCart,
                badgeCount = viewModel.cantidadCarrito()
            ),
            BottomNavItem(
                title = "Pedidos",
                route = Routes.PEDIDOS,
                icon = Icons.AutoMirrored.Filled.ReceiptLong
            ),
            BottomNavItem(
                title = "Perfil",
                route = Routes.PERFIL,
                icon = Icons.Default.Person
            )
        )
    }

    NavigationBar(
        containerColor = BlancoPuro,
        modifier = Modifier
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
    ) {
        items.forEach { item ->
            val isSelected = currentRoute == item.route

            NavigationBarItem(
                selected = isSelected,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = VerdePetroleoOscuro,
                    unselectedIconColor = MoradoCiruela,
                    selectedTextColor = MoradoCiruela,
                    unselectedTextColor = MoradoCiruela,
                    indicatorColor = Color(0xFFE0F2F1) // Verde menta muy pálido
                ),
                onClick = {
                    if (currentRoute != item.route) {
                        val startDestination = if (rol == Rol.VENDEDOR) Routes.VENDEDOR else Routes.COMPRADOR
                        navController.navigate(item.route) {
                            popUpTo(startDestination) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    if (item.badgeCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge {
                                    Text(item.badgeCount.toString())
                                }
                            }
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title
                            )
                        }
                    } else {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title
                        )
                    }
                },
                label = {
                    Text(text = item.title)
                }
            )
        }
    }
}
