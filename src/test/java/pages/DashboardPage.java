package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class DashboardPage extends BasePage {

    private final By titulo = By.id("titulo");
    private final By usuarioActual = By.id("usuarioActual");
    private final By botonCerrarSesion = By.id("btnLogout");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    public String obtenerTitulo() {
        return texto(titulo);
    }

    public String obtenerUsuario() {
        return texto(usuarioActual);
    }

    public void cerrarSesion() {
        clic(botonCerrarSesion);
    }
}