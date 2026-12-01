package tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import base.BaseTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pages.LoginPage;
import pages.TransaccionPage;

class TransaccionCrearTest extends BaseTest {

    private TransaccionPage formulario;

    @BeforeEach
    void iniciarSesionYAbrirFormulario() {
        new LoginPage(driver).abrir(BASE_URL).iniciarSesion("admin", "admin123");
        formulario = new TransaccionPage(driver).abrirNueva(BASE_URL);
    }

    private String unica(String base) {
        return base + " " + System.currentTimeMillis();
    }

    @Test
    @DisplayName("HU-02 | Camino feliz | Crear transacci\u00f3n con datos v\u00e1lidos")
    void HU02_Crear_CaminoFeliz() {
        String desc = unica("Compra supermercado");
        formulario.completar("GASTO", "1500.50", desc);
        formulario.guardar();

        assertTrue(driver.getCurrentUrl().endsWith("/transacciones"));
        assertTrue(formulario.obtenerMensajeOk().contains("registrada correctamente"));
        assertTrue(formulario.hayFilaConDescripcion(desc));
    }

    @Test
    @DisplayName("HU-02 | Negativa | Monto vac\u00edo no se guarda y muestra error")
    void HU02_Crear_Negativa_MontoVacio() {
        formulario.completar("GASTO", "", unica("Sin monto"));
        formulario.guardar();

        assertEquals("El monto es obligatorio", formulario.obtenerErrorMonto());
        assertTrue(driver.getCurrentUrl().endsWith("/transacciones"));
    }

    @Test
    @DisplayName("HU-02 | L\u00edmite | Monto 0 es rechazado")
    void HU02_Crear_Limite_MontoCero() {
        formulario.completar("GASTO", "0", unica("Monto cero"));
        formulario.guardar();

        assertEquals("El monto debe ser mayor que 0", formulario.obtenerErrorMonto());
    }

    @Test
    @DisplayName("HU-02 | L\u00edmite | Monto m\u00ednimo 0.01 es aceptado")
    void HU02_Crear_Limite_MontoMinimo() {
        String desc = unica("Monto minimo");
        formulario.completar("INGRESO", "0.01", desc);
        formulario.guardar();

        assertTrue(formulario.obtenerMensajeOk().contains("registrada correctamente"));
        assertTrue(formulario.hayFilaConDescripcion(desc));
    }

    @Test
    @DisplayName("HU-02 | L\u00edmite | Descripci\u00f3n de 101 caracteres es rechazada")
    void HU02_Crear_Limite_Descripcion101() {
        formulario.completar("GASTO", "10", "d".repeat(101));
        formulario.guardar();

        assertEquals("M\u00e1ximo 100 caracteres", formulario.obtenerErrorDescripcion());
    }

    @Test
    @DisplayName("HU-02 | L\u00edmite | Descripci\u00f3n de 100 caracteres es aceptada")
    void HU02_Crear_Limite_Descripcion100() {
        String desc = "e".repeat(100);
        formulario.completar("GASTO", "10", desc);
        formulario.guardar();

        assertTrue(formulario.obtenerMensajeOk().contains("registrada correctamente"));
        assertTrue(formulario.hayFilaConDescripcion(desc));
    }
}