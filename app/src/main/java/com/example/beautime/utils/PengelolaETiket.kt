package com.example.beautime.utils

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import com.example.beautime.modeldata.*
import java.io.File

class PengelolaETiket(
    ctx: Context,
    id: Int
) {

    // Setiap akun memiliki folder tersendiri
    private val dir = File(
        ctx.filesDir,
        "etiket/$id"
    )

    fun daftar(): List<File> {

        return dir.listFiles()
            .orEmpty()
            .filter {
                it.extension == "pdf"
            }
            .sortedByDescending {
                it.lastModified()
            }
    }

    // Menyimpan E-Tiket
    fun simpan(
        nama: String,
        r: ReservasiUi
    ): File {

        require(
            r.nomor_antrean.matches(
                Regex("[a-zA-Z0-9_-]{1,30}")
            )
        )

        check(
            dir.isDirectory || dir.mkdirs()
        )

        val file = File(
            dir,
            "${r.nomor_antrean}.pdf"
        )

        val temp = File.createTempFile(
            "tiket",
            ".tmp",
            dir
        )

        val document = PdfDocument()

        try {

            val page = document.startPage(
                PdfDocument.PageInfo.Builder(
                    595,
                    440,
                    1
                ).create()
            )

            try {

                val canvas = page.canvas

                val paint = Paint(
                    Paint.ANTI_ALIAS_FLAG
                )

                paint.color = Color.rgb(
                    53,
                    34,
                    21
                )

                canvas.drawRect(
                    0f,
                    0f,
                    595f,
                    108f,
                    paint
                )

                paint.color = Color.WHITE
                paint.textSize = 18f

                canvas.drawText(
                    "BeauTime Salon • E-Tiket",
                    28f,
                    36f,
                    paint
                )

                paint.textSize = 26f

                canvas.drawText(
                    r.nomor_antrean,
                    28f,
                    80f,
                    paint
                )

                paint.color = Color.rgb(
                    53,
                    34,
                    21
                )

                val informasi = listOf(
                    "Pelanggan" to nama,
                    "Layanan" to r.nama_layanan,
                    "Jadwal" to r.jadwal,
                    "Status saat disimpan" to r.status_booking
                )

                informasi.forEachIndexed { index, item ->

                    val y = 161f + index * 64f

                    paint.textSize = 16f

                    canvas.drawText(
                        item.first,
                        28f,
                        y,
                        paint
                    )

                    val isi = item.second

                    if (paint.measureText(isi) > 350f) {

                        paint.textSize *=
                            350f / paint.measureText(isi)
                    }

                    canvas.drawText(
                        isi,
                        210f,
                        y,
                        paint
                    )
                }

            } finally {

                document.finishPage(page)
            }

            temp.outputStream().use {

                document.writeTo(it)
            }

            check(
                temp.renameTo(file)
            )

            return file

        } finally {

            document.close()

            temp.delete()
        }
    }

    // Membuka PDF offline
    fun baca(file: File): Bitmap {

        val descriptor =
            ParcelFileDescriptor.open(
                file,
                ParcelFileDescriptor.MODE_READ_ONLY
            )

        val pdf = try {

            PdfRenderer(descriptor)

        } catch (e: Exception) {

            descriptor.close()

            throw e
        }

        return pdf.use { renderer ->

            renderer.openPage(0).use { page ->

                val gambar = Bitmap.createBitmap(
                    1190,
                    880,
                    Bitmap.Config.ARGB_8888
                )

                gambar.eraseColor(Color.WHITE)

                page.render(
                    gambar,
                    null,
                    null,
                    PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
                )

                gambar
            }
        }
    }
}