# Guía por indicador · Rúbrica grupal de la EFT (Anexo 1, 40 %)

Cada sección toma un indicador de la rúbrica y muestra **dónde y cómo** lo cumple este proyecto de referencia. Úsala como lista de revisión: para cada indicador, busca el equivalente en **tu** caso de negocio.

En el código, cada parte relevante tiene una marca `[IE x.y.z]`. Para encontrarlas todas:

```bash
grep -rn "\[IE 3.3.1\]" src/        # Linux / macOS / Git Bash
```

En IntelliJ IDEA: *Edit → Find → Find in Files* y busca `[IE 3.3.1]`.

> **Ojo:** este proyecto usa la Fonda San Belarmino, un caso **ya trabajado en clases**. Según la condición C8, tu pareja no puede usarlo en la EFT. Copia la **estructura**, no el caso.

---

## Resumen

| Indicador | Pond. | Dónde mirar |
|---|---|---|
| [IE 1.1.1 Paradigma OOP](#ie-111-aplicación-del-paradigma-oop) | 3 % | Todo `src/`, en especial `model/` |
| [IE 1.2.1 Estructuras de control y métodos](#ie-121-estructuras-de-control-y-métodos) | 2 % | `Bebida.calcularTotal`, `FondaRepository.vender`, `FormularioBebidaController.leerNumero` |
| [IE 1.3.1 Encapsulamiento y colaboración](#ie-131-encapsulamiento-y-colaboración-entre-clases) | 4 % | `Bebida`, `Proveedor` |
| [IE 1.5.1 Polimorfismo y excepciones](#ie-151-polimorfismo-y-manejo-de-excepciones) | 2 % | `calcularPrecio()`, `ValidacionException`, `PersistenciaException` |
| [IE 1.6.1 Colecciones tipadas](#ie-161-uso-de-colecciones-tipadas) | 3 % | `FondaRepository` |
| [IE 2.1.1 Configuración y clase de inicio](#ie-211-configuración-del-proyecto-y-clase-de-inicio) | 2 % | `pom.xml`, `AppFX`, `Launcher` |
| [IE 2.2.1 Vistas con vinculación](#ie-221-diseño-de-vistas-con-vinculación-de-componentes) | 2 % | `principal.fxml`, `formulario-bebida.fxml` |
| [IE 2.3.1 Controlador y eventos](#ie-231-lógica-del-controlador-y-manejadores-de-eventos) | 2 % | `PrincipalController` |
| [IE 2.5.1 Colección observable y filtrado](#ie-251-colección-observable-y-filtrado-dinámico) | 2 % | `PrincipalController.initialize`, `aplicarFiltro` |
| [IE 2.6.1 Navegación y validación](#ie-261-navegación-entre-vistas-y-validación-de-formularios) | 2 % | `PrincipalController.abrirFormulario`, `FormularioBebidaController` |
| [IE 2.7.1 DAO/Repository](#ie-271-patrón-daorepository-con-interfaz-y-repository) | 2 % | `dao/BebidaDao`, `repository/FondaRepository` |
| [IE 2.8.1 Integración funcional](#ie-281-integración-funcional-de-todos-los-componentes) | 2 % | La aplicación completa |
| [IE 3.1.1 Biblioteca de conectividad](#ie-311-incorporación-de-biblioteca-de-conectividad) | 1 % | `pom.xml` |
| [IE 3.2.1 Modelo relacional](#ie-321-diseño-del-modelo-relacional) | 2 % | `sql/01_mysql.sql`, `docs/modelo-datos.md` |
| [IE 3.2.2 Clase de conexión](#ie-322-clase-de-gestión-de-la-conexión) | 2 % | `dao/ConexionBD` |
| [IE 3.3.1 CRUD parametrizado](#ie-331-operaciones-crud-con-sentencias-parametrizadas) | 3 % | `dao/BebidaDaoMySQL` |
| [IE 3.4.1 DAO concreto con BD](#ie-341-dao-concreto-con-conectividad-a-base-de-datos) | 2 % | `dao/BebidaDaoMySQL`, `AppFX` |
| [IE 3.6.1 Flujo colaborativo Git](#ie-361-flujo-colaborativo-y-control-de-versiones) | 2 % | `git log`, `.gitignore` |

La defensa individual (Anexo 2, 60 %) está en [`GUIA-DEFENSA.md`](GUIA-DEFENSA.md). Los requisitos funcionales RF1–RF8 y las variantes R1–R4 / I1–I4 están en [`GUIA-VARIANTES.md`](GUIA-VARIANTES.md).

---

## Condiciones del caso (C1–C8) en este proyecto

| Cond. | Cómo se cumple en la Fonda |
|---|---|
| **C1** Elemento principal con tipos | `Bebida` (abstracta) con datos comunes código, nombre, volumen, stock, estado y proveedor. `BebidaAlcoholica` agrega grados y certificada; `BebidaSinAlcohol` agrega azúcar y con hielo. |
| **C2** Valor calculado por tipo | `calcularPrecio()`: alcohólica $3.500 por 500 ml (+20 % si no está certificada); sin alcohol $2.000 por 500 ml (+10 % si supera 80 g/L de azúcar, +$300 con hielo). |
| **C3** Comportamiento común | Interfaz `ConsumoResponsable` (venta restringida y límite de 3 unidades por cliente). |
| **C4** Entidad relacionada 1:N | `Proveedor`: cada bebida tiene uno; un proveedor abastece varias bebidas. En la BD, `bebida.proveedor_id` es FK. |
| **C5** Identificador único | `FSB-` y cuatro dígitos (`FSB-0001`). Se valida con expresión regular, no se repite (Set en memoria + PK en BD) y no tiene setter. |
| **C6** Estado | Enum `EstadoBebida`: En bodega → En barra → Agotada. Toda bebida nueva parte en En bodega. |
| **C7** Validaciones | Obligatorios, rangos numéricos, listas cerradas (ComboBox) y formato del código, en el formulario **y** en el modelo. |
| **C8** Datos ficticios | Proveedores y bebidas inventados; sin servicios externos. |

---

## IE 1.1.1 Aplicación del paradigma OOP

**Qué pide el 100 %:** tipificación estática en todos los atributos y métodos; solo clases como unidad de organización; nada procedural fuera de clases.

**En el proyecto**

- Toda la lógica vive en clases con una responsabilidad clara: el modelo (`model/`) no sabe de ventanas ni de SQL; el DAO no sabe de ventanas; el controlador no sabe de SQL.
- Todos los atributos y parámetros tienen tipo explícito. No se usa `var` en atributos ni `Object` donde corresponde un tipo concreto.
- Las reglas del negocio están en los objetos que tienen los datos: `Bebida.avanzarEstado()`, `Bebida.descontarStock()`, no en el controlador.

```java
public abstract class Bebida {
    private final String codigo;
    private String nombre;
    private int volumenML;
    private int stock;
    private EstadoBebida estado;
    private Proveedor proveedor;
```

**Cómo verificarlo:** abre cualquier clase y revisa que no haya métodos `static` con lógica del negocio (salvo utilidades como `ConexionBD` o `Bebida.esCodigoValido`).

**Errores que bajan el nivel:** toda la lógica dentro del controlador (estilo procedural con botones); un `Main` gigante con `if` encadenados; listas de `Object`; clases sin métodos propios que solo guardan datos mientras otra clase hace todo.

---

## IE 1.2.1 Estructuras de control y métodos

**Qué pide el 100 %:** condicionales y ciclos que resuelven el caso; métodos con parámetros tipados y retorno declarado; **al menos una sobrecarga funcional**.

**En el proyecto**

| Estructura | Dónde |
|---|---|
| `if / else if` | `Bebida.avanzarEstado()`, `BebidaAlcoholica.calcularPrecio()` |
| `switch` | `FondaRepository.vender()` (según estado), `BebidaDaoMySQL.mapear()` (según tipo) |
| `for-each` | `FondaRepository.buscarPorCodigo()`, `contarPorEstado()`, `valorizarInventario()` |
| `for` con índice | `BebidaDaoMemoria.actualizar()` |
| `while` | `BebidaDaoMySQL.listar()` (`while (rs.next())`) |

**Sobrecarga (tres casos):**

```java
// Bebida: mismo nombre, distinta lista de parámetros
public double calcularTotal(int unidades) { return calcularTotal(unidades, 0); }
public double calcularTotal(int unidades, double porcentajeDescuento) { ... }

// FormularioBebidaController: misma firma salvo el tipo de los límites
private Integer leerNumero(TextField campo, String etiqueta, int minimo, int maximo, List<String> errores)
private Double  leerNumero(TextField campo, String etiqueta, double minimo, double maximo, List<String> errores)
```

Además, los constructores de `Bebida` y sus subclases están sobrecargados (bebida nueva / bebida reconstruida desde la BD).

**Errores que bajan el nivel:** no tener sobrecarga (80 %); el mismo bloque de validación copiado en cada manejador en vez de un método (60 %).

---

## IE 1.3.1 Encapsulamiento y colaboración entre clases

**Qué pide el 100 %:** atributos privados tipados en **todas** las clases del modelo, constructores parametrizados, getters/setters completos y colaboración mediante **referencias entre clases**.

**En el proyecto**

- `Bebida`, `BebidaAlcoholica`, `BebidaSinAlcohol` y `Proveedor` tienen todos sus atributos `private`.
- Los setters **validan** antes de asignar: el objeto nunca queda en un estado inválido.
- El código no tiene setter (`private final`): se fija en el constructor y no cambia (C5).
- **Colaboración:** `Bebida` guarda un objeto `Proveedor`, no un `int proveedorId`:

```java
private Proveedor proveedor;      // referencia a otro objeto del modelo

public void setProveedor(Proveedor proveedor) {
    if (proveedor == null) {
        throw new ValidacionException("proveedor", "Debe seleccionar un proveedor.");
    }
    this.proveedor = proveedor;
}
```

Gracias a la referencia, la tabla puede mostrar `bebida.getProveedor().getNombre()` y el repositorio puede contar cuántas bebidas tiene un proveedor (`contarBebidasDe`).

**Errores que bajan el nivel:** guardar solo el id del proveedor en la bebida (no hay colaboración entre objetos); atributos `public` o `protected` sin necesidad; una clase secundaria (la entidad relacionada) sin constructor parametrizado (80 %).

---

## IE 1.5.1 Polimorfismo y manejo de excepciones

**Qué pide el 100 %:** un método redefinido con **comportamiento diferenciado observable**, y excepciones **específicas** capturadas donde se generan.

**Polimorfismo**

`calcularPrecio()`, `getTipo()` y `obtenerDetalle()` son abstractos en `Bebida` y cada subclase los redefine con su propia regla. Se demuestra **sobre una colección de distintos subtipos** (requisito del 60 % hacia arriba):

```java
// FondaRepository.valorizarInventario(): no pregunta el tipo, cada objeto responde a su manera
for (Bebida bebida : bebidas) {
    total += bebida.calcularPrecioFinal() * bebida.getStock();
}
```

Se observa en la aplicación: la columna **Precio** de la tabla, la **ficha** del panel derecho y el **inventario valorizado** del pie. (`calcularPrecioFinal()` llama al `calcularPrecio()` polimórfico y le resta el descuento R4 si corresponde.)

**Excepciones**

| Excepción | Tipo | Quién la lanza | Quién la captura |
|---|---|---|---|
| `ValidacionException` | propia, no verificada | setters del modelo, `FondaRepository` | cada manejador de `PrincipalController`, `FormularioBebidaController.onGuardar` |
| `PersistenciaException` | propia, verificada | `BebidaDaoMySQL`, `BebidaDaoMemoria` | manejadores de `PrincipalController`, `AppFX.start` |
| `NumberFormatException` | de Java | `Integer.parseInt` | `FormularioBebidaController.leerNumero` |
| `SQLIntegrityConstraintViolationException` | de JDBC | MySQL (código duplicado o FK inválida) | `BebidaDaoMySQL.insertar` |

```java
try {
    repositorio.agregar(nueva);
    ...
} catch (ValidacionException e) {
    mostrarError("No se pudo registrar", e.getMessage());
} catch (PersistenciaException e) {
    mostrarError("Error en la base de datos", e.getMessage());
}
```

**Errores que bajan el nivel:** `catch (Exception e)` en todas partes (80 % o menos); `e.printStackTrace()` sin informar al usuario; redefinir `calcularPrecio()` con la misma fórmula en ambas clases (30 %).

---

## IE 1.6.1 Uso de colecciones tipadas

**Qué pide el 100 %:** colecciones con tipo, operaciones de la API para agregar, recorrer y eliminar, y una **elección justificada** de la estructura.

**En el proyecto** (`FondaRepository`):

| Colección | Por qué esa estructura |
|---|---|
| `List<Bebida>` (`ArrayList`) | Mantiene el orden y se recorre completa para mostrar y calcular. |
| `Set<String>` (`HashSet`) | Los códigos no se repiten; `contains` es directo para detectar duplicados (C5). |
| `Map<Integer, Proveedor>` (`LinkedHashMap`) | Acceso por id y conserva el orden en que llegaron. |
| `Map<EstadoBebida, Integer>` (`EnumMap`) | Conteo por estado, recorrido en el orden del enum. |
| `Map<Proveedor, Integer>` (`HashMap`) | Bebidas por proveedor para el descuento por cantidad (R4). Funciona porque `Proveedor` redefine `equals` y `hashCode`. |
| `ObservableList`, `FilteredList`, `SortedList` | En el controlador, para la tabla (IE 2.5.1). |

Operaciones de la API: `add`, `set`, `indexOf`, `contains`, `removeIf`, `merge`, `put`, `values`, `setAll`.

```java
bebidas.removeIf(b -> b.getCodigo().equals(codigo));
conteo.merge(bebida.getEstado(), 1, Integer::sum);
```

**Errores que bajan el nivel:** `ArrayList` sin tipo (`new ArrayList()`, 30 %); borrar recorriendo con índice y `remove(i)` a mano cuando existe `removeIf` (60 %); usar `List` para verificar duplicados recorriéndola entera cuando un `Set` lo resuelve (80 %).

---

## IE 2.1.1 Configuración del proyecto y clase de inicio

**Qué pide el 100 %:** el gestor de dependencias declara las bibliotecas del framework gráfico y la clase de inicio carga y muestra la vista principal.

**En el proyecto**

- `pom.xml` declara `javafx-controls` y `javafx-fxml` con la misma versión (`${javafx.version}` = 21.0.6) y el plugin `javafx-maven-plugin` para `mvn javafx:run`.
- `AppFX extends Application`: en `start(Stage)` carga `principal.fxml` con `FXMLLoader`, entrega el repositorio al controlador y muestra el `Stage` que recibe (no crea otro).
- `Launcher` permite ejecutar con el botón Run del IDE sin `module-info.java`.

**Errores que bajan el nivel:** versiones distintas de `javafx-controls` y `javafx-fxml` (80 %); dependencias de JavaFX que no se usan, como `javafx-web` (80 %); copiar `.jar` de JavaFX a mano en vez de declararlos (30 %).

---

## IE 2.2.1 Diseño de vistas con vinculación de componentes

**Qué pide el 100 %:** vistas en FXML, `fx:id` en todos los componentes interactivos, `fx:controller` correcto y cada `@FXML` corresponde a un componente existente.

**En el proyecto**

- Dos vistas: `principal.fxml` → `PrincipalController`, `formulario-bebida.fxml` → `FormularioBebidaController`.
- Los `fx:id` usan prefijo por tipo de control: `txtBuscar`, `cmbFiltroEstado`, `tblBebidas`, `colPrecio`, `btnVender`, `spnUnidades`, `lblResumen`.
- Los eventos se declaran en el FXML: `onAction="#onVender"`.

```xml
<BorderPane ... fx:controller="cl.dsy1102.fonda.controller.PrincipalController">
    <TextField fx:id="txtBuscar" promptText="Buscar por nombre, código o proveedor…"/>
```

```java
@FXML private TextField txtBuscar;
```

**Cómo verificarlo:** abre cada FXML en Scene Builder; en *Controller* debe aparecer la clase y en cada componente su `fx:id`. Ejecuta: si un `@FXML` no tiene pareja en el FXML, queda `null` y aparece un `NullPointerException` al usarlo.

**Errores que bajan el nivel:** construir toda la interfaz por código Java sin FXML; un `fx:id` mal escrito (`txtbuscar` vs `txtBuscar`); dos vistas que apuntan al mismo controlador.

---

## IE 2.3.1 Lógica del controlador y manejadores de eventos

**Qué pide el 100 %:** método de inicialización que configura el estado inicial; un manejador por acción; el estado de los componentes se actualiza tras cada evento.

**En el proyecto** (`PrincipalController`):

- `initialize()` configura columnas, ComboBox, Spinner, oyentes de búsqueda y selección, y deja los botones deshabilitados hasta que haya selección.
- Manejadores: `onNuevo`, `onEditar`, `onEliminar`, `onAvanzarEstado`, `onVender`, `onLimpiarFiltro`.
- Después de cada operación, `refrescar(codigo)` recarga la tabla, vuelve a seleccionar la fila, actualiza la ficha, el conteo y el resumen; `mostrarSeleccion(...)` habilita o deshabilita botones según el estado (por ejemplo, **Vender** solo con una bebida *En barra*).

**Errores que bajan el nivel:** la tabla no se actualiza después de editar (60 %); botones que lanzan `NullPointerException` cuando no hay fila seleccionada (30 %); el mismo código de refresco repetido en cada manejador en vez de un método auxiliar (80 %).

---

## IE 2.5.1 Colección observable y filtrado dinámico

**Qué pide el 100 %:** tabla respaldada por una colección observable, columnas configuradas y filtrado **en tiempo real** sin botón.

```java
private final ObservableList<Bebida> bebidas = FXCollections.observableArrayList();
private final FilteredList<Bebida> bebidasFiltradas = new FilteredList<>(bebidas, b -> true);

// initialize()
SortedList<Bebida> bebidasOrdenadas = new SortedList<>(bebidasFiltradas);
bebidasOrdenadas.comparatorProperty().bind(tblBebidas.comparatorProperty());
tblBebidas.setItems(bebidasOrdenadas);

txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());
cmbFiltroEstado.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());
```

- El filtro busca por **nombre, código o proveedor** y se combina con el **estado** (más de un atributo).
- `SortedList` mantiene el orden por columna al filtrar.
- El contador «Mostrando 2 de 6 bebidas» confirma el filtro.

**Cómo verificarlo:** escribe «chicha» en el buscador: la tabla se reduce letra a letra. Ver `docs/capturas/02-filtro-dinamico.png`.

**Errores que bajan el nivel:** filtrar con un botón «Buscar» (80 %); filtrar un solo atributo cuando el caso pide más (80 %); llenar la tabla con `tblBebidas.getItems().add(...)` sin colección observable propia (30 %).

---

## IE 2.6.1 Navegación entre vistas y validación de formularios

**Qué pide el 100 %:** abrir y cerrar vistas secundarias **transfiriendo datos entre controladores**, y validar antes de procesar con mensajes descriptivos.

**Navegación con transferencia de datos** (`PrincipalController.abrirFormulario`):

```java
FormularioBebidaController formulario = loader.getController();
formulario.configurar(bebidaAEditar, repositorio.listarProveedores(),
        repositorio.codigosRegistrados());           // datos hacia el formulario
...
ventana.initModality(Modality.WINDOW_MODAL);
ventana.showAndWait();                               // espera a que se cierre
return formulario.getResultado();                    // dato de vuelta
```

**Guardado sin cerrar el formulario:** el controlador principal también le pasa **qué hacer al guardar** (`repositorio::agregar` o `repositorio::actualizar`) mediante la interfaz funcional `GuardadoBebida`. Si el repositorio rechaza la bebida (código repetido, límite R2, capacidad R3, error de BD), el formulario muestra el motivo en su ventana y conserva lo escrito.

**Validación** (`FormularioBebidaController.onGuardar`):

- Revisa **todos** los campos y junta los errores en una lista, en vez de detenerse en el primero.
- Cada mensaje dice qué corregir: «Volumen (ml): debe estar entre 100 y 3000».
- Marca en rojo cada campo con error (`campo-error` en `estilos.css`).
- Solo si no hay errores construye el objeto y cierra la ventana.
- En edición, el código y el tipo quedan bloqueados (C5).

Ver `docs/capturas/03-formulario-validacion.png`.

**Errores que bajan el nivel:** pasar datos entre vistas con atributos `static` públicos (80 %, «solución alternativa»); un único mensaje «Datos inválidos» (60 %); validar solo algunos campos (60 %); dejar que el `NumberFormatException` cierre la aplicación (30 %).

---

## IE 2.7.1 Patrón DAO/Repository con interfaz y Repository

**Qué pide el 100 %:** interfaz DAO con el contrato, un Repository que la usa, una implementación concreta **inyectada** al Repository y el controlador hablando **solo** con el Repository.

```
PrincipalController ──► FondaRepository ──► «interface» BebidaDao
                                                ▲            ▲
                                    BebidaDaoMySQL    BebidaDaoMemoria
```

```java
public class FondaRepository {
    private final BebidaDao bebidaDao;          // tipo de la interfaz
    private final ProveedorDao proveedorDao;

    public FondaRepository(BebidaDao bebidaDao, ProveedorDao proveedorDao) {   // inyección por constructor
```

**Cómo verificarlo:** en `PrincipalController` no hay ningún `import` del paquete `dao` salvo `PersistenciaException`. Busca `new BebidaDao` en el proyecto: solo aparece en `AppFX`.

**Errores que bajan el nivel:** el controlador crea el DAO y lo llama directamente (60 %); el Repository se limita a reenviar llamadas sin reglas (válido, pero se pierde la oportunidad de mostrar el patrón); un «DAO» sin interfaz (30 %).

---

## IE 2.8.1 Integración funcional de todos los componentes

**Qué pide el 100 %:** todos los flujos principales funcionan de punta a punta sin errores.

**Flujos verificados** (contra MySQL/MariaDB):

| Flujo | Resultado esperado |
|---|---|
| Registrar | Aparece en la tabla en *En bodega* y queda en la BD. |
| Registrar con código repetido | El formulario lo rechaza antes de guardar. |
| Editar | Cambian tabla, ficha y BD; código y tipo no cambian. |
| Eliminar | Pide confirmación; desaparece de la tabla y de la BD (con sus datos propios). |
| Avanzar estado | Bodega → Barra → Agotada; sin stock no puede ir a barra. |
| Vender | Solo *En barra*; respeta venta restringida y límite de 3; si llega a 0 pasa a *Agotada*. |
| Filtrar | En tiempo real, por texto, tipo y estado. |
| Registrar con proveedor nuevo | El proveedor se inserta primero y la bebida queda asociada a él (RF1). |
| Variantes R1–R4 | Cada rechazo se informa con su motivo; el descuento R4 aparece y desaparece al cambiar la cantidad de bebidas del proveedor. |
| Sin conexión | Aviso al iniciar y trabajo en memoria, sin cerrarse. |

**Errores que bajan el nivel:** un flujo que funciona en memoria pero no se guarda en la BD (60 %); excepciones sin capturar en la consola al usar la aplicación (30 %).

---

## IE 3.1.1 Incorporación de biblioteca de conectividad

**Qué pide el 100 %:** la dependencia del controlador JDBC del SGBD declarada en el gestor de dependencias y el proyecto compila.

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>${mysql.version}</version>
</dependency>
```

Si tu pareja usa Oracle, el equivalente es `com.oracle.database.jdbc:ojdbc11`.

**Errores que bajan el nivel:** agregar el `.jar` del conector a mano en el IDE (30 %); usar el artefacto antiguo `mysql:mysql-connector-java` (genera advertencia de reubicación, 80 %).

---

## IE 3.2.1 Diseño del modelo relacional

**Qué pide el 100 %:** todas las entidades del modelo OOP tienen tabla con PK; relaciones con FK; tipos apropiados; 3FN; y un **modelo entidad-relación coherente con el script**.

**En el proyecto** (`sql/01_mysql.sql` y [`modelo-datos.md`](modelo-datos.md)):

- `proveedor` (PK `id`) **1 ── N** `bebida` (FK `proveedor_id`) → relación C4.
- La herencia se guarda como **tabla por subclase**: `bebida_alcoholica` y `bebida_sin_alcohol` tienen como PK el mismo `codigo`, que además es FK a `bebida` con `ON DELETE CASCADE`.
- Restricciones `CHECK` repiten en la BD las reglas del modelo: formato del código, rangos y lista cerrada de estados.
- **3FN:** los datos del proveedor no se repiten en cada bebida (solo su id); los datos propios de cada tipo no quedan como columnas vacías en `bebida`.

**Errores que bajan el nivel:** una sola tabla con columnas `grados` y `azucar` casi siempre nulas (redundancia, 80 %); guardar el nombre del proveedor en `bebida` (dependencia transitiva, 60 %); diagrama ER que no coincide con el script (60 %).

---

## IE 3.2.2 Clase de gestión de la conexión

**Qué pide el 100 %:** una clase con los parámetros centralizados, métodos para obtener y cerrar la conexión, y liberación de recursos en todos los flujos.

```java
public final class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/fonda_san_belarmino?...";
    private static final String USUARIO = "fonda_app";
    private static final String CLAVE = "Fonda.2026";

    public static Connection obtenerConexion() throws SQLException { ... }
    public static void cerrar(Connection conexion) { ... }
}
```

Los DAO liberan recursos de dos formas, según el caso:

- **try-with-resources** en lecturas y en eliminar: `Connection`, `PreparedStatement` y `ResultSet` se cierran solos.
- **finally + `ConexionBD.cerrar`** en insertar y actualizar, porque la conexión debe seguir abierta para hacer `commit` o `rollback`.

**Errores que bajan el nivel:** la URL y la clave escritas en cada DAO (60 %); `ResultSet` que nunca se cierra (80 %).

---

## IE 3.3.1 Operaciones CRUD con sentencias parametrizadas

**Qué pide el 100 %:** todas las operaciones con `PreparedStatement`, parámetros con el tipo correcto, mapeo completo a objetos y verificación de filas afectadas.

```java
try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR_BEBIDA)) {
    ps.setString(1, bebida.getCodigo());
    ps.setString(2, bebida.getNombre());
    ps.setInt(3, bebida.getVolumenML());
    ...
    verificarUnaFila(ps.executeUpdate(), "insertar la bebida " + bebida.getCodigo());
}
```

| Operación | Método | Detalle |
|---|---|---|
| Consulta | `listar()` | `JOIN` + `LEFT JOIN`, `mapear(rs)` elige la subclase. |
| Inserción | `insertar()` | Dos tablas en una **transacción** (`commit` / `rollback`). |
| Actualización | `actualizar()` | Ídem, y verifica 1 fila por tabla. |
| Eliminación | `eliminar()` | `ON DELETE CASCADE` borra los datos propios. |

**Errores que bajan el nivel:** concatenar valores en el SQL (`"... WHERE codigo = '" + codigo + "'"`), que permite inyección SQL; ignorar el `int` que devuelve `executeUpdate()` (80 %); no mapear algún atributo al leer (80 %).

---

## IE 3.4.1 DAO concreto con conectividad a base de datos

**Qué pide el 100 %:** el DAO con BD implementa **todos** los métodos de la interfaz; el Repository usa la interfaz; ni controlador ni modelo tienen SQL ni referencias a la conexión.

- `BebidaDaoMySQL implements BebidaDao` y `ProveedorDaoMySQL implements ProveedorDao`.
- `FondaRepository` declara sus atributos como `BebidaDao` y `ProveedorDao`.
- La única clase que nombra `BebidaDaoMySQL` es `AppFX`, que arma la aplicación:

```java
if (ConexionBD.probarConexion()) {
    repositorio = new FondaRepository(new BebidaDaoMySQL(), new ProveedorDaoMySQL());
} else {
    repositorio = new FondaRepository(new BebidaDaoMemoria(), new ProveedorDaoMemoria());
}
```

Esa línea es la prueba de la independencia: cambiar de MySQL a memoria no obliga a tocar el Repository ni los controladores.

**Cómo verificarlo:** busca `java.sql` en el proyecto; solo debe aparecer en el paquete `dao`.

---

## IE 3.6.1 Flujo colaborativo y control de versiones

**Qué pide el 100 %:** al menos 10 commits distribuidos, mensajes descriptivos, commits de ambos integrantes desde sus cuentas, docente como colaborador, `.gitignore` y ZIP con el historial.

**En el proyecto**

- Revisa el historial con `git log --format="%h %ad %an %s" --date=short`. Los commits avanzan por capas (modelo → DAO → vista → BD) y están repartidos entre dos integrantes **de ejemplo** a lo largo de varios días.
- Mensajes en infinitivo que dicen qué cambió: «Validar el formulario de bebida antes de guardar», no «cambios» ni «avance».
- `.gitignore` excluye `target/` y los archivos del IDE.
- El ZIP de entrega se genera **con** la carpeta `.git` (la descarga *Code → Download ZIP* de GitHub **no** incluye el historial).

**Errores que bajan el nivel:** un único commit al final (30 %); todos los commits desde la cuenta de un integrante (30 %); mensajes como «asd» o «final final» (80 %); subir `target/` (80 %).
