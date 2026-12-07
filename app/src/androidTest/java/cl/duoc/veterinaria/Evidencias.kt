package cl.duoc.veterinaria

import android.graphics.Bitmap
import android.os.ParcelFileDescriptor
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File

/** Guarda el fotograma real del emulador, sin componer ni modificar la imagen. */
internal fun guardarCaptura(nombre: String) {
    val inst = InstrumentationRegistry.getInstrumentation()
    val carpeta = File(inst.targetContext.getExternalFilesDir(null), "evidencias").apply { mkdirs() }
    val archivo = File(carpeta, nombre)
    val bitmap = requireNotNull(inst.uiAutomation.takeScreenshot())
    archivo.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    bitmap.recycle()
    listOf("mkdir -p /sdcard/Download/VeterinariaSemana7", "cp ${archivo.absolutePath} /sdcard/Download/VeterinariaSemana7/$nombre").forEach {
        ParcelFileDescriptor.AutoCloseInputStream(inst.uiAutomation.executeShellCommand(it)).use { stream -> stream.readBytes() }
    }
}
