package base;

import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import utils.ReportExtension;

@ExtendWith(ReportExtension.class)
public abstract class BaseTest {

    protected static final String BASE_URL = System.getProperty("baseUrl", "http://localhost:8080");

    protected WebDriver driver;

    @BeforeEach
    public void iniciarNavegador() {
        ChromeOptions opciones = new ChromeOptions();
        opciones.addArguments("--start-maximized", "--incognito");
        opciones.setExperimentalOption("prefs", Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false));
        driver = new ChromeDriver(opciones);
    }

    @AfterEach
    public void cerrarNavegador() {
        if (driver != null) {
            driver.quit();
        }
    }

    public WebDriver getDriver() {
        return driver;
    }
}