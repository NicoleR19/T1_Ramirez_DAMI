package com.cibertec.t1_ramirez_mejia_dami

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cibertec.t1_ramirez_mejia_dami.ui.theme.InputSection
import com.cibertec.t1_ramirez_mejia_dami.ui.theme.T1_Ramirez_Mejia_DAMITheme
import com.cibertec.t1_ramirez_mejia_dami.ui.theme.libroItem
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            T1_Ramirez_Mejia_DAMITheme {
                Surface (modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    LibroMundoApp()
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    T1_Ramirez_Mejia_DAMITheme {
        Greeting("Android")
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibroMundoApp(){
    val listaLibros= remember { mutableStateListOf<Libro>() }

    var titulo by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("") }

    var categoriaSeleccionada by remember { mutableStateOf("Seleccionar") }
    val categorias= arrayOf("Seleccionar","Fantasia","Accion","Romance","Ciencia Ficccion")

    var subtotalDisply by remember { mutableStateOf("S/. 0.00") }
    var descuentoDisply by remember { mutableStateOf("S/. 0.00 (0%)") }
    var totalDisply by remember { mutableStateOf("S/. 0.00") }

    var resumenFabEnable by remember { mutableStateOf(false) }
    var libroAEliminar by remember { mutableStateOf<Libro?>(null) }

    val snakebarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var dialogState by remember { mutableStateOf<Pair<String, String>?>(null) }//Pair Empareja Titulo y mensaje

    var showResumenDialog by remember { mutableStateOf(false) }

    val showSnackbar : (String, Color)-> Unit = {msg, color ->
        scope.launch {
            snakebarHostState.showSnackbar(
                message= msg,
                withDismissAction = true,
                actionLabel = "Ok"
            )
        }
    }

    val updateTotalDisplay: (sub:String,desc:String, total:String) ->Unit = {
        sub, desc, total ->
        subtotalDisply=sub
        descuentoDisply=desc
        totalDisply=total
    }

    val onCleanField ={
        titulo= ""
        precio=""
        cantidad=""
    }
    val recalcularTotal: () -> Unit = {
        calcularTotal(listaLibros,updateTotalDisplay,showSnackbar)
    }

    val onLibroDelete: (Libro)->Unit={libroToDelete->
        libroAEliminar = libroToDelete
    }

    val onCleanCarritoClick: ()->Unit={
        dialogState = Pair("Confirmar Limpieza","¿Estas seguro de que deseas Limpiar el carrito?")
    }

    val onConfirmClean:()->Unit={
        listaLibros.clear()
        recalcularTotal()
        onCleanField()
        resumenFabEnable=false
        showSnackbar("Carrito Limpiado",Color.Blue)
    }

    Scaffold (snackbarHost = { SnackbarHost(snakebarHostState) },
        floatingActionButton = {
            if(resumenFabEnable){
                FloatingActionButton(
                    onClick = {showResumenDialog=true}
                ) {
                    Icon(Icons.Default.Info, contentDescription = "MostrarResumen")
                }
            }
        }
        ){ paddingValues ->
        Column (modifier = Modifier.padding(paddingValues).padding(16.dp).verticalScroll(
            rememberScrollState()
        )){
            Text("Agregar Libro", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))
            InputSection(
                titulo=titulo, onTituloChange = {titulo=it},
                precio=precio, onPrecioChange = {precio=it},
                cantidad=cantidad, onCantidadChange = {cantidad=it},
                categorias=categorias,
                categoriaSeleccionada=categoriaSeleccionada,
                onCategoriaSelected = {categoriaSeleccionada=it}
            )
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = {
                    agregarLibro(
                        titulo, precio, cantidad, categoriaSeleccionada,
                        mostrarAlerta = { titulo, mensaje -> dialogState = Pair(titulo, mensaje) },
                        mostrarSnackbar = showSnackbar,
                        onClean = onCleanField,
                        listaLibros = listaLibros
                    )
                    if(dialogState==null)  recalcularTotal()
                },
                modifier =Modifier.fillMaxWidth()
            ) { Text("Agregar Libro") }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Libros en Carrito", style = MaterialTheme.typography.titleLarge)

            Spacer(modifier = Modifier.height(8.dp) )

            Box(modifier = Modifier.heightIn(max = 200.dp)){
                LazyColumn (modifier=Modifier.fillMaxSize()){
                    items(listaLibros){ libro ->
                        libroItem(libro = libro, onDelete=onLibroDelete)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(text="Subtotal: ${subtotalDisply}", style = MaterialTheme.typography.bodyLarge)
            Text(text="Descuento: ${descuentoDisply}", style = MaterialTheme.typography.bodyLarge)
            Text(text="Total a pagar: ${totalDisply}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.ExtraBold)

            Spacer(modifier = Modifier.height(16.dp))

            Row (modifier = Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                OutlinedButton(onClick = onCleanCarritoClick,modifier=Modifier.weight(1f).padding(end = 8.dp))
                { Text("Limpiar") }

                Button(onClick = {recalcularTotal(); resumenFabEnable=true},
                    modifier= Modifier.weight(1f))
                { Text("Calcular") }
            }
        }

        if(showResumenDialog){
            AlertDialog(
                onDismissRequest = {showResumenDialog=false},
                title = { Text("Resumen de compra") },
                text={
                    Column {
                        Text("Total de Libros: ${listaLibros.sumOf { it.cantidad }}")
                        Spacer(Modifier.height(8.dp))
                        Text("Subtoral: ${subtotalDisply}")
                        Text("Descuento: ${descuentoDisply}")
                        Text("Toral: ${totalDisply}", fontWeight = FontWeight.ExtraBold)
                    }
                },
                confirmButton = {
                    Button(onClick = {showResumenDialog=false}) { Text("Cerrar") }
                }
            )
        }
        dialogState?.let { (title, message) ->
            AlertDialog(
                onDismissRequest = { dialogState = null },
                title = { Text(title) },
                text = { Text(message) },
                confirmButton = {
                    Button(onClick = {
                        dialogState = null
                        if (title.contains("Limpieza")) onConfirmClean()
                    }) { Text("Aceptar") }
                },
                dismissButton = if (title.contains("Limpieza")) {
                    { Button(onClick = { dialogState = null }) { Text("Cancelar") } }
                } else null
            )
        }

        libroAEliminar?.let { libro ->
            AlertDialog(
                onDismissRequest = { libroAEliminar = null },
                title = { Text("Confirmar Eliminación") },
                text = { Text("¿Eliminar '${libro.titulo}' del carrito?") },
                confirmButton = {
                    Button(onClick = {
                        listaLibros.remove(libro)
                        recalcularTotal()
                        libroAEliminar = null
                        showSnackbar("Libro eliminado del carrito", Color.Red)
                    }) { Text("Eliminar") }
                },
                dismissButton = {
                    Button(onClick = { libroAEliminar = null }) { Text("Cancelar") }
                }
            )
        }
    }
}

fun agregarLibro(titulo:String, precioStr:String,cantidadStr:String,categoria:String,
                 mostrarAlerta:(String,String)->Unit,
                 mostrarSnackbar:(String,Color)-> Unit,
                 onClean:()->Unit,
                 listaLibros: SnapshotStateList<Libro>){
    if (titulo.isBlank()){
        mostrarAlerta("Error de Validacion","Por favor, ingrese Titulo")
        return
    }

    val precio= precioStr.toDoubleOrNull()
    val cantidad=cantidadStr.toIntOrNull()

    if (precio==null || precio<=0 || cantidad ==null || cantidad<=0){
        mostrarAlerta("Error de Validacion","El precio y la cantidad deben ser mayores a 0")
        return
    }
    if (categoria=="Seleccionar"){
        mostrarAlerta("Error de Validacion","Por favor, seleccione una categoria")
        return
    }
    val subtotalCalculado=precio*cantidad
    val nuevoLibro=Libro(titulo,precio,cantidad,categoria,subtotalCalculado)
    listaLibros.add(nuevoLibro)
    mostrarSnackbar("Libro agregado al carrito",Color.Green)
    onClean()
}


fun calcularTotal(listaLibros: SnapshotStateList<Libro>,
                  updateDisplays: (sub:String,desc:String,total:String) -> Unit,
                  mostrarSnackbar: (msg:String, color:Color) -> Unit) {

    if(listaLibros.isEmpty()){
        updateDisplays("S/. 0.00", "S/. 0.00 (0%)", "S/. 0.00")
        mostrarSnackbar("El carrito esta vacio",Color.Gray)
    }
    val subtotalGeneral= listaLibros.sumOf { it.subtotal }
    val cantidadTotalLibros= listaLibros.sumOf { it.cantidad }

    val (descuentoPorcentaje, colorSnackbar, mensajeBase)=when (cantidadTotalLibros){
        in 0..2 -> Triple(0.0,Color.Gray,"No hay descuento")
        in 3..5 -> Triple(0.10,Color.Green,"Ahorraste 10%")
        in 6..10 -> Triple(0.15,Color.Blue,"Ahorraste 15%")
        else -> Triple(0.20,Color.Yellow,"Ahorraste 20%")
    }

    val montoDescuento= subtotalGeneral*descuentoPorcentaje
    val totalFinal=subtotalGeneral-montoDescuento

    val discDisplay = String.format("S/. %.2f (%.0f%%)", montoDescuento,descuentoPorcentaje*100)
    updateDisplays(
        String.format("S/. %.2f",subtotalGeneral),
        discDisplay,
        String.format("S/. %.2f",totalFinal)
    )

    val mensajeFinal= if(descuentoPorcentaje== 0.0) mensajeBase  else String.format("%s S/. %.2f",mensajeBase,montoDescuento)
    mostrarSnackbar(mensajeFinal,colorSnackbar)
}