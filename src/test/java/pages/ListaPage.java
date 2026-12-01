package pages;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ListaPage extends BasePage {

    public ListaPage(WebDriver driver) {
        super(driver);
    }

    private WebDriverWait espera() {
        return new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public ListaPage abrir(String baseUrl) {
        driver.get(baseUrl + "/transacciones");
        espera().until(ExpectedConditions.visibilityOfElementLocated(By.id("totalIngresos")));
        return this;
    }

    private BigDecimal leerTotal(String id) {
        String texto = espera().until(ExpectedConditions.visibilityOfElementLocated(By.id(id))).getText();
        return new BigDecimal(texto.replace(",", "").trim());
    }

    public BigDecimal totalIngresos() {
        return leerTotal("totalIngresos");
    }

    public BigDecimal totalGastos() {
        return leerTotal("totalGastos");
    }

    private WebElement filaPorDescripcion(String descripcion) {
        By fila = By.xpath("//tr[@class='fila'][td[@class='desc' and normalize-space(text())='"
                + descripcion + "']]");
        return espera().until(ExpectedConditions.visibilityOfElementLocated(fila));
    }

    private List<WebElement> celdas(WebElement fila) {
        return fila.findElements(By.tagName("td"));
    }

    public String fecha(String descripcion) {
        return celdas(filaPorDescripcion(descripcion)).get(0).getAttribute("textContent").trim();
    }

    public String categoria(String descripcion) {
        return celdas(filaPorDescripcion(descripcion)).get(2).getText().trim();
    }

    public String clasesTipo(String descripcion) {
        return filaPorDescripcion(descripcion).findElement(By.cssSelector("span.badge")).getAttribute("class");
    }

    public String monto(String descripcion) {
        return celdas(filaPorDescripcion(descripcion)).get(4).getAttribute("textContent").trim();
    }

    public String descripcionPrimeraFila() {
        WebElement primera = espera().until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("tr.fila")));
        return primera.findElement(By.cssSelector("td.desc")).getText().trim();
    }

    public boolean hayTabla() {
        return !driver.findElements(By.id("tablaTransacciones")).isEmpty();
    }

    public void cerrarSesion() {
        driver.findElement(By.id("btnLogout")).click();
        espera().until(ExpectedConditions.urlContains("/login"));
    }

    private By xpathFila(String descripcion) {
        return By.xpath("//tr[@class='fila'][td[@class='desc' and normalize-space(text())='"
                + descripcion + "']]");
    }

    public boolean hayFila(String descripcion) {
        return !driver.findElements(xpathFila(descripcion)).isEmpty();
    }

    public void clicEditar(String descripcion) {
        clicSeguro(filaPorDescripcion(descripcion).findElement(By.cssSelector("a.btnEditar")));
        espera().until(ExpectedConditions.urlContains("/editar"));
    }

    /** Pulsa Eliminar, lee el confirm() y lo acepta o cancela. Devuelve el texto del confirm. */
    public String eliminar(String descripcion, boolean confirmar) {
        clicSeguro(filaPorDescripcion(descripcion).findElement(By.cssSelector("button.btnEliminar")));
        org.openqa.selenium.Alert alerta = espera().until(ExpectedConditions.alertIsPresent());
        String texto = alerta.getText();
        if (confirmar) {
            alerta.accept();
            espera().until(ExpectedConditions.invisibilityOfElementLocated(xpathFila(descripcion)));
        } else {
            alerta.dismiss();
        }
        return texto;
    }

    private void clicSeguro(WebElement el) {
        org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView({block:'center',inline:'center'});", el);
        try {
            el.click();
        } catch (org.openqa.selenium.ElementNotInteractableException e) {
            js.executeScript("var b=arguments[0]; setTimeout(function(){ b.click(); }, 0);", el);
        }
    }
}
