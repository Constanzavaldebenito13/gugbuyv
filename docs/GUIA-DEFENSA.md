# Guía para la defensa individual (Anexo 2, 60 %)

En la defensa cada integrante expone un aspecto **sorteado ese día** y responde preguntas sobre **su** proyecto. Por eso los dos deben entender todo el proyecto, no solo la parte que programaron.

Esta guía muestra, con la Fonda San Belarmino, qué significa dominar cada indicador. Prepara las mismas respuestas para tu caso.

| Indicador | Pond. | Qué evalúa |
|---|---|---|
| IE 0.1.1 Calidad de la exposición oral | 5 % | Exponer sin leer, con lenguaje técnico, estructura y tiempo. |
| IE 1.4.1 Dominio del diseño OOP | 15 % | Jerarquía, clase abstracta, interfaz, polimorfismo. |
| IE 2.4.1 Dominio de la arquitectura MVC | 15 % | Responsabilidad de cada capa y comunicación entre ellas. |
| IE 3.5.1 Dominio de la integración GUI-BD | 12 % | El flujo completo desde el clic hasta la base de datos y de vuelta. |
| IE 3.6.2 Participación mediante evidencia Git | 13 % | Commits propios distribuidos y capacidad de explicarlos. |

---

## IE 0.1.1 Calidad de la exposición oral

Una estructura simple para cualquier aspecto sorteado, en unos 5 minutos:

1. **Introducción (30 s):** qué parte del proyecto vas a mostrar y para qué sirve en el negocio.
2. **Desarrollo (3–4 min):** muéstralo funcionando en la aplicación y luego en el código, en ese orden.
3. **Cierre (30 s):** una decisión de diseño que tomaron y por qué.

Usa los nombres técnicos: «clase abstracta», «redefinición», «colección observable», «sentencia parametrizada», «inyección por constructor». Evita «la cosa que guarda» o «el archivo ese».

---

## IE 1.4.1 Dominio del diseño OOP

**Lo que deberías poder explicar sin mirar el código (ejemplo con la Fonda):**

> `Bebida` es abstracta porque no existe una «bebida» genérica en la fonda: siempre es alcohólica o sin alcohol. Concentra lo común (código, nombre, volumen, stock, estado y proveedor) y declara `calcularPrecio()` como abstracto porque cada tipo lo calcula distinto. `BebidaAlcoholica` cobra $3.500 por cada 500 ml con recargo si no está certificada; `BebidaSinAlcohol` cobra $2.000 por cada 500 ml con recargo por azúcar y cargo por hielo.
>
> `ConsumoResponsable` es una interfaz y no una clase porque es un comportamiento que podría tener otro producto que no sea bebida alcohólica, por ejemplo una bebida energética. El repositorio pregunta `instanceof ConsumoResponsable` y no `instanceof BebidaAlcoholica`.
>
> El polimorfismo se ve en `valorizarInventario()`: recorre una `List<Bebida>` con objetos de los dos tipos y llama `calcularPrecio()` sin preguntar el tipo; cada objeto ejecuta su propia regla.

**Preguntas que puede hacer el docente**

- ¿Por qué `Bebida` es abstracta? ¿Qué pasa si intentas `new Bebida(...)`?
- ¿Cuál es la diferencia entre clase abstracta e interfaz? ¿Por qué `ConsumoResponsable` es interfaz?
- Muéstrame dónde ocurre el polimorfismo. ¿Qué método se ejecuta en esta línea y cómo lo decide Java?
- ¿Qué es la sobrecarga y dónde la usaron? ¿En qué se diferencia de la redefinición?
- ¿Por qué el código no tiene setter?
- ¿Cómo se relaciona `Bebida` con `Proveedor`? ¿Por qué guardar el objeto y no solo el id?

---

## IE 2.4.1 Dominio de la arquitectura MVC

| Capa | Clases en la Fonda | Responsabilidad | Lo que **no** hace |
|---|---|---|---|
| Vista | `principal.fxml`, `formulario-bebida.fxml`, `estilos.css` | Cómo se ve | No tiene lógica |
| Controlador | `PrincipalController`, `FormularioBebidaController` | Recibe eventos, valida la entrada, actualiza la vista | No tiene SQL ni reglas de negocio |
| Modelo | `Bebida` y subclases, `Proveedor`, `EstadoBebida` | Datos y reglas del negocio | No conoce JavaFX ni la BD |
| Acceso a datos | `FondaRepository`, `BebidaDao`, `BebidaDaoMySQL` | Guardar y recuperar | No conoce la interfaz gráfica |

**Gestión de eventos:** el FXML declara `onAction="#onVender"`; al hacer clic, JavaFX llama ese método del controlador. Los cambios continuos (escribir en el buscador, cambiar la selección de la tabla) se escuchan con oyentes (`addListener`) registrados en `initialize()`.

**Preguntas que puede hacer el docente**

- ¿Qué pasa entre que se hace clic en «Vender» y se ejecuta `onVender`?
- ¿Cuándo se ejecuta `initialize()`? ¿Por qué ahí todavía no existe el repositorio?
- ¿Cómo llega el repositorio al controlador principal? ¿Y los datos al formulario?
- ¿Por qué la validación del formulario está en el controlador **y** en el modelo?
- Si mañana la fonda quiere una versión web, ¿qué capas se reutilizan?

---

## IE 3.5.1 Dominio de la integración GUI-base de datos

El 100 % pide describir el ciclo completo. Ejemplo: **vender 2 unidades de Pisco Sour**.

```
1. Vista          Clic en «Vender» con 2 en el Spinner
2. Controlador    onVender() lee la fila seleccionada y las unidades
                  └─► repositorio.vender("FSB-0002", 2)
3. Repository     buscarPorCodigo → revisa el estado (switch) → revisa ConsumoResponsable
                  → bebida.calcularTotal(2) → bebida.descontarStock(2)
                  └─► bebidaDao.actualizar(bebida)        (no sabe que es MySQL)
4. DAO            BebidaDaoMySQL.actualizar: abre conexión (ConexionBD), desactiva autocommit,
                  UPDATE bebida ... WHERE codigo = ?  → verifica 1 fila
                  UPDATE bebida_alcoholica ...        → verifica 1 fila → commit
5. Base de datos  stock de FSB-0002 queda en 23
6. De vuelta      el repositorio devuelve el total ($7.000)
7. Controlador    refrescar(): bebidas.setAll(repositorio.listar())
8. Vista          la ObservableList avisa a la TableView, que redibuja la fila;
                  la ficha, el resumen y el mensaje se actualizan
```

**¿Y si la base de datos falla en el paso 4?** El DAO hace `rollback`, lanza `PersistenciaException`, el repositorio restaura el stock y el estado anteriores, y el controlador la captura y muestra un `Alert`. La tabla nunca muestra algo que no quedó guardado.

**Preguntas que puede hacer el docente**

- Haz este mismo recorrido para «Eliminar» o «Registrar».
- ¿Por qué se usa `PreparedStatement` y no se concatena el SQL?
- ¿Para qué sirven `commit` y `rollback` aquí? ¿Qué pasaría sin ellos?
- ¿Qué hace `mapear(rs)` y cómo decide qué subclase crear?
- ¿Cómo se entera la tabla de que cambiaron los datos?
- ¿Qué pasa si inicias la aplicación con MySQL apagado?

---

## IE 3.6.2 Participación mediante evidencia Git

Revisa **tus** commits antes de la defensa:

```bash
git log --author="Tu Nombre" --format="%h %ad %s" --date=short
git show <hash>          # qué cambió en ese commit
```

El 100 % pide commits propios **en al menos dos momentos distintos**, con mensajes que identifiquen el cambio, y explicar con precisión qué hiciste en ellos. Elige dos de tus commits y prepara qué cambió, por qué y qué problema tuviste.

**Para que tu evidencia cuente:**

- Configura tu identidad en tu equipo antes del primer commit:
  `git config --global user.name "Tu Nombre"` y `git config --global user.email "tu-correo-de-github"`.
- Haz commits pequeños mientras trabajas, no uno grande al final.
- Si programan juntos en un solo equipo, alternen quién hace el commit, cada uno desde su cuenta.
