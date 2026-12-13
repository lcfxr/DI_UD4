# DI · UD4 — Informes con JasperReports, documentación y ayuda

**Alumna:** Nerea García Vergara
**Módulo:** Desarrollo de Interfaces (DI) · 2º DAM
**Centro:** I.E.S. Polígono Sur (Sevilla)
**Curso:** 2026-2027

Repositorio con las prácticas de la **Unidad 4**: diseño de un informe con **Jaspersoft Studio** y su integración en una aplicación **JavaFX** que lo genera, lo muestra, lo exporta a PDF y ofrece un **sistema de ayuda**.

---

## Estructura del repositorio

```
DI_UD4/
├── Informe_UD4/          Proyecto de Jaspersoft Studio (diseño del informe)
│   └── InformePedidos.jrxml
├── GestionInformes/      Aplicación JavaFX (proyecto Maven de NetBeans)
│   ├── pom.xml
│   └── src/main/
│       ├── java/
│       │   ├── module-info.java
│       │   └── com/clasedam/gestioninformes/
│       │       ├── App.java
│       │       ├── ConexionJDBC.java
│       │       ├── GestorInformes.java
│       │       └── InformesController.java
│       └── resources/
│           ├── com/clasedam/gestioninformes/informes.fxml
│           ├── informes/   InformePedidos.jrxml + Pedidos.csv
│           └── ayuda/      manual, referencia, tutorial, datos y javadoc (HTML)
├── .gitignore
└── README.md
```

---

## Prácticas realizadas

### Práctica 1 · Informe de pedidos (Jaspersoft Studio)
- Consulta SQL sobre la tabla `ORDERS`: `ORDERID`, `CUSTOMERID`, `ORDERDATE`, `SHIPCITY`, `FREIGHT`.
- Bandas: título en **Title**, cabeceras en **Column Header**, un pedido por fila en **Detail** y total en **Summary**.
- Formatos: fechas `dd/MM/yyyy` y dinero `#,##0.00`.
- Variable `TotalGastosEnvio` (`BigDecimal`, cálculo `Sum`, reinicio `Report`) con el total de gastos de envío.

### Práctica 2 · Parámetro y gráfico
- Parámetro `Ciudad` (`String`) en la consulta principal: `WHERE SHIPCITY LIKE $P{Ciudad}` (con `%` salen todas las ciudades).
- Dataset secundario `GastosPorCiudad`: las **10 ciudades con más gastos** más la **ciudad elegida**, mediante una subconsulta y `UNION`.
- Gráfico de barras en **Summary** que usa ese dataset, con la conexión del informe (`$P{REPORT_CONNECTION}`) y el parámetro `Ciudad` enlazado.

### Práctica 3 · Aplicación JavaFX
- Proyecto Maven con **JDK 21** y las librerías JavaFX (controls, fxml, swing, web), **JasperReports 6.21.5** y **HSQLDB**.
- `ConexionJDBC`: crea una base de datos en memoria y la carga desde `Pedidos.csv`.
- `GestorInformes`: compila el `.jrxml`, rellena el informe con el parámetro `Ciudad` y lo exporta a PDF.
- `informes.fxml` (Scene Builder): combo editable de ciudades, botones **Generar informe** y **Exportar a PDF**, y zona central para el visor.
- `InformesController`: carga las ciudades, genera el informe y lo muestra con `JRViewer` dentro de un `SwingNode`, y exporta a PDF con `FileChooser`.

### Práctica 4 · Usabilidad y documentación
- **Tooltips** en el combo y en los botones.
- Aviso de **ciudad no válida**, sin distinguir mayúsculas y minúsculas.
- **Javadoc** de todas las clases y métodos, generado con NetBeans y copiado a `resources/ayuda/javadoc`.

### Práctica 5 · Sistema de ayuda
- Botón **? Ayuda** (`MenuButton`) con 5 opciones: manual de usuario, guía de referencia, tutorial, documentación de datos y Javadoc.
- Método `mostrarAyuda(ruta, titulo)`: abre cada documento HTML en una ventana nueva con un `WebView`, y avisa si el documento no existe.

---

## Tecnologías y versiones

| Herramienta | Versión |
|---|---|
| Java (JDK) | 21 |
| JavaFX | 21.0.9 |
| JasperReports | 6.21.5 |
| Jaspersoft Studio | 6.21.5 |
| HSQLDB | 2.7.4 |
| IDE | Apache NetBeans + Scene Builder |

> Jaspersoft Studio y la librería JasperReports tienen que ser de la **misma versión (6.21.5)**: un `.jrxml` de Studio 7 no compila con la librería 6.

---

## Cómo ejecutar la aplicación

1. Abrir la carpeta `GestionInformes` en NetBeans.
2. Comprobar que el proyecto usa **JDK 21** (Properties → Build → Compile).
3. Pulsar **Run** (equivale a `mvn clean javafx:run`).
4. Elegir una ciudad (o "Todas las ciudades") y pulsar **Generar informe**.

Para abrir el diseño del informe: Jaspersoft Studio 6.21.5 → abrir el proyecto `Informe_UD4`.

---

## Material de la profesora utilizado

Parte del material procede del **proyecto de ejemplo GestionInformes** de la profesora, que se ha usado como modelo y como recurso:

| Material | Uso |
|---|---|
| `ConexionJDBC.java` | Copiada sin cambios (carga del CSV en HSQLDB) |
| `Pedidos.csv` | Datos de los pedidos |
| Documentos de ayuda HTML: manual de usuario, guía de referencia, tutorial y documentación de datos (con sus imágenes) | Usados tal cual en `resources/ayuda` |
| Estructura y diseño de la aplicación | Tomados como referencia para construir la mía |

Elaborado por mí: el informe `InformePedidos.jrxml` (prácticas 1 y 2), `GestorInformes`, `InformesController`, `App`, `informes.fxml`, la configuración del `pom.xml` y `module-info.java`, la validación de ciudad, los tooltips y el **Javadoc**.

---

## Notas

- Los archivos `.jasper` y la carpeta `target/` no se suben (están en el `.gitignore`): se generan al compilar.
- Al ejecutar puede salir el aviso *"Loading FXML document with JavaFX API of version 26 by JavaFX runtime of version 21.0.9"*. No es un error: el FXML se guardó con una versión más nueva de Scene Builder y la aplicación funciona igual.
