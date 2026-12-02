# API Empleados

API REST para gestionar los empleados de una empresa, sus roles y sus licencias (vacaciones, enfermedad, estudio), desarrollada con Spring Boot. Los datos se guardan en MySQL. Las operaciones que modifican datos están protegidas con usuarios, contraseñas y tokens JWT (Spring Security). Incluye un front-end simple (HTML, CSS y JavaScript) para usar la API desde el navegador.

Proyecto final del curso de Java. Parte del modelo y las validaciones de la preentrega 1.

## Tecnologías

- Java 17
- Spring Boot 4.1.2 (Spring Web MVC)
- Spring Data JPA / Hibernate
- Spring Security + JWT (librería jjwt) + BCrypt para las contraseñas
- MySQL
- Maven (incluye Maven Wrapper)
- Front-end: HTML, CSS y JavaScript (`fetch`)

## Requisitos previos

- JDK 17 o superior
- MySQL en ejecución en `localhost:3306`, usuario `root` y contraseña `root`
- VS Code con la extensión **Live Server** (para el front)
- Postman u otro cliente HTTP (opcional, para probar la API directamente)

## Estructura del proyecto

```
proyecto-final-java/
├── db/
│   └── schema.sql                      # Crea la base y las tablas, carga los roles y el usuario admin
├── front/
│   ├── index.html
│   ├── styles.css
│   └── script.js
├── postman/
│   └── api-empleados.postman_collection.json # Pruebas de todos los endpoints
└── src/main/java/com/proyectofinal/api_empleados/
    ├── ApiEmpleadosApplication.java    # Clase principal
    ├── config/
    │   ├── CorsConfig.java             # Permite llamadas desde el front (Live Server)
    │   ├── SecurityConfig.java         # Qué endpoints son públicos y cuáles piden token o rol ADMIN
    │   └── JwtAuthenticationFilter.java # Lee el token de cada request y autentica al usuario
    ├── controller/
    │   ├── AuthController.java         # Endpoints /auth (registro y login)
    │   ├── EmpleadoController.java     # Endpoints /empleados
    │   ├── LicenciaController.java     # Endpoints /licencias
    │   └── RolController.java          # Endpoint /roles
    ├── service/
    │   ├── AuthService.java            # Registro y login de usuarios
    │   ├── JwtService.java             # Genera y valida los tokens
    │   ├── UsuarioDetailsService.java  # Carga el usuario para Spring Security
    │   ├── EmpleadoService.java        # Lógica de negocio
    │   ├── LicenciaService.java        # Reglas de licencias (fechas, superposición)
    │   └── RolService.java
    ├── repository/
    │   ├── EmpleadoRepository.java     # Acceso a datos + consultas
    │   ├── LicenciaRepository.java
    │   ├── RolRepository.java
    │   └── UsuarioRepository.java
    ├── model/
    │   ├── Empleado.java               # Entidad Empleado (@ManyToOne con Rol)
    │   ├── Licencia.java               # Entidad Licencia (@ManyToOne con Empleado)
    │   ├── TipoLicencia.java           # Enum: VACACIONES, ENFERMEDAD, ESTUDIO
    │   ├── Rol.java                    # Entidad Rol (puesto del empleado)
    │   ├── Usuario.java                # Entidad Usuario (quien usa la API)
    │   └── RolUsuario.java             # Enum: USER, ADMIN
    ├── dto/
    │   ├── EmpleadoConRol.java         # Vista resumida de empleado
    │   ├── CantidadPorRol.java         # Resultado de un GROUP BY
    │   ├── LicenciaRequest.java        # Datos que recibe el POST de licencias
    │   ├── LicenciaResponse.java       # Licencia que devuelve la API (con días calculados)
    │   ├── AuthRequest.java            # Email y contraseña (registro y login)
    │   └── LoginResponse.java          # Token, email y rol devueltos por el login
    ├── util/
    │   └── Validador.java              # Validaciones de empleados, licencias y credenciales
    └── exception/
        ├── GlobalExceptionHandler.java # Manejo centralizado de errores
        ├── EmpleadoNoEncontradoException.java
        ├── EmpleadoDuplicadoException.java
        ├── EmpleadoEnUsoException.java
        ├── LicenciaNoEncontradaException.java
        ├── LicenciaSuperpuestaException.java
        ├── RolNoEncontradoException.java
        ├── UsuarioDuplicadoException.java
        └── CredencialesInvalidasException.java
```

La aplicación sigue una arquitectura en capas: **controller → service → repository → base de datos**. Antes de llegar al controller, cada request pasa por el filtro de seguridad.

## Base de datos

La conexión se define en `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/empleados_db
spring.datasource.username=root
spring.datasource.password=root
spring.jpa.hibernate.ddl-auto=validate
```

Como `ddl-auto` está en `validate`, Hibernate **no crea las tablas**: solo verifica que existan y coincidan con las entidades. Antes de iniciar la aplicación hay que ejecutar el script `db/schema.sql` (por ejemplo, desde MySQL Workbench). El script:

- crea la base `empleados_db`,
- crea las tablas `rol`, `empleado` (`legajo` y `cuil` son únicos), `licencia` (con clave foránea a `empleado`) y `usuario` (`email` único),
- carga los roles: Desarrollador, Analista, RRHH y Gerente,
- carga un usuario administrador (ver [Autenticación](#autenticación)).

Si el usuario o la contraseña de MySQL son otros, se modifican en `application.properties`.

## Cómo ejecutar

### API

Desde la carpeta del proyecto (`proyecto-final-java`):

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

La API queda disponible en `http://localhost:8080`.

### Front-end

Con la API en ejecución, abrir `front/index.html` con **Live Server** (clic derecho → *Open with Live Server*). Se abre en `http://127.0.0.1:5500`.

> No abrir el archivo con doble clic (`file://`): el navegador bloquea las llamadas a la API por CORS. La API solo acepta los orígenes `http://127.0.0.1:5500` y `http://localhost:5500`.

Desde el front se puede:

- iniciar sesión, crear una cuenta nueva (queda como `USER`) y cerrar sesión desde el encabezado,
- ver los empleados en tarjetas, buscar por apellido y filtrar por rol (sin iniciar sesión),
- cargar licencias y verlas en una tabla, todas o las de un empleado (botón **Licencias** de cada tarjeta) — requiere sesión,
- crear, editar y eliminar empleados — requiere sesión con un usuario `ADMIN`.

### Pruebas con Postman

`postman/api-empleados.postman_collection.json` tiene pruebas de todos los endpoints, con casos exitosos y de error (400, 401, 403, 404, 409). Cada request verifica el código de respuesta con tests.

1. En Postman: **Import** → elegir el archivo.
2. Con la API en ejecución, abrir la colección → **Run collection** (correrla completa y en orden).

La carpeta **Auth** registra un usuario con email al azar, inicia sesión con él y con el admin, y guarda los tokens en variables de la colección (`tokenUser`, `tokenAdmin`). El resto de los requests usa el token del admin, salvo los de **Seguridad**, que prueban sin token, con token `USER`, con un token inválido y con un token alterado. Los empleados de prueba usan legajo y CUIL al azar o se borran al final, así que la colección se puede correr varias veces. La URL base es la variable `base` (`http://localhost:8080`).

El front solo muestra los formularios y botones que el usuario puede usar. La sesión (token, email y rol) se guarda en el `localStorage` del navegador, así que se mantiene al recargar la página; si el token vence, el front cierra la sesión y lo avisa.

## Autenticación

La API usa tokens **JWT**. El flujo es:

1. Registrarse con `POST /auth/register` (o usar el admin ya cargado).
2. Iniciar sesión con `POST /auth/login`: la respuesta trae un `token`.
3. Enviar ese token en cada request protegido, en el header:

```
Authorization: Bearer <token>
```

El token no se guarda en la base: la API lo valida con su firma y su fecha de vencimiento. Las contraseñas se guardan encriptadas con BCrypt.

### Usuarios y roles

Hay dos roles de usuario: `USER` y `ADMIN`. Todo usuario registrado por `/auth/register` queda como `USER`.

`db/schema.sql` carga un administrador para poder empezar:

| Email | Contraseña | Rol |
|---|---|---|
| `admin@mail.com` | `admin123` | `ADMIN` |

Para convertir otro usuario en administrador se cambia su rol en la base:

```sql
UPDATE usuario SET rol = 'ADMIN' WHERE email = 'ana@mail.com';
```

La API lee el rol desde la base en cada request, así que el cambio vale enseguida. En el front hay que cerrar sesión y volver a entrar para que aparezcan los botones de administrador.

### Permisos

| Endpoint | Sin token | `USER` | `ADMIN` |
|---|---|---|---|
| `POST /auth/register`, `POST /auth/login` | ✅ | ✅ | ✅ |
| `GET /empleados/**` (salvo licencias), `GET /roles` | ✅ | ✅ | ✅ |
| `GET /empleados/{id}/licencias` | 401 | ✅ | ✅ |
| `GET /licencias/**`, `POST /licencias` | 401 | ✅ | ✅ |
| `POST`, `PUT`, `DELETE /empleados/**` | 401 | 403 | ✅ |

- **401**: falta el token, es inválido (por ejemplo, fue modificado) o venció.
- **403**: el token es válido pero el usuario no tiene permiso (un `USER` intentando crear, editar o borrar empleados).

### Configuración del token

En `application.properties`:

```properties
jwt.secret=clave-de-desarrollo-api-empleados-proyecto-final-java
jwt.expiration=3600000
```

- `jwt.secret`: clave con la que se firman los tokens. Debe tener al menos 32 caracteres. Si se cambia, los tokens emitidos antes dejan de ser válidos.
- `jwt.expiration`: duración del token en milisegundos (`3600000` = 1 hora).

> La clave y las credenciales de MySQL están escritas en el archivo porque es un proyecto de práctica. En un entorno real se cargarían desde variables de entorno.

## Endpoints

### Autenticación

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| POST | `/auth/register` | Registra un usuario con rol `USER` | 201, 400, 409 |
| POST | `/auth/login` | Inicia sesión y devuelve un token | 200, 400, 401 |

Reglas al registrarse:

- El email tiene que tener formato válido (`algo@dominio.com`). Se guarda en minúsculas y sin espacios.
- La contraseña tiene que tener al menos 6 caracteres.
- No puede haber dos usuarios con el mismo email.

### Empleados

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| GET | `/empleados` | Lista todos los empleados | 200 |
| GET | `/empleados/{id}` | Obtiene un empleado | 200, 404 |
| GET | `/empleados?apellido={texto}` | Busca por apellido (contiene, sin distinguir mayúsculas) | 200 |
| GET | `/empleados/rol/{rol}` | Lista los empleados de un rol (por nombre) | 200 |
| GET | `/empleados/con-rol` | Vista resumida: nombre completo, email y rol como texto | 200 |
| GET | `/empleados/cantidad-por-rol` | Cantidad de empleados por rol | 200 |
| POST | `/empleados` | Crea un empleado (`ADMIN`) | 201, 400, 401, 403, 409 |
| PUT | `/empleados/{id}` | Actualiza un empleado (`ADMIN`) | 200, 400, 401, 403, 404, 409 |
| DELETE | `/empleados/{id}` | Elimina un empleado; no se puede si tiene licencias (`ADMIN`) | 204, 401, 403, 404, 409 |
| GET | `/empleados/{id}/licencias` | Licencias de un empleado (con sesión) | 200, 401, 404 |

### Licencias

Todos requieren sesión (`USER` o `ADMIN`).

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| GET | `/licencias` | Lista todas las licencias | 200, 401 |
| GET | `/licencias/{id}` | Obtiene una licencia | 200, 401, 404 |
| POST | `/licencias` | Crea una licencia | 201, 400, 401, 404, 409 |

Reglas al crear una licencia:

- El empleado, el tipo y las dos fechas son obligatorios; el motivo es opcional.
- El tipo es `VACACIONES`, `ENFERMEDAD` o `ESTUDIO`.
- Las fechas van en formato `AAAA-MM-DD` y la fecha hasta no puede ser anterior a la fecha desde.
- No puede superponerse con otra licencia del mismo empleado (los extremos cuentan: una que termina el 10 choca con otra que empieza el 10).

### Roles

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| GET | `/roles` | Lista los roles | 200 |

Los roles se cargan desde `db/schema.sql`; la API no los crea ni los modifica.

### Códigos de error

| Código | Cuándo |
|---|---|
| 400 | Datos inválidos (legajo ≤ 0, nombre o apellido vacíos, CUIL sin 11 dígitos, rol inexistente, licencia sin tipo o fechas, fechas invertidas, email con formato inválido, contraseña corta) o JSON con formato incorrecto (tipo de licencia inexistente, fecha mal escrita, texto donde va un número) |
| 401 | Email o contraseña incorrectos en el login, o falta el token, es inválido o venció |
| 403 | El usuario no tiene permiso (un `USER` intentando crear, editar o borrar empleados) |
| 404 | No existe un empleado o una licencia con ese id |
| 409 | Ya existe otro empleado con ese legajo o CUIL, ya existe un usuario con ese email, la licencia se superpone con otra del mismo empleado, o se intenta eliminar un empleado que tiene licencias |

Todos los errores se responden con el mismo formato:

```json
{ "error": "El CUIL debe tener 11 dígitos numéricos." }
```

## Ejemplos

### Registrarse

`POST /auth/register`

```json
{
  "email": "ana@mail.com",
  "password": "secreta123"
}
```

Respuesta `201 Created`:

```json
{
  "mensaje": "Usuario registrado.",
  "email": "ana@mail.com",
  "rol": "USER"
}
```

### Iniciar sesión

`POST /auth/login` con el mismo formato que el registro.

Respuesta `200 OK`:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "email": "ana@mail.com",
  "rol": "USER"
}
```

Con datos incorrectos, la respuesta es `401`:

```json
{ "error": "Email o contraseña incorrectos." }
```

En Postman, el token se pega en la pestaña **Authorization** → tipo **Bearer Token**.

### Crear un empleado

`POST /empleados` (con token de `ADMIN`)

```json
{
  "legajo": 1001,
  "nombre": "Ana",
  "apellido": "Gomez",
  "cuil": "27123456789",
  "rol": { "id": 2 }
}
```

- El rol se envía como objeto con su id. Es opcional: sin `rol` (o con `null`), el empleado queda sin rol.
- El `id` y el `email` no se envían: el id lo asigna la base y el email se genera a partir del nombre y el apellido.

Respuesta `201 Created`:

```json
{
  "id": 1,
  "legajo": 1001,
  "nombre": "Ana",
  "apellido": "Gomez",
  "cuil": "27123456789",
  "email": "agomez@mail.com",
  "nombreCompleto": "Gomez, Ana",
  "rol": { "id": 2, "nombre": "Analista" }
}
```

Con un token de `USER`, la respuesta es `403`:

```json
{ "error": "No tenés permiso para realizar esta acción." }
```

### Actualizar un empleado

`PUT /empleados/1` (con token de `ADMIN`) con el mismo formato que el POST. Un empleado puede conservar su propio legajo y CUIL; si se usan los de otro empleado, la respuesta es `409`.

### Vista resumida

`GET /empleados/con-rol`

```json
[
  { "id": 1, "legajo": 1001, "nombreCompleto": "Gomez, Ana", "email": "agomez@mail.com", "rol": "Analista" }
]
```

### Cantidad por rol

`GET /empleados/cantidad-por-rol`

```json
[
  { "rol": "Analista", "cantidad": 1 },
  { "rol": "Desarrollador", "cantidad": 3 }
]
```

### Crear una licencia

`POST /licencias` (con token de `USER` o `ADMIN`)

```json
{
  "empleadoId": 1,
  "tipo": "VACACIONES",
  "fechaDesde": "2026-12-01",
  "fechaHasta": "2026-12-10",
  "motivo": "Vacaciones de verano"
}
```

Respuesta `201 Created`:

```json
{
  "id": 1,
  "empleadoId": 1,
  "empleado": "Gomez, Ana",
  "tipo": "VACACIONES",
  "fechaDesde": "2026-12-01",
  "fechaHasta": "2026-12-10",
  "dias": 10,
  "motivo": "Vacaciones de verano"
}
```

- El empleado se indica solo con su id (`empleadoId`); la respuesta incluye su nombre completo.
- `dias` lo calcula la API contando el primer y el último día.

Si las fechas se superponen con otra licencia del mismo empleado, la respuesta es `409`:

```json
{ "error": "El empleado Gomez, Ana ya tiene una licencia que se superpone con esas fechas." }
```

Sin token, la respuesta es `401`:

```json
{ "error": "Hay que iniciar sesión (token ausente, inválido o vencido)." }
```

## Autor

[agusfmartinez](https://github.com/agusfmartinez)
