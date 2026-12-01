package tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import base.BaseTest;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pages.ListaPage;
import pages.LoginPage;
import pages.TransaccionPage;

class TransaccionListarTest extends BaseTest {

    private TransaccionPage formulario;
    private ListaPage lista;

    @BeforeEach
    void iniciarSesion() {
        new LoginPage(driver).abrir(BASE_URL).iniciarSesion("admin", "admin123");
        formulario = new TransaccionPage(driver);
        lista = new ListaPage(driver);
    }

    private String unica(String base) {
        return base + " " + System.nanoTime();
    }

    private void crear(String tipo, String monto, String descripcion) {
        formulario.abrirNueva(BASE_URL);
        formulario.completar(tipo, monto, descripcion);
        formulario.guardar();
    }

    @Test
    @DisplayName("HU-03 | Camino feliz | La lista muestra los datos de la transacci\u00f3n creada")
    void HU03_Listar_CaminoFeliz_DatosEnFila() {
        String desc = unica("Lista datos");
        crear("GASTO", "1500.50", desc);

        String hoy = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        assertEquals(hoy, lista.fecha(desc));
        assertFalse(lista.categoria(desc).isEmpty());
        assertTrue(lista.clasesTipo(desc).contains("gasto"));
        assertEquals("1,500.50", lista.monto(desc));
    }

    @Test
    @DisplayName("HU-03 | Camino feliz | El total de ingresos se actualiza con un nuevo ingreso")
    void HU03_Listar_CaminoFeliz_TotalIngresos() {
        BigDecimal antes = lista.abrir(BASE_URL).totalIngresos();
        crear("INGRESO", "250.75", unica("Ingreso total"));
        BigDecimal despues = lista.totalIngresos();

        assertEquals(0, antes.add(new BigDecimal("250.75")).compareTo(despues));
    }

    @Test
    @DisplayName("HU-03 | Negativa | Sin sesi\u00f3n no se puede ver la lista y redirige al login")
    void HU03_Listar_Negativa_SinSesion() {
        lista.abrir(BASE_URL);
        lista.cerrarSesion();

        driver.get(BASE_URL + "/transacciones");

        assertTrue(driver.getCurrentUrl().contains("/login"));
        assertFalse(lista.hayTabla());
    }

    @Test
    @DisplayName("HU-03 | L\u00edmite | Monto m\u00e1ximo 1,000,000 se muestra con formato")
    void HU03_Listar_Limite_MontoMaximo() {
        String desc = unica("Monto maximo");
        crear("INGRESO", "1000000", desc);

        assertEquals("1,000,000.00", lista.monto(desc));
    }

    @Test
    @DisplayName("HU-03 | L\u00edmite | La transacci\u00f3n m\u00e1s reciente aparece en la primera fila")
    void HU03_Listar_Limite_OrdenMasReciente() {
        crear("GASTO", "10", unica("Primera"));
        String segunda = unica("Segunda");
        crear("GASTO", "20", segunda);

        assertEquals(segunda, lista.descripcionPrimeraFila());
    }
}