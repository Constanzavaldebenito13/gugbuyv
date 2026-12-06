# Modelo de clases y modelo de datos

## Diagrama de clases

```mermaid
classDiagram
    direction LR

    class Bebida {
        <<abstract>>
        +String FORMATO_CODIGO$
        -String codigo
        -String nombre
        -int volumenML
        -int stock
        -EstadoBebida estado
        -Proveedor proveedor
        +Bebida(String, String, int, int, Proveedor)
        +Bebida(String, String, int, int, EstadoBebida, Proveedor)
        +esCodigoValido(String codigo)$ boolean
        +avanzarEstado() void
        +descontarStock(int unidades) void
        +calcularTotal(int unidades) double
        +calcularTotal(int unidades, double porcentajeDescuento) double
        -double porcentajeDescuento
        +calcularPrecio()* double
        +calcularPrecioFinal() double
        +getTipo()* String
        +obtenerDetalle()* String
    }

    class BebidaAlcoholica {
        -double gradosAlcohol
        -boolean certificada
        -boolean ventaRestringida
        +calcularPrecio() double
        +getTipo() String
        +obtenerDetalle() String
        +tieneVentaRestringida() boolean
        +setVentaRestringida(boolean) void
    }

    class BebidaSinAlcohol {
        -int azucarPorLitro
        -boolean conHielo
        +calcularPrecio() double
        +getTipo() String
        +obtenerDetalle() String
    }

    class ConsumoResponsable {
        <<interface>>
        +int LIMITE_UNIDADES_POR_CLIENTE$
        +tieneVentaRestringida() boolean
        +setVentaRestringida(boolean) void
        +superaLimite(int unidades) boolean
    }

    class EstadoBebida {
        <<enumeration>>
        EN_BODEGA
        EN_BARRA
        AGOTADA
        +siguiente() EstadoBebida
        +tieneSiguiente() boolean
    }

    class Proveedor {
        -int id
        -String nombre
        -String comuna
    }

    class BebidaDao {
        <<interface>>
        +listar() List~Bebida~
        +insertar(Bebida) void
        +actualizar(Bebida) void
        +eliminar(String codigo) void
    }

    class FondaRepository {
        -BebidaDao bebidaDao
        -ProveedorDao proveedorDao
        -List~Bebida~ bebidas
        -Set~String~ codigosRegistrados
        -Map~Integer, Proveedor~ proveedores
        +agregar(Bebida) void
        +actualizar(Bebida) void
        +eliminar(String codigo) void
        +avanzarEstado(String codigo) void
        +vender(String codigo, int unidades) double
        +contarPorEstado() Map~EstadoBebida, Integer~
        +valorizarInventario() double
        +sumarPrecios() double
        +estaBloqueada(Bebida) boolean
        -validarLimitePorProveedor() void
        -validarCapacidadPorTipo() void
        -recalcularDescuentos() void
    }

    class Variantes {
        +cargar()$ Variantes
        +r1AvanceEstado() boolean
        +r2MaximoPorProveedor() int
        +i2EstadoEnTabla() boolean
    }

    Bebida <|-- BebidaAlcoholica
    Bebida <|-- BebidaSinAlcohol
    ConsumoResponsable <|.. BebidaAlcoholica
    Bebida --> "1" Proveedor : proveedor
    Bebida --> "1" EstadoBebida : estado
    BebidaDao <|.. BebidaDaoMySQL
    BebidaDao <|.. BebidaDaoMemoria
    FondaRepository --> BebidaDao
    FondaRepository --> Variantes
    FondaRepository o-- "*" Bebida
    PrincipalController --> FondaRepository
    PrincipalController ..> FormularioBebidaController : abre y transfiere datos
```

## Modelo entidad-relación

Coincide con `sql/01_mysql.sql`.

```mermaid
erDiagram
    PROVEEDOR ||--o{ BEBIDA : "abastece"
    BEBIDA ||--o| BEBIDA_ALCOHOLICA : "es una"
    BEBIDA ||--o| BEBIDA_SIN_ALCOHOL : "es una"

    PROVEEDOR {
        INT id PK
        VARCHAR nombre UK "60"
        VARCHAR comuna "40"
    }
    BEBIDA {
        CHAR codigo PK "FSB-0000"
        VARCHAR nombre "40"
        INT volumen_ml "100 a 3000"
        INT stock "0 a 999"
        VARCHAR estado "EN_BODEGA, EN_BARRA, AGOTADA"
        VARCHAR tipo "ALCOHOLICA, SIN_ALCOHOL"
        INT proveedor_id FK
    }
    BEBIDA_ALCOHOLICA {
        CHAR codigo PK, FK
        DECIMAL grados_alcohol "0,5 a 45"
        BOOLEAN certificada
        BOOLEAN venta_restringida
    }
    BEBIDA_SIN_ALCOHOL {
        CHAR codigo PK, FK
        INT azucar_por_litro "0 a 200"
        BOOLEAN con_hielo
    }
```

## Del modelo OOP a las tablas

| Modelo OOP | Base de datos | Decisión |
|---|---|---|
| `Bebida` (abstracta) | `bebida` | Datos comunes. `tipo` indica qué subclase construir al leer. |
| `BebidaAlcoholica` | `bebida_alcoholica` | Tabla por subclase: sin columnas vacías. PK = FK a `bebida`. |
| `BebidaSinAlcohol` | `bebida_sin_alcohol` | Ídem. |
| `Proveedor` | `proveedor` | Relación 1:N mediante `bebida.proveedor_id`. |
| Referencia `bebida.proveedor` | FK `proveedor_id` | En Java se guarda el objeto; en la BD, su id. |
| `EstadoBebida` (enum) | `VARCHAR` + `CHECK` | Se guarda `name()` y se lee con `EstadoBebida.desdeNombre(...)`. |
| `ConsumoResponsable.ventaRestringida` | columna en `bebida_alcoholica` | El dato de la interfaz se persiste en la tabla de la clase que la implementa. |
| `Bebida.porcentajeDescuento` (R4) | no se guarda | Depende de cuántas bebidas tiene el proveedor: se recalcula al cargar y tras cada operación. |

### Por qué está en 3FN

- **1FN:** cada columna guarda un solo valor; no hay listas dentro de una celda.
- **2FN:** todas las PK son simples (`id` o `codigo`), así que no puede haber dependencias parciales.
- **3FN:** ninguna columna no clave depende de otra no clave. El nombre y la comuna del proveedor dependen de `proveedor.id`, por eso viven en `proveedor` y no se repiten en `bebida`. El precio **no** se guarda: se calcula con `calcularPrecio()`, porque depende de otras columnas.
