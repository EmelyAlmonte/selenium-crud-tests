package tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import base.BaseTest;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pages.ListaPage;
import pages.LoginPage;
import pages.TransaccionPage;

class TransaccionEliminarTest extends BaseTest {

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
    @DisplayName("HU-05 | Camino feliz | Confirmar la eliminaci\u00f3n quita la transacci\u00f3n de la lista")
    void HU05_Eliminar_CaminoFeliz() {
        String desc = unica("Eliminar feliz");
        crear("GASTO", "50", desc);
        assertTrue(lista.hayFila(desc));

        String mensaje = lista.eliminar(desc, true);

        assertTrue(mensaje.contains("Eliminar esta transacci"));
        assertFalse(lista.hayFila(desc));
    }

    @Test
    @DisplayName("HU-05 | Negativa | Cancelar la confirmaci\u00f3n mantiene la transacci\u00f3n")
    void HU05_Eliminar_Negativa_CancelarConfirmacion() {
        String desc = unica("Eliminar cancelar");
        crear("GASTO", "50", desc);

        lista.eliminar(desc, false);

        assertTrue(driver.getCurrentUrl().endsWith("/transacciones"));
        assertTrue(lista.hayFila(desc));
        assertEquals("50.00", lista.monto(desc));
    }

    @Test
    @DisplayName("HU-05 | L\u00edmite | Eliminar un ingreso de monto m\u00e1ximo descuenta exactamente 1,000,000 del total")
    void HU05_Eliminar_Limite_MontoMaximoActualizaTotal() {
        String desc = unica("Eliminar maximo");
        crear("INGRESO", "1000000", desc);
        BigDecimal antes = lista.abrir(BASE_URL).totalIngresos();

        lista.eliminar(desc, true);
        BigDecimal despues = lista.totalIngresos();

        assertFalse(lista.hayFila(desc));
        assertEquals(0, antes.subtract(new BigDecimal("1000000")).compareTo(despues));
    }
}