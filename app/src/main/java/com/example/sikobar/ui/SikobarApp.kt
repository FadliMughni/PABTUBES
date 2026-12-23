package com.example.sikobar.ui

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sikobar.data.AppContainer
import com.example.sikobar.data.LoadState
import com.example.sikobar.data.Session
import com.example.sikobar.data.SessionState
import com.example.sikobar.data.StockType
import com.example.sikobar.data.UserRole
import com.example.sikobar.ui.components.AppBottomBar
import com.example.sikobar.ui.components.AppIcons
import com.example.sikobar.ui.components.AppTopBar
import com.example.sikobar.ui.components.NavItem
import com.example.sikobar.ui.screens.*
import com.example.sikobar.ui.theme.AppBackground

private val OwnerTabs = listOf(
    NavItem("Beranda", Icons.Outlined.Home),
    NavItem("Produk", AppIcons.Box),
    NavItem("Stok", Icons.Outlined.SwapVert),
    NavItem("Profil", Icons.Outlined.Person),
)

private val CashierTabs = listOf(
    NavItem("Beranda", Icons.Outlined.Home),
    NavItem("Produk", AppIcons.Box),
    NavItem("Riwayat", Icons.Outlined.History),
    NavItem("Profil", Icons.Outlined.Person),
)

/** Titik masuk UI: halaman login atau aplikasi, tergantung sesi. */
@Composable
fun SikobarApp(container: AppContainer) {
    val session by container.session.state.collectAsState()
    val auth = viewModel { AuthViewModel(container.auth) }

    when (val state = session) {
        SessionState.Loading -> Box(Modifier.fillMaxSize().background(AppBackground))
        is SessionState.LoggedOut -> AuthFlow(auth, state.expired)
        // key: semua layar dan ViewModel dibuat baru untuk setiap login, jadi data akun lama tidak terbawa.
        is SessionState.LoggedIn -> key(state.session.token) { LoggedInApp(container, state.session, auth) }
    }
}

@Composable
private fun AuthFlow(auth: AuthViewModel, sessionExpired: Boolean) {
    val form by auth.form.state.collectAsState()
    var registering by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(registering) { auth.form.reset() }
    BackHandler(enabled = registering) { registering = false }

    if (registering) {
        RegisterScreen(form = form, onBack = { registering = false }, onRegister = auth::register)
    } else {
        LoginScreen(
            form = form,
            sessionExpired = sessionExpired,
            onLogin = auth::login,
            onRegister = { registering = true }
        )
    }
}

@Composable
private fun LoggedInApp(container: AppContainer, session: Session, auth: AuthViewModel) {
    val context = LocalContext.current
    val id = session.token
    val isOwner = session.user.role == UserRole.OWNER
    val nav = viewModel(key = "nav-$id") { NavViewModel() }
    val products = viewModel(key = "products-$id") { ProductViewModel(container.products) }
    val categories = viewModel(key = "categories-$id") { CategoryViewModel(container.categories) }
    val stock = viewModel(key = "stock-$id") { StockViewModel(container.stock) }
    // Menyimpan pencarian, filter, dan posisi gulir tiap tab saat membuka layar lain.
    val tabStates = rememberSaveableStateHolder()

    BackHandler(enabled = nav.backStack.size > 1) { nav.back() }

    when (val route = nav.backStack.last()) {
        Route.Main -> MainShell(session, nav, products, categories, stock, auth, tabStates)

        is Route.ProductDetail -> {
            val vm = detailViewModel(container, id, route.productId)
            val state by vm.detail.state.collectAsState()
            val form by vm.form.state.collectAsState()
            LaunchedEffect(Unit) { vm.detail.load() }
            FormErrorToast(form)
            WithBackBar("Detail Produk", nav, show = state.data == null) {
                StateContent(state, onRetry = vm.detail::load) { detail ->
                    ProductDetailScreen(
                        product = detail.product,
                        history = detail.history,
                        canEdit = isOwner,
                        onBack = nav::back,
                        onEdit = { nav.navigate(Route.ProductForm(route.productId)) },
                        onDelete = { vm.delete { nav.back(); showToast(context, it) } },
                        onStockIn = { nav.navigate(Route.StockRecord(route.productId, StockType.IN)) },
                        onStockOut = { nav.navigate(Route.StockRecord(route.productId, StockType.OUT)) }
                    )
                }
            }
        }

        is Route.ProductForm -> {
            val form by products.form.state.collectAsState()
            val categoryState by categories.categories.state.collectAsState()
            // Ubah produk hanya dibuka dari detail, jadi datanya sudah dimuat.
            val initial = route.productId?.let { detailViewModel(container, id, it).detail.state.collectAsState().value.data?.product }
            LaunchedEffect(Unit) {
                products.form.reset()
                categories.categories.load()
            }
            FormErrorToast(form)
            WithBackBar("Produk", nav, show = categoryState.data == null) {
                StateContent(categoryState, onRetry = categories.categories::load) { list ->
                    ProductFormScreen(
                        initial = initial,
                        categories = list,
                        form = form,
                        onBack = nav::back,
                        onSave = { product, photo -> products.save(product, photo) { nav.back(); showToast(context, it) } }
                    )
                }
            }
        }

        is Route.StockRecord -> StockRecordRoute(
            products = products,
            stock = stock,
            initialProductId = route.productId,
            initialType = route.type,
            allowStockIn = isOwner,
            onBack = nav::back,
            onSaved = nav::back
        )

        Route.Categories -> {
            val state by categories.categories.state.collectAsState()
            val form by categories.form.state.collectAsState()
            LaunchedEffect(Unit) {
                categories.form.reset()
                categories.categories.load()
            }
            FormErrorToast(form)
            WithBackBar("Kategori Produk", nav, show = state.data == null) {
                StateContent(state, onRetry = categories.categories::load) { list ->
                    CategoryScreen(
                        categories = list,
                        form = form,
                        onBack = nav::back,
                        onSave = { categoryId, name, close ->
                            categories.save(categoryId, name) { close(); showToast(context, it) }
                        },
                        onDelete = { categories.delete(it) { message -> showToast(context, message) } }
                    )
                }
            }
        }

        Route.History -> HistoryRoute(stock, onBack = nav::back)

        Route.Cashiers -> {
            val vm = viewModel(key = "cashiers-$id") { CashierViewModel(container.cashiers) }
            val state by vm.cashiers.state.collectAsState()
            val form by vm.form.state.collectAsState()
            LaunchedEffect(Unit) {
                vm.form.reset()
                vm.cashiers.load()
            }
            FormErrorToast(form)
            WithBackBar("Kelola Akun Kasir", nav, show = state.data == null) {
                StateContent(state, onRetry = vm.cashiers::load) { list ->
                    CashierScreen(
                        cashiers = list,
                        form = form,
                        onBack = nav::back,
                        onAdd = { name, email, password, close ->
                            vm.add(name, email, password) { close(); showToast(context, it) }
                        },
                        onDeactivate = { vm.deactivate(it) { message -> showToast(context, message) } },
                        onActivate = { vm.activate(it) { message -> showToast(context, message) } }
                    )
                }
            }
        }

        Route.EditProfile -> {
            val form by auth.form.state.collectAsState()
            LaunchedEffect(Unit) { auth.form.reset() }
            FormErrorToast(form)
            EditProfileScreen(
                user = session.user,
                store = session.store.takeIf { isOwner },
                form = form,
                onBack = nav::back,
                onSave = { name, email, store ->
                    auth.updateProfile(name, email, store) { nav.back(); showToast(context, it) }
                }
            )
        }

        Route.ChangePassword -> {
            val form by auth.form.state.collectAsState()
            LaunchedEffect(Unit) { auth.form.reset() }
            FormErrorToast(form)
            ChangePasswordScreen(
                form = form,
                onBack = nav::back,
                onSave = { old, new -> auth.changePassword(old, new) { nav.back(); showToast(context, it) } }
            )
        }
    }
}

@Composable
private fun detailViewModel(container: AppContainer, sessionId: String, productId: Int): ProductDetailViewModel =
    viewModel(key = "detail-$productId-$sessionId") { ProductDetailViewModel(productId, container.products) }

/** Bar judul untuk keadaan loading dan error. Setelah data ada, layar memakai bar judulnya sendiri. */
@Composable
private fun WithBackBar(title: String, nav: NavViewModel, show: Boolean, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize().background(AppBackground)) {
        if (show) AppTopBar(title = title, onBack = nav::back)
        content()
    }
}

@Composable
private fun StockRecordRoute(
    products: ProductViewModel,
    stock: StockViewModel,
    initialProductId: Int?,
    initialType: StockType,
    allowStockIn: Boolean,
    onBack: (() -> Unit)?,
    onSaved: () -> Unit,
    onHistory: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val state by products.products.state.collectAsState()
    val form by stock.form.state.collectAsState()
    LaunchedEffect(Unit) {
        stock.form.reset()
        products.products.load()
    }
    FormErrorToast(form)
    Column(Modifier.fillMaxSize().background(AppBackground)) {
        if (state.data == null) AppTopBar(title = "Catat Stok", onBack = onBack)
        StateContent(state, onRetry = products.products::load) { list ->
            StockRecordScreen(
                products = list,
                initialProductId = initialProductId,
                initialType = initialType,
                saving = form.saving,
                allowStockIn = allowStockIn,
                onBack = onBack,
                onHistory = onHistory,
                onSave = { productId, type, quantity, note, date, clear ->
                    stock.record(productId, type, quantity, note, date) {
                        clear()
                        onSaved()
                        showToast(context, it)
                    }
                }
            )
        }
    }
}

@Composable
private fun HistoryRoute(stock: StockViewModel, onBack: (() -> Unit)?) {
    val state by stock.history.state.collectAsState()
    LaunchedEffect(Unit) { stock.history.load() }
    Column(Modifier.fillMaxSize().background(AppBackground)) {
        AppTopBar(title = "Riwayat Stok", onBack = onBack)
        StateContent(state, onRetry = stock.history::load) { HistoryList(it) }
    }
}

/** Layar utama dengan navigasi bawah (berbeda untuk Pemilik dan Kasir). */
@Composable
private fun MainShell(
    session: Session,
    nav: NavViewModel,
    products: ProductViewModel,
    categories: CategoryViewModel,
    stock: StockViewModel,
    auth: AuthViewModel,
    tabStates: SaveableStateHolder,
) {
    val isOwner = session.user.role == UserRole.OWNER
    val tabs = if (isOwner) OwnerTabs else CashierTabs

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            AppBottomBar(items = tabs, selectedIndex = nav.mainTab, onSelect = { nav.mainTab = it })
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().background(AppBackground).padding(padding).consumeWindowInsets(padding)) {
            tabStates.SaveableStateProvider(nav.mainTab) {
                when (nav.mainTab) {
                    0 -> {
                        val state by stock.dashboard.state.collectAsState()
                        LaunchedEffect(Unit) { stock.dashboard.load() }
                        StateContent(state, onRetry = stock.dashboard::load) { summary ->
                            if (isOwner) {
                                OwnerDashboardScreen(
                                    storeName = session.store.name,
                                    summary = summary,
                                    onAddProduct = { nav.navigate(Route.ProductForm(null)) },
                                    onStockIn = { nav.navigate(Route.StockRecord(null, StockType.IN)) },
                                    onStockOut = { nav.navigate(Route.StockRecord(null, StockType.OUT)) },
                                    onCategories = { nav.navigate(Route.Categories) },
                                    onSeeAllRestock = nav::openRestock,
                                    onProductClick = { nav.navigate(Route.ProductDetail(it)) }
                                )
                            } else {
                                CashierDashboardScreen(
                                    user = session.user,
                                    summary = summary,
                                    onRecordOut = { nav.navigate(Route.StockRecord(null, StockType.OUT)) },
                                    onSeeRestock = nav::openRestock,
                                    onSeeHistory = { nav.mainTab = 2 }
                                )
                            }
                        }
                    }

                    1 -> {
                        val state by products.products.state.collectAsState()
                        val categoryState by categories.categories.state.collectAsState()
                        val reload = {
                            products.products.load()
                            categories.categories.load()
                        }
                        LaunchedEffect(Unit) { reload() }
                        ProductListScreen(
                            products = state.data.orEmpty(),
                            categories = categoryState.data.orEmpty().map { it.name },
                            loadState = when {
                                state.data != null -> LoadState.CONTENT
                                state.error != null -> LoadState.ERROR
                                else -> LoadState.LOADING
                            },
                            errorMessage = state.error,
                            canEdit = isOwner,
                            onProductClick = { nav.navigate(Route.ProductDetail(it)) },
                            onAddProduct = { nav.navigate(Route.ProductForm(null)) },
                            onRetry = reload,
                            restockOnly = nav.restockOnly,
                            onRestockOnlyChange = { nav.restockOnly = it }
                        )
                    }

                    2 -> if (isOwner) {
                        StockRecordRoute(
                            products = products,
                            stock = stock,
                            initialProductId = null,
                            initialType = StockType.IN,
                            allowStockIn = true,
                            onBack = null,
                            onSaved = products.products::load,
                            onHistory = { nav.navigate(Route.History) }
                        )
                    } else {
                        HistoryRoute(stock, onBack = null)
                    }

                    else -> ProfileScreen(
                        user = session.user,
                        store = session.store,
                        onEditProfile = { nav.navigate(Route.EditProfile) },
                        onManageCashier = { nav.navigate(Route.Cashiers) },
                        onCategories = { nav.navigate(Route.Categories) },
                        onChangePassword = { nav.navigate(Route.ChangePassword) },
                        onLogout = auth::logout
                    )
                }
            }
        }
    }
}
