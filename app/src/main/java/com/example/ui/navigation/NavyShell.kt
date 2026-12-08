package com.example.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.UserEntity
import com.example.data.security.NavyModule
import com.example.data.security.RbacPolicy
import com.example.ui.theme.NavyExecutivePrimary
import com.example.ui.theme.PremiumBlueAccent
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavyShell(
    user: UserEntity,
    activeModule: NavyModule,
    breadcrumbTail: String?,
    globalSearchQuery: String,
    unreadNotificationsCount: Int,
    isDarkTheme: Boolean,
    snackbarHostState: SnackbarHostState,
    onModuleSelected: (NavyModule) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleTheme: () -> Unit,
    onOpenNotifications: () -> Unit,
    onLogout: () -> Unit,
    content: @Composable () -> Unit
) {
    val allowedModules = remember(user.roleCode, user.isActive) {
        RbacPolicy.visibleModulesFor(user)
    }
    var isSidebarCollapsed by remember { mutableStateOf(false) }
    var showSearchField by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 840.dp
        val drawerState = rememberDrawerState(DrawerValue.Closed)
        val scope = rememberCoroutineScope()

        val mainScaffold: @Composable () -> Unit = {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    Column {
                        TopAppBar(
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = NavyExecutivePrimary,
                                titleContentColor = PureWhite,
                                navigationIconContentColor = PureWhite,
                                actionIconContentColor = PureWhite
                            ),
                            navigationIcon = {
                                if (!isWideScreen) {
                                    IconButton(
                                        onClick = { scope.launch { drawerState.open() } },
                                        modifier = Modifier.testTag("btn_open_drawer")
                                    ) {
                                        Icon(Icons.Default.Menu, contentDescription = "Abrir menú")
                                    }
                                }
                            },
                            title = {
                                Column {
                                    Text(
                                        text = "NAVY EXECUTIVE",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.8.sp,
                                        color = PureWhite,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "${user.fullName} • ${RbacPolicy.roleOf(user).displayName}",
                                        fontSize = 10.sp,
                                        color = PureWhite.copy(alpha = 0.78f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = { showSearchField = !showSearchField },
                                    modifier = Modifier.testTag("btn_global_search_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (showSearchField) Icons.Default.Close else Icons.Default.Search,
                                        contentDescription = "Búsqueda global"
                                    )
                                }
                                IconButton(
                                    onClick = onOpenNotifications,
                                    modifier = Modifier.testTag("btn_top_notifications")
                                ) {
                                    BadgedBox(
                                        badge = {
                                            if (unreadNotificationsCount > 0) {
                                                Badge(containerColor = PremiumBlueAccent) {
                                                    Text(
                                                        text = unreadNotificationsCount.toString(),
                                                        color = PureWhite,
                                                        fontSize = 9.sp
                                                    )
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Default.Notifications, contentDescription = "Notificaciones")
                                    }
                                }
                                IconButton(
                                    onClick = onToggleTheme,
                                    modifier = Modifier.testTag("btn_toggle_theme")
                                ) {
                                    Icon(Icons.Default.Brightness4, contentDescription = "Modo claro/oscuro")
                                }
                                IconButton(
                                    onClick = onLogout,
                                    modifier = Modifier.testTag("btn_logout")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar sesión")
                                }
                            }
                        )

                        if (showSearchField) {
                            Surface(color = NavyExecutivePrimary, modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = globalSearchQuery,
                                    onValueChange = onSearchChange,
                                    placeholder = {
                                        Text(
                                            "Búsqueda global: expedientes, clientes, documentos...",
                                            color = PureWhite.copy(alpha = 0.7f),
                                            fontSize = 12.sp
                                        )
                                    },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = PureWhite,
                                        unfocusedTextColor = PureWhite,
                                        focusedBorderColor = PremiumBlueAccent,
                                        unfocusedBorderColor = PureWhite.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                        .testTag("input_global_search")
                                )
                            }
                        }

                        // Breadcrumbs corporativos
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "NAVY EXECUTIVE",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = "  /  ${activeModule.title}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (!breadcrumbTail.isNullOrBlank()) {
                                    Text(
                                        text = "  /  $breadcrumbTail",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    content()
                }
            }
        }

        if (isWideScreen) {
            Row(modifier = Modifier.fillMaxSize()) {
                SidebarContent(
                    modules = allowedModules,
                    activeModule = activeModule,
                    isCollapsed = isSidebarCollapsed,
                    showCollapseToggle = true,
                    onToggleCollapse = { isSidebarCollapsed = !isSidebarCollapsed },
                    onSelectModule = onModuleSelected,
                    modifier = Modifier
                        .width(if (isSidebarCollapsed) 76.dp else 252.dp)
                        .fillMaxHeight()
                )
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    mainScaffold()
                }
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = NavyExecutivePrimary,
                        modifier = Modifier.width(276.dp)
                    ) {
                        SidebarContent(
                            modules = allowedModules,
                            activeModule = activeModule,
                            isCollapsed = false,
                            showCollapseToggle = false,
                            onToggleCollapse = {},
                            onSelectModule = { mod ->
                                scope.launch { drawerState.close() }
                                onModuleSelected(mod)
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            ) {
                mainScaffold()
            }
        }
    }
}

@Composable
private fun SidebarContent(
    modules: List<NavyModule>,
    activeModule: NavyModule,
    isCollapsed: Boolean,
    showCollapseToggle: Boolean,
    onToggleCollapse: () -> Unit,
    onSelectModule: (NavyModule) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(NavyExecutivePrimary)
            .padding(vertical = 12.dp, horizontal = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (isCollapsed) Arrangement.Center else Arrangement.SpaceBetween
        ) {
            if (!isCollapsed) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccountBalance,
                        contentDescription = null,
                        tint = PremiumBlueAccent,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("NAVY EXECUTIVE", color = PureWhite, fontSize = 13.sp, fontWeight = FontWeight.Black)
                        Text("Paraguay • Corporate Law", color = PureWhite.copy(alpha = 0.65f), fontSize = 9.sp)
                    }
                }
            }
            if (showCollapseToggle) {
                IconButton(onClick = onToggleCollapse, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = if (isCollapsed) Icons.Default.ChevronRight else Icons.Default.ChevronLeft,
                        contentDescription = "Contraer barra lateral",
                        tint = PureWhite
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = PureWhite.copy(alpha = 0.14f))
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(modules, key = { it.routeKey }) { module ->
                val isSelected = module == activeModule
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) PremiumBlueAccent else PureWhite.copy(alpha = 0.0f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectModule(module) }
                        .testTag("nav_${module.routeKey}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = if (isCollapsed) Arrangement.Center else Arrangement.Start
                    ) {
                        Icon(
                            imageVector = iconForModule(module),
                            contentDescription = module.title,
                            tint = if (isSelected) PureWhite else PureWhite.copy(alpha = 0.78f),
                            modifier = Modifier.size(20.dp)
                        )
                        if (!isCollapsed) {
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = module.title,
                                color = if (isSelected) PureWhite else PureWhite.copy(alpha = 0.88f),
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun iconForModule(module: NavyModule): ImageVector = when (module) {
    NavyModule.DASHBOARD -> Icons.Default.Dashboard
    NavyModule.EXPEDIENTES -> Icons.Default.Gavel
    NavyModule.CLIENTES -> Icons.Default.Groups
    NavyModule.AGENDA -> Icons.Default.CalendarMonth
    NavyModule.TAREAS -> Icons.Default.Checklist
    NavyModule.DOCUMENTOS -> Icons.Default.FolderCopy
    NavyModule.NOTIFICACIONES -> Icons.Default.Notifications
    NavyModule.COLABORACION -> Icons.Default.Forum
    NavyModule.REPORTES -> Icons.Default.BarChart
    NavyModule.PORTAL_CLIENTE -> Icons.Default.PersonPin
    NavyModule.AUTOMATIZACION -> Icons.Default.AutoFixHigh
    NavyModule.ADMINISTRACION -> Icons.Default.AdminPanelSettings
    NavyModule.CONFIGURACION -> Icons.Default.Settings
}
