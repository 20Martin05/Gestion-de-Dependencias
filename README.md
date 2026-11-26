# Gestion-de-Dependencias

Sistema de escritorio para la gestión CRUD de contactos con persistencia en archivos JSON, desarrollado en Java 21 con Java Swing, arquitectura MVC y compilación automatizada mediante Apache Maven.

## Características principales

* **Operaciones CRUD completas:** creación, lectura, modificación y eliminación de contactos con validación de campos (nombre, teléfono de 7 a 15 dígitos, correo electrónico válido, categoría y marca de favorito).
* **Persistencia y exportación JSON:** almacenamiento automático en `tabla_contactos.json` y exportación personalizada de la tabla a JSON mediante `JFileChooser`.
* **Importación JSON:** incorpora contactos de un archivo JSON existente y asigna identificadores nuevos para evitar colisiones.
* **Búsqueda y ordenación en tiempo real:** filtrado asíncrono en segundo plano (`SwingWorker`) por nombre, teléfono, correo o categoría, junto con ordenación por columnas en la `JTable`.
* **Internacionalización (i18n):** cambio dinámico de idioma entre **Español**, **English** y **Português** usando archivos `ResourceBundle` (`messages`).
* **Informe estadístico:** cálculo automático de métricas (total de contactos, proporción de favoritos y distribución por categorías) con exportación a `.txt`.
* **Experiencia de usuario:** diseño construido con IntelliJ GUI Designer, tema FlatLaf, iconos por categoría/acción, notificaciones en tiempo real, barra de progreso, menú contextual y atajos de teclado (`Ctrl+G`, `Ctrl+S`, `Supr`, `Ctrl+E`, `Ctrl+I`, `Ctrl+F`, `Esc`).

## Estructura del proyecto

```text
src/main/java/
├── controlador/
│   ├── BusquedaControlador.java
│   ├── CategoriasControlador.java
│   ├── ContactosControlador.java
│   ├── ExportacionControlador.java
│   ├── Iconos.java
│   ├── IdiomaControlador.java
│   ├── ImportacionControlador.java
│   ├── LogicaVentana.java
│   ├── NotificacionControlador.java
│   ├── ReporteEstadisticas.java
│   └── TablaContactos.java
├── modelo/
│   ├── Persona.java
│   └── PersonaDAO.java
└── vista/
    ├── base/
    │   └── VentanaUI.java
    └── ventana.java
```

## Requisitos y tecnologías

* **Java JDK:** 21
* **Apache Maven:** 3.8+
* **Dependencias principales:**
  * `com.formdev:flatlaf` (`3.8`)
  * `com.intellij:forms_rt` (`7.0.3`)
  * `com.google.code.gson:gson` (`2.15.0`)
