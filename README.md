# Modelo Verbal – Sistema de Gestión de Tareas "TaskMaster"

## 1. Título
TaskMaster – Aplicación de Gestión de Tareas (To-Do) de Escritorio

## 2. Descripción General de la Necesidad y el Problema

### Necesidad
Los profesionales y estudiantes requieren una herramienta centralizada, rápida y accesible desde su escritorio para organizar sus actividades diarias, priorizar entregas y realizar un seguimiento de su progreso sin distracciones ni dependencias externas.

### Problema
Actualmente, muchas soluciones de gestión de tareas son aplicaciones web que requieren conexión constante a internet, o son aplicaciones móviles que no se integran bien con el flujo de trabajo de escritorio. Además, la privacidad de los datos es una preocupación creciente, y los usuarios buscan alternativas que almacenen su información localmente en lugar de en la nube.

### Justificación
El desarrollo de una aplicación de escritorio nativa (JavaFX) permite aprovechar al máximo los recursos del sistema, ofrecer una interfaz de usuario fluida y reactiva, y garantizar la disponibilidad total de la herramienta incluso sin conexión a internet. El uso de una base de datos local (SQLite) asegura la integridad, seguridad y persistencia robusta de los datos del usuario.

## 3. Descripción Detallada de los Procesos (Módulos)

El sistema se divide en los siguientes módulos funcionales:

### Módulo de Gestión de Tareas
Creación: Permite registrar nuevas tareas con información detallada (título, descripción, fecha límite, prioridad).
Edición: Facilita la modificación de cualquier atributo de una tarea existente.
Eliminación: Permite borrar tareas que ya no son necesarias o fueron creadas por error.
Finalización: Permite marcar tareas como "Completadas", registrando la fecha y hora exacta de finalización.

### Módulo de Visualización y Organización
Listado: Muestra las tareas en una lista interactiva, con indicadores visuales de estado y prioridad.
Cálculo de Tiempos: Calcula y muestra automáticamente el tiempo restante para la fecha límite (ej. "Vence mañana", "Retrasada 2 días").
Filtrado y Búsqueda: Permite al usuario encontrar tareas específicas mediante una barra de búsqueda en tiempo real que filtra por título o descripción.

### Módulo de Persistencia
Almacenamiento Local: Gestiona la conexión con una base de datos SQLite (`tasks.db`) para guardar, actualizar y recuperar la información de manera eficiente y segura.
Integridad: Asegura que los datos no se pierdan al cerrar la aplicación.

### Módulo de Configuración de UI
Temas: Permite al usuario alternar entre un "Modo Claro" y un "Modo Oscuro" para adaptar la interfaz a sus preferencias visuales o condiciones de iluminación.

## 4. Alcance Esperado

El proyecto entregará una aplicación de escritorio funcional (.jar o ejecutable) compatible con sistemas operativos que soporten Java (Windows, Linux, macOS).
Incluye: CRUD completo de tareas, persistencia en base de datos SQLite, validaciones de entrada, manejo de temas visuales y cálculo de fechas.
No incluye: Sincronización en la nube, versiones móviles, ni integración con calendarios de terceros (Google Calendar, Outlook) en esta primera versión.

## 5. Requisitos

### 5.1 Requisitos Funcionales (RF)
RF-01: El sistema debe permitir crear una tarea ingresando obligatoriamente un título y opcionalmente una descripción, fecha de vencimiento y prioridad.
RF-02: El sistema debe permitir editar todos los datos de una tarea seleccionada.
RF-03: El sistema debe permitir eliminar una tarea seleccionada previa confirmación.
RF-04: El sistema debe permitir cambiar el estado de una tarea de "Pendiente" a "Completada" y viceversa.
RF-05: El sistema debe permitir buscar tareas filtrando la lista principal por coincidencia de texto.
RF-06: El sistema debe permitir cambiar el tema visual de la aplicación (Claro/Oscuro).

### 5.2 Requisitos No Funcionales (RNF)
RNF-01 (Rendimiento): La aplicación debe iniciar y cargar los datos en menos de 3 segundos.
RNF-02 (Usabilidad): La interfaz debe ser intuitiva y limpia, siguiendo principios de diseño moderno.
RNF-03 (Persistencia): Los datos deben almacenarse en una base de datos relacional ligera (SQLite).
RNF-04 (Portabilidad): El software debe ser ejecutable en cualquier entorno con JRE 17 o superior.

### 5.3 Reglas de Negocio (RN)
RN-01: La fecha límite de una tarea no puede ser anterior a la fecha actual en el momento de su creación.
RN-02: Una tarea se considera "Vencida" si su fecha límite es anterior a la fecha actual y su estado es "Pendiente".
RN-03: La prioridad por defecto de una tarea será "MEDIA" si no se especifica otra.

## 6. Especificación de Requisitos: Casos de Uso

| ID | Caso de Uso | Actor | Descripción |
| CU-01 | Crear Tarea | Usuario | El usuario accede al formulario de creación, ingresa los datos y guarda. El sistema valida y almacena la tarea en la BD. |
| CU-02 | Gestionar Tarea | Usuario | El usuario selecciona una tarea para editarla o eliminarla. El sistema actualiza o borra el registro en la BD. |
| CU-03 | Consultar Tareas | Usuario | El usuario visualiza la lista o usa el buscador. El sistema filtra y muestra los resultados en tiempo real. |
| CU-04 | Cambiar Tema | Usuario | El usuario selecciona un tema visual. El sistema recarga las hojas de estilo CSS sin reiniciar la aplicación. |

## 7. Diagrama de Clases

El sistema se estructura bajo el patrón MVC (Modelo-Vista-Controlador) con una capa de Repositorio para los datos.

Modelo: `Task`, `Priority` (Enum), `Status` (Enum).
Vista: Archivos FXML (`main.fxml`) y CSS (`light.css`, `dark.css`).
Controlador: `MainController` (gestiona la lógica de la UI).
Datos: `TaskRepository` (Interfaz), `SqliteTaskRepository` (Implementación), `Database` (Conexión JDBC).
