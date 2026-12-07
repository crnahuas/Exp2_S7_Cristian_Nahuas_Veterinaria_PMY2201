package cl.duoc.veterinaria.ui

import java.time.LocalDate
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class FechaSelectorTest {
    @Test fun calendarioConservaElDiaEnChileInclusoEnCambiosDeHorario() {
        val anterior = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("America/Santiago"))
            listOf("2026-11-30", "2026-04-05", "2026-09-06", "2028-02-29").forEach {
                val fecha = LocalDate.parse(it)
                assertEquals(fecha, fechaDesdeMilisegundos(fechaAMilisegundos(fecha)))
            }
            assertEquals(LocalDate.of(1970, 1, 1), fechaDesdeMilisegundos(0))
            assertEquals(0L, fechaAMilisegundos(LocalDate.of(1970, 1, 1)))
        } finally {
            TimeZone.setDefault(anterior)
        }
    }
}
