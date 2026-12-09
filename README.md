# Pruebas de Software — JMeter (Potter DB) & Selenium (EvilTester Forms)

Proyecto final del curso de **Pruebas de Software** (Universidad La Salle). Reúne dos suites de pruebas automatizadas en un mismo proyecto Maven:

1. **Pruebas de API REST y rendimiento** con Apache JMeter 5.6.3 sobre 10 servicios de [Potter DB](https://docs.potterdb.com/).
2. **Pruebas funcionales E2E** con Selenium WebDriver 4 y JUnit 5 sobre la sección **Forms** de [EvilTester Test Pages](https://testpages.eviltester.com/pages/forms/).

<p align="left">
  <img src="https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 17" />
  <img src="https://img.shields.io/badge/Apache%20Maven-3.9-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white" alt="Apache Maven" />
  <img src="https://img.shields.io/badge/Apache%20JMeter-5.6.3-D22128?style=for-the-badge&logo=apachejmeter&logoColor=white" alt="Apache JMeter 5.6.3" />
  <img src="https://img.shields.io/badge/Selenium-4.54.0-43B02A?style=for-the-badge&logo=selenium&logoColor=white" alt="Selenium 4" />
  <img src="https://img.shields.io/badge/JUnit%205-5.10.2-25A162?style=for-the-badge&logo=junit5&logoColor=white" alt="JUnit 5" />
  <img src="https://img.shields.io/badge/Chrome-158-4285F4?style=for-the-badge&logo=googlechrome&logoColor=white" alt="Google Chrome" />
  <img src="https://img.shields.io/badge/Eclipse%20IDE-Java-2C2255?style=for-the-badge&logo=eclipseide&logoColor=white" alt="Eclipse IDE" />
</p>

---

## Estructura del proyecto

```text
Actividad_JMeter_Selenium/
├── pom.xml                                                 # Dependencias (Selenium 4.54.0, JUnit 5.10.2) y Java 17
├── jmeter/
│   └── PotterDB_10Servicios.jmx                            # Plan de pruebas JMeter 5.6.3 (10 servicios REST)
├── src/test/java/com/pruebas/forms/
│   └── EvilTesterFormsTest.java                            # Suite JUnit 5 con 10 casos Selenium en Forms
├── evidencias/
│   ├── jmeter/
│   │   ├── resultados.csv                                  # Muestras crudas (100 registros)
│   │   └── reporte_html/                                   # Dashboard HTML generado por JMeter
│   └── selenium/
│       └── test01_*.png ... test10_*.png                   # Capturas automáticas de cada test
├── overleaf/
│   ├── main.tex                                            # Código fuente LaTeX del informe final
│   └── imagenes/                                           # Capturas numeradas para el informe
├── RESUMEN_RESULTADOS.md                                   # Tablas detalladas y guía rápida
└── README.md
```

---

## Parte 1: Pruebas de API con Apache JMeter (Potter DB)

El plan [`jmeter/PotterDB_10Servicios.jmx`](jmeter/PotterDB_10Servicios.jmx) apunta a `https://api.potterdb.com` usando la cabecera `Accept: application/vnd.api+json`.

**Configuración del Thread Group (`TG_PotterDB_10Servicios`):**
- 5 usuarios virtuales, Ramp-Up de 5 s, 2 iteraciones y un `Constant Timer` de 200 ms (10 muestras por servicio = **100 muestras totales**, sin disparar límite 429).
- Extracción dinámica (`JSON Extractor`) de `book_id`, `chapter_id`, `character_id` y `movie_id` con `$.data[0].id`.
- En los 10 samplers: `Response Assertion` validando HTTP `200` y `JSON Assertion` verificando `$.data`.
- Listeners incluidos: *View Results Tree*, *Summary Report*, *Aggregate Report* y *Graph Results*.

> **Ajustes hechos tras probar la API en vivo:** en `S10`, buscar `Expelliarmus` con `filter[name_cont]` devolvía un arreglo vacío porque en Potter DB el hechizo se llama *Disarming Charm* y `Expelliarmus` está en el campo `incantation`; por eso se usa `filter[incantation_cont]=Expelliarmus`. Además, los query params con corchetes (`page[size]`, `filter[...]`) se definieron como `HTTPArgument` con URL-encoding activo para evitar errores de sintaxis URI en HttpClient.

### Resultados obtenidos (100 muestras, 0.00% de error)

| Sampler | Endpoint (`GET`) | HTTP | Muestras | Promedio (ms) | Mín / Máx (ms) | % Error |
| :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| `S01_Listar_Libros` | `/v1/books` | 200 | 10 | 659.70 | 406 / 1213 | 0.00% |
| `S02_Detalle_Libro` | `/v1/books/${book_id}` | 200 | 10 | 212.40 | 206 / 235 | 0.00% |
| `S03_Listar_Capitulos_Libro` | `/v1/books/${book_id}/chapters` | 200 | 10 | 321.20 | 212 / 419 | 0.00% |
| `S04_Detalle_Capitulo` | `/v1/books/${book_id}/chapters/${chapter_id}` | 200 | 10 | 210.90 | 206 / 222 | 0.00% |
| `S05_Listar_Personajes_Paginados` | `/v1/characters?page[size]=25&page[number]=1` | 200 | 10 | 356.70 | 214 / 607 | 0.00% |
| `S06_Detalle_Personaje` | `/v1/characters/${character_id}` | 200 | 10 | 207.80 | 205 / 211 | 0.00% |
| `S07_Filtrar_Ordenar_Personajes` | `/v1/characters?filter[name_cont]=Weasley&sort=name` | 200 | 10 | 653.60 | 620 / 841 | 0.00% |
| `S08_Listar_Peliculas` | `/v1/movies` | 200 | 10 | 214.90 | 205 / 251 | 0.00% |
| `S09_Listar_Pociones` | `/v1/potions?page[size]=20` | 200 | 10 | 212.00 | 207 / 215 | 0.00% |
| `S10_Buscar_Hechizo_Expelliarmus` | `/v1/spells?filter[incantation_cont]=Expelliarmus` | 200 | 10 | 211.50 | 207 / 225 | 0.00% |
| **Total** | **10 servicios REST** | **200** | **100** | **326.07** | **205 / 1213** | **0.00%** |

---

## Parte 2: Pruebas Funcionales con Selenium y JUnit 5 (EvilTester Forms)

La clase [`EvilTesterFormsTest.java`](src/test/java/com/pruebas/forms/EvilTesterFormsTest.java) cubre 10 escenarios independientes dentro de `https://testpages.eviltester.com/pages/forms/`, usando `WebDriverWait` (sin `Thread.sleep`), `ChromeDriver` gestionado por Selenium Manager y captura automática de pantalla al terminar cada test.

> **Notas de implementación:** el sitio usa `scroll-behavior: smooth` (lo que puede interceptar clics si no terminó de desplazarse), así que el helper de scroll fuerza `behavior: 'instant'`. En `basic-inputs/`, los checkboxes y radios tienen CSS `zoom: 200%`, por lo que se hace clic sobre su `<label>` asociado para evitar desfase de coordenadas en Chrome.

### Casos ejecutados (`Tests run: 10, Failures: 0, Errors: 0, Skipped: 0`)

| # | Subpágina | Escenario | Tipo | Tiempo | Estado |
| :-: | :--- | :--- | :---: | :---: | :---: |
| 01 | `html-form/` | Envío completo de username, password, comments, checkboxes, radio, multi-select y dropdown | Positivo | 4.06 s | PASS |
| 02 | `html-form/` | Botón Reset (`cancel`) restaura todos los campos a su estado por defecto | Positivo | 2.74 s | PASS |
| 03 | `basic-inputs/` | Interacción con button, checkbox, radio (`Two`) y validación de envío | Positivo | 2.86 s | PASS |
| 04 | `number-inputs/` | Valores válidos (`45` y `250`) con validación activa (`min=27, max=68, step=2`) | Positivo | 2.75 s | PASS |
| 05 | `number-inputs/` | Valor `100` fuera de límite (`max=68`): bloqueo HTML5, `rangeOverflow` y `:invalid` | Negativo | 2.75 s | PASS |
| 06 | `text-inputs/` | Envío válido de los 7 controles (`text`, `search`, `password`, `email`, `url`, `tel`, `text-default`) | Positivo | 3.04 s | PASS |
| 07 | `text-inputs/` | Email (`correo-sin-arroba`) y URL inválidos: bloqueo HTML5, `typeMismatch` y aviso de error | Negativo | 2.48 s | PASS |
| 08 | `other-text/` | `textarea`, `multi-select` (`ms1`, `ms2`) y `dropdown` (`dd4`) | Positivo | 2.87 s | PASS |
| 09 | `special-formats/` | Controles `color` (`#ff5733`), `date`, `time` y `month` | Positivo | 2.79 s | PASS |
| 10 | `ajax/` | Carga dinámica `XmlHttpRequest` (`Desktop` -> espera `#ajaxBusy` -> `C++`) y envío | Positivo | 5.39 s | PASS |

---

## Muestra de evidencias (Selenium)

<table>
  <tr>
    <td align="center" width="50%">
      <img src="evidencias/selenium/test01_html_form_envio_valido.png" alt="Test 01 HTML Form" /><br />
      <sub><b>Test 01:</b> HTML Form — Envío completo válido</sub>
    </td>
    <td align="center" width="50%">
      <img src="evidencias/selenium/test05_number_inputs_limites_invalido.png" alt="Test 05 Number Inputs validación" /><br />
      <sub><b>Test 05 (Negativo):</b> Number Inputs — Validación HTML5 fuera de rango</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="evidencias/selenium/test07_text_inputs_formato_invalido.png" alt="Test 07 Text Inputs validación" /><br />
      <sub><b>Test 07 (Negativo):</b> Text Inputs — Rechazo de email/URL inválidos</sub>
    </td>
    <td align="center" width="50%">
      <img src="evidencias/selenium/test10_ajax_carga_dinamica.png" alt="Test 10 Ajax dinámico" /><br />
      <sub><b>Test 10:</b> Ajax (XmlHttpRequest) — Sincronización con WebDriverWait</sub>
    </td>
  </tr>
</table>

<details>
  <summary>Ver las 10 capturas completas de Selenium</summary>
  <br />
  <ul>
    <li><a href="evidencias/selenium/test01_html_form_envio_valido.png">test01_html_form_envio_valido.png</a></li>
    <li><a href="evidencias/selenium/test02_html_form_reset.png">test02_html_form_reset.png</a></li>
    <li><a href="evidencias/selenium/test03_basic_inputs_envio.png">test03_basic_inputs_envio.png</a></li>
    <li><a href="evidencias/selenium/test04_number_inputs_validos.png">test04_number_inputs_validos.png</a></li>
    <li><a href="evidencias/selenium/test05_number_inputs_limites_invalido.png">test05_number_inputs_limites_invalido.png</a></li>
    <li><a href="evidencias/selenium/test06_text_inputs_validos.png">test06_text_inputs_validos.png</a></li>
    <li><a href="evidencias/selenium/test07_text_inputs_formato_invalido.png">test07_text_inputs_formato_invalido.png</a></li>
    <li><a href="evidencias/selenium/test08_other_text_inputs.png">test08_other_text_inputs.png</a></li>
    <li><a href="evidencias/selenium/test09_special_format_inputs.png">test09_special_format_inputs.png</a></li>
    <li><a href="evidencias/selenium/test10_ajax_carga_dinamica.png">test10_ajax_carga_dinamica.png</a></li>
  </ul>
</details>

---

## Cómo ejecutar el proyecto

### 1. Pruebas Selenium (Eclipse IDE o Maven)
- **Desde Eclipse:** importar como *Existing Maven Project* -> clic derecho en el proyecto -> `Maven -> Update Project` -> clic derecho en `EvilTesterFormsTest.java` -> `Run As -> JUnit Test`.
- **Desde terminal:**
  ```bash
  mvn clean test
  ```

### 2. Pruebas de API (Apache JMeter 5.6.3)
- **Modo GUI:** abrir `jmeter.bat` -> `File -> Open` -> seleccionar `jmeter/PotterDB_10Servicios.jmx` -> pulsar **Start** (`Ctrl+R`).
- **Modo no-GUI (regenerando CSV y dashboard HTML):**
  ```bash
  jmeter -n -t jmeter/PotterDB_10Servicios.jmx -l evidencias/jmeter/resultados.csv -e -o evidencias/jmeter/reporte_html
  ```
- **Dashboard HTML ya generado:** abrir [`evidencias/jmeter/reporte_html/index.html`](evidencias/jmeter/reporte_html/index.html) en el navegador.

---

## Créditos

- **Estudiante:** Cristian Edward Carrizales Luna
- **Docente:** Luis Enrique Patiño Herrera
- **Universidad:** Universidad La Salle — Curso de Pruebas de Software
