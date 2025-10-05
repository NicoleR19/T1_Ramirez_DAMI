package com.cibertec.t1_ramirez_mejia_dami.ui.theme

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.cibertec.t1_ramirez_mejia_dami.Libro

@Composable
fun libroItem(libro: Libro, onDelete: (Libro)->Unit){
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape= RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ){
        Row (
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ){
            Column (modifier = Modifier.weight(1f)){
                Text(
                    text = libro.titulo,
                    style=MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = String.format( "Cantidad:${libro.cantidad}, Precio: S/. ${libro.precio}"),
                    style=MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.width(10.dp))

                IconButton(
                    onClick = {onDelete(libro)}
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Elimiar Libro",
                        tint= MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun categoriaDropdown(categorias: Array<String>, selected:String, onSelect:(String)->Unit){
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox (expanded= expanded,
        onExpandedChange={expanded=it},
        modifier = Modifier.fillMaxWidth()){
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text("Categoría") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = {expanded=false}) {
            categorias.forEach { categoria ->
                DropdownMenuItem(
                    text={ Text(categoria) },
                    onClick = {
                        onSelect(categoria)
                        expanded=false
                    }
                )
            }
        }
    }
}

@Composable
fun InputSection(titulo:String,onTituloChange: (String)->Unit,
                 precio:String,onPrecioChange: (String)->Unit,
                 cantidad:String,onCantidadChange: (String)->Unit,
                 categorias:Array<String>,
                 categoriaSeleccionada:String,
                 onCategoriaSelected:(String)->Unit){

    val spacerModifier = Modifier.padding(vertical = 8.dp)

    OutlinedTextField(
        value = titulo, onValueChange = onTituloChange,
        label = { Text("Titulo del Libro ") },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = spacerModifier)

    OutlinedTextField(
        value = precio, onValueChange = onPrecioChange,
        label = { Text("Precio ") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = spacerModifier)

    OutlinedTextField(
        value = cantidad, onValueChange = onCantidadChange,
        label = { Text("Cantidad ") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = spacerModifier)

    categoriaDropdown(
        categorias=categorias,
        selected = categoriaSeleccionada, onSelect = onCategoriaSelected
    )

}

