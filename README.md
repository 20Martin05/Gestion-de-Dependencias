# Sistema de Gestión de Contactos — Gestión de Dependencias

**Proyecto de la Unidad 4 que migra y extiende el sistema de gestión de contactos en Java, Apache Maven y Java Swing incorporando gestión avanzada de dependencias, serialización e importación/exportación en formato JSON, ejecución asíncrona en segundo plano y generación automática de contactos mediante una API externa gratuita.**

El desarrollo mantiene la arquitectura **MVC (Modelo-Vista-Controlador)** e internacionalización (`ResourceBundle` en Español, Inglés y Portugués), desacoplando las operaciones costosas de validación, búsqueda, importación/exportación JSON, consumo de API externa y actualización de reportes fuera del **Event Dispatch Thread (EDT)**.

---

### ⚙️ Características Técnicas

- **Gestión de Dependencias con Apache Maven (`pom.xml`):** configuración estructurada de versiones estables, repositorios confiables (Maven Central) y control explícito de dependencias transitivas.
- **Serialización e Importación/Exportación JSON (`Gson` + `PersonaDAO`):**
  - Persistencia maestra sincronizada en `tabla_contactos.json` mediante bloques de exclusión mutua (`LOCK_ARCHIVO_MAESTRO`).
  - Importación (`ImportacionControlador`) y exportación (`ExportacionControlador`) asíncrona de archivos `.json` externos sin bloquear la interfaz gráfica.
- **Generación Automática de Contactos por API (`GeneradorContactosControlador`):**
  - Consumo HTTP asíncrono (`java.net.http.HttpClient` + `SwingWorker`) de **Random User Generator** (`https://randomuser.me/api/?results=25&nat=es,ec,us`) desde el botón **Generar** (`btn_generar`).
  - Normalización automática de nombres, correos electrónicos, números telefónicos (7 a 15 dígitos) y asignación de categorías traducidas evitando registros duplicados.
- **Arquitectura MVC Concurrente (`SwingWorker` y `Thread`):**
  - **Búsqueda en vivo (`BusquedaControlador`):** filtrado asíncrono sobre copia defensiva mediante `DocumentListener` sin congelar la escritura en `txt_buscar`.
  - **Validación de duplicados (`VerificacionControlador`):** verificación en hilo dedicado antes de registrar contactos nuevos, con actualización segura en el EDT mediante `SwingUtilities.invokeLater`.
  - **Carga visual y estadísticas (`LogicaVentana` y `ReporteEstadisticas`):** barra de progreso (`JProgressBar`) ejecutada en hilo demonio (`barra-progreso-contactos`) y guardado de estadísticas en tiempo real.
- **Internacionalización (`ResourceBundle`):** soporte completo en Español, Inglés y Portugués para componentes, botones (`btn_generar`), diálogos y reportes estadísticos.
- **Codificación UTF-8:** lectura y escritura consistente con `StandardCharsets.UTF_8` para tildes y caracteres especiales.

---

### 🛠️ Requisitos Previos

- **Java Development Kit (JDK):** versión 21 o superior.
- **Apache Maven:** versión 3.9 o superior.
- **IntelliJ IDEA** (recomendado, por el soporte nativo del diseñador de formularios Swing y `forms_rt`).
- **Conexión a internet** (requerida para consultar la API gratuita al utilizar la opción **Generar**).

---

### 📦 Dependencias Principales

| Dependencia | Artefacto Maven | Propósito en el Proyecto |
| :--- | :--- | :--- |
| **Google Gson** | `com.google.code.gson:gson` | Serialización y deserialización de contactos en formato JSON y parseo de respuestas de la API externa. |
| **IntelliJ Forms RT** | `com.intellij:forms_rt` | Soporte en tiempo de ejecución para los componentes visuales diseñados con `GridLayoutManager` (`VentanaUI`). |

---

### 📂 Estructura del Proyecto

```text
src/
├── main/
│   ├── java/
│   │   ├── controlador/
│   │   │   ├── BusquedaControlador.java           # Filtrado asíncrono en tiempo real (SwingWorker)
│   │   │   ├── CategoriasControlador.java         # Gestión y traducción de categorías del formulario
│   │   │   ├── ContactosControlador.java          # Validaciones y operaciones CRUD
│   │   │   ├── ExportacionControlador.java        # Exportación JSON en segundo plano (SwingWorker)
│   │   │   ├── GeneradorContactosControlador.java # Generación asíncrona de 25 contactos vía API (SwingWorker)
│   │   │   ├── Iconos.java                        # Carga de iconos y renderizado de categorías
│   │   │   ├── IdiomaControlador.java             # Gestión del selector de idiomas
│   │   │   ├── ImportacionControlador.java        # Importación JSON en segundo plano (SwingWorker)
│   │   │   ├── LogicaVentana.java                 # Coordinador principal, eventos, atajos y progreso
│   │   │   ├── NotificacionControlador.java       # Notificaciones temporales en tiempo real
│   │   │   ├── ReporteEstadisticas.java           # Generación y guardado de reportes estadísticos
│   │   │   ├── TablaContactos.java                # Modelo, ordenamiento y actualización de tabla
│   │   │   └── VerificacionControlador.java       # Validación concurrente de registros duplicados
│   │   ├── modelo/
│   │   │   ├── Persona.java                       # Entidad del contacto
│   │   │   └── PersonaDAO.java                    # Persistencia JSON sincronizada con bloqueos estáticos
│   │   └── vista/
│   │       ├── base/
│   │       │   ├── VentanaUI.java                 # Componentes generados por IntelliJ
│   │       │   └── VentanaUI.form                 # Diseño visual (IntelliJ GUI Designer)
│   │       └── ventana.java                       # Ventana principal y punto de arranque
│   └── resources/
│       ├── files/
│       │   ├── reporte_estadisticas.txt           # Reporte estadístico generado
│       │   └── tabla_contactos.json               # Persistencia maestra de contactos en JSON
│       ├── images/
│       │   ├── icons/
│       │   │   ├── application/                   # Icono de la aplicación
│       │   │   ├── buttons/                       # Iconos de los botones (incluye generar.png)
│       │   │   └── categories/                    # Iconos de las categorías
│       │   └── screenshots/                      # Capturas de ejecución y esquema del proyecto
│       ├── messages_en.properties                 # Textos en Inglés
│       ├── messages_es.properties                 # Textos en Español
│       └── messages_pt.properties                 # Textos en Portugués
├── pom.xml                                        # Configuración de dependencias y construcción Maven
└── README.md                                      # Documentación del proyecto
```

---

### 🖥️ Capturas de Ejecución

#### 1. Aplicación en Español
![Aplicación en Español](src/main/resources/images/screenshots/Aplicacion%20en%20el%20Idioma%20Espa%C3%B1ol%20.png)

#### 2. Aplicación en Inglés
![Aplicación en Inglés](src/main/resources/images/screenshots/Aplicacion%20en%20el%20Idioma%20Ingl%C3%A9s%20.png)

#### 3. Aplicación en Portugués
![Aplicación en Portugués](src/main/resources/images/screenshots/Aplicacion%20en%20el%20Idioma%20Portugu%C3%A9s%20.png)

---

### 📥 Obtener el Proyecto

```bash
git clone https://github.com/20Martin05/Gestion-de-Dependencias.git
cd Gestion-de-Dependencias
```

También puedes descargar el proyecto en formato ZIP desde GitHub y descomprimirlo.

---

### 🎨 Diseño y Arquitectura

- **Separación de Hilos:** el EDT queda reservado exclusivamente para el renderizado de componentes Swing, delegando operaciones de E/S, búsqueda, importación/exportación JSON y consumo de API a hilos trabajadores (`SwingWorker`).
- **Control de Concurrencia en Disco:** `PersonaDAO` serializa las operaciones sobre `tabla_contactos.json` y archivos JSON externos evitando corrupción ante accesos concurrentes.
- **Prototipo de Interfaz:** diseño visual con paleta accesible, tipografía `Segoe UI` e iconos por categoría.
- 
### ▶️ Compilar y Ejecutar

1. Abre el proyecto en IntelliJ IDEA seleccionando el archivo `pom.xml` como proyecto Maven.
2. Espera a que Maven descargue las dependencias configuradas y ejecuta la clase `vista.ventana` (`src/main/java/vista/ventana.java`).

Desde la terminal (Windows / PowerShell):

### 🚀 Instrucciones de Uso

- **Agregar contacto:** completa Nombres, Teléfono y Correo, elige la categoría, marca Favorito si aplica y pulsa **Añadir Contacto** (`Ctrl + G`). La verificación de duplicados se ejecuta en segundo plano antes de actualizar la tabla.
- **Generar contactos desde API:** pulsa el botón **Generar** (`btn_generar`) para consultar la API gratuita en segundo plano, obtener hasta 25 contactos normalizados sin duplicados y actualizar automáticamente la tabla, `tabla_contactos.json` y el reporte estadístico.
- **Modificar contacto:** selecciona una fila en la tabla; sus datos se cargan en el formulario. Edita y pulsa **Modificar** (`Ctrl + S`).
- **Eliminar contacto:** selecciona una fila y pulsa **Eliminar** o la tecla `Supr`.
- **Buscar en tiempo real:** escribe en el campo de búsqueda (`Ctrl + F`); `BusquedaControlador` filtra los resultados en segundo plano sin bloquear la interfaz.
- **Importar / Exportar JSON:** pulsa **Importar JSON** (`Ctrl + I`) o **Exportar JSON** (`Ctrl + E`), selecciona el archivo `.json` correspondiente y la operación se ejecuta de forma asíncrona notificando al finalizar.
- **Cambiar idioma:** usa el selector de idioma de la interfaz. Todos los textos, botones, diálogos y reportes estadísticos se actualizan al instante.
- **Atajos de teclado:**
  - `Ctrl + G`: agregar contacto.
  - `Ctrl + S`: modificar contacto seleccionado.
  - `Supr / Delete`: eliminar contacto seleccionado.
  - `Ctrl + E`: exportar contactos a JSON.
  - `Ctrl + I`: importar contactos desde JSON.
  - `Ctrl + F`: enfocar barra de búsqueda.
  - `Escape`: deseleccionar la fila actual.

---

### 👤 Autor

- **Desarrollado por:** Martin Rody Rosero Játiva
- **Materia:** Programación de Interfaces Gráficas
- **Universidad:** Universidad Politécnica Salesiana
- **Nivel / Bloque:** Tercer Semestre, Bloque I (Unidad 4)