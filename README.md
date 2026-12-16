# DI · UD4 — Informes con JasperReports, documentación y ayuda

**Alumna:** Nerea García Vergara
**Módulo:** Desarrollo de Interfaces (DI) · 2º DAM
**Centro:** I.E.S. Polígono Sur (Sevilla)
**Curso:** 2026-2027

Repositorio con el trabajo de la **Unidad 4**: diseño de informes con **Jaspersoft Studio** e integración en aplicaciones **JavaFX** que los generan, los muestran, los exportan a PDF y ofrecen un **sistema de ayuda**.

Contiene las prácticas de la unidad y **cuatro simulacros de examen**: el propuesto en clase (SportRent) y tres más de repaso (CineLuz, VetSur y Hotel Mirador), que practican parámetros de tipo **texto** y **número**, distintas variables y dos tipos de gráfico.

---

## Estructura del repositorio

```
DI_UD4/
├── APP_GESTION_INFORMES/          Prácticas de la unidad (app de pedidos)
│   ├── GestionInformes/           Aplicación JavaFX (proyecto Maven de NetBeans)
│   └── Informe_UD4/               Proyecto de Jaspersoft Studio
│
├── SIMULACRO_CLASE/               Simulacro de clase "SportRent"
│   ├── GestionAlquileres/         Aplicación JavaFX
│   ├── Informe_SportRent/         Proyecto de Jaspersoft Studio
│   └── Documentacion/             Enunciado, preparación, script SQL,
│                                  plantillas y capturas propias
│
├── SIMULACRO_CINE/                Simulacro de repaso "CineLuz"
│   ├── GestionCine/
│   ├── Informe_CineLuz/
│   └── Documentacion/
│
├── SIMULACRO_VET/                 Simulacro de repaso "VetSur"
│   ├── GestionVeterinaria/
│   ├── Informe_VetSur/
│   └── Documentacion/
│
├── SIMULACRO_HOTEL/               Simulacro de repaso "Hotel Mirador"
│   ├── GestionHotel/
│   ├── Informe_HotelMirador/
│   └── Documentacion/
│
├── .gitignore
└── README.md
```

---

## Resumen de los simulacros

| Simulacro | Datos | Parámetro | "Todos" | Variables del Summary | Gráfico |
|---|---|---|---|---|---|
| **SportRent** | Alquileres de material deportivo | `Material` · **String** | `%` con `LIKE` | Count · Sum | Barras |
| **CineLuz** | Ventas de entradas de cine | `Sala` · **Integer** | `0` con `= 0 OR` | Count · Sum · Sum | Barras |
| **VetSur** | Consultas de una clínica veterinaria | `Especie` · **String** | `%` con `LIKE` | Count · Sum · **Average** | **Tarta** |
| **Hotel Mirador** | Reservas de un hotel | `Planta` · **Integer** | `0` con `= 0 OR` | Count · Sum · Sum | Barras |

Todos siguen el mismo esquema de examen: **1)** informe en Jaspersoft Studio sobre MySQL, **2)** integración en JavaFX, **3)** documentación y Javadoc y **4)** sistema de ayuda.

---

## 1. APP_GESTION_INFORMES · Prácticas de la unidad

Aplicación de consulta de **pedidos por ciudad** (datos de `Pedidos.csv`).

| Práctica | Contenido |
|---|---|
| **P1 · Informe** | Consulta de la tabla `ORDERS`, bandas (Title, Column Header, Detail, Summary), formatos `dd/MM/yyyy` y `#,##0.00`, variable `TotalGastosEnvio` (Sum) |
| **P2 · Parámetro y gráfico** | Parámetro `Ciudad` (`WHERE SHIPCITY LIKE $P{Ciudad}`, `%` = todas) y dataset `GastosPorCiudad` con el top 10 de ciudades + la ciudad elegida en un gráfico de barras |
| **P3 · App JavaFX** | `GestorInformes` (compilar, rellenar y exportar), ventana `informes.fxml` y `InformesController` (combo editable, visor `JRViewer` en un `SwingNode`, exportación con `FileChooser`) |
| **P4 · Usabilidad y documentación** | Tooltips, aviso de ciudad no válida (sin distinguir mayúsculas) y Javadoc de todas las clases |
| **P5 · Sistema de ayuda** | `MenuButton` "? Ayuda" con 5 opciones que abren cada documento HTML en una ventana nueva con `WebView` |

---

## 2. SIMULACRO_CLASE · SportRent

Aplicación **GestionAlquileres** para consultar los **alquileres de material deportivo**.

- **Informe** `InformeAlquileres.jrxml`: título **ALQUILERES DE MATERIAL**, parámetro **`Material`** (String, `WHERE MATERIAL LIKE $P{Material}`), Summary con nº de alquileres y importe total, y gráfico de barras **UNIDADES ALQUILADAS** (dataset `UnidadesPorMaterial`).
- **App**: selector editable ("Todos los materiales" o vacío = todos), nombres sin distinguir mayúsculas, aviso si el material no existe **sin sustituir el informe anterior** y exportación a PDF solo tras generar un informe.
- **Documentación**: diccionario de datos, manual, guía de referencia y tutorial (informe de Raqueta) con **capturas propias** (`Documentacion/capturas`).

| Filtro | Nº alquileres | Importe total | Gráfico (unidades) |
|---|---|---|---|
| Todos | 10 | 200,00 € | Balon 6 · Bicicleta 6 · Patines 5 · Raqueta 6 |
| Raqueta | 3 | 36,00 € | Raqueta 6 |

---

## 3. SIMULACRO_CINE · CineLuz

Aplicación **GestionCine** para consultar las **ventas de entradas** de un cine con tres salas.

- **Informe** `InformeVentas.jrxml`: título **VENTAS DE ENTRADAS**, parámetro **`Sala`** (Integer, `WHERE ($P{Sala} = 0 OR SALA = $P{Sala})`), Summary con nº de ventas, total de entradas y recaudación, y gráfico de barras **ENTRADAS POR PELÍCULA**.
- **App**: las salas (números) se cargan en el selector como texto con `String.valueOf`; el texto escrito se convierte con `Integer.parseInt`. Dos avisos: **dato no válido** (no es un número) y **la sala no existe**.

| Sala | Nº ventas | Entradas | Recaudación | Gráfico (entradas por película) |
|---|---|---|---|---|
| 0 (todas) | 12 | 346 | 2.595,00 € | El faro 57 · La isla 56 · Risas en casa 110 · Viaje a Marte 123 |
| 2 | 4 | 110 | 825,00 € | El faro 45 · Risas en casa 65 |

---

## 4. SIMULACRO_VET · VetSur

Aplicación **GestionVeterinaria** para consultar las **consultas de una clínica veterinaria**.

- **Informe** `InformeConsultas.jrxml`: título **CONSULTAS VETERINARIAS**, parámetro **`Especie`** (String, `WHERE ESPECIE LIKE $P{Especie}`), Summary con nº de consultas, importe total e **importe medio** (variable **Average**), y **gráfico de tarta** **IMPORTE POR TRATAMIENTO** (Key = tratamiento, Value = suma del importe).
- **App**: la especie se reconoce sin distinguir mayúsculas (`gato` = `Gato`) y avisa si no existe, sin sustituir el informe anterior.

| Especie | Nº consultas | Importe total | Importe medio | Gráfico (importe por tratamiento) |
|---|---|---|---|---|
| `%` (todas) | 12 | 475,00 € | 39,58 € | Consulta 125,00 € · Limpieza dental 215,00 € · Vacuna 135,00 € |
| Gato | 4 | 160,00 € | 40,00 € | Consulta 50,00 € · Limpieza dental 75,00 € · Vacuna 35,00 € |

---

## 5. SIMULACRO_HOTEL · Hotel Mirador

Aplicación **GestionHotel** para consultar las **reservas** de un hotel con tres plantas.

- **Informe** `InformeReservas.jrxml`: título **RESERVAS DEL HOTEL**, **7 columnas**, parámetro **`Planta`** (Integer, `WHERE ($P{Planta} = 0 OR PLANTA = $P{Planta})`), Summary con nº de reservas, total de noches e ingresos, y gráfico de barras **NOCHES POR TIPO DE HABITACIÓN**.
- **App**: igual que CineLuz, con los avisos **dato no válido** y **la planta no existe**.

| Planta | Nº reservas | Noches | Ingresos | Gráfico (noches por tipo) |
|---|---|---|---|---|
| 0 (todas) | 12 | 28 | 2.760,00 € | Doble 12 · Individual 10 · Suite 6 |
| 3 | 4 | 11 | 1.320,00 € | Doble 2 · Individual 4 · Suite 5 |

---

## Lo que tienen en común todas las aplicaciones

| Parte | Cómo se hace |
|---|---|
| `GestorInformes` | Carga `"/informes/Informe....jrxml"` (con `/` delante), lo compila, rellena el parámetro con `Map<String, Object>` y exporta a PDF |
| Controlador | `initialize()` carga el selector y, al final, conecta botones y menú; `generarInforme()` valida y muestra el informe en un `SwingNode` con `JRViewer`; `exportarInforme()` usa `FileChooser` |
| Validación | Los avisos hacen `return` **antes** de tocar el informe, así se conserva el anterior |
| Ayuda | Tooltips en selector y botones, y `MenuButton` "? Ayuda" con 5 opciones que llaman a `mostrarAyuda(ruta, titulo)` (ventana con `WebView` y control de documento inexistente) |
| Documentación | Datos, manual, referencia y tutorial exportados a HTML en `resources/ayuda/...`, y Javadoc generado en `resources/ayuda/javadoc` |

---

## Tecnologías y versiones

| Herramienta | Versión |
|---|---|
| Java (JDK) | 21 |
| JavaFX | 21.0.9 |
| JasperReports / Jaspersoft Studio | 6.21.5 |
| HSQLDB | 2.7.4 |
| MySQL (Docker) + Connector/J | 8.0 + 8.4.0 |
| IDE | Apache NetBeans + Scene Builder · DBeaver |

> Jaspersoft Studio y la librería JasperReports tienen que ser de la **misma versión (6.21.5)**: un `.jrxml` de Studio 7 no compila con la librería 6.

---

## Cómo ejecutar

**Base de datos para los informes (Jaspersoft Studio)**
1. Arrancar el contenedor: `docker start mysql-jasper` (o crearlo con el `docker run` de la guía de preparación de cada simulacro).
2. Ejecutar el script de la carpeta `Documentacion` de cada simulacro desde DBeaver (**Alt + X**): `Alquileres.sql`, `Ventas.sql`, `Consultas.sql` o `Reservas.sql`. Cada uno crea su propia base de datos (`deporte`, `cine`, `veterinaria`, `hotel`).
3. Crear el adaptador JDBC con `com.mysql.cj.jdbc.Driver`, la URL `jdbc:mysql://localhost:3307/<bd>?useSSL=false&allowPublicKeyRetrieval=true`, el usuario `jasper` y el conector `mysql-connector-j-8.4.0.jar` en *Driver Classpath*.

**Aplicaciones**
1. Abrir el proyecto en NetBeans con **JDK 21**.
2. Pulsar **Run** (`mvn clean javafx:run`). Las aplicaciones no usan MySQL: cargan su CSV en una base de datos **HSQLDB en memoria**.

---

## Material utilizado

| Material | Origen |
|---|---|
| Proyecto de ejemplo **GestionInformes** (`ConexionJDBC.java`, `Pedidos.csv`, documentos de ayuda HTML) | Profesora |
| Simulacro **SportRent**: proyecto inicial, enunciado, guía de preparación, `Alquileres.sql` y plantillas | Profesora |
| Simulacros de repaso **CineLuz, VetSur y Hotel Mirador**: enunciados y proyectos iniciales con el mismo formato que SportRent | Material de repaso adicional (no proporcionado por la profesora) |

**Elaborado por mí:** los informes `.jrxml` de las prácticas y de los simulacros, las clases `GestorInformes` y los controladores, los tooltips y el menú de ayuda, la validación de datos, el Javadoc, la documentación y las capturas.

---

## Notas
- Los archivos `.jasper`, las carpetas `target/` y `.github/` no se suben (están en el `.gitignore`).
- Al ejecutar puede salir el aviso *"Loading FXML document with JavaFX API of version 26 by JavaFX runtime of version 21.0.9"*. No es un error: el FXML se guardó con una versión más nueva de Scene Builder.