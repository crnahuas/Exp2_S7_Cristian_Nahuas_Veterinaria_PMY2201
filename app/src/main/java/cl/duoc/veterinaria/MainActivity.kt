package cl.duoc.veterinaria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.veterinaria.datos.RepositoriosLocales
import cl.duoc.veterinaria.viewmodel.*
import cl.duoc.veterinaria.ui.ClinicaApp
import cl.duoc.veterinaria.ui.theme.VeterinariaTheme

class MainActivity : ComponentActivity() {
    // Solo se evalúa dentro de las factorías. Tras rotar se recuperan los tres
    // ViewModels retenidos y sus repositorios originales, sin crear otra sesión.
    private val repositorios by lazy { RepositoriosLocales() }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val main = viewModel { MainViewModel(repositorios.resumen) }
            val registro = viewModel { RegistroViewModel(repositorios.clientes, repositorios.mascotas,
                repositorios.pedidos, repositorios.productos) }
            val consulta = viewModel { ConsultaViewModel(repositorios.productos) }
            VeterinariaTheme { ClinicaApp(main, registro, consulta) }
        }
    }
}
