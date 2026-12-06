# Requisitos funcionales y variantes de la EFT

Esta guía muestra cómo se resuelven en la Fonda los **requisitos funcionales RF1–RF8** (iguales para todas las parejas) y las **variantes** del documento del caso de negocio: cuatro reglas de negocio (R1–R4) y cuatro requisitos de interfaz (I1–I4). A cada pareja se le sortea **una regla y un requisito de interfaz**.

## Cómo activar o desactivar variantes

En este proyecto las ocho variantes están programadas y se activan en
`src/main/resources/cl/dsy1102/fonda/variantes.properties`:

```properties
R1.activa=true
R2.activa=true
R2.maximoPorProveedor=3
R3.activa=true
R3.capacidad.alcoholica=4
R3.capacidad.sinAlcohol=4
R4.activa=true
I1.activa=true
I2.activa=true
I3.activa=true
I4.activa=true
```

Cambia un `true` por `false`, vuelve a ejecutar y compara. La barra superior de la aplicación muestra qué variantes están activas.

> **En tu proyecto no necesitas este archivo.** Programa directamente tu regla y tu requisito de interfaz. El archivo existe aquí solo para mostrar las ocho en un mismo proyecto. Es configuración, no almacenamiento de datos: las bebidas y proveedores se guardan solo en MySQL (RF8).

Los límites de R2 y R3 son los que la pareja declara en su ficha de propuesta. Para la Fonda: **máximo 3 bebidas por proveedor** (R2) y **capacidad de 4 alcohólicas y 4 sin alcohol no agotadas** (R3).

---

## Requisitos funcionales

| RF | Qué pide | Dónde está en la Fonda |
|---|---|---|
| **RF1** | Registrar desde un formulario en una vista secundaria, con una entidad relacionada ya registrada **o registrándola en ese momento**. | `formulario-bebida.fxml`: lista de proveedores o casilla **Registrar proveedor nuevo**. `FondaRepository.agregar` inserta primero el proveedor nuevo (`ProveedorDao.insertar`, lee el id generado) y después la bebida. |
| **RF2** | Tabla con identificador, tipo, entidad relacionada, estado y valor calculado. | Columnas Código, Tipo, Proveedor, Estado y Precio (`calcularPrecioFinal()`). |
| **RF3** | Búsqueda en tiempo real por identificador o por un dato de la entidad relacionada. | `txtBuscar` filtra por código, nombre o proveedor con cada tecla (`aplicarFiltro`). |
| **RF4** | Editar: formulario con datos cargados, identificador no editable y tabla actualizada al guardar. | `FormularioBebidaController.configurar(...)` carga los datos y deshabilita código y tipo. |
| **RF5** | Eliminar con confirmación. | `onEliminar`: `Alert` de confirmación antes de llamar al repositorio. |
| **RF6** | Al elegir el tipo, solo quedan habilitados sus datos propios. | `mostrarPanelDelTipo(...)`: muestra el panel del tipo elegido y oculta el otro. |
| **RF7** | Hoja de estilos propia en todas las vistas. | `estilos.css` en la vista principal y en el formulario (la escena del formulario copia las hojas de la principal). |
| **RF8** | Todo en MySQL u Oracle, sin archivos de datos; los datos persisten al reabrir. | `BebidaDaoMySQL`, `ProveedorDaoMySQL`. Sin conexión, la app avisa y usa memoria solo como respaldo para no cerrarse. |

### RF1 en detalle: registrar el proveedor en el mismo momento

![Proveedor nuevo](capturas/06-formulario-proveedor-nuevo.png)

```java
// FondaRepository.agregar(...)
Proveedor proveedor = bebida.getProveedor();
if (proveedor.esNuevo()) {                    // id 0: todavía no está en la BD
    validarNombreProveedorLibre(proveedor);
    proveedorDao.insertar(proveedor);         // INSERT + getGeneratedKeys() → id
    proveedores.put(proveedor.getId(), proveedor);
}
bebidaDao.insertar(bebida);                   // la FK ya tiene un id válido
```

El orden importa: la bebida tiene una FK a `proveedor`, así que el proveedor debe existir antes.

---

## Reglas de negocio

### R1 · Avance de estado

> El estado solo puede cambiar al siguiente en el orden definido. Un elemento en el último estado no puede editarse ni eliminarse.

- **Solo al siguiente:** `EstadoBebida.siguiente()` devuelve `values()[ordinal() + 1]`. No hay forma de saltar ni retroceder: el formulario no permite elegir el estado, solo existe el botón **Pasar a «…»**.
- **Último estado bloqueado:** `FondaRepository.estaBloqueada(bebida)` y `validarNoBloqueada(...)` en `actualizar` y `eliminar`.
- **En la interfaz:** con una bebida *Agotada* seleccionada, **Editar** y **Eliminar** quedan deshabilitados y la ficha explica por qué.

![R1](capturas/04-seleccion-r1.png)

```java
private void validarNoBloqueada(Bebida bebida, String accion) {
    if (estaBloqueada(bebida)) {
        throw new ValidacionException("estado", "No se puede " + accion + " " + bebida.getNombre()
                + ": está en el último estado (" + bebida.getEstado() + ").");
    }
}
```

**Por qué en dos lugares:** deshabilitar el botón es comodidad para el usuario; la regla de verdad vive en el repositorio. Si mañana otra vista llama a `eliminar`, la regla se sigue cumpliendo.

### R2 · Límite por entidad relacionada

> Una misma entidad relacionada puede tener como máximo la cantidad indicada en la ficha. Un registro que supere el límite se rechaza indicando el motivo.

- `FondaRepository.validarLimitePorProveedor(...)` cuenta las bebidas del proveedor con `contarBebidasDe` y rechaza si ya llegó al máximo.
- También se aplica al **editar** si se cambia el proveedor (si no cambia, la cantidad no cambia y se omite).
- El rechazo aparece **dentro del formulario**, sin cerrarlo ni perder lo escrito:

![R2](capturas/05-formulario-r2.png)

Para lograrlo, el controlador principal le pasa al formulario la acción de guardar (`repositorio::agregar`) mediante la interfaz funcional `GuardadoBebida`. El formulario la ejecuta y, si recibe una `ValidacionException`, la muestra en su propia ventana.

### R3 · Capacidad por tipo

> Cada tipo admite como máximo la cantidad indicada en la ficha, sin contar los que están en el último estado.

```java
int activas = 0;
for (Bebida bebida : bebidas) {
    boolean mismoTipo = bebida.getClass() == nueva.getClass();
    if (mismoTipo && bebida.getEstado().tieneSiguiente()) {   // no está Agotada
        activas++;
    }
}
if (activas >= capacidad) { throw new ValidacionException(...); }
```

**Cómo probarlo:** con los datos iniciales hay 3 alcohólicas no agotadas. Registra una (queda en 4) e intenta una quinta: se rechaza. Si una de ellas pasa a *Agotada*, se libera un cupo.

### R4 · Descuento por cantidad

> Si una entidad relacionada tiene tres o más elementos asociados, el valor calculado de cada uno se reduce en 10 %. El descuento se actualiza cada vez que esa cantidad cambia.

- El precio de cada tipo sigue siendo polimórfico (`calcularPrecio()`). El descuento se aplica encima, en `Bebida.calcularPrecioFinal()`.
- `FondaRepository.recalcularDescuentos()` cuenta las bebidas por proveedor en un `Map<Proveedor, Integer>` y marca el 10 % en cada bebida. Se llama al **cargar, agregar, actualizar y eliminar**, así que el descuento aparece y desaparece solo.
- El descuento **no se guarda** en la BD: depende de otras filas y se puede recalcular (guardarlo sería una dependencia transitiva, contra la 3FN).
- La ficha muestra el desglose: precio según tipo, descuento y precio final (ver la captura principal en el README: Viña Los Aromos tiene 3 bebidas y el Pisco Sour baja de $3.500 a $3.150).

---

## Requisitos de interfaz

### I1 · Tema acorde al contexto

> Diseño simple con colores y tonalidades acordes al contexto.

- `estilos.css` tiene la estructura y colores neutros (RF7, siempre activa).
- `tema-fonda.css` reemplaza solo los colores: azul, blanco y rojo de la bandera sobre fondos crema. `AppFX` la agrega encima si I1 está activa.
- Prueba con `I1.activa=false`: la aplicación funciona igual, en gris.

### I2 · Estado visible en la tabla

> Cada fila se distingue visualmente según el estado, con un estilo distinto para cada estado.

`PrincipalController.configurarFilasPorEstado()` usa un `rowFactory`: cada `TableRow` recibe la clase `fila-en-bodega`, `fila-en-barra` o `fila-agotada`, definidas en `estilos.css` (amarillo pálido, verde pálido y gris en cursiva).

```java
tblBebidas.setRowFactory(tabla -> new TableRow<>() {
    @Override
    protected void updateItem(Bebida bebida, boolean vacia) {
        super.updateItem(bebida, vacia);
        getStyleClass().removeAll("fila-en-bodega", "fila-en-barra", "fila-agotada");
        if (vacia || bebida == null) return;
        switch (bebida.getEstado()) { ... }
    }
});
```

**Error típico:** no quitar las clases anteriores (`removeAll`). JavaFX **reutiliza** las filas al desplazarse o filtrar, y una fila vacía queda pintada con el color de la bebida que tuvo antes.

### I3 · Filtro por tipo

> Selector con Todos y cada uno de los tipos, combinado con la búsqueda: la tabla muestra solo lo que cumple ambos criterios.

`cmbFiltroTipo` (Todos / Alcohólica / Sin alcohol) tiene su propio oyente y el predicado del `FilteredList` exige los tres criterios a la vez: texto, tipo y estado.

```java
bebidasFiltradas.setPredicate(bebida -> coincideTexto(bebida, texto)
        && coincideEstado(bebida, estado)
        && coincideTipo(bebida, tipo));
```

![I3](capturas/02-filtro-dinamico.png)

### I4 · Indicadores permanentes

> La vista principal muestra en todo momento la cantidad de elementos registrados y la suma de su valor calculado, actualizadas después de cada operación.

- `lblIndicadores`, en la barra superior: «Bebidas registradas: 7 · Suma de precios: $25.350».
- Se actualiza en `actualizarResumen()`, que llama `refrescar(...)` después de **cada** operación (registrar, editar, eliminar, avanzar estado, vender).
- La suma usa `repositorio.sumarPrecios()`, con el precio final: si R4 está activa, la suma refleja los descuentos.
- Cuenta **todas** las bebidas registradas, no solo las visibles con el filtro.

---

## Si tu pareja tiene otra combinación

| Variante | Qué piezas de la Fonda mirar |
|---|---|
| R1 | `EstadoBebida.siguiente()`, `FondaRepository.estaBloqueada`, `PrincipalController.mostrarSeleccion` |
| R2 | `FondaRepository.validarLimitePorProveedor`, `GuardadoBebida`, `FormularioBebidaController.onGuardar` |
| R3 | `FondaRepository.validarCapacidadPorTipo` |
| R4 | `Bebida.calcularPrecioFinal`, `FondaRepository.recalcularDescuentos` |
| I1 | `tema-fonda.css`, `AppFX.start` |
| I2 | `PrincipalController.configurarFilasPorEstado`, clases `fila-*` en `estilos.css` |
| I3 | `cmbFiltroTipo`, `PrincipalController.aplicarFiltro` |
| I4 | `lblIndicadores`, `PrincipalController.actualizarResumen`, `FondaRepository.sumarPrecios` |

En la defensa pueden preguntar por la variante: prepárate para explicar **dónde vive la regla** (repositorio o modelo, no el controlador) y **cuándo se recalcula**.
