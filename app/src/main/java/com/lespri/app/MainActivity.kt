package com.lespri.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lespri.app.ui.AppViewModel
import com.lespri.app.ui.LespriTheme
import com.lespri.app.ui.screens.DashboardScreen
import com.lespri.app.ui.screens.ExportImportScreen
import com.lespri.app.ui.screens.FaqScreen
import com.lespri.app.ui.screens.HelpScreen
import com.lespri.app.ui.screens.JadwalDetailScreen
import com.lespri.app.ui.screens.JadwalFormScreen
import com.lespri.app.ui.screens.JenjangScreen
import com.lespri.app.ui.screens.KelasScreen
import com.lespri.app.ui.screens.JadwalFormScreen
import com.lespri.app.ui.screens.JadwalScreen
import com.lespri.app.ui.screens.KeuanganScreen
import com.lespri.app.ui.screens.MapelScreen
import com.lespri.app.ui.screens.MuridDetailScreen
import com.lespri.app.ui.screens.MuridFormScreen
import com.lespri.app.ui.screens.MuridListScreen
import com.lespri.app.ui.screens.LiburRentangScreen
import com.lespri.app.ui.screens.PengecualianFormScreen
import com.lespri.app.ui.screens.PresensiFormScreen
import com.lespri.app.ui.screens.ResetScreen
import com.lespri.app.ui.screens.SearchScreen
import com.lespri.app.ui.screens.SettingsScreen
import com.lespri.app.ui.screens.TagihanDetailScreen
import com.lespri.app.ui.screens.TutorDetailScreen
import com.lespri.app.ui.screens.TutorFormScreen
import com.lespri.app.ui.screens.TutorListScreen
import com.lespri.app.ui.screens.WaTemplatesScreen

class MainActivity : ComponentActivity() {
    private val notifPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            LespriTheme {
                val vm: AppViewModel = viewModel()
                AppRoot(vm)
            }
        }
    }
}

private data class BottomItem(val route: String, val label: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(vm: AppViewModel) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: "dashboard"
    val snack by vm.snack.collectAsStateWithLifecycle()
    val snackbarHost = remember { SnackbarHostState() }
    var overflowOpen by remember { mutableStateOf(false) }

    LaunchedEffect(snack) {
        snack?.let {
            snackbarHost.showSnackbar(it)
            vm.clearSnack()
        }
    }

    val bottomItems = listOf(
        BottomItem("dashboard", "Dashboard"),
        BottomItem("murid", "Murid"),
        BottomItem("tutor", "Tutor"),
        BottomItem("jadwal", "Jadwal"),
        BottomItem("keuangan", "Keuangan")
    )
    val topLevel = bottomItems.map { it.route }
    val baseRoute = currentRoute.substringBefore("?").substringBefore("/")
    // Tab bawah tetap tersorot di layar turunan (detail/form) sesuai bagiannya.
    val activeTab = when (baseRoute) {
        "dashboard" -> "dashboard"
        "murid", "murid_form", "murid_detail" -> "murid"
        "tutor", "tutor_form", "tutor_detail" -> "tutor"
        "jadwal", "jadwal_form", "jadwal_detail", "presensi_form", "pengecualian_form", "libur_rentang" -> "jadwal"
        "keuangan", "tagihan_detail" -> "keuangan"
        else -> null
    }
    val isTop = currentRoute.substringBefore("?") in topLevel
    val title = when (baseRoute) {
        "dashboard" -> "Dashboard"
        "murid" -> "Murid"
        "murid_form" -> "Tambah/Ubah Murid"
        "murid_detail" -> "Detail Murid"
        "tutor" -> "Tutor"
        "tutor_form" -> "Tambah/Ubah Tutor"
        "tutor_detail" -> "Detail Tutor"
        "jadwal" -> "Jadwal"
        "jadwal_form" -> "Tambah/Ubah Jadwal"
        "jadwal_detail" -> "Detail Jadwal"
        "jenjang" -> "Jenjang"
        "kelas" -> "Kelas"
        "presensi_form" -> "Kehadiran"
        "pengecualian_form" -> "Pengaturan Sesi"
        "libur_rentang" -> "Libur Beberapa Tanggal"
        "keuangan" -> "Keuangan"
        "tagihan_detail" -> "Detail Tagihan"
        "mapel" -> "Mata Pelajaran"
        "wa" -> "Pesan WhatsApp"
        "csv" -> "Backup & Pulihkan Data"
        "settings" -> "Pengaturan"
        "reset" -> "Reset Data"
        "faq" -> "FAQ"
        "help" -> "Asisten Lespri"
        "search" -> "Pencarian"
        else -> "lespri"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    if (!isTop) {
                        IconButton(onClick = { nav.popBackStack() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                        }
                    }
                },
                actions = {
                    if (baseRoute == "dashboard") {
                        IconButton(onClick = { nav.navigate("search") }) {
                            Icon(Icons.Default.Search, contentDescription = "Cari")
                        }
                    }
                    IconButton(onClick = { overflowOpen = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu lainnya")
                    }
                    DropdownMenu(expanded = overflowOpen, onDismissRequest = { overflowOpen = false }) {
                        val items = listOf(
                            "Mata Pelajaran" to "mapel",
                            "Jenjang" to "jenjang",
                            "Kelas" to "kelas",
                            "Pesan WhatsApp" to "wa",
                            "Backup & Pulihkan Data" to "csv",
                            "Pengaturan" to "settings"
                        )
                        for ((label, route) in items) {
                            DropdownMenuItem(text = { Text(label) }, onClick = {
                                overflowOpen = false
                                vm.formDrafts.commit()
                                nav.navigate(route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = false }
                                    launchSingleTop = true
                                }
                            })
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (baseRoute != "help" && baseRoute != "faq") {
                NavigationBar {
                    for (item in bottomItems) {
                        val selected = activeTab == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                vm.formDrafts.commit()
                                if (item.route == "dashboard") {
                                    // Dashboard adalah start destination: jangan simpan/pulihkan state di atasnya,
                                    // agar tab Dashboard tidak memulihkan halaman yang dibuka dari Aksi Cepat.
                                    nav.navigate(item.route) {
                                        popUpTo(nav.graph.findStartDestination().id) { saveState = false }
                                        launchSingleTop = true
                                    }
                                } else {
                                    nav.navigate(item.route) {
                                        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    when (item.route) {
                                        "dashboard" -> Icons.Default.Home
                                        "murid" -> Icons.Default.Person
                                        "tutor" -> Icons.Default.School
                                        "jadwal" -> Icons.Default.DateRange
                                        else -> Icons.Default.Payments
                                    },
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (baseRoute == "dashboard") {
                FloatingActionButton(onClick = {
                    nav.navigate("help") {
                        popUpTo(nav.graph.findStartDestination().id) { saveState = false }
                        launchSingleTop = true
                    }
                }) {
                    Icon(Icons.Default.Chat, contentDescription = "Asisten Lespri")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHost) }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = "dashboard",
            modifier = Modifier.padding(padding)
        ) {
            composable("dashboard") { DashboardScreen(vm, nav) }
            composable("murid") { MuridListScreen(vm, nav) }
            composable(
                "murid_form?id={id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType; nullable = true; defaultValue = null })
            ) { entry -> MuridFormScreen(vm, nav, entry.arguments?.getString("id")) }
            composable("murid_detail/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                MuridDetailScreen(vm, nav, entry.arguments?.getString("id") ?: "")
            }
            composable("tutor") { TutorListScreen(vm, nav) }
            composable(
                "tutor_form?id={id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType; nullable = true; defaultValue = null })
            ) { entry -> TutorFormScreen(vm, nav, entry.arguments?.getString("id")) }
            composable("tutor_detail/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                TutorDetailScreen(vm, nav, entry.arguments?.getString("id") ?: "")
            }
            composable("jadwal") { JadwalScreen(vm, nav) }
            composable(
                "jadwal_form?id={id}&muridId={muridId}",
                arguments = listOf(
                    navArgument("id") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("muridId") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) { entry ->
                JadwalFormScreen(vm, nav, entry.arguments?.getString("id"), entry.arguments?.getString("muridId"))
            }
            composable("jadwal_detail/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                JadwalDetailScreen(vm, nav, entry.arguments?.getString("id") ?: "")
            }
            composable("jenjang") { JenjangScreen(vm, nav) }
            composable("kelas") { KelasScreen(vm, nav) }
            composable(
                "presensi_form?jadwalId={jadwalId}&presensiId={presensiId}&tanggal={tanggal}&sesiKey={sesiKey}&ketidakhadiranId={ketidakhadiranId}",
                arguments = listOf(
                    navArgument("jadwalId") { type = NavType.StringType; defaultValue = "" },
                    navArgument("presensiId") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("tanggal") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("sesiKey") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("ketidakhadiranId") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) { entry ->
                PresensiFormScreen(
                    vm, nav,
                    entry.arguments?.getString("jadwalId") ?: "",
                    entry.arguments?.getString("presensiId"),
                    entry.arguments?.getString("tanggal"),
                    entry.arguments?.getString("sesiKey"),
                    entry.arguments?.getString("ketidakhadiranId")
                )
            }
            composable(
                "pengecualian_form?jadwalId={jadwalId}&tanggal={tanggal}&id={id}",
                arguments = listOf(
                    navArgument("jadwalId") { type = NavType.StringType; defaultValue = "" },
                    navArgument("tanggal") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("id") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) { entry ->
                PengecualianFormScreen(
                    vm, nav,
                    entry.arguments?.getString("jadwalId") ?: "",
                    entry.arguments?.getString("tanggal"),
                    entry.arguments?.getString("id")
                )
            }
            composable("libur_rentang") { LiburRentangScreen(vm, nav) }
            composable("keuangan") { KeuanganScreen(vm, nav) }
            composable("tagihan_detail/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                TagihanDetailScreen(vm, nav, entry.arguments?.getString("id") ?: "")
            }
            composable("mapel") { MapelScreen(vm, nav) }
            composable("wa") { WaTemplatesScreen(vm) }
            composable("csv") { ExportImportScreen(vm) }
            composable("settings") { SettingsScreen(vm, nav) }
            composable("reset") { ResetScreen(vm, nav) }
            composable("faq") { FaqScreen(vm) }
            composable("help") { HelpScreen(vm, nav) }
            composable("search") { SearchScreen(vm, nav) }
        }
    }
}
