# SistemaAlmacenFinal

Aplicación de escritorio en Java para la gestión de inventario y productos, conectada a una base de datos remota MySQL en Aiven y desarrollada en Eclipse IDE.

## Características principales

* Consulta de productos desde la tabla `productos` con soporte de precio decimal (`double`).
* Operaciones CRUD (`listarTodos`, `insertar`, `actualizar`, `eliminar`) encapsuladas mediante el patrón DAO.
* Gestión de conexión a la base de datos mediante `ConexionBD`.
* Interfaz gráfica de escritorio (`PrincipalFrame`, `RegistroFrame`, entre otras vistas).

## Estructura del proyecto

* `src/dao/ProductoDAO.java`: acceso a datos y consultas SQL sobre `productos`.
* `src/conexion/` (o paquete de conexión): administración de la conexión a MySQL (`ConexionBD`).
* `src/modelo/`: entidades del dominio (como `Producto`).
* `src/` (vistas/frames): ventanas e interfaz de usuario.
* `.settings/`, `.classpath`, `.project`: archivos de configuración del proyecto en Eclipse IDE.

## Requisitos y configuración

1. **Java JDK** y **Eclipse IDE** instalados.
2. **Driver JDBC de MySQL** agregado al *build path* del proyecto.
3. Credenciales y cadena de conexión configuradas en `ConexionBD` apuntando a tu instancia de MySQL (Aiven).

> **Nota sobre credenciales:** Si en la configuración de conexión aparece un marcador de ejemplo como `Tu password aquí`, debe reemplazarlo por la contraseña real de la base de datos para poder iniciar sesión y conectarte, porque git me blequea el acceso si subo la real. No suba la contraseña real al repositorio
> (Contraseña que usted nos dio)

## Ejecución

1. Abre el proyecto en Eclipse (`C:\Users\UserGPC\eclipse-workspace\SistemaAlmacenFinal`).
2. Verifica que tu contraseña real y los parámetros de conexión estén configurados en el proyecto y que el servicio de base de datos esté activo.
3. Ejecuta la clase principal (`Main.java`).

## Gestión de usuarios — Botón Crear

Se implementó la funcionalidad del botón **Crear** en `PrincipalFrame` para registrar nuevos usuarios directamente desde la pestaña de gestión de usuarios[cite: 1, 2, 3]:

- Instanciación de `UsuarioDAO` y registro del `ActionListener` sobre `btnCrear`[cite: 2, 3].
- Lectura y recorte de espacios (`trim()`) en `UserName`, `Nombre`, `Apellido`, `Teléfono`, `Email` y contraseña[cite: 2, 3].
- Validación de campos obligatorios (`UserName`, `Nombre`, `Apellido` y contraseña) mediante `JOptionPane`[cite: 2, 3].
- Creación de la entidad con `EntidadFactory.crearUsuario(...)` y guardado en base de datos mediante `usuarioDAO.registrar(nuevo)`[cite: 2, 3].
- Actualización de la tabla llamando a `cargarUsuarios()`, limpieza de los campos del formulario y notificación de éxito o error[cite: 2, 3].

## Cambios subidos a Git (`origin/main`)

Archivos modificados y sincronizados en la rama `main`:

- `src/vista/PrincipalFrame.java`[cite: 4, 5, 6]
- `bin/vista/PrincipalFrame.class`[cite: 4, 5, 6]
- `bin/vista/PrincipalFrame$2.class`[cite: 4, 5, 6]
