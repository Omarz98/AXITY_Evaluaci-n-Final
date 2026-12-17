AXITY Academia Java y Python | Recta Final| Indicaciones de Evaluación Final

## 1. Descripción general

Se construyo una aplicación web para administrar clientes, vehículos, categorías, rentas y devoluciones de una empresa de alquiler de vehículos. El empleado consulta la disponibilidad, registra la renta y recibe el vehículo al finalizar la operación. El sistema contempla autenticación JWT y reportes operativos.

### Alcance

- Gestión de clientes, categorías y flotilla.
- Registro de rentas y devoluciones.
- Consulta de disponibilidad y reportes de rentas realizadas y activas.
- Autenticación JWT con un único rol `EMPLOYEE` y empleados precargados.
- Ejecución local; Docker se utiliza exclusivamente para PostgreSQL.
- Fuera de alcance: administración avanzada de roles, pagos en línea, seguros y multas.

## 2. Herramientas utilizadas

| Herramienta | Versión objetivo | Propósito |
|---|---|---|
| Java | 21 | Backend |
| Maven | 3.6.3 o superior | Dependencias y compilación |
| Spring Boot | 4.2.0 | API REST |
| Angular | 22 | Frontend |
| Node.js | 24 LTS | Entorno frontend |
| PostgreSQL | 17 | Base de datos relacional |
| Docker / Compose | Instalación local | Ejecutar PostgreSQL |
| Git / GitHub | Instalación local | Control de versiones y entrega pública |

## 3. Configuración del entorno

### 3.1 Requisitos previos

Verificar desde PowerShell:

```powershell
java -version
javac -version
mvn -version
node -v
npm -v
ng version
docker --version
docker compose version
git --version
```

### 3.2 Obtener el proyecto

Clonar el repositorio público cuando esté disponible

```powershell
git clone https://github.com/Omarz98/AXITY_Evaluaci-n-Final.git 
cd AXITY_Evaluaci-n-Final
```

### 3.3 Configurar PostgreSQL

El entorno observado utiliza PostgreSQL 17, base `postgres` y esquema `public`. Conservar el `compose.yaml` del proyecto; el nombre original del contenedor es `java-python-final-project`. Se recomienda restringir el puerto publicado a `127.0.0.1:5432:5432` y externalizar las credenciales mediante `.env` (no versionarlo).

Ejemplo de `.env.example` si Compose utiliza variables:

```dotenv
POSTGRES_USER=postgres
POSTGRES_PASSWORD=CAMBIAR_PASSWORD_LOCAL
POSTGRES_DB=postgres
```

Cambiar las variables de un volumen ya inicializado no modifica automáticamente las credenciales de PostgreSQL.

### 3.4 Configurar backend

Paquete base: `com.axity.proyectofinal`. Clase principal: `ProyectoFinalApplication`.

`application.properties`:

```properties
spring.application.name=proyecto-final
spring.profiles.active=dev
server.port=8080
spring.jpa.open-in-view=false
spring.jackson.time-zone=America/Mexico_City
```

`application-dev.properties`:

```properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/postgres}
spring.datasource.username=${DB_USER:postgres}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=validate
spring.flyway.enabled=false
management.endpoints.web.exposure.include=health,info
app.jwt.secret=${JWT_SECRET}
app.jwt.expiration=3600
app.jwt.issuer=rentcar-backend
logging.level.org.springframework.security=INFO
```

En PowerShell, antes de iniciar el backend:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/postgres"
$env:DB_USER="postgres"
$env:DB_PASSWORD="CONTRASENA_LOCAL"
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
```

Configurar las mismas variables en IntelliJ si se ejecuta desde el IDE. La clave JWT es Base64 de al menos 32 bytes; regenerarla invalida los tokens anteriores. No publicar secretos ni código temporal de diagnóstico. La expiración se expresa en segundos. Hibernate valida el esquema, no lo crea.

### 3.5 Configurar frontend 

Configurar la URL base de la API en el entorno Angular: `http://localhost:8080/api`. El backend deberá permitir mediante CORS el origen local `http://localhost:4200`. El interceptor Angular enviará el JWT en el encabezado `Authorization: Bearer <token>`.

## 4. Ejecución del proyecto

El backend se ejecuta localmente; el frontend aún está pendiente.

### 4.1 Base de datos

Desde la raíz, con Docker Desktop iniciado:

```powershell
docker compose up -d
docker compose ps
docker exec -it java-python-final-project psql -U postgres -d postgres
```

Dentro de PostgreSQL:

```sql
SELECT current_database(), current_user;
SELECT version();
\dt
\q
```

Si el puerto 5432 está ocupado, cambiar el puerto externo del Compose a 5433 y actualizar `DB_URL`.

### Inicialización del esquema

En una base nueva, desde la raíz del repositorio:

```powershell
docker cp .\database\ddl.sql java-python-final-project:/tmp/ddl.sql
docker cp .\database\dml.sql java-python-final-project:/tmp/dml.sql
docker exec java-python-final-project psql -U postgres -d postgres -v ON_ERROR_STOP=1 -f /tmp/ddl.sql
docker exec java-python-final-project psql -U postgres -d postgres -v ON_ERROR_STOP=1 -f /tmp/dml.sql
```

Para una base existente anterior al módulo de vehículos, aplicar la actualización sin volver a ejecutar DDL/DML:

```powershell
docker cp .\database\003_condicion_vehiculo.sql java-python-final-project:/tmp/003.sql
docker exec java-python-final-project psql -U postgres -d postgres -v ON_ERROR_STOP=1 -f /tmp/003.sql
```

El DDL consolidado debe incluir `vehiculos.condicion_actual`, `rentas.condicion_entrega` y `devoluciones.condicion_recepcion` (VARCHAR(500), NOT NULL). Si aún no las incluye, aplicar también la actualización en una instalación nueva. Sustituir contenedor, usuario y base si se modificó Compose.

### 4.2 Backend

En una terminal con las variables de entorno configuradas:

```powershell
cd backend
.\mvnw.cmd clean compile
.\mvnw.cmd spring-boot:run
```

Si no existe Maven Wrapper, utilizar `mvn clean verify` y `mvn spring-boot:run`.

API: http://localhost:8080/api

### 4.3 Frontend

En otra terminal, desde la raíz:

```powershell
cd frontend
npm ci
npm start
```

Se presupone que existe `package-lock.json` y que el script `start` ejecuta Angular. Durante la creación inicial, si aún no existe el lockfile, utilizar `npm install`.

Aplicación prevista: http://localhost:4200

### 4.4 Detener el sistema

Detener backend y frontend con `Ctrl+C`. Desde la raíz:

```powershell
docker compose down
```

Los datos permanecen en el volumen. No utilizar `docker compose down -v` salvo que se desee eliminar los datos.


### Ejemplo de autenticación y consulta

Credenciales exclusivamente de demostración del DML: `EMP001` / `Demo123!*`. Si el hash local fue cambiado, utilizar la contraseña vigente.

```powershell
$body = @{ numeroEmpleado = "EMP001"; password = "Demo123!*" } | ConvertTo-Json
$login = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method POST -ContentType "application/json" -Body $body
$headers = @{ Authorization = "Bearer $($login.token)" }
Invoke-RestMethod -Uri "http://localhost:8080/api/auth/me" -Headers $headers
Invoke-RestMethod -Uri "http://localhost:8080/api/vehiculos?pagina=0&tamanio=10" -Headers $headers
```

### Registro de vehículo

`POST /api/vehiculos` — JSON de ejemplo (verificar el ID de categoría):

```json
{
  "categoriaId": 2,
  "marca": "Volkswagen",
  "modelo": "Virtus",
  "anio": 2026,
  "placa": "RENT-004",
  "tarifaDiaria": 750.00,
  "condicionActual": "Buen estado general"
}
```

Respuesta esperada: `201 Created`. El estado inicial es `DISPONIBLE`. El listado admite `busqueda`, `estado`, `categoriaId`, `pagina` (desde cero) y `tamanio` (1 a 100). Ejemplo: `/api/vehiculos?estado=DISPONIBLE&busqueda=Nissan`.

`PATCH /api/vehiculos/{id}/estado`:

```json
{"estado":"MANTENIMIENTO","condicionActual":"Requiere revisión de frenos"}
```
