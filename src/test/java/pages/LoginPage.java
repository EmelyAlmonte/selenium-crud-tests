package pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LoginPage extends BasePage {

    private final By campoUsuario = By.id("username");
    private final By campoClave = By.id("password");
    private final By botonEntrar = By.id("btnLogin");
    private final By mensajeError = By.id("errorMsg");
    private final By mensajeLogout = By.id("logoutMsg");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage abrir(String baseUrl) {
        driver.get(baseUrl + "/login");
        return this;
    }

    public void iniciarSesion(String usuario, String clave) {
        escribir(campoUsuario, usuario);
        escribir(campoClave, clave);
        clic(botonEntrar);
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.or(
                ExpectedConditions.urlContains("/dashboard"),
                ExpectedConditions.urlContains("/login?error")));
    }

    public String obtenerError() {
        return texto(mensajeError);
    }

    public boolean hayError() {
        return existe(mensajeError);
    }

    public String obtenerMensajeLogout() {
        return texto(mensajeLogout);
    }
}