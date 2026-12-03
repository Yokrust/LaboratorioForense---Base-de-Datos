# Vistas (FXML) y lo que necesita cada controlador

Todas las vistas están en `src/main/resources/com/example/LaboratorioForense/`. Cada controlador va en `src/main/java/com/example/LaboratorioForense/` con **el nombre exacto** que indica `fx:controller`.

Atajo en Scene Builder: abre el `.fxml` y usa **View → Show Sample Controller Skeleton** para copiar los campos `@FXML` y los métodos vacíos.

Cada vista se probó cargándola con JavaFX: todos los `fx:id` y botones quedan conectados si el controlador tiene estos nombres.

| Vista | Controlador | Estado |
|---|---|---|
| `Login-view.fxml` | `LoginController` | **Existe** (`LoginController`); hay que adaptarlo |
| `principal.fxml` | `PrincipalController` | Por hacer |
| `cuerpos.fxml` | `CuerposController` | **Hecho** |
| `entregar-cuerpo.fxml` | `EntregarCuerpoController` | **Hecho** |
| `procedimientos-realizados.fxml` | `ProcedimientosRealizadosController` | Por hacer |
| `procedimientos.fxml` | `ProcedimientosController` | Por hacer |
| `personal.fxml` | `PersonalController` | Por hacer |
| `equipo.fxml` | `EquipoController` | Por hacer |
| `catalogos.fxml` | `CatalogosController` | Por hacer |
| `informes.fxml` | `InformesController` | Por hacer |

## `Login-view.fxml` → `LoginController`

| fx:id | Control |
|---|---|
| `urlTxt` | `TextField` |
| `usuarioTxt` | `TextField` |
| `passwordTxt` | `PasswordField` |
| `lblError` | `Label` |
| `btnSalir` | `Button` |
| `btnIngresar` | `Button` |

Métodos `@FXML` (On Action): `ingresar()`

- Se conservaron `urlTxt`, `usuarioTxt`, `passwordTxt` y `#ingresar`, así que el `LoginController` actual sigue funcionando.
- Nuevos: `lblError` (Label rojo, oculto con `visible=false` y `managed=false`; mostrarlo si falla la conexión) y `btnSalir` (sin `onAction`: agregar un método `#salir` o `btnSalir.setOnAction(e -> Platform.exit())`).
- Pendiente: crear la `Conexion` y abrir `principal.fxml` en lugar de `CRUDEmpleados-view.fxml`.

## `principal.fxml` → `PrincipalController`

| fx:id | Control |
|---|---|
| `lblUsuario` | `Label` |
| `btnCerrarSesion` | `Button` |
| `tabPane` | `TabPane` |
| `tabCuerpos` | `Tab` |
| `tabProcedimientosRealizados` | `Tab` |
| `tabProcedimientos` | `Tab` |
| `tabPersonal` | `Tab` |
| `tabEquipo` | `Tab` |
| `tabCatalogos` | `Tab` |
| `tabInformes` | `Tab` |

Pestañas incluidas (`fx:include`) y su campo de controlador:

| fx:id | Archivo | Campo del controlador |
|---|---|---|
| `cuerpos` | `cuerpos.fxml` | `CuerposController cuerposController` |
| `procedimientosRealizados` | `procedimientos-realizados.fxml` | `ProcedimientosRealizadosController procedimientosRealizadosController` |
| `procedimientos` | `procedimientos.fxml` | `ProcedimientosController procedimientosController` |
| `personal` | `personal.fxml` | `PersonalController personalController` |
| `equipo` | `equipo.fxml` | `EquipoController equipoController` |
| `catalogos` | `catalogos.fxml` | `CatalogosController catalogosController` |
| `informes` | `informes.fxml` | `InformesController informesController` |

Métodos `@FXML` (On Action): `cerrarSesion()`

- Cada pestaña es un `fx:include`. JavaFX inyecta su controlador en un campo llamado **fx:id + `Controller`**, por ejemplo `@FXML private CuerposController cuerposController;`.
- Después de cargar, pasar la conexión a cada pestaña: `cuerposController.setConexion(conexion);` y lo mismo con las demás (cada controlador necesita su propio `setConexion`).
- `#cerrarSesion`: volver a abrir `Login-view.fxml`.

## `procedimientos-realizados.fxml` → `ProcedimientosRealizadosController`

| fx:id | Control |
|---|---|
| `cbFiltroCuerpo` | `ComboBox<…>` |
| `cbFiltroProcedimiento` | `ComboBox<…>` |
| `btnNuevo` | `Button` |
| `tablaRegistros` | `TableView<…>` |
| `colCuerpo` | `TableColumn<…, …>` |
| `colProcedimiento` | `TableColumn<…, …>` |
| `colPersonal` | `TableColumn<…, …>` |
| `colResultados` | `TableColumn<…, …>` |
| `lblTitulo` | `Label` |
| `cbCuerpo` | `ComboBox<…>` |
| `cbProcedimiento` | `ComboBox<…>` |
| `cbPersonal` | `ComboBox<…>` |
| `txtResultados` | `TextArea` |
| `txtDetalles` | `TextArea` |
| `chkAutopsia` | `CheckBox` |
| `cbNuevoEstado` | `ComboBox<…>` |
| `btnLimpiar` | `Button` |
| `btnEliminar` | `Button` |
| `btnGuardar` | `Button` |
| `lblEstado` | `Label` |

Métodos `@FXML` (On Action): `nuevo()`, `limpiar()`, `eliminar()`, `guardar()`

- CRUD de `Procedimiento_Cuerpo` y **proceso 1 con transacción**: al guardar, INSERT del registro + UPDATE del cuerpo (`chkAutopsia`, `cbNuevoEstado`) con `setAutoCommit(false)`, `commit()` / `rollback()`.
- Al editar un registro, deshabilitar `cbCuerpo`, `cbProcedimiento` y `cbPersonal` (forman la llave primaria).
- Los filtros (`cbFiltroCuerpo`, `cbFiltroProcedimiento`) se conectan con listeners en `initialize()`, como el buscador de Cuerpos.

## `procedimientos.fxml` → `ProcedimientosController`

| fx:id | Control |
|---|---|
| `txtBuscar` | `TextField` |
| `btnBuscar` | `Button` |
| `btnNuevo` | `Button` |
| `tablaProcedimientos` | `TableView<…>` |
| `colId` | `TableColumn<…, …>` |
| `colCategoria` | `TableColumn<…, …>` |
| `colDetalles` | `TableColumn<…, …>` |
| `colEquipos` | `TableColumn<…, …>` |
| `lblTitulo` | `Label` |
| `txtCategoria` | `TextField` |
| `txtDetalles` | `TextArea` |
| `tablaEquipo` | `TableView<…>` |
| `colEquipo` | `TableColumn<…, …>` |
| `colCantidad` | `TableColumn<…, …>` |
| `cbEquipo` | `ComboBox<…>` |
| `txtCantidad` | `TextField` |
| `btnAgregarEquipo` | `Button` |
| `btnQuitarEquipo` | `Button` |
| `btnLimpiar` | `Button` |
| `btnEliminar` | `Button` |
| `btnGuardar` | `Button` |
| `lblEstado` | `Label` |

Métodos `@FXML` (On Action): `buscar()`, `nuevo()`, `agregarEquipo()`, `quitarEquipo()`, `limpiar()`, `eliminar()`, `guardar()`

- CRUD de `Procedimiento` y su equipo (`Procedimiento_Equipo`), y **proceso 2 con transacción**: INSERT del procedimiento `RETURNING id` + un INSERT por cada fila de `tablaEquipo`, todo en una transacción.
- `tablaEquipo` es una lista en memoria: `#agregarEquipo` y `#quitarEquipo` solo la modifican; se guarda todo al pulsar `#guardar`.

## `personal.fxml` → `PersonalController`

| fx:id | Control |
|---|---|
| `txtBuscar` | `TextField` |
| `btnBuscar` | `Button` |
| `cbFiltroPuesto` | `ComboBox<…>` |
| `chkMostrarBajas` | `CheckBox` |
| `btnNuevo` | `Button` |
| `tablaPersonal` | `TableView<…>` |
| `colId` | `TableColumn<…, …>` |
| `colNombre` | `TableColumn<…, …>` |
| `colApellido` | `TableColumn<…, …>` |
| `colPuesto` | `TableColumn<…, …>` |
| `colAlta` | `TableColumn<…, …>` |
| `colBaja` | `TableColumn<…, …>` |
| `lblTitulo` | `Label` |
| `txtNombre` | `TextField` |
| `txtApellido` | `TextField` |
| `cbPuesto` | `ComboBox<…>` |
| `cbGenero` | `ComboBox<…>` |
| `dpNacimiento` | `DatePicker` |
| `dpAlta` | `DatePicker` |
| `dpBaja` | `DatePicker` |
| `txtCualificacion` | `TextField` |
| `txtDetalles` | `TextArea` |
| `btnLimpiar` | `Button` |
| `btnEliminar` | `Button` |
| `btnGuardar` | `Button` |
| `lblEstado` | `Label` |

Métodos `@FXML` (On Action): `buscar()`, `nuevo()`, `limpiar()`, `eliminar()`, `guardar()`

- Las fechas son `DATE` en la base: solo `DatePicker`, sin hora.
- `chkMostrarBajas` y `cbFiltroPuesto` se conectan con listeners en `initialize()`.

## `equipo.fxml` → `EquipoController`

| fx:id | Control |
|---|---|
| `txtBuscar` | `TextField` |
| `btnBuscar` | `Button` |
| `cbFiltroEstado` | `ComboBox<…>` |
| `btnNuevo` | `Button` |
| `tablaEquipo` | `TableView<…>` |
| `colId` | `TableColumn<…, …>` |
| `colDetalles` | `TableColumn<…, …>` |
| `colEstado` | `TableColumn<…, …>` |
| `colCantidad` | `TableColumn<…, …>` |
| `lblTitulo` | `Label` |
| `txtDetalles` | `TextArea` |
| `cbEstado` | `ComboBox<…>` |
| `txtCantidad` | `TextField` |
| `btnLimpiar` | `Button` |
| `btnEliminar` | `Button` |
| `btnGuardar` | `Button` |
| `lblEstado` | `Label` |

Métodos `@FXML` (On Action): `buscar()`, `nuevo()`, `limpiar()`, `eliminar()`, `guardar()`

- `cbEstado`: «Disponible», «En mantenimiento», «Fuera de servicio». `txtCantidad`: entero ≥ 0.

## `catalogos.fxml` → `CatalogosController`

| fx:id | Control |
|---|---|
| `tablaEstados` | `TableView<…>` |
| `colEstadoId` | `TableColumn<…, …>` |
| `colEstadoNombre` | `TableColumn<…, …>` |
| `colEstadoDescripcion` | `TableColumn<…, …>` |
| `txtEstadoNombre` | `TextField` |
| `txtEstadoDescripcion` | `TextArea` |
| `btnEstadoNuevo` | `Button` |
| `btnEstadoEliminar` | `Button` |
| `btnEstadoGuardar` | `Button` |
| `tablaPuestos` | `TableView<…>` |
| `colPuestoId` | `TableColumn<…, …>` |
| `colPuestoNombre` | `TableColumn<…, …>` |
| `colPuestoDescripcion` | `TableColumn<…, …>` |
| `txtPuestoNombre` | `TextField` |
| `txtPuestoDescripcion` | `TextArea` |
| `btnPuestoNuevo` | `Button` |
| `btnPuestoEliminar` | `Button` |
| `btnPuestoGuardar` | `Button` |
| `lblEstado` | `Label` |

Métodos `@FXML` (On Action): `nuevoEstado()`, `eliminarEstado()`, `guardarEstado()`, `nuevoPuesto()`, `eliminarPuesto()`, `guardarPuesto()`

- Un solo controlador con dos CRUD: Estados del cuerpo (`EstadoCuerpoDAO`, nombre de hasta 50) y Puestos de trabajo (`PuestoTrabajoDAO`, nombre de hasta 100).
- Si se intenta borrar uno en uso, PostgreSQL responde SQLState 23001: mostrar un aviso claro.

## `informes.fxml` → `InformesController`

| fx:id | Control |
|---|---|
| `tgInforme` | `ToggleGroup` |
| `rbCuerpos` | `RadioButton` |
| `rbPersonal` | `RadioButton` |
| `rbEquipo` | `RadioButton` |
| `dpDesde` | `DatePicker` |
| `dpHasta` | `DatePicker` |
| `cbEstado` | `ComboBox<…>` |
| `btnVer` | `Button` |
| `btnExportar` | `Button` |
| `lblTituloInforme` | `Label` |
| `tablaInforme` | `TableView<…>` |
| `colInforme1` | `TableColumn<…, …>` |
| `colInforme2` | `TableColumn<…, …>` |
| `colInforme3` | `TableColumn<…, …>` |
| `colInforme4` | `TableColumn<…, …>` |
| `lblResumen` | `Label` |

Métodos `@FXML` (On Action): `verDatos()`, `exportarPdf()`

- `tgInforme` es el `ToggleGroup` de los tres RadioButton (está en `<fx:define>`).
- Las 4 columnas cambian de título según el informe: Cuerpos por estado → Estado · Cuerpos · % del total · Con autopsia; Personal por puesto → Puesto · Activos · De baja · Total; Inventario de equipo → Equipo · Estado · Disponible · Usado en (procedimientos).
- `#exportarPdf`: `FileChooser` y generar el PDF con la librería elegida (ver la plantilla en `docs/diseño.pdf`).
