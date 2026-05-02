package com.linarez.combustiblegt

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF6F6F1) // Beige muy claro como en la imagen
                ) {
                    CombustibleApp()
                }
            }
        }
    }
}

@Composable
fun CombustibleApp() {
    val context = LocalContext.current
    var precio by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf(obtenerFechaActual()) }
    var notas by remember { mutableStateOf("") }
    var tipoSeleccionado by remember { mutableStateOf("Regular") }
    var registros by remember { mutableStateOf(leerArchivo(context)) }

    val tipos = listOf("Regular", "Super", "Diesel")
    val azulPrincipal = Color(0xFF1565C0)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- HEADER ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(azulPrincipal, RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Text("Combustible GT", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("Precios actuales y registro", color = Color.White, fontSize = 14.sp)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // --- PRECIOS ACTUALES ---
        item {
            Text(
                "PRECIO POR GALÓN",
                modifier = Modifier.fillMaxWidth(),
                color = Color.Gray,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            tipos.forEach { tipo ->
                val ultimoPrecio = obtenerUltimoPrecio(tipo, registros)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(obtenerColorTipo(tipo))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(tipo, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                        Text(ultimoPrecio, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // --- FORMULARIO NUEVO PRECIO ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("NUEVO PRECIO", color = Color.Gray, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Botones de tipo
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        tipos.forEach { tipo ->
                            val isSelected = tipo == tipoSeleccionado
                            Button(
                                onClick = { tipoSeleccionado = tipo },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) azulPrincipal else Color.LightGray,
                                    contentColor = if (isSelected) Color.White else Color.Black
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).padding(horizontal = 2.dp)
                            ) {
                                Text(tipo, fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = precio,
                        onValueChange = { precio = it },
                        label = { Text("Precio (Q por galón)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = fecha,
                        onValueChange = { fecha = it },
                        label = { Text("Fecha") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = notas,
                        onValueChange = { notas = it },
                        label = { Text("Notas (Opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (precio.isNotBlank()) {
                                val linea = "$tipoSeleccionado|Q$precio|$fecha|$notas\n"
                                guardarEnArchivo(context, linea)
                                Toast.makeText(context, "Precio guardado", Toast.LENGTH_SHORT).show()
                                precio = ""
                                notas = ""
                                registros = leerArchivo(context)
                            } else {
                                Toast.makeText(context, "Ingrese el precio", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = azulPrincipal)
                    ) {
                        Text("Guardar precio", fontSize = 16.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // --- HISTORIAL ---
        item {
            Text("HISTORIAL", modifier = Modifier.fillMaxWidth(), color = Color.Gray, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(registros) { registro ->
            val partes = registro.split("|")
            if (partes.size >= 3) {
                val tipo = partes[0]
                val precioReg = partes[1]
                val fechaReg = partes[2]
                val notaReg = if (partes.size > 3) partes[3] else ""

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(obtenerColorTipo(tipo))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tipo, fontWeight = FontWeight.Bold)
                            Text(fechaReg, color = Color.Gray, fontSize = 12.sp)
                            if (notaReg.isNotBlank()) {
                                Text(notaReg, color = Color.Gray, fontSize = 12.sp)
                            }
                        }
                        Text(precioReg, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

fun obtenerColorTipo(tipo: String): Color {
    return when (tipo) {
        "Regular" -> Color(0xFFD32F2F) // Rojo
        "Super" -> Color(0xFFFBC02D) // Amarillo/Naranja
        "Diesel" -> Color(0xFF388E3C) // Verde
        else -> Color.Gray
    }
}

fun obtenerUltimoPrecio(tipo: String, registros: List<String>): String {
    // Busca el primer registro de ese tipo (la lista ya viene invertida, así que el primero es el más reciente)
    for (registro in registros) {
        val partes = registro.split("|")
        if (partes.isNotEmpty() && partes[0] == tipo && partes.size >= 2) {
            return partes[1]
        }
    }
    return "Q0.00"
}

fun obtenerFechaActual(): String {
    val sdf = SimpleDateFormat("dd 'de' MMMM, yyyy", Locale.getDefault())
    return sdf.format(Date())
}

fun guardarEnArchivo(context: Context, data: String) {
    try {
        context.openFileOutput("registros_combustible.txt", Context.MODE_APPEND).use {
            it.write(data.toByteArray())
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun leerArchivo(context: Context): List<String> {
    val lista = mutableListOf<String>()
    try {
        val file = File(context.filesDir, "registros_combustible.txt")
        if (file.exists()) {
            file.bufferedReader().useLines { lines ->
                lines.forEach { 
                    if(it.isNotBlank()) {
                        lista.add(it) 
                    }
                }
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return lista.reversed() // Mostrar los mas recientes primero
}