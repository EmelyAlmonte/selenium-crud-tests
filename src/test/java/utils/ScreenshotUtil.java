package utils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ScreenshotUtil {

    public static String capturar(WebDriver driver, String nombre) {
        try {
            esperarPaginaEstable(driver);
            byte[] bytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Path carpeta = Paths.get("reports", "screenshots");
            Files.createDirectories(carpeta);
            Files.write(carpeta.resolve(nombre + ".png"), bytes);
            return "screenshots/" + nombre + ".png";
        } catch (Exception e) {
            return null;
        }
    }

    private static void esperarPaginaEstable(WebDriver driver) {
        try {
            ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, 0);");
            String js = "return document.readyState === 'complete' && "
                    + "(!document.getAnimations || document.getAnimations().every(function(a) {"
                    + " var t = a.effect && a.effect.getComputedTiming();"
                    + " return a.playState !== 'running' || (t && t.iterations === Infinity); }));";
            new WebDriverWait(driver, Duration.ofSeconds(5)).until(
                    d -> Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(js)));
            Thread.sleep(300);
        } catch (Exception ignorado) {
            // si no se puede esperar, se captura igual
        }
    }
}