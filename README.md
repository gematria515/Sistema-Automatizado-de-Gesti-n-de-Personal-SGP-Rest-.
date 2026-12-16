# SGP-Rest – Entrega final | Grupo 1

**Curso:** SC-403 Desarrollo de Aplicaciones Web y Patrones  
**Universidad:** Universidad Fidélitas

SGP-Rest (Sistema Automatizado de Gestión de Personal) es una aplicación web diseñada para La Mesa Restaurante. Su objetivo es facilitar la administración del personal, los horarios, el registro de asistencia y las solicitudes de los empleados, sustituyendo procesos manuales por información centralizada en una base de datos.

El proyecto mantiene la estructura del curso y el diseño del prototipo elaborado en Figma durante el Avance 1. Para la entrega final se incorpora un inicio de sesión con usuario y contraseña y seguridad por roles, en lugar de la selección manual de perfiles del Avance 2.

## Integrantes y distribución del trabajo

| Integrante | Aportes |
| --- | --- |
| Leonardo Brenes | Mantenimiento de empleados y turnos: agregar, editar, eliminar y asignar horarios. |
| Daniel Mena | Control de asistencia: entrada, descanso, regreso, salida, llegadas tardías y consulta de turnos personales. |
| Fernanda Vargas | Administración de solicitudes: aprobación y rechazo; consultas de asistencia por fechas para la pre-nómina. |
| Brandon Delgado | Solicitudes de empleados, estructura de las vistas, menú, mensajes y base de datos. En la entrega final, implementación de Login y Security mediante Spring Security, autenticación en MySQL, contraseñas con BCrypt, autorización por roles y cierre de sesión. |

## Tecnologías utilizadas

- Java 21 y Maven.
- Spring Boot 4.1.1 y Spring MVC.
- Spring Data JPA e Hibernate con MySQL.
- Thymeleaf, Bootstrap 5.3.8, Font Awesome y WebJars.
- Lombok y JavaScript.
- Spring Security y Thymeleaf Extras Spring Security.
- BCrypt para el almacenamiento de contraseñas mediante hash.
- Git y GitHub para el trabajo colaborativo.

## Organización del proyecto

El proyecto sigue la estructura de capas utilizada durante el curso, bajo el paquete `com.sgprest`.

- `domain`: entidades que representan las tablas de la base de datos.
- `repository`: acceso a datos y consultas derivadas mediante JPA.
- `service`: lógica de negocio.
- `controller`: controladores MVC y navegación.
- `SecurityConfig.java`: configuración de autenticación, permisos, acceso denegado y cierre de sesión.
- `src/main/resources/templates`: vistas HTML y fragmentos Thymeleaf.
- `src/main/resources/static`: archivos CSS y JavaScript.
- `src/main/resources/messages.properties`: textos utilizados por las vistas.
- `src/main/resources/db/crear_bd.sql`: script único de la base de datos.

## Login y seguridad

El inicio de sesión consulta las cuentas activas registradas en MySQL mediante `UsuarioDetailsService`, `CuentaAccesoService` y `CuentaAccesoRepository`.

Spring Security verifica la contraseña con BCrypt y determina el perfil a partir de la cuenta almacenada. El controlador `AccesoController` establece los datos del usuario autenticado en la sesión para conservar la integración con los módulos existentes.

La configuración de rutas en `SecurityConfig.java` restringe el acceso según el rol. En las vistas se utiliza `sec:authorize` para presentar únicamente las opciones correspondientes. Los intentos de acceso sin permisos muestran la página `acceso_denegado.html`. El cierre de sesión se realiza mediante Spring Security en `/logout`.

### Permisos por perfil

| Funcionalidad | ADMIN | EMPLEADO |
| --- | --- | --- |
| Resumen del sistema | Sí | Sí |
| Mantenimiento de empleados | Sí | No |
| Administración de turnos | Sí | No |
| Consulta de turnos propios | No | Sí |
| Registro y consulta de asistencia propia | No | Sí |
| Consulta de solicitudes | Todas | Propias |
| Crear solicitudes personales | No | Sí |
| Aprobar o rechazar solicitudes | Sí | No |
| Consulta de pre-nómina | Sí | No |
| Cerrar sesión | Sí | Sí |

La configuración descrita corresponde a los módulos conocidos del Avance 2. Si se integran módulos adicionales del equipo, deben incorporarse sus rutas y permisos en `SecurityConfig.java` antes de la entrega.

## Base de datos

Se utiliza una sola base de datos MySQL llamada `sgprest`. El archivo `crear_bd.sql` reúne la estructura original y la sección de Login y Security.

| Tabla | Descripción |
| --- | --- |
| `empleado` | Información del personal del restaurante. |
| `turno` | Horarios asignados a los empleados. |
| `asistencia` | Marcas de entrada, descansos, salida y tiempo trabajado. |
| `solicitud` | Solicitudes y estados de aprobación. |
| `perfil_acceso` | Perfiles ADMIN y EMPLEADO. |
| `cuenta_acceso` | Credenciales, estado, perfil y relación con el empleado. |

Las tablas de seguridad se relacionan con los empleados existentes, sin requerir otra base de datos. La contraseña de cada cuenta se almacena como hash BCrypt, no en texto plano.

## Instalación y ejecución

### Requisitos

- JDK 21.
- Apache NetBeans con soporte para Maven.
- MySQL Server y MySQL Workbench.
- Acceso a las dependencias de Maven.

### Pasos

1. Clonar o descargar el repositorio y localizar la carpeta `SGP-Rest/` que contiene el archivo `pom.xml`.
2. Iniciar MySQL Server y abrir una conexión local en MySQL Workbench con permisos para crear la base de datos.
3. Abrir `SGP-Rest/src/main/resources/db/crear_bd.sql`. Para una instalación nueva de demostración, ejecutar el script completo, que crea la base, las tablas y los datos de ejemplo, incluidas las cuentas de prueba.
   - **Importante:** el script original incluye `DROP DATABASE`. Si ya existe una base con datos que se desean conservar, no ejecutar el script completo; realizar un respaldo y aplicar únicamente la sección nueva que corresponda. Para incorporar la seguridad al Avance 2, ejecutar solo la sección **LOGIN Y SECURITY**.
4. Verificar que la conexión definida en `src/main/resources/application.properties` corresponda a la base local `sgprest` en el puerto 3306 y que las credenciales de conexión coincidan con las configuradas para MySQL.
5. Abrir el proyecto en NetBeans, seleccionar JDK 21 y ejecutar **Clean and Build**.
6. Ejecutar **Run** y abrir [http://localhost:8080/login](http://localhost:8080/login).
7. Ingresar con una de las cuentas de demostración indicadas a continuación.

## Usuarios y contraseñas de prueba para el profesor

Estas cuentas son creadas por la sección **LOGIN Y SECURITY** del archivo `crear_bd.sql` utilizando contraseñas con hash BCrypt.

| Usuario | Contraseña de demostración | Perfil | Persona asociada |
| --- | --- | --- | --- |
| `admin.demo` | `MesaAdmin!2026` | ADMIN | Administrador |
| `ana.demo` | `MesaAna!2026` | EMPLEADO | Ana Torres |
| `luis.demo` | `MesaLuis!2026` | EMPLEADO | Luis Ortega |

Las cuentas de Ana y Luis permiten demostrar que cada empleado consulta su propia información. Para que se creen ambos usuarios, deben existir sus registros originales en la tabla `empleado`.

**Nota de seguridad:** las credenciales anteriores son únicamente para una instalación local con datos ficticios, destinada a la evaluación académica. No deben utilizarse en producción ni en un despliegue accesible públicamente. No publicar contraseñas reales de empleados, claves privadas ni credenciales de servicios externos. Las cuentas de prueba deben reemplazarse o deshabilitarse antes de cualquier despliegue real.

## Funcionalidades

### Avance 2

- Mantenimiento de empleados y turnos (US01).
- Registro de entrada, descansos, salida y detección de tardías (US02, US03 y US04).
- Consulta de turnos personales (US05).
- Consulta de jornadas por fechas para pre-nómina (avance de US06).
- Solicitudes de vacaciones y cambios de turno (US09 y US10).
- Aprobación o rechazo de solicitudes (avance de US12).

### Aporte de Login y Security para la entrega final

- Autenticación con usuario y contraseña almacenados en MySQL.
- Verificación de contraseñas mediante BCrypt.
- Perfiles ADMIN y EMPLEADO y acceso a rutas por rol.
- Validación de cuentas activas y de empleados activos al iniciar sesión.
- Menús, tarjetas, formularios y botones de acuerdo con el perfil.
- Página de acceso denegado y cierre de sesión.
- Conservación de los datos de sesión requeridos por asistencia, turnos y solicitudes.

### Integración y alcance restante

El Avance 2 contemplaba como trabajo posterior las ventas, el cierre de caja, las tareas y el historial del personal. Su estado final debe actualizarse según las funcionalidades que el equipo incorpore efectivamente. También se deben revisar las mejoras pendientes del avance: conflictos de turnos, actualización automática del calendario al aprobar solicitudes y cálculo completo de pre-nómina.

La lista de tablas y funcionalidades de este documento refleja el Avance 2 y el módulo de seguridad desarrollado; debe completarse al integrar los aportes finales del resto del equipo.

## Pruebas para la demostración

| Prueba | Resultado esperado |
| --- | --- |
| Iniciar sesión como administrador | Acceso a los módulos administrativos. |
| Iniciar sesión como Ana y como Luis | Acceso al menú de empleado y a la información propia de cada cuenta. |
| Ingresar una contraseña incorrecta | Mensaje de error de autenticación. |
| Acceder a `/empleado/listado` como empleado | Acceso denegado. |
| Acceder a `/prenomina` como empleado | Acceso denegado. |
| Registrar una solicitud como empleado | Solicitud asociada al empleado autenticado. |
| Aprobar o rechazar una solicitud como administrador | Actualización del estado de la solicitud. |
| Cerrar sesión e intentar acceder a una ruta privada | Redirección al inicio de sesión. |
| Intentar acceder con una cuenta desactivada | Rechazo de un nuevo inicio de sesión. |

Estas pruebas deben comprobarse en la versión integrada del proyecto. La desactivación de una cuenta impide nuevos inicios de sesión, pero no implica la revocación inmediata de todas las sesiones que ya estaban abiertas.

## Trabajo colaborativo en GitHub

Durante el Avance 2 se realizó una carga conjunta del código. Para la entrega final se adoptó el trabajo mediante ramas, commits descriptivos y Pull Requests, con revisión de un integrante del equipo antes de integrar los cambios a la rama principal.

| Integrante | Rama de trabajo registrada |
| --- | --- |
| Leonardo Brenes | `feature/empleados-turnos` |
| Daniel Mena | `feature/asistencia` |
| Fernanda Vargas | `feature/solicitudes-prenomina` |
| Brandon Delgado | `feature/solicitudes-plantilla` (Avance 2), `feature/login-security` (entrega final) |

La revisión y el historial de contribuciones pueden consultarse en las secciones de commits, ramas y Pull Requests del repositorio.
