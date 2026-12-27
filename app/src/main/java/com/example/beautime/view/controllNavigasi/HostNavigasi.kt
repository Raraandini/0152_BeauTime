package com.example.beautime.view.controllNavigasi

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.example.beautime.ui.theme.*
import com.example.beautime.view.auth.AuthScreen
import com.example.beautime.view.booking.AntreanScreen
import com.example.beautime.view.component.*
import com.example.beautime.view.etiket.EtiketScreen
import com.example.beautime.view.pelanggan.HomePelangganScreen
import com.example.beautime.view.profil.ProfilScreen
import com.example.beautime.viewmodel.PelangganViewModel

@Composable
fun HostNavigasi(
    vm: PelangganViewModel = viewModel()
) {

    val pengguna = vm.akun

    // Loading pemeriksaan sesi
    if (vm.awal) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

        return
    }

    key(
        pengguna?.id_user,
        pengguna?.role
    ) {

        val nav = rememberNavController()

        val entry by nav.currentBackStackEntryAsState()

        val menu = listOf(
            "Beranda" to Icons.Outlined.Spa,

            "Antrean" to
                    Icons.AutoMirrored.Outlined.ReceiptLong,

            (if (vm.admin) "Jadwal" else "E-Tiket") to
                    Icons.Outlined.Event,

            "Profil" to Icons.Outlined.Person
        )

        val tab = entry?.destination?.route
            ?: "Beranda"

        var tiket by rememberSaveable {
            mutableStateOf<String?>(null)
        }

        fun pindah(route: String) {

            nav.navigate(route) {

                popUpTo("Beranda")

                launchSingleTop = true
            }
        }

        Scaffold(

            bottomBar = {

                if (pengguna != null) {

                    NavigationBar(
                        containerColor = Color.White
                    ) {

                        menu.forEach { (nama, ikon) ->

                            NavigationBarItem(
                                selected = tab == nama,

                                onClick = {
                                    pindah(nama)
                                },

                                icon = {
                                    Icon(
                                        ikon,
                                        contentDescription = null
                                    )
                                },

                                label = {
                                    Text(nama)
                                },

                                colors =
                                    NavigationBarItemDefaults.colors(
                                        indicatorColor = Beige
                                    )
                            )
                        }
                    }
                }
            }

        ) { padding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .consumeWindowInsets(padding)
                    .imePadding()
            ) {

                if (pengguna != null) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 16.dp,
                                vertical = 8.dp
                            ),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Kecil(
                                if (vm.admin) {
                                    "BeauTime • Admin"
                                } else {
                                    "BeauTime Salon"
                                },
                                Honey
                            )

                            Text(
                                text = if (tab == "Beranda") {
                                    "Halo, " +
                                            pengguna.nama.substringBefore(" ")
                                } else {
                                    tab
                                },

                                style =
                                    MaterialTheme.typography.titleLarge
                            )
                        }

                        IconButton(
                            onClick = vm::muat,
                            enabled = !vm.sibuk
                        ) {

                            Icon(
                                Icons.Outlined.Refresh,
                                "Muat ulang"
                            )
                        }
                    }
                }

                if (vm.sibuk) {

                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Informasi hasil request
                if (vm.pesan.isNotBlank()) {

                    Row(
                        modifier = Modifier.padding(
                            horizontal = 16.dp
                        ),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            text = vm.pesan,
                            modifier = Modifier.weight(1f),
                            color = Honey
                        )

                        TextButton(
                            onClick = {
                                vm.pesan = ""
                            }
                        ) {

                            Text("Tutup")
                        }
                    }
                }

                // Navigasi sebelum login
                if (pengguna == null) {

                    LaunchedEffect(vm.baruDaftar) {

                        if (vm.baruDaftar) {

                            nav.popBackStack(
                                "login",
                                false
                            )

                            vm.baruDaftar = false
                        }
                    }

                    NavHost(
                        navController = nav,
                        startDestination = "login"
                    ) {

                        composable("login") {

                            AuthScreen(
                                vm,
                                false
                            ) {

                                vm.pesan = ""

                                nav.navigate("daftar")
                            }
                        }

                        composable("daftar") {

                            AuthScreen(
                                vm,
                                true
                            ) {

                                vm.pesan = ""

                                nav.popBackStack()
                            }
                        }
                    }

                } else {

                    // Navigasi setelah login
                    NavHost(
                        navController = nav,
                        startDestination = "Beranda"
                    ) {

                        composable("Beranda") {

                            HomePelangganScreen(
                                vm,
                                false
                            ) {

                                pindah("Antrean")
                            }
                        }

                        composable("Antrean") {

                            AntreanScreen(vm) {

                                tiket = it

                                pindah("E-Tiket")
                            }
                        }

                        if (vm.admin) {

                            composable("Jadwal") {

                                HomePelangganScreen(
                                    vm,
                                    true
                                ) {}
                            }

                        } else {

                            composable("E-Tiket") {

                                EtiketScreen(
                                    vm,
                                    tiket
                                ) {

                                    tiket = null
                                }
                            }
                        }

                        composable("Profil") {

                            ProfilScreen(vm)
                        }
                    }
                }
            }
        }
    }
}