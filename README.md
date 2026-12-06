# Fonda San Belarmino · Proyecto de referencia EFT

**DSY1102 · Programación Orientada a Objetos · Evaluación Final Transversal**

> Material de apoyo. Muestra un caso práctico de **cada indicador de la rúbrica de la EFT** sobre un caso ya trabajado en clases. Tu pareja debe desarrollar **su propio caso de negocio** (condición C8): usa este proyecto para entender qué se espera, no para copiarlo.

![Vista principal](docs/capturas/01-principal.png)

## Qué hace la aplicación

La Fonda San Belarmino administra las bebidas que vende en Fiestas Patrias:

- Registrar, editar y eliminar bebidas alcohólicas y sin alcohol, cada una con su proveedor.
- Buscar en tiempo real por nombre, código o proveedor, y filtrar por estado.
- Mover cada bebida por sus estados: **En bodega → En barra → Agotada**.
- Vender respetando el control de consumo responsable (venta restringida y máximo 3 unidades por cliente).
- Registrar un proveedor nuevo desde el mismo formulario de la bebida (RF1).
- Guardar todo en MySQL. Si no hay conexión, avisa y trabaja con datos de ejemplo en memoria.
- Aplicar las **ocho variantes** de la EFT (R1–R4 e I1–I4), que se activan o desactivan en `variantes.properties`.

## Cómo está organizado

```
src/main/java/cl/dsy1102/fonda/
├── AppFX.java                 clase de inicio: arma repositorio + DAO y abre la vista
├── Launcher.java              para ejecutar con el botón Run del IDE
├── config/Variantes.java      lee qué variantes (R1–R4, I1–I4) están activas
├── model/                     Modelo: Bebida, BebidaAlcoholica, BebidaSinAlcohol,
│                              ConsumoResponsable, Proveedor, EstadoBebida, ValidacionException
├── repository/                FondaRepository: única puerta de entrada para los controladores
├── dao/                       BebidaDao (interfaz), BebidaDaoMySQL, BebidaDaoMemoria,
│                              ProveedorDao…, ConexionBD, PersistenciaException
└── controller/                PrincipalController, FormularioBebidaController, GuardadoBebida
src/main/resources/cl/dsy1102/fonda/
├── variantes.properties       activar o desactivar cada variante
└── view/
    ├── principal.fxml         vista principal
    ├── formulario-bebida.fxml vista secundaria (modal)
    ├── estilos.css            hoja de estilos propia (RF7) + estilos por estado (I2)
    └── tema-fonda.css         colores del contexto (I1)
sql/01_mysql.sql               creación de la BD, usuario y datos de prueba
docs/
├── GUIA-RUBRICA.md            ★ cada indicador grupal: qué pide y dónde está en el código
├── GUIA-VARIANTES.md          ★ RF1–RF8 y las variantes R1–R4 / I1–I4
├── GUIA-DEFENSA.md            ★ cada indicador individual: qué explicar y preguntas típicas
├── modelo-datos.md            diagrama de clases, modelo ER y normalización
└── capturas/                  pantallas de la aplicación
```

Cada parte del código que evidencia un indicador tiene la marca `[IE x.y.z]` o `[Cn]`. Búscalas con *Find in Files* en tu IDE.

## Requisitos

| Herramienta | Versión |
|---|---|
| JDK | 21 (LTS) |
| Maven | 3.8 o superior (IntelliJ IDEA y NetBeans traen uno) |
| MySQL | 8.x (también funciona con MariaDB 10.6+) |
| Scene Builder | 21 (opcional, para abrir los FXML) |

## Puesta en marcha

1. **Base de datos.** Ejecuta el script como administrador:
   ```bash
   mysql -u root -p < sql/01_mysql.sql
   ```
   Crea la base `fonda_san_belarmino`, el usuario `fonda_app` y seis bebidas de prueba. Desde MySQL Workbench: *File → Open SQL Script* y ejecutar todo.
2. **Conexión.** Si usas otro usuario o clave, cámbialos en `dao/ConexionBD.java` (es el único lugar donde están).
3. **Ejecutar:**
   ```bash
   mvn javafx:run
   ```
   O desde el IDE, con el botón Run sobre `Launcher`.

Si MySQL no está disponible, la aplicación lo avisa y abre igual con los datos de ejemplo en memoria.

## Mapa rápido: indicador → dónde mirar

| Indicador (Anexo 1) | Archivo principal |
|---|---|
| IE 1.1.1 Paradigma OOP | `model/` |
| IE 1.2.1 Control y métodos (sobrecarga) | `Bebida.calcularTotal(...)`, `FormularioBebidaController.leerNumero(...)` |
| IE 1.3.1 Encapsulamiento y colaboración | `Bebida` ↔ `Proveedor` |
| IE 1.5.1 Polimorfismo y excepciones | `calcularPrecio()`, `ValidacionException`, `PersistenciaException` |
| IE 1.6.1 Colecciones tipadas | `FondaRepository` |
| IE 2.1.1 Configuración y clase de inicio | `pom.xml`, `AppFX` |
| IE 2.2.1 Vistas y vinculación | `principal.fxml`, `formulario-bebida.fxml` |
| IE 2.3.1 Controlador y eventos | `PrincipalController` |
| IE 2.5.1 Colección observable y filtrado | `PrincipalController.initialize()` / `aplicarFiltro()` |
| IE 2.6.1 Navegación y validación | `abrirFormulario(...)`, `FormularioBebidaController.onGuardar()` |
| IE 2.7.1 DAO/Repository | `BebidaDao`, `FondaRepository` |
| IE 2.8.1 Integración | La aplicación completa |
| IE 3.1.1 Biblioteca de conectividad | `pom.xml` (`mysql-connector-j`) |
| IE 3.2.1 Modelo relacional | `sql/01_mysql.sql`, `docs/modelo-datos.md` |
| IE 3.2.2 Clase de conexión | `ConexionBD` |
| IE 3.3.1 CRUD parametrizado | `BebidaDaoMySQL` |
| IE 3.4.1 DAO concreto con BD | `BebidaDaoMySQL`, `AppFX` |
| IE 3.6.1 Control de versiones | `git log`, `.gitignore` |

El detalle, con fragmentos de código y los errores que bajan cada nivel, está en [`docs/GUIA-RUBRICA.md`](docs/GUIA-RUBRICA.md).

## Variantes (R1–R4 e I1–I4)

A cada pareja se le sortea una regla de negocio y un requisito de interfaz. Este proyecto los tiene todos programados; se activan en `src/main/resources/cl/dsy1102/fonda/variantes.properties`.

| Variante | En la Fonda |
|---|---|
| R1 Avance de estado | Una bebida *Agotada* no se edita ni se elimina. |
| R2 Límite por entidad | Máximo 3 bebidas por proveedor. |
| R3 Capacidad por tipo | Máximo 4 alcohólicas y 4 sin alcohol no agotadas. |
| R4 Descuento por cantidad | −10 % a cada bebida de un proveedor con 3 o más. |
| I1 Tema | Colores de fonda dieciochera (`tema-fonda.css`). |
| I2 Estado en la tabla | Fila amarilla (bodega), verde (barra) o gris (agotada). |
| I3 Filtro por tipo | Selector Todos / Alcohólica / Sin alcohol, combinado con la búsqueda. |
| I4 Indicadores | Cantidad de bebidas y suma de precios, siempre visibles arriba. |

Detalle y código de cada una en [`docs/GUIA-VARIANTES.md`](docs/GUIA-VARIANTES.md). La captura de arriba se tomó con las ocho activas y una tercera bebida de Viña Los Aromos registrada, por eso sus precios aparecen con el 10 % de descuento (R4).

## Entrega del ZIP con historial

La EFT pide el ZIP **con el historial completo**. *Code → Download ZIP* de GitHub no incluye la carpeta `.git`. Comprime la carpeta del proyecto desde tu equipo, sin `target/`:

```bash
git archive --format=zip -o entrega.zip HEAD    # NO sirve: tampoco incluye .git
zip -r entrega.zip fonda-eft -x "fonda-eft/target/*"   # sí incluye .git
```

En Windows: clic derecho sobre la carpeta → *Comprimir*, después de borrar `target/`. Verifica que la carpeta oculta `.git` quedó dentro.

## Contacto

Dudas: rob.morenop@profesor.duoc.cl
