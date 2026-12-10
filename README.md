# Sonido_Vivo_Backend
Proyecto de fullstack 2, separado para que solo contenga la API de SpringBoot, se puede encontrar el frontend de React en el otro repositorio con el mismo nombre. Si quieres ejecutar el backend de forma rápida busca iniciar.bat (o iniciar.sh) en la carpeta de comandos de windows (o macos), déjalo en la carpeta raíz, abre docker destop, detén el servicio de mysql si ya lo tienes instalado y ejecuta el archivo de iniciar para que comienze la instalación y ejecución de la API! n_n


## Documentación técnica del backend

### Tecnologías

- Java 21.
- Spring Boot 4.1.2.
- Spring Web MVC, Spring Data JPA y Spring Security.
- JWT para autenticación y autorización.
- MySQL 8 como base de datos principal.
- H2 para las pruebas.
- Maven para compilación y gestión de dependencias.
- Docker y Docker Compose para el entorno contenedorizado.
- SpringDoc OpenAPI/Swagger para documentar y probar la API.

### Arquitectura

El proyecto sigue una organización por capas dentro de `backend/demo/src/main/java/com/sonidoVivo/demo`:

- `controller`: recibe las solicitudes HTTP y expone los recursos REST.
- `dto`: define los datos intercambiados con los clientes.
- `model`: representa las entidades JPA.
- `repository`: realiza el acceso a datos mediante Spring Data JPA.
- `service`: contiene la lógica de negocio.
- `config`: configura seguridad, CORS, JWT y OpenAPI.

La documentación Swagger se publica en `http://localhost:8080/swagger-ui/index.html` y el esquema OpenAPI en `http://localhost:8080/v3/api-docs`.

### Recursos y autenticación

La API expone recursos para autenticación, usuarios, productos, categorías, pedidos y mensajes de contacto.

| Recurso | Ruta base |
| --- | --- |
| Autenticación | `/auth` |
| Usuarios | `/api/usuarios` |
| Productos | `/api/productos` |
| Categorías | `/api/categorias` |
| Pedidos | `/api/pedidos` |
| Contacto | `/api/contacto` |

Los métodos públicos e protegidos se definen en `SecurityConfig`. Las operaciones administrativas y de vendedor requieren una sesión autenticada con JWT enviado en el encabezado `Authorization: Bearer <token>`. Las operaciones públicas incluyen el inicio de sesión, el registro de usuarios, la consulta pública de productos y categorías, la creación pública de pedidos y el envío público de mensajes de contacto.

Las respuestas de error de seguridad pueden ser `401 Unauthorized` o `403 Forbidden`.

### Base de datos

El esquema inicial se encuentra en `database/creacion-tablas.sql`. Docker Compose monta este archivo en el directorio de inicialización de MySQL, por lo que se ejecuta automáticamente cuando se crea por primera vez el volumen `backend_mysql_data`.

Para reinicializar completamente la base de datos local puede utilizarse el script correspondiente de `macos comandos` o `windows comandos`. Estos scripts eliminan el volumen de datos; por lo tanto, cualquier información almacenada localmente se perderá.

## Objetivos y alcance de la API

### Objetivos

- Gestionar el catálogo de categorías y productos.
- Permitir el registro e inicio de sesión de usuarios.
- Separar permisos de cliente, vendedor y administrador.
- Registrar pedidos y permitir su seguimiento por número de orden.
- Recibir y gestionar mensajes enviados desde el formulario de contacto.
- Entregar endpoints seguros y documentados para el frontend.

### Alcance

La API cubre operaciones CRUD para usuarios, productos, categorías y pedidos, además de consulta de estado, autenticación JWT y gestión de mensajes de contacto. Las interfaces HTTP permiten que el frontend consuma los recursos sin depender de la implementación interna.

Quedan fuera de este repositorio la interfaz React, los proveedores externos de correo o pagos, el almacenamiento externo de archivos y la administración de infraestructura de producción.

## Requisitos y configuración del entorno servidor

### Requisitos

- Docker Desktop con Docker Compose v2.
- Java 21 y Maven 3.9 o superior, únicamente para ejecución o pruebas sin Docker.
- Puerto `3306` disponible para MySQL y puerto `8080` disponible para la API.
- Detener previamente un MySQL local si ya utiliza el puerto `3306`.
- Git para descargar y actualizar el proyecto.

### Variables de entorno

Copie `.env.example` a `.env` en la raíz del proyecto y configure valores propios:

```dotenv
MYSQL_ROOT_PASSWORD=su-clave-de-base-de-datos
JWT_SECRET=una-clave-jwt-secreta-de-al-menos-32-caracteres
```

- `MYSQL_ROOT_PASSWORD`: contraseña del usuario `root` de MySQL y contraseña utilizada por el backend.
- `JWT_SECRET`: clave utilizada para firmar y validar tokens JWT. Debe tener al menos 32 caracteres.

No confirme `.env` en Git. Puede conservar `.env.example` como plantilla de configuración.

El perfil local también admite las variables `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` y `JWT_SECRET`. La configuración predeterminada de desarrollo usa MySQL en `localhost:3306`, la base `sonido_vivo` y el usuario `root`.

## Ejecución local

### Inicio rápido con Docker Compose

1. Abra Docker Desktop y espere a que el motor esté activo.
2. Cree `.env` a partir de `.env.example` y configure las variables.
3. Detenga cualquier MySQL local que ocupe el puerto `3306`.
4. Desde la raíz del repositorio, ejecute:

```bash
docker compose up --build -d
```

También puede copiar el script `iniciar.bat` o `iniciar.sh` a la raíz del repositorio y ejecutarlo desde allí. En macOS utilice el script de `macos comandos`; en Windows utilice el de `windows comandos`.

Servicios disponibles:

- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- MySQL: `localhost:3306`

Comandos útiles:

```bash
docker compose ps
docker compose logs -f backend-api
docker compose logs -f mysql-db
docker compose down
```

Para detener los servicios y conservar los datos:

```bash
docker compose down
```

Para eliminar los contenedores y el volumen de base de datos:

```bash
docker compose down -v
```

### Ejecución sin contenedores

Instale Java 21 y tenga MySQL disponible. Cree la base y cargue el esquema:

```bash
mysql -u root -p < database/creacion-tablas.sql
```

Configure las variables de entorno y ejecute Maven:

```bash
cd backend/demo
export SPRING_DATASOURCE_URL='jdbc:mysql://localhost:3306/sonido_vivo?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago'
export SPRING_DATASOURCE_USERNAME='root'
export SPRING_DATASOURCE_PASSWORD='su-clave'
export JWT_SECRET='una-clave-jwt-secreta-de-al-menos-32-caracteres'
./mvnw spring-boot:run
```

En Windows puede usar `mvnw.cmd spring-boot:run`.

### Pruebas

Desde `backend/demo`:

```bash
./mvnw test
```

Las pruebas utilizan el perfil H2 definido en `application-test.properties`, por lo que no requieren modificar la base de datos local.

## Despliegue

El despliegue incluido está preparado para un servidor o una máquina que tenga Docker y Docker Compose disponibles.

1. Instale Docker Engine y Docker Compose en el servidor.
2. Copie el proyecto o despliegue una versión del repositorio.
3. Cree un archivo `.env` con credenciales diferentes y fuertes de las usadas localmente.
4. Configure el firewall para permitir solamente los puertos necesarios.
5. Construya e inicie los servicios:

```bash
docker compose up --build -d
```

6. Verifique el estado y los registros:

```bash
docker compose ps
docker compose logs -f backend-api
curl --fail http://localhost:8080/swagger-ui/index.html
```

Para un despliegue público se recomienda colocar la API detrás de un proxy inverso con HTTPS, restringir el acceso directo a MySQL y sustituir los orígenes CORS locales de `SecurityConfig` por los dominios reales del frontend. También se deben gestionar copias de seguridad del volumen `backend_mysql_data` y proteger el archivo `.env`.
