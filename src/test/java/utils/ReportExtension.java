package utils;

import base.BaseTest;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import java.util.Optional;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ExtensionContext.Namespace;

public class ReportExtension implements AfterTestExecutionCallback {

    private static final Namespace NS = Namespace.create(ReportExtension.class);

    private static class Reporte implements ExtensionContext.Store.CloseableResource {

        private final ExtentReports extent = new ExtentReports();

        Reporte() {
            ExtentSparkReporter spark = new ExtentSparkReporter("reports/reporte.html");
            spark.config().setDocumentTitle("Reporte de pruebas Selenium");
            spark.config().setReportName("Pruebas automatizadas - Mis Finanzas");
            extent.attachReporter(spark);
            extent.setSystemInfo("Lenguaje", "Java 17");
            extent.setSystemInfo("Herramienta", "Selenium WebDriver 4 + JUnit 5");
        }

        @Override
        public void close() {
            extent.flush();
        }
    }

    @Override
    public void afterTestExecution(ExtensionContext context) {
        Reporte reporte = context.getRoot().getStore(NS)
                .getOrComputeIfAbsent("reporte", k -> new Reporte(), Reporte.class);

        ExtentTest test = reporte.extent.createTest(context.getDisplayName());
        test.assignCategory(context.getRequiredTestClass().getSimpleName());

        Optional<Throwable> error = context.getExecutionException();
        if (error.isPresent()) {
            test.fail(error.get());
        } else {
            test.pass("La prueba termin\u00f3 correctamente");
        }

        Object instancia = context.getRequiredTestInstance();
        if (instancia instanceof BaseTest base && base.getDriver() != null) {
            String nombre = context.getRequiredTestClass().getSimpleName()
                    + "_" + context.getRequiredTestMethod().getName();
            String ruta = ScreenshotUtil.capturar(base.getDriver(), nombre);
            if (ruta != null) {
                test.addScreenCaptureFromPath(ruta, "Captura del escenario");
            }
        }
    }
}