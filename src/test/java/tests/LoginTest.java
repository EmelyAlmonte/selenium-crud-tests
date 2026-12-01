package tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import base.BaseTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pages.DashboardPage;
import pages.LoginPage;

class LoginTest extends BaseTest {

    @Test
    @DisplayName("HU-01 | Camino feliz | Inicio de sesi\u00f3n correcto con admin")
    void HU01_Login_CaminoFeliz() {
        LoginPage login = new LoginPage(driver).abrir(BASE_URL);
        login.iniciarSesion("admin", "admin123");

        DashboardPage panel = new DashboardPage(driver);
        assertEquals("Panel principal", panel.obtenerTitulo());
        assertEquals("admin", panel.obtenerUsuario());
        assertTrue(driver.getCurrentUrl().endsWith("/dashboard"));
    }

    @Test
    @DisplayName("HU-01 | Negativa | Contrase\u00f1a incorrecta muestra error")
    void HU01_Login_Negativa() {
        LoginPage login = new LoginPage(driver).abrir(BASE_URL);
        login.iniciarSesion("admin", "clave_incorrecta");

        assertTrue(login.obtenerError().contains("inv\u00e1lidos"));
        assertTrue(driver.getCurrentUrl().contains("/login?error"));
    }

    @Test
    @DisplayName("HU-01 | L\u00edmite | Usuario de 256 caracteres es rechazado")
    void HU01_Login_Limite_Usuario256() {
        LoginPage login = new LoginPage(driver).abrir(BASE_URL);
        login.iniciarSesion("a".repeat(256), "admin123");

        assertTrue(login.hayError());
        assertTrue(driver.getCurrentUrl().contains("/login?error"));
    }

    @Test
    @DisplayName("HU-01 | L\u00edmite | Usuario de 1 car\u00e1cter es rechazado")
    void HU01_Login_Limite_Usuario1Caracter() {
        LoginPage login = new LoginPage(driver).abrir(BASE_URL);
        login.iniciarSesion("a", "admin123");

        assertTrue(login.hayError());
        assertTrue(driver.getCurrentUrl().contains("/login?error"));
    }
}