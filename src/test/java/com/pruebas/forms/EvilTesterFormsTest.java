package com.pruebas.forms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Suite de 10 pruebas automatizadas con Selenium WebDriver 4 y JUnit 5
 * para la sección Forms de https://testpages.eviltester.com/pages/forms/.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Suite de Pruebas Selenium - Sección Forms (EvilTester Test Pages)")
class EvilTesterFormsTest {

    private static final String BASE_FORMS_URL = "https://testpages.eviltester.com/pages/forms/";
    private static final Path EVIDENCIAS_DIR = Paths.get("evidencias", "selenium");

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void setUp() throws IOException {
        Files.createDirectories(EVIDENCIAS_DIR);

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @Order(1)
    @DisplayName("01 - HTML Form: Envío completo válido de todos los controles")
    void test01HtmlFormEnvioCompletoValido() throws IOException {
        driver.get(BASE_FORMS_URL + "html-form/");

        WebElement usernameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username")));
        usernameInput.clear();
        usernameInput.sendKeys("qa_automation_user");

        WebElement passwordInput = driver.findElement(By.name("password"));
        passwordInput.clear();
        passwordInput.sendKeys("ClaveSegura2026");

        WebElement commentsArea = driver.findElement(By.name("comments"));
        commentsArea.clear();
        commentsArea.sendKeys("Prueba automatizada completa del formulario HTML con Selenium 4.");

        WebElement cb1 = driver.findElement(By.cssSelector("input[name='checkboxes[]'][value='cb1']"));
        WebElement cb2 = driver.findElement(By.cssSelector("input[name='checkboxes[]'][value='cb2']"));
        WebElement cb3 = driver.findElement(By.cssSelector("input[name='checkboxes[]'][value='cb3']"));
        if (!cb1.isSelected()) {
            clickSeguro(cb1);
        }
        if (!cb2.isSelected()) {
            clickSeguro(cb2);
        }
        if (cb3.isSelected()) {
            clickSeguro(cb3);
        }

        WebElement radio1 = driver.findElement(By.cssSelector("input[name='radioval'][value='rd1']"));
        clickSeguro(radio1);

        Select multiSelect = new Select(driver.findElement(By.name("multipleselect[]")));
        multiSelect.deselectAll();
        multiSelect.selectByValue("ms1");
        multiSelect.selectByValue("ms3");

        Select dropdown = new Select(driver.findElement(By.name("dropdown")));
        dropdown.selectByValue("dd2");

        WebElement submitBtn = driver.findElement(By.cssSelector("input[type='submit'][value='submit']"));
        clickSeguro(submitBtn);

        WebElement resultsContainer = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("rendered-form-results")));
        scrollAlCentro(resultsContainer);

        assertEquals("qa_automation_user", driver.findElement(By.id("_valueusername")).getText().trim());
        assertEquals("ClaveSegura2026", driver.findElement(By.id("_valuepassword")).getText().trim());
        assertEquals("Prueba automatizada completa del formulario HTML con Selenium 4.",
                driver.findElement(By.id("_valuecomments")).getText().trim());
        assertEquals("cb1", driver.findElement(By.id("_valuecheckboxes0")).getText().trim());
        assertEquals("cb2", driver.findElement(By.id("_valuecheckboxes1")).getText().trim());
        assertEquals("rd1", driver.findElement(By.id("_valueradioval")).getText().trim());
        assertEquals("ms1", driver.findElement(By.id("_valuemultipleselect0")).getText().trim());
        assertEquals("ms3", driver.findElement(By.id("_valuemultipleselect1")).getText().trim());
        assertEquals("dd2", driver.findElement(By.id("_valuedropdown")).getText().trim());

        tomarCaptura("test01_html_form_envio_valido.png");
    }

    @Test
    @Order(2)
    @DisplayName("02 - HTML Form: Botón Reset restaura el formulario a su estado inicial")
    void test02HtmlFormBotonReset() throws IOException {
        driver.get(BASE_FORMS_URL + "html-form/");

        WebElement usernameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username")));
        WebElement passwordInput = driver.findElement(By.name("password"));
        WebElement commentsArea = driver.findElement(By.name("comments"));
        WebElement cb1 = driver.findElement(By.cssSelector("input[name='checkboxes[]'][value='cb1']"));
        WebElement cb3 = driver.findElement(By.cssSelector("input[name='checkboxes[]'][value='cb3']"));
        WebElement radio2 = driver.findElement(By.cssSelector("input[name='radioval'][value='rd2']"));
        WebElement radio3 = driver.findElement(By.cssSelector("input[name='radioval'][value='rd3']"));
        Select dropdown = new Select(driver.findElement(By.name("dropdown")));

        usernameInput.sendKeys("usuario_temporal");
        passwordInput.sendKeys("temporal123");
        commentsArea.clear();
        commentsArea.sendKeys("Comentario que debe restablecerse");
        clickSeguro(cb1);
        clickSeguro(cb3);
        clickSeguro(radio3);
        dropdown.selectByValue("dd6");

        assertEquals("usuario_temporal", usernameInput.getAttribute("value"));
        assertTrue(cb1.isSelected());
        assertFalse(cb3.isSelected());
        assertTrue(radio3.isSelected());
        assertEquals("dd6", dropdown.getFirstSelectedOption().getAttribute("value"));

        WebElement resetBtn = driver.findElement(By.cssSelector("input[type='reset'][value='cancel']"));
        clickSeguro(resetBtn);

        scrollAlCentro(driver.findElement(By.id("HTMLFormElements")));

        assertEquals("", usernameInput.getAttribute("value"));
        assertEquals("", passwordInput.getAttribute("value"));
        assertEquals("Comments...", commentsArea.getAttribute("value"));
        assertFalse(cb1.isSelected(), "Checkbox 1 debe volver a desmarcado");
        assertTrue(cb3.isSelected(), "Checkbox 3 debe volver a marcado por defecto");
        assertTrue(radio2.isSelected(), "Radio 2 debe volver a seleccionado por defecto");
        assertFalse(radio3.isSelected(), "Radio 3 debe volver a no seleccionado");
        assertEquals("dd3", dropdown.getFirstSelectedOption().getAttribute("value"));

        tomarCaptura("test02_html_form_reset.png");
    }

    @Test
    @Order(3)
    @DisplayName("03 - Basic Inputs Form: Interacción con button, checkbox, radio y envío")
    void test03BasicInputsFormEnvio() throws IOException {
        driver.get(BASE_FORMS_URL + "basic-inputs/");

        WebElement buttonInput = wait.until(ExpectedConditions.elementToBeClickable(By.id("button-input")));
        assertEquals("A Button", buttonInput.getAttribute("value"));
        clickSeguro(buttonInput);

        WebElement checkboxInput = driver.findElement(By.id("checkbox-input"));
        WebElement checkboxLabel = driver.findElement(By.cssSelector("label[for='checkbox-input']"));
        clickSeguro(checkboxLabel);
        assertTrue(checkboxInput.isSelected(), "El checkbox debe quedar seleccionado");

        WebElement radioTwo = driver.findElement(By.id("radio-input-2"));
        WebElement radioTwoLabel = driver.findElement(By.cssSelector("label[for='radio-input-2']"));
        clickSeguro(radioTwoLabel);
        assertTrue(radioTwo.isSelected(), "Radio 2 debe quedar seleccionado");

        WebElement submitBtn = driver.findElement(By.cssSelector("input[type='submit'][value='submit']"));
        clickSeguro(submitBtn);

        WebElement resultsContainer = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("rendered-form-results")));
        scrollAlCentro(resultsContainer);

        assertEquals("on", driver.findElement(By.id("_valuecheckbox")).getText().trim());
        assertEquals("Two", driver.findElement(By.id("_valueradio")).getText().trim());
        assertEquals("bob", driver.findElement(By.id("_valuehidden")).getText().trim());
        assertEquals("submit", driver.findElement(By.id("_valuesubmitbutton")).getText().trim());

        tomarCaptura("test03_basic_inputs_envio.png");
    }

    @Test
    @Order(4)
    @DisplayName("04 - Number Inputs Form: Valores válidos dentro de rango y paso")
    void test04NumberInputsValoresValidos() throws IOException {
        driver.get(BASE_FORMS_URL + "number-inputs/");

        WebElement toggleValidationBtn = wait.until(
                ExpectedConditions.elementToBeClickable(By.id("toggle-validation")));
        clickSeguro(toggleValidationBtn);

        wait.until(ExpectedConditions.attributeToBe(By.id("number-input"), "min", "27"));

        WebElement numberInput = driver.findElement(By.id("number-input"));
        numberInput.clear();
        // Rango activo: min=27, max=68, step=2 -> 45 es válido (27 + 2*9)
        numberInput.sendKeys("45");

        WebElement rangeInput = driver.findElement(By.id("range-input"));
        // Rango activo: min=10, max=1000, step=5 -> 250 es válido
        establecerValorYDispararEventos(rangeInput, "250");

        assertTrue(esCampoValido(numberInput), "El campo number con 45 debe ser válido");
        assertTrue(esCampoValido(rangeInput), "El campo range con 250 debe ser válido");

        WebElement submitBtn = driver.findElement(By.cssSelector("input[type='submit'][value='submit']"));
        clickSeguro(submitBtn);

        WebElement resultsContainer = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("rendered-form-results")));
        scrollAlCentro(resultsContainer);

        assertEquals("45", driver.findElement(By.id("_valuenumber")).getText().trim());
        assertEquals("250", driver.findElement(By.id("_valuerange")).getText().trim());

        tomarCaptura("test04_number_inputs_validos.png");
    }

    @Test
    @Order(5)
    @DisplayName("05 - Number Inputs Form: Validación de límites (min/max/required)")
    void test05NumberInputsValidacionLimites() throws IOException {
        driver.get(BASE_FORMS_URL + "number-inputs/");

        WebElement toggleRequiredBtn = wait.until(
                ExpectedConditions.elementToBeClickable(By.id("toggle-required")));
        clickSeguro(toggleRequiredBtn);

        WebElement toggleValidationBtn = driver.findElement(By.id("toggle-validation"));
        clickSeguro(toggleValidationBtn);
        wait.until(ExpectedConditions.attributeToBe(By.id("number-input"), "max", "68"));

        WebElement numberInput = driver.findElement(By.id("number-input"));
        numberInput.clear();
        // Valor fuera del límite máximo permitido (max=68)
        numberInput.sendKeys("100");

        WebElement submitBtn = driver.findElement(By.cssSelector("input[type='submit'][value='submit']"));
        clickSeguro(submitBtn);

        assertTrue(driver.getCurrentUrl().contains("/pages/forms/number-inputs/"),
                "El envío debe quedar bloqueado por la validación HTML5");

        WebElement validateJsBtn = driver.findElement(By.id("validate-inputs"));
        clickSeguro(validateJsBtn);

        WebElement statusMessage = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("statusmessage")));
        wait.until(ExpectedConditions.textToBePresentInElement(statusMessage, "Inputs have errors"));

        assertFalse(esCampoValido(numberInput), "El campo number con 100 debe marcarse inválido");
        assertTrue(cumpleSelectorCss(numberInput, ":invalid"), "El campo debe coincidir con :invalid");
        assertTrue(tienePropiedadValidity(numberInput, "rangeOverflow"), "Debe reportar rangeOverflow");

        String validationMsg = obtenerMensajeValidacion(numberInput);
        assertFalse(validationMsg.isBlank(), "Debe existir un validationMessage no vacío del navegador");

        scrollAlCentro(driver.findElement(By.id("form-elements-wrapper")));
        tomarCaptura("test05_number_inputs_limites_invalido.png");
    }

    @Test
    @Order(6)
    @DisplayName("06 - Text Inputs Form: Entradas de texto, email, URL y teléfono válidas")
    void test06TextInputsValoresValidos() throws IOException {
        driver.get(BASE_FORMS_URL + "text-inputs/");

        WebElement toggleValidationBtn = wait.until(
                ExpectedConditions.elementToBeClickable(By.id("toggle-validation")));
        clickSeguro(toggleValidationBtn);
        wait.until(ExpectedConditions.attributeToBe(By.id("text-input"), "maxlength", "20"));

        driver.findElement(By.id("text-input")).sendKeys("QA Engineer");
        driver.findElement(By.id("search-input")).sendKeys("Selenium WebDriver");
        driver.findElement(By.id("password-input")).sendKeys("Pass_2026");
        driver.findElement(By.id("email-input")).sendKeys("ingeniero.qa@ejemplo.com");
        driver.findElement(By.id("url-input")).sendKeys("https://testpages.eviltester.com");
        driver.findElement(By.id("tel-input")).sendKeys("+51 987654321");
        driver.findElement(By.id("text-default-input")).sendKeys("202601");

        WebElement submitBtn = driver.findElement(By.cssSelector("input[type='submit'][value='submit']"));
        clickSeguro(submitBtn);

        WebElement resultsContainer = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("rendered-form-results")));
        scrollAlCentro(resultsContainer);

        assertEquals("QA Engineer", driver.findElement(By.id("_valuetext")).getText().trim());
        assertEquals("Selenium WebDriver", driver.findElement(By.id("_valuesearch")).getText().trim());
        assertEquals("Pass_2026", driver.findElement(By.id("_valuepassword")).getText().trim());
        assertEquals("ingeniero.qa@ejemplo.com", driver.findElement(By.id("_valueemail")).getText().trim());
        assertEquals("https://testpages.eviltester.com", driver.findElement(By.id("_valueurl")).getText().trim());
        assertEquals("+51 987654321", driver.findElement(By.id("_valuetel")).getText().trim());
        assertEquals("202601", driver.findElement(By.id("_valuetext-default")).getText().trim());

        tomarCaptura("test06_text_inputs_validos.png");
    }

    @Test
    @Order(7)
    @DisplayName("07 - Text Inputs Form: Validación de formato inválido en email y URL")
    void test07TextInputsValidacionFormatoInvalido() throws IOException {
        driver.get(BASE_FORMS_URL + "text-inputs/");

        WebElement emailInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("email-input")));
        WebElement urlInput = driver.findElement(By.id("url-input"));

        emailInput.sendKeys("correo-sin-arroba");
        urlInput.sendKeys("formato-url-invalido");

        WebElement submitBtn = driver.findElement(By.cssSelector("input[type='submit'][value='submit']"));
        clickSeguro(submitBtn);

        assertTrue(driver.getCurrentUrl().contains("/pages/forms/text-inputs/"),
                "El formulario no debe enviarse con email/URL inválidos");

        WebElement validateJsBtn = driver.findElement(By.id("validate-inputs"));
        clickSeguro(validateJsBtn);

        WebElement statusMessage = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("statusmessage")));
        wait.until(ExpectedConditions.textToBePresentInElement(statusMessage, "Inputs have errors"));

        assertFalse(esCampoValido(emailInput), "El email inválido debe fallar la validación");
        assertTrue(tienePropiedadValidity(emailInput, "typeMismatch"), "Email debe reportar typeMismatch");
        assertTrue(cumpleSelectorCss(emailInput, ":invalid"), "Email debe coincidir con :invalid");
        assertFalse(obtenerMensajeValidacion(emailInput).isBlank(), "Email debe mostrar validationMessage");

        assertFalse(esCampoValido(urlInput), "La URL inválida debe fallar la validación");
        assertTrue(tienePropiedadValidity(urlInput, "typeMismatch"), "URL debe reportar typeMismatch");
        assertTrue(cumpleSelectorCss(urlInput, ":invalid"), "URL debe coincidir con :invalid");
        assertFalse(obtenerMensajeValidacion(urlInput).isBlank(), "URL debe mostrar validationMessage");

        scrollAlCentro(driver.findElement(By.id("form-elements-wrapper")));
        tomarCaptura("test07_text_inputs_formato_invalido.png");
    }

    @Test
    @Order(8)
    @DisplayName("08 - Other Text Inputs Form: Textarea, multi-select y dropdown")
    void test08OtherTextInputsForm() throws IOException {
        driver.get(BASE_FORMS_URL + "other-text/");

        WebElement textArea = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("text-area-input")));
        textArea.clear();
        textArea.sendKeys("Comentario de prueba para textarea, multi-select y dropdown.");

        Select multiSelect = new Select(driver.findElement(By.id("multi-select-input")));
        multiSelect.deselectAll();
        multiSelect.selectByValue("ms1");
        multiSelect.selectByValue("ms2");

        Select dropdown = new Select(driver.findElement(By.id("select-input")));
        dropdown.selectByValue("dd4");

        WebElement submitBtn = driver.findElement(By.cssSelector("input[type='submit'][value='submit']"));
        clickSeguro(submitBtn);

        WebElement resultsContainer = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("rendered-form-results")));
        scrollAlCentro(resultsContainer);

        assertEquals("Comentario de prueba para textarea, multi-select y dropdown.",
                driver.findElement(By.id("_valuecomments")).getText().trim());
        assertEquals("ms1", driver.findElement(By.id("_valuemultipleselect0")).getText().trim());
        assertEquals("ms2", driver.findElement(By.id("_valuemultipleselect1")).getText().trim());
        assertEquals("dd4", driver.findElement(By.id("_valuedropdown")).getText().trim());

        tomarCaptura("test08_other_text_inputs.png");
    }

    @Test
    @Order(9)
    @DisplayName("09 - Special Format Inputs Form: Campos color, date, time y month")
    void test09SpecialFormatInputsForm() throws IOException {
        driver.get(BASE_FORMS_URL + "special-formats/");

        WebElement colorInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("color-input")));
        WebElement dateInput = driver.findElement(By.id("date-input"));
        WebElement timeInput = driver.findElement(By.id("time-input"));
        WebElement monthInput = driver.findElement(By.id("month-input"));

        establecerValorYDispararEventos(colorInput, "#ff5733");
        establecerValorYDispararEventos(dateInput, "2026-12-08");
        establecerValorYDispararEventos(timeInput, "14:30");
        establecerValorYDispararEventos(monthInput, "2026-12");

        WebElement submitBtn = driver.findElement(By.cssSelector("input[type='submit'][value='submit']"));
        clickSeguro(submitBtn);

        WebElement resultsContainer = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("rendered-form-results")));
        scrollAlCentro(resultsContainer);

        assertEquals("#ff5733", driver.findElement(By.id("_valuecolor")).getText().trim());
        assertEquals("2026-12-08", driver.findElement(By.id("_valuedate")).getText().trim());
        assertEquals("14:30", driver.findElement(By.id("_valuetime")).getText().trim());
        assertEquals("2026-12", driver.findElement(By.id("_valuemonth")).getText().trim());

        tomarCaptura("test09_special_format_inputs.png");
    }

    @Test
    @Order(10)
    @DisplayName("10 - Ajax (XmlHttpRequest): Carga dinámica de opciones con WebDriverWait y envío")
    void test10AjaxCargaDinamicaYEnvio() throws IOException {
        driver.get(BASE_FORMS_URL + "ajax/");

        WebElement combo1Element = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("combo1")));
        Select categorySelect = new Select(combo1Element);

        // Cambiar categoría a Desktop (value=2) dispara XMLHttpRequest a api/ajaxselect?id=2
        categorySelect.selectByValue("2");

        // Esperar explícitamente que desaparezca el spinner y aparezcan las nuevas opciones dinámicas
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("ajaxBusy")));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#combo2 option[value='10']")));

        Select languageSelect = new Select(driver.findElement(By.id("combo2")));
        languageSelect.selectByValue("10");
        assertEquals("C++", languageSelect.getFirstSelectedOption().getText().trim());

        WebElement submitBtn = driver.findElement(By.cssSelector("input[type='submit'][name='submitbutton']"));
        clickSeguro(submitBtn);

        WebElement resultsContainer = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("rendered-form-results")));
        scrollAlCentro(resultsContainer);

        assertEquals("2", driver.findElement(By.id("_valueid")).getText().trim());
        assertEquals("10", driver.findElement(By.id("_valuelanguage_id")).getText().trim());
        assertEquals("Code In It", driver.findElement(By.id("_valuesubmitbutton")).getText().trim());

        tomarCaptura("test10_ajax_carga_dinamica.png");
    }

    // ==================== Métodos auxiliares ====================

    private void tomarCaptura(String nombreArchivo) throws IOException {
        File capturaTemporal = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        Path destino = EVIDENCIAS_DIR.resolve(nombreArchivo);
        Files.copy(capturaTemporal.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
    }

    private void scrollAlCentro(WebElement elemento) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior: 'instant', block: 'center', inline: 'nearest'});", elemento);
    }

    private void clickSeguro(WebElement elemento) {
        scrollAlCentro(elemento);
        wait.until(ExpectedConditions.elementToBeClickable(elemento));
        elemento.click();
    }

    private void establecerValorYDispararEventos(WebElement elemento, String valor) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1];"
                        + "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));"
                        + "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                elemento, valor);
    }

    private boolean esCampoValido(WebElement elemento) {
        Object resultado = ((JavascriptExecutor) driver).executeScript(
                "return arguments[0].validity.valid;", elemento);
        return Boolean.TRUE.equals(resultado);
    }

    private boolean tienePropiedadValidity(WebElement elemento, String propiedad) {
        Object resultado = ((JavascriptExecutor) driver).executeScript(
                "return Boolean(arguments[0].validity[arguments[1]]);", elemento, propiedad);
        return Boolean.TRUE.equals(resultado);
    }

    private boolean cumpleSelectorCss(WebElement elemento, String selector) {
        Object resultado = ((JavascriptExecutor) driver).executeScript(
                "return arguments[0].matches(arguments[1]);", elemento, selector);
        return Boolean.TRUE.equals(resultado);
    }

    private String obtenerMensajeValidacion(WebElement elemento) {
        Object resultado = ((JavascriptExecutor) driver).executeScript(
                "return arguments[0].validationMessage;", elemento);
        return resultado == null ? "" : resultado.toString();
    }
}
