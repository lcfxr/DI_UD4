# DI · UD4 — Informes con JasperReports, documentación y ayuda

**Alumna:** Nerea García Vergara
**Módulo:** Desarrollo de Interfaces (DI) · 2º DAM
**Centro:** I.E.S. Polígono Sur (Sevilla)
**Curso:** 2026-2027

Repositorio con el trabajo de la **Unidad 4**: diseño de informes con **Jaspersoft Studio** e integración en aplicaciones **JavaFX** que los generan, los muestran, los exportan a PDF y ofrecen un **sistema de ayuda**.

---

## Estructura del repositorio

```
DI_UD4/
├── APP_GESTION_INFORMES/          Prácticas de la unidad (app de pedidos)
│   ├── GestionInformes/           Aplicación JavaFX (proyecto Maven de NetBeans)
│   └── Informe_UD4/               Proyecto de Jaspersoft Studio
│       └── InformePedidos.jrxml
│
├── SIMULACRO_CLASE/               Simulacro de clase "SportRent"
│   ├── GestionAlquileres/         Aplicación JavaFX (proyecto Maven de NetBeans)
│   ├── Informe_SportRent/         Proyecto de Jaspersoft Studio
│   │   └── InformeAlquileres.jrxml
│   └── Documentacion/             Enunciado, guía de preparación, script SQL,
│                                  plantillas de ayuda y capturas propias
├── .gitignore
└── README.md
```

---

## 1. APP_GESTION_INFORMES · Prácticas de la unidad

Aplicación de consulta de **pedidos por ciudad** (datos de `Pedidos.csv`).

| Práctica | Contenido |
|---|---|
| **P1 · Informe** | Consulta de la tabla `ORDERS`, bandas (Title, Column Header, Detail, Summary), formatos `dd/MM/yyyy` y `#,##0.00`, variable `TotalGastosEnvio` (Sum) |
| **P2 · Parámetro y gráfico** | Parámetro `Ciudad` (`WHERE SHIPCITY LIKE $P{Ciudad}`, `%` = todas) y dataset `GastosPorCiudad` con el top 10 de ciudades + la ciudad elegida (subconsulta y `UNION`) en un gráfico de barras |
| **P3 · App JavaFX** | `pom.xml` y `module-info.java`, `GestorInformes` (compilar, rellenar y exportar), ventana `informes.fxml` y `InformesController` (combo editable, visor `JRViewer` en un `SwingNode`, exportación con `FileChooser`) |
| **P4 · Usabilidad y documentación** | Tooltips, aviso de ciudad no válida (sin distinguir mayúsculas) y Javadoc de todas las clases |
| **P5 · Sistema de ayuda** | `MenuButton` "? Ayuda" con 5 opciones que abren cada documento HTML en una ventana nueva con `WebView` |

---

## 2. SIMULACRO_CLASE · SportRent

Simulacro propuesto en clase: aplicación **GestionAlquileres** para consultar los **alquileres de material deportivo** de SportRent.

### Entorno
- **MySQL 8.0 en Docker** (contenedor `mysql-jasper`, puerto **3307**), con la base de datos `deporte` creada con `Alquileres.sql`.
- Adaptador JDBC **`DeporteMySQL`** en Jaspersoft Studio, con el conector `mysql-connector-j-8.4.0.jar`.
- La aplicación no usa MySQL: carga `Alquileres.csv` en una base de datos **HSQLDB en memoria** con la misma tabla `ALQUILERES`.

### 1. Informe (`InformeAlquileres.jrxml`)
- Título **ALQUILERES DE MATERIAL** (22 pt, negrita, `#24476B`) y cabeceras con fondo `#24476B` y texto blanco.
- Columnas Nº alquiler, Material, Fecha (`dd/MM/yyyy`), Unidades e Importe (`#,##0.00 €`).
- Parámetro **`Material`** (String): `WHERE MATERIAL LIKE $P{Material}` (`%` = todos).
- **Summary** con el número de alquileres (Count) y el importe total (Sum), fondo `#E7EFF7`.
- Gráfico de barras **UNIDADES ALQUILADAS** con el dataset `UnidadesPorMaterial` (`SUM(UNIDADES)` por material, filtrado por el mismo parámetro), barras `#24476B`.

### 2. Integración en JavaFX
- `GestorInformes`: genera el informe con el parámetro `Material` y lo exporta a PDF.
- `AlquileresController`: selector editable ("Todos los materiales" o vacío = todos), nombres sin distinguir mayúsculas, aviso si el material no existe **sin sustituir el informe anterior**, y exportación a PDF habilitada solo tras generar un informe válido.

### 3. Documentación
- Diccionario de datos, manual de usuario, guía de referencia y tutorial (informe de Raqueta), redactados a partir de las plantillas e ilustrados con **capturas propias** (`Documentacion/capturas`).
- Javadoc de los métodos implementados.

### 4. Sistema de ayuda
- Tooltips en el selector y en los dos botones.
- `MenuButton` **"? Ayuda"** arriba a la derecha con 5 opciones (Manual de usuario, Guía de referencia, Tutorial, Documentación de datos y Documentación técnica), que se abren con un método reutilizable `mostrarAyuda(ruta, titulo)` y controlan los documentos inexistentes.

### Valores de comprobación
| Filtro | Nº alquileres | Importe total | Gráfico (unidades) |
|---|---|---|---|
| Todos | 10 | 200,00 € | Balon 6 · Bicicleta 6 · Patines 5 · Raqueta 6 |
| Raqueta | 3 | 36,00 € | Raqueta 6 |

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

**Aplicaciones (GestionInformes / GestionAlquileres)**
1. Abrir el proyecto en NetBeans y comprobar que usa **JDK 21** (Properties → Build → Compile).
2. Pulsar **Run** (`mvn clean javafx:run`).

**Informe del simulacro en Jaspersoft Studio**
1. Arrancar el contenedor: `docker start mysql-jasper` (o crearlo con el `docker run` de la guía de preparación).
2. Ejecutar `Documentacion/Alquileres.sql` (desde DBeaver o con `docker exec -it mysql-jasper mysql -u root -p`).
3. Abrir el proyecto `Informe_SportRent` con el adaptador `DeporteMySQL`.

---

## Material de la profesora utilizado

| Material | Uso |
|---|---|
| Proyecto de ejemplo **GestionInformes**: `ConexionJDBC.java`, `Pedidos.csv` y documentos de ayuda HTML | Usados como modelo y recurso en `APP_GESTION_INFORMES` |
| Proyecto inicial **GestionAlquileres**: `App.java`, `ConexionJDBC.java`, `alquileres.fxml` (diseño base), `pom.xml`, `module-info.java` y `Alquileres.csv` | Punto de partida del simulacro |
| Enunciado, guía de preparación, `Alquileres.sql` y plantillas de documentación | En `SIMULACRO_CLASE/Documentacion` |

**Elaborado por mí:** los informes `InformePedidos.jrxml` e `InformeAlquileres.jrxml`, las clases `GestorInformes`, `InformesController` y `AlquileresController`, la ventana `informes.fxml`, los tooltips y el menú de ayuda, la validación de datos, el Javadoc, la documentación del simulacro y todas las capturas.

---

## Notas
- Los archivos `.jasper`, las carpetas `target/` y `.github/` no se suben (están en el `.gitignore`).
- Al ejecutar puede salir el aviso *"Loading FXML document with JavaFX API of version 26 by JavaFX runtime of version 21.0.9"*. No es un error: el FXML se guardó con una versión más nueva de Scene Builder.
