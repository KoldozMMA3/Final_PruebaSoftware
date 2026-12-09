# Resumen de Resultados — Actividad de Pruebas de Software (JMeter & Selenium)

## 1. Información General del Entorno y Proyecto

- **Proyecto Maven:** `com.pruebas.final:Actividad_JMeter_Selenium:0.0.1-SNAPSHOT`
- **Compilación Java:** Java 17 (`maven.compiler.source=17`, `maven.compiler.target=17`, `--release 17`, codificación `UTF-8`)
- **Framework de Pruebas:** JUnit 5 (`org.junit.jupiter:junit-jupiter:5.10.2`) + `maven-surefire-plugin:3.5.3`
- **Automatización Web:** Selenium WebDriver 4 (`org.seleniumhq.selenium:selenium-java:4.54.0` con soporte nativo CDP v158 y Selenium Manager)
- **Navegador validado:** Google Chrome `158.0.8127.108` / ChromeDriver `158.0.8127.107`
- **Pruebas de API y Rendimiento:** Apache JMeter `5.6.3`
- **Fecha de ejecución:** 8 de diciembre de 2026

---

## 2. Parte 1 — Pruebas de 10 Servicios REST en Potter DB (Apache JMeter 5.6.3)

- **API bajo prueba:** `https://api.potterdb.com` (Documentación: `https://docs.potterdb.com/`)
- **Archivo del plan:** `jmeter/PotterDB_10Servicios.jmx`
- **Configuración de carga (`TG_PotterDB_10Servicios`):** 5 usuarios virtuales, Ramp-Up 5 s, 2 iteraciones, `Constant Timer` de 200 ms -> **10 muestras por servicio (100 muestras totales)**.
- **Cabeceras globales:** `Accept: application/vnd.api+json`
- **Listeners incluidos en el plan:** `View Results Tree`, `Summary Report`, `Aggregate Report` y `Graph Results`.
- **Evidencias generadas:**
  - Datos crudos: `evidencias/jmeter/resultados.csv`
  - Dashboard HTML: `evidencias/jmeter/reporte_html/index.html`
  - Log de ejecución: `evidencias/jmeter/jmeter.log`

### Resultados por Servicio (Fuente: `evidencias/jmeter/reporte_html/statistics.json`)

| ID / Sampler | Endpoint | Método | Código HTTP | Muestras | Tiempo Promedio (ms) | Mín / Máx (ms) | % Error | Aserciones y Correlación |
| :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :--- |
| `S01_Listar_Libros` | `/v1/books` | GET | 200 | 10 | 659.70 | 406 / 1213 | 0.00% | HTTP `200`, existe `$.data`, extrae `book_id` (`$.data[0].id`) |
| `S02_Detalle_Libro` | `/v1/books/${book_id}` | GET | 200 | 10 | 212.40 | 206 / 235 | 0.00% | HTTP `200`, existe `$.data` (usa `book_id` dinámico) |
| `S03_Listar_Capitulos_Libro` | `/v1/books/${book_id}/chapters` | GET | 200 | 10 | 321.20 | 212 / 419 | 0.00% | HTTP `200`, existe `$.data`, extrae `chapter_id` (`$.data[0].id`) |
| `S04_Detalle_Capitulo` | `/v1/books/${book_id}/chapters/${chapter_id}` | GET | 200 | 10 | 210.90 | 206 / 222 | 0.00% | HTTP `200`, existe `$.data` (usa `book_id` y `chapter_id`) |
| `S05_Listar_Personajes_Paginados` | `/v1/characters?page[size]=25&page[number]=1` | GET | 200 | 10 | 356.70 | 214 / 607 | 0.00% | HTTP `200`, existe `$.data`, extrae `character_id` (`$.data[0].id`) |
| `S06_Detalle_Personaje` | `/v1/characters/${character_id}` | GET | 200 | 10 | 207.80 | 205 / 211 | 0.00% | HTTP `200`, existe `$.data` (usa `character_id` dinámico) |
| `S07_Filtrar_Ordenar_Personajes` | `/v1/characters?filter[name_cont]=Weasley&sort=name` | GET | 200 | 10 | 653.60 | 620 / 841 | 0.00% | HTTP `200`, existe `$.data` (filtro Ransack + ordenamiento) |
| `S08_Listar_Peliculas` | `/v1/movies` | GET | 200 | 10 | 214.90 | 205 / 251 | 0.00% | HTTP `200`, existe `$.data`, extrae `movie_id` (`$.data[0].id`) |
| `S09_Listar_Pociones` | `/v1/potions?page[size]=20` | GET | 200 | 10 | 212.00 | 207 / 215 | 0.00% | HTTP `200`, existe `$.data` (paginación de 20 registros) |
| `S10_Buscar_Hechizo_Expelliarmus` | `/v1/spells?filter[incantation_cont]=Expelliarmus` | GET | 200 | 10 | 211.50 | 207 / 225 | 0.00% | HTTP `200`, existe `$.data` (retorna el hechizo *Disarming Charm*) |
| **TOTAL** | **10 servicios REST** | **GET** | **200** | **100** | **326.07** | **205 / 1213** | **0.00%** | **100/100 muestras exitosas — Throughput: 7.07 req/s** |

> **Notas técnicas verificadas en vivo:**
> 1. En `S10` se comprobó directamente contra la API real que `"Expelliarmus"` corresponde al atributo `incantation` del hechizo `"Disarming Charm"` (`filter[name_cont]=Expelliarmus` devolvía `data: []`), por lo que se utilizó `filter[incantation_cont]=Expelliarmus` para obtener el registro real (`records: 1`).
> 2. En los samplers con corchetes en los parámetros de consulta (`page[size]`, `filter[...]`), se configuraron parámetros `HTTPArgument` con codificación URL (`always_encode=true`) para evitar errores `URISyntaxException` en Apache HttpClient y mantener la tabla de parámetros limpia en JMeter GUI.

---

## 3. Parte 2 — 10 Pruebas Automatizadas en Sección Forms (Selenium WebDriver 4 + JUnit 5)

- **Sitio bajo prueba:** `https://testpages.eviltester.com/pages/forms/`
- **Clase de prueba:** `src/test/java/com/pruebas/forms/EvilTesterFormsTest.java`
- **Resultado Maven Surefire:** `Tests run: 10, Failures: 0, Errors: 0, Skipped: 0` (Tiempo total de suite: `31.73 s`)
- **Carpeta de evidencias:** `evidencias/selenium/` (10 capturas `.png` generadas automáticamente con `TakesScreenshot`)

### Resultados por Caso de Prueba

| ID | Subpágina de Forms | Escenario | Aserciones verificadas | Tiempo (s) | Resultado | Archivo de captura |
| :---: | :--- | :--- | :--- | :---: | :---: | :--- |
| 01 | `html-form/` | Envío completo válido de todos los controles | `_valueusername`, `_valuepassword`, `_valuecomments`, `_valuecheckboxes0/1` (`cb1`, `cb2`), `_valueradioval` (`rd1`), `_valuemultipleselect0/1` (`ms1`, `ms3`), `_valuedropdown` (`dd2`) | 4.06 | PASS | `evidencias/selenium/test01_html_form_envio_valido.png` |
| 02 | `html-form/` | Botón Reset (cancelar modificaciones) | Verifica modificación previa y posterior restauración a valores iniciales: `username=""`, `password=""`, `comments="Comments..."`, `cb1` desmarcado, `cb3` marcado, `rd2` seleccionado, `dropdown="dd3"` | 2.74 | PASS | `evidencias/selenium/test02_html_form_reset.png` |
| 03 | `basic-inputs/` | Interacción con button, checkbox, radio y envío | Verifica botón `"A Button"`, selección de checkbox y radio `"Two"` (interactuando con su `<label>` por el CSS `zoom: 200%`), envío y validación de `_valuecheckbox=on`, `_valueradio=Two`, `_valuehidden=bob` | 2.86 | PASS | `evidencias/selenium/test03_basic_inputs_envio.png` |
| 04 | `number-inputs/` | Valores numéricos válidos con validación activa | Activa reglas (`min=27, max=68, step=2` y `range min=10..1000 step=5`), valida `validity.valid=true` para `45` y `250`, envía y verifica `_valuenumber=45`, `_valuerange=250` | 2.75 | PASS | `evidencias/selenium/test04_number_inputs_validos.png` |
| 05 | `number-inputs/` | Validación de límites fuera de rango (`min`/`max`/`required`) | Activa `required` y límites, ingresa `100` (> `max=68`), verifica bloqueo de envío, `#statusmessage` con `"Inputs have errors"`, `validity.valid=false`, `rangeOverflow=true`, `:invalid` y `validationMessage` no vacío | 2.75 | PASS | `evidencias/selenium/test05_number_inputs_limites_invalido.png` |
| 06 | `text-inputs/` | Entradas válidas de texto, búsqueda, clave, email, URL y teléfono | Activa validación y envía 7 campos válidos (`text`, `search`, `password`, `email`, `url`, `tel`, `text-default`), verificando recepción exacta en los 7 elementos `_value*` | 3.04 | PASS | `evidencias/selenium/test06_text_inputs_validos.png` |
| 07 | `text-inputs/` | Validación de formato inválido en email y URL | Ingresa `"correo-sin-arroba"` y `"formato-url-invalido"`, verifica bloqueo de envío, `#statusmessage` con `"Inputs have errors"`, `typeMismatch=true`, `:invalid` y `validationMessage` en ambos campos | 2.48 | PASS | `evidencias/selenium/test07_text_inputs_formato_invalido.png` |
| 08 | `other-text/` | Interacción con textarea, multi-select y dropdown | Completa `textarea`, selecciona `ms1` y `ms2` en multi-select y `dd4` en dropdown, envía y verifica `_valuecomments`, `_valuemultipleselect0/1` y `_valuedropdown` | 2.87 | PASS | `evidencias/selenium/test08_other_text_inputs.png` |
| 09 | `special-formats/` | Campos especiales: `color`, `date`, `time` y `month` | Establece `#ff5733`, `2026-12-08`, `14:30` y `2026-12` disparando eventos `input`/`change`, envía y confirma los 4 valores formateados en el servidor | 2.79 | PASS | `evidencias/selenium/test09_special_format_inputs.png` |
| 10 | `ajax/` | Carga dinámica `XmlHttpRequest` con `WebDriverWait` y envío | Selecciona categoría `Desktop` (`value=2`), espera desaparición del spinner `#ajaxBusy` y carga dinámica de `#combo2 option[value='10']` (`C++`), envía y verifica `_valueid=2`, `_valuelanguage_id=10`, `_valuesubmitbutton=Code In It` | 5.39 | PASS | `evidencias/selenium/test10_ajax_carga_dinamica.png` |

---

## 4. Instrucciones para Abrir y Re-ejecutar en Eclipse IDE y Apache JMeter GUI

### A. Refrescar y ejecutar las pruebas Selenium en Eclipse IDE
1. Abrir Eclipse IDE con el proyecto **`Actividad_JMeter_Selenium`**.
2. Hacer clic derecho sobre el proyecto -> **Refresh** (`F5`) para ver las nuevas carpetas (`jmeter/`, `evidencias/`, `src/test/java/com/pruebas/forms/`).
3. Hacer clic derecho sobre el proyecto -> **Maven** -> **Update Project...** (`Alt+F5`), marcar `Actividad_JMeter_Selenium` y pulsar **OK** (todas las dependencias ya se encuentran descargadas en `C:\Users\Cayetano\.m2\repository`).
4. Para ejecutar las 10 pruebas:
   - Opción 1 (JUnit View): clic derecho en `EvilTesterFormsTest.java` -> **Run As** -> **JUnit Test**.
   - Opción 2 (Maven): clic derecho en `pom.xml` -> **Run As** -> **Maven test**.

### B. Abrir y re-ejecutar el plan en Apache JMeter 5.6.3
1. **Abrir en JMeter GUI:**
   - Ejecutar `C:\Users\Cayetano\Downloads\apache-jmeter-5.6.3\apache-jmeter-5.6.3\bin\jmeter.bat`.
   - En el menú superior ir a **File -> Open** y seleccionar `jmeter/PotterDB_10Servicios.jmx`.
   - Pulsar el botón verde **Start** (`Ctrl+R`) para ver los resultados en vivo en *View Results Tree*, *Summary Report*, *Aggregate Report* y *Graph Results*.
2. **Ver el Dashboard HTML ya generado:**
   - Abrir directamente `evidencias/jmeter/reporte_html/index.html` en cualquier navegador web.
3. **Re-ejecutar desde PowerShell en modo no-GUI (regenerando CSV y Dashboard):**
   ```powershell
   Remove-Item -Recurse -Force evidencias\jmeter\resultados.csv, evidencias\jmeter\reporte_html -ErrorAction SilentlyContinue
   & "C:\Users\Cayetano\Downloads\apache-jmeter-5.6.3\apache-jmeter-5.6.3\bin\jmeter.bat" -n -t jmeter\PotterDB_10Servicios.jmx -l evidencias\jmeter\resultados.csv -e -o evidencias\jmeter\reporte_html
   ```
