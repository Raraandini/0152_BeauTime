package com.example.beautime.view.component

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.beautime.ui.theme.*
import com.example.beautime.modeldata.*
import com.example.beautime.viewmodel.PelangganViewModel

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.example.beautime.R

val sudut = RoundedCornerShape(10.dp)
fun rupiah(harga: Int) = "Rp " + java.text.NumberFormat.getIntegerInstance(java.util.Locale("id","ID")).format(harga)

@Composable
fun Panel(bg: Color = Color.White, padding: Int = 16, body: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = sudut, color = bg,
        contentColor = if (bg == Ink) Color.White else Ink,
        border = BorderStroke(1.dp, if (bg == Ink) Ink else Line)) {
        Column(Modifier.padding(padding.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = body)
    }
}

@Composable
fun Judul(teks: String, info: String = "") {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(teks, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Text(info, style = MaterialTheme.typography.bodySmall, color = Muted)
    }
}

@Composable
fun Kecil(teks: String, warna: Color = Muted) {
    Text(teks, style = MaterialTheme.typography.bodySmall, color = warna)
}

@Composable
fun Status(status: String) {
    val (bg, fg) = when (status) {
        "Selesai" -> Color(0xFFE1F3EC) to Color(0xFF265B47)
        "Diproses" -> Color(0xFFE0F2F6) to Color(0xFF285968)
        "Dibatalkan" -> Color(0xFFFFE6E3) to Red
        else -> Color(0xFFF8E4D8) to Ink
    }
    Surface(shape = RoundedCornerShape(50), color = bg) {
        Text(status, Modifier.padding(horizontal = 12.dp, vertical = 4.dp), color = fg, fontSize = 12.sp)
    }
}

@Composable
fun Pencarian(hint: String, opsi: List<String>, query: String, filter: String,
               ketik: (String) -> Unit, pilih: (String) -> Unit) {
    OutlinedTextField(query, ketik, Modifier.fillMaxWidth(), singleLine = true,
        shape = sudut, placeholder = { Text(hint, fontSize = 14.sp) },
        trailingIcon = { Icon(Icons.Outlined.Search, null) },
        colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color.White,
            focusedContainerColor = Color.White, unfocusedBorderColor = Line))
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(opsi) { teks ->
            val aktif = filter == teks
            Surface(onClick = { pilih(teks) }, shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, if (aktif) Ink else Line),
                color = if (aktif) Ink else Color.White) {
                Text(teks, Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    color = if (aktif) Color.White else Ink, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun FotoLayanan(l: LayananUi) {
    val res = LocalContext.current.resources
    val foto = remember(res, l.gambar) {
        val src = BitmapFactory.decodeResource(res, R.drawable.beautime_salon)
        val batas = listOf(0f, .251f, .511f, .751f, 1f).map { (it * src.height).toInt() }
        val y = batas[l.gambar]
        Bitmap.createBitmap(src, 0, y, src.width, batas[l.gambar + 1] - y).asImageBitmap()
    }
    Image(foto, l.nama, Modifier.fillMaxWidth().height(150.dp), contentScale = ContentScale.Crop)
}

@Composable
fun Konfirmasi(judul: String, pesan: String, label: String, tutup: () -> Unit, aksi: () -> Unit) {
    AlertDialog(onDismissRequest = tutup, title = { Text(judul) }, text = { Text(pesan) },
        confirmButton = { Button(onClick = aksi) { Text(label) } },
        dismissButton = { TextButton(onClick = tutup) { Text("Tutup") } })
}

