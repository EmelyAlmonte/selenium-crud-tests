package tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import base.BaseTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pages.ListaPage;
import pages.LoginPage;
import pages.TransaccionPage;

class TransaccionEditarTest extends BaseTest {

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

    /** Descripcion unica de exactamente 100 caracteres. */
    private String descripcionDe100() {
        return ("h" + System.nanoTime() + "x".repeat(100)).substring(0, 100);
    }

    private void crearYAbrirEdicion(String descripcion, String monto) {
        formulario.abrirNueva(BASE_URL);
        formulario.completar("GASTO", monto, descripcion);
        formulario.guardar();
        lista.clicEditar(descripcion);
        formulario.esperarFormulario();
    }

    @Test
    @DisplayName("HU-04 | Camino feliz | Editar monto y descripci\u00f3n con datos v\u00e1lidos")
    void HU04_Editar_CaminoFeliz() {
        String original = unica("Editar original");
        String nueva = unica("Editar nueva");
        crearYAbrirEdicion(original, "100.00");

        assertEquals("Editar transacci\u00f3n", formulario.titulo());
        assertEquals(original, formulario.valorDescripcion());

        formulario.completar("GASTO", "250.00", nueva);
        formulario.guardar();

        assertTrue(driver.getCurrentUrl().endsWith("/transacciones"));
        assertTrue(lista.hayFila(nueva));
        assertFalse(lista.hayFila(original));
        assertEquals("250.00", lista.monto(nueva));
    }

    @Test
    @DisplayName("HU-04 | Negativa | Monto vac\u00edo conserva el valor original y muestra error")
    void HU04_Editar_Negativa_MontoVacio() {
        String original = unica("Editar vacio");
        crearYAbrirEdicion(original, "100.00");

        formulario.completar("GASTO", "", original);
        formulario.guardar();

        assertEquals("El monto es obligatorio", formulario.obtenerErrorMonto());
        lista.abrir(BASE_URL);
        assertTrue(lista.hayFila(original));
        assertEquals("100.00", lista.monto(original));
    }

    @Test
    @DisplayName("HU-04 | L\u00edmite | Monto 0 conserva el valor original y muestra error")
    void HU04_Editar_Limite_MontoCero() {
        String original = unica("Editar cero");
        crearYAbrirEdicion(original, "100.00");

        formulario.completar("GASTO", "0", original);
        formulario.guardar();

        assertEquals("El monto debe ser mayor que 0", formulario.obtenerErrorMonto());
        lista.abrir(BASE_URL);
        assertEquals("100.00", lista.monto(original));
    }

    @Test
    @DisplayName("HU-04 | L\u00edmite | Descripci\u00f3n de 101 caracteres es rechazada al editar")
    void HU04_Editar_Limite_Descripcion101() {
        String original = unica("Editar 101");
        crearYAbrirEdicion(original, "100.00");

        formulario.completar("GASTO", "100.00", "z".repeat(101));
        formulario.guardar();

        assertEquals("M\u00e1ximo 100 caracteres", formulario.obtenerErrorDescripcion());
        lista.abrir(BASE_URL);
        assertTrue(lista.hayFila(original));
    }

    @Test
    @DisplayName("HU-04 | L\u00edmite | Descripci\u00f3n de 100 caracteres es aceptada al editar")
    void HU04_Editar_Limite_Descripcion100() {
        String original = unica("Editar 100");
        String nueva = descripcionDe100();
        assertEquals(100, nueva.length());
        crearYAbrirEdicion(original, "100.00");

        formulario.completar("GASTO", "100.00", nueva);
        formulario.guardar();

        assertTrue(driver.getCurrentUrl().endsWith("/transacciones"));
        assertTrue(lista.hayFila(nueva));
        assertFalse(lista.hayFila(original));
    }
}