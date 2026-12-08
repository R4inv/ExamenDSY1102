# SelloCraft – Sistema de Gestión de Taller de Sellos Personalizados

Aplicación de escritorio desarrollada en **Java 21** con **JavaFX** y persistencia en **MySQL**, creada para la Evaluación Final Transversal (EFT) de la asignatura **DSY1102 – Programación Orientada a Objetos**.

---

## 1. Contexto y Objetivo

**SelloCraft** es un taller ficticio de sellos personalizados que anteriormente administraba sus pedidos en planillas, generando problemas de códigos duplicados, errores de cálculo y falta de seguimiento. Esta aplicación centraliza el registro, consulta, edición y eliminación (CRUD) de solicitudes de tipo **Sello Manual** y **Sello Automático**, calculando automáticamente su valor en pesos chilenos y almacenando toda la información en una base de datos relacional.

---

## 2. Tecnologías Utilizadas

* **Lenguaje:** Java 21
* **Interfaz Gráfica:** JavaFX + FXML (diseñado con Scene Builder) + CSS personalizado (`sellocraft.css`)
* **Gestor de Dependencias:** Maven (`pom.xml`)
* **Base de Datos:** MySQL (conectividad mediante JDBC y `PreparedStatement`)
* **Control de Versiones:** Git y GitHub

---

## 3. Arquitectura del Proyecto

El proyecto sigue el patrón **MVC (Modelo–Vista–Controlador)** combinado con **DAO / Repository** para desacoplar la lógica de negocio y la interfaz gráfica del acceso a la base de datos:

* `app`: Clases de inicio y configuración de la aplicación (`App.java`, `Launcher.java` y `Configuracion.java`).
* `model`: Entidades del dominio (`OrdenSello`, `SelloManual`, `SelloAutomatico`, `Comprador`, `EstadoOrden`, interfaz `Resumible`).
* `dao`: Interfaces DAO (`OrdenSelloDAO`, `CompradorDAO`) y sus implementaciones concretas para MySQL (`OrdenSelloMySQLDAO`, `CompradorMySQLDAO`).
* `database`: Gestión centralizada de la conexión JDBC (`ConexionMySQL.java`).
* `sql/sellocraft.sql` (raíz del proyecto): script de creación de la base de datos, datos ficticios y usuario de la aplicación.
* `docs/MER_SelloCraft.png` (raíz del proyecto): diagrama Modelo Entidad-Relación.
* `repository`: Clase `SelloRepository`, que centraliza las operaciones de negocio y validaciones, recibiendo los DAO a través de sus interfaces. Los controladores interactúan únicamente con el repositorio.
* `controller`: Controladores JavaFX (`MainController` para la vista principal y `FormularioOrdenController` para el formulario secundario).
* `exception`: Excepciones específicas para el manejo controlado de errores de validación, límites de negocio y persistencia (`ValidacionException`, `LimiteActivoException`, `PersistenciaException`).
* `resources/view`: Vistas FXML (`main-view.fxml`, `formulario-orden.fxml`) y hoja de estilos (`sellocraft.css`).

---

## 4. Modelo de Negocio y Reglas Implementadas (C1–C8)

* **Jerarquía y Polimorfismo (C1–C2):**
  * `OrdenSello` es la clase abstracta base con atributos comunes (`codigo`, `descripcion`, `cantidad`, `estado` y referencia a `Comprador`).
  * `SelloManual` agrega `caracteres` (1–500) y `material` (`goma` o `polímero`). Calcula su valor como: `cantidad × caracteres × tarifa` ($50 goma / $150 polímero).
  * `SelloAutomatico` agrega `tamano` (`pequeño` o `grande`) y `tinta` (`negra` o `color`). Calcula su valor como: `cantidad × (tarifa tamaño + recargo tinta)` ($2.000 pequeño, $3.500 grande; $0 negra, $500 color).
* **Interfaz de Negocio (C3):** `Resumible` define el método `obtenerResumen()`, implementado en cada subtipo para mostrar el detalle de la solicitud seleccionada en la vista principal.
* **Entidad Relacionada (C4):** `Comprador` con código único (`ENT-0001`), nombre y correo electrónico válidos. Un comprador puede tener cero o muchas solicitudes.
* **Identificador y Estados (C5–C6):** Código con formato `SEL-XXXX` único e inmutable tras el registro. Estados: `Pendiente` → `En proceso` → `Finalizada`.
* **Validaciones (C7–C8):** Control de campos obligatorios, rangos numéricos (cantidad entre 1 y 100), formato de correo y códigos, prevención de duplicados y uso exclusivo de datos ficticios.

---

## 5. Requisitos Funcionales y Variantes Asignadas

### Requisitos Funcionales (RF1–RF8)
* **RF1 / RF4 (Registro y Edición):** Formulario modal secundario (`formulario-orden.fxml`) que permite crear solicitudes (asociando un comprador existente o registrando uno nuevo) y editar solicitudes precargadas con el código bloqueado.
* **RF2 / RF3 (Listado y Búsqueda):** `TableView` respaldado por `ObservableList` y `FilteredList` para filtrar en tiempo real por código de solicitud o nombre del comprador sin necesidad de botón de búsqueda.
* **RF5 (Eliminación):** Eliminación de solicitudes previa confirmación del usuario mediante alerta. Al eliminar una solicitud, se elimina de `orden_sello` y de su tabla hija correspondiente, manteniendo intacto al `comprador`.
* **RF6 (Campos Dinámicos):** Al elegir `SelloManual` o `SelloAutomatico`, se habilitan únicamente los campos propios del tipo seleccionado.
* **RF7 (Estilos CSS):** Hoja de estilos propia **`sellocraft.css`** aplicada tanto a la vista principal (`main-view.fxml`) como al formulario secundario (`formulario-orden.fxml`).
* **RF8 (Persistencia):** Todas las operaciones CRUD se ejecutan directamente contra MySQL usando sentencias parametrizadas (`PreparedStatement`).

### Variantes Asignadas
* **R3 (Límite de solicitudes activas):** Se restringe a un máximo de **10 solicitudes activas** de tipo `SelloManual` y **8 activas** de tipo `SelloAutomatico` (excluyendo las que están en estado `Finalizada`).
* **I2 (Estilos por estado en tabla):** Mediante `TableRow` en `MainController`, cada fila de la tabla cambia de color según su estado:
  * `Pendiente`: amarillo suave (`#fef9c3`)
  * `En proceso`: azul suave (`#dbeafe`)
  * `Finalizada`: verde suave (`#dcfce7`)

---

## 6. Base de Datos y Modelo Entidad-Relación (MER)

El esquema relacional está normalizado en **4 tablas** que representan fielmente la jerarquía de clases y la relación con compradores:

1. **`comprador`**: `codigo` (PK), `nombre`, `correo`.
2. **`orden_sello`**: `codigo` (PK), `tipo`, `descripcion`, `cantidad`, `estado`, `codigo_comprador` (FK → `comprador.codigo`).
3. **`sello_manual`**: `codigo_orden` (PK, FK → `orden_sello.codigo`), `caracteres`, `material`.
4. **`sello_automatico`**: `codigo_orden` (PK, FK → `orden_sello.codigo`), `tamano`, `tinta`.

**Cardinalidades:**
* `comprador` **1 : N** `orden_sello` (`ON UPDATE CASCADE`, `ON DELETE RESTRICT`).
* `orden_sello` **1 : 1** `sello_manual` (`ON UPDATE CASCADE`, `ON DELETE CASCADE`).
* `orden_sello` **1 : 1** `sello_automatico` (`ON UPDATE CASCADE`, `ON DELETE CASCADE`).

![Modelo Entidad-Relación](docs/MER_SelloCraft.png)

---

## 7. Configuración y Ejecución

1. **Crear la base de datos:**
   * Abrir MySQL Workbench (o consola MySQL) y ejecutar el script SQL ubicado en `sql/sellocraft.sql`. Esto creará el esquema `sellocraft`, las 4 tablas y los registros ficticios iniciales.
2. **Configurar credenciales:**
   * Verificar los parámetros de conexión (URL, usuario y contraseña de MySQL) en `app/Configuracion.java` y `database/ConexionMySQL.java`.
3. **Compilar y ejecutar:**
   * Abrir el proyecto en IntelliJ IDEA como proyecto Maven y recargar dependencias (`pom.xml`).
   * Ejecutar la clase **`Launcher.java`** (o mediante Maven con `mvn javafx:run`).

---

## 8. Integrantes

* **Integrante 1:** Maximiliano Pino
* **Sección:** 001D