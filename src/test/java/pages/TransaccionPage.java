package pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class TransaccionPage extends BasePage {

    private final By campoTipo = By.id("tipo");
    private final By campoCategoria = By.id("categoria");
    private final By campoMonto = By.id("monto");
    private final By campoDescripcion = By.id("descripcion");
    private final By botonGuardar = By.id("btnGuardar");
    private final By errorMonto = By.id("errMonto");
    private final By errorDescripcion = By.id("errDescripcion");
    private final By mensajeOk = By.id("msgOk");

    public TransaccionPage(WebDriver driver) {
        super(driver);
    }

    private WebDriverWait espera() {
        return new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public TransaccionPage abrirNueva(String baseUrl) {
        driver.get(baseUrl + "/transacciones/nueva");
        espera().until(ExpectedConditions.visibilityOfElementLocated(campoMonto));
        return this;
    }

    public void completar(String tipo, String monto, String descripcion) {
        new Select(driver.findElement(campoTipo)).selectByValue(tipo);
        new Select(driver.findElement(campoCategoria)).selectByIndex(1);
        driver.findElement(campoMonto).clear();
        if (!monto.isEmpty()) {
            driver.findElement(campoMonto).sendKeys(monto);
        }
        driver.findElement(campoDescripcion).clear();
        driver.findElement(campoDescripcion).sendKeys(descripcion);
    }

    public void guardar() {
        org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) driver;
        js.executeScript("window.__antesDeGuardar = true;");
        driver.findElement(botonGuardar).click();
        espera().until(d -> {
            try {
                Object marca = js.executeScript("return window.__antesDeGuardar === true;");
                Object listo = js.executeScript("return document.readyState === 'complete';");
                return !Boolean.TRUE.equals(marca) && Boolean.TRUE.equals(listo);
            } catch (org.openqa.selenium.WebDriverException e) {
                return false;
            }
        });
    }

    public String obtenerErrorMonto() {
        return espera().until(ExpectedConditions.visibilityOfElementLocated(errorMonto)).getText();
    }

    public String obtenerErrorDescripcion() {
        return espera().until(ExpectedConditions.visibilityOfElementLocated(errorDescripcion)).getText();
    }

    public String obtenerMensajeOk() {
        return espera().until(ExpectedConditions.visibilityOfElementLocated(mensajeOk)).getText();
    }

    public boolean hayFilaConDescripcion(String descripcion) {
        By fila = By.xpath("//tr[@class='fila']/td[@class='desc' and normalize-space(text())='"
                + descripcion + "']");
        return !driver.findElements(fila).isEmpty();
    }

    public TransaccionPage esperarFormulario() {
        espera().until(ExpectedConditions.visibilityOfElementLocated(campoMonto));
        return this;
    }

    public String titulo() {
        return espera().until(ExpectedConditions.visibilityOfElementLocated(By.id("titulo"))).getText();
    }

    public String valorDescripcion() {
        return driver.findElement(campoDescripcion).getAttribute("value");
    }
}
