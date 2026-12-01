package pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(8));
    }

    protected WebElement visible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected void escribir(By by, String texto) {
        WebElement elemento = visible(by);
        elemento.clear();
        elemento.sendKeys(texto);
    }

    protected void clic(By by) {
        wait.until(ExpectedConditions.elementToBeClickable(by)).click();
    }

    protected String texto(By by) {
        return visible(by).getText();
    }

    protected boolean existe(By by) {
        return !driver.findElements(by).isEmpty();
    }
}