package com.cibertec.dannyjoyoexament2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cibertec.dannyjoyoexament2.data.DatabaseProvider
import com.cibertec.dannyjoyoexament2.data.Gastos
import com.cibertec.dannyjoyoexament2.data.obtenerCategoriaPorNombre
import com.cibertec.dannyjoyoexament2.repository.GastosRepository
import com.cibertec.dannyjoyoexament2.screens.AñadirGastoScreen
import com.cibertec.dannyjoyoexament2.ui.theme.Dannyjoyoexament2Theme
import com.cibertec.dannyjoyoexament2.viewmodel.GastoViewModel
import com.cibertec.dannyjoyoexament2.viewmodel.GastosViewModelFactory
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class) // Anotación necesaria para los componentes de M3
class MainActivity : ComponentActivity() {

    private val viewModel: GastoViewModel by viewModels {
        val database = DatabaseProvider.getDatabase(this.applicationContext)
        val repository = GastosRepository(database.daoGastos())
        GastosViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Dannyjoyoexament2Theme {
                val navController = rememberNavController()
                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()

                LaunchedEffect(Unit) {
                    viewModel.snackbarEvent.collect { message ->
                        scope.launch {
                            snackbarHostState.showSnackbar(message)
                        }
                    }
                }

                Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
                    NavHost(
                        navController = navController,
                        startDestination = "lista_gastos",
                        modifier = Modifier.padding(padding)
                    ) {
                        composable("lista_gastos") {
                            ListaGastosUI(
                                viewModel = viewModel,
                                navController = navController
                            )
                        }
                        composable("registrar_gasto") {
                            AñadirGastoScreen(
                                viewModel = viewModel,
                                onGastoAdded = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaGastosUI(viewModel: GastoViewModel, navController: NavController) {
    val gastos by viewModel.gastos.collectAsState()
    val totalGastos = gastos.sumOf { it.monto }

    // 1. Volvemos a la implementación original con un booleano para controlar la visibilidad
    var showBottomSheet by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var gastoSeleccionado by remember { mutableStateOf<Gastos?>(null) }

    // 2. Usamos el rememberModalBottomSheetState de Material 3
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lista de Gastos") },
                actions = {
                    FloatingActionButton(
                        onClick = { navController.navigate("registrar_gasto") },
                        containerColor = Color.Green,
                        contentColor = Color.White,
                        modifier = Modifier.padding(end = 16.dp),
                        elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp)
                    ) {
                        Icon(Icons.Default.Add, "Registrar Nuevo Gasto")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(16.dp)) {
                items(gastos, key = { it.id }) { gasto ->
                    GastoItem(
                        gasto = gasto,
                        onClick = {
                            gastoSeleccionado = gasto
                            showBottomSheet = true // Simplemente mostramos la hoja
                        }
                    )
                    Divider()
                }
            }
            TotalGastosView(total = totalGastos)
        }
    }

    // 3. El ModalBottomSheet se llama condicionalmente
    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = sheetState
        ) {
            Column(Modifier.padding(vertical = 16.dp)) {
                ListItem(
                    headlineContent = { Text("🗑️ Eliminar") },
                    modifier = Modifier.clickable {
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            showBottomSheet = false
                            showDeleteDialog = true
                        }
                    }
                )
                ListItem(
                    headlineContent = { Text("✕ Cancelar") },
                    modifier = Modifier.clickable {
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            showBottomSheet = false
                        }
                    }
                )
            }
        }
    }

    if (showDeleteDialog && gastoSeleccionado != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar Gasto") },
            text = { Text("¿Eliminar este gasto de $${String.format("%.2f", gastoSeleccionado!!.monto)}?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarGastos(gastoSeleccionado!!)
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) { Text("Eliminar") }
            },
            dismissButton = { Button(onClick = { showDeleteDialog = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
fun GastoItem(gasto: Gastos, onClick: () -> Unit) {
    val categoria = remember(gasto.categoria) { obtenerCategoriaPorNombre(gasto.categoria) }
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(categoria?.icono ?: "❓", fontSize = 24.sp)
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(gasto.descripcion.ifEmpty { gasto.categoria }, fontWeight = FontWeight.Bold)
            Text(dateFormat.format(Date(gasto.fecha)), fontSize = 12.sp, color = Color.Gray)
        }
        Text("-$${String.format("%.2f", gasto.monto)}", color = Color.Red, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun TotalGastosView(total: Double) {
    Box(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        Text(
            "Total: -$${String.format("%.2f", total)}",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Red
        )
    }
}