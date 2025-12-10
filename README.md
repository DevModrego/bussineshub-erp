# BusinessHub ERP - Sistema de Gestión Empresarial

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

> Sistema ERP completo desarrollado con Spring Boot para la gestión integral de productos, clientes y facturación empresarial.

## Tabla de Contenidos

- [Características](#-características)
- [Tecnologías](#-tecnologías)
- [Requisitos Previos](#-requisitos-previos)
- [Instalación](#-instalación)
- [Configuración](#-configuración)
- [Uso](#-uso)
- [Endpoints API](#-endpoints-api)
- [Arquitectura](#-arquitectura)
- [Seguridad](#-seguridad)
- [Capturas de Pantalla](#-capturas-de-pantalla)
- [Roadmap](#-roadmap)
- [Contribuir](#-contribuir)
- [Autor](#-autor)
- [Licencia](#-licencia)

## Características

### Autenticación y Autorización
- Sistema de autenticación con **JWT** (JSON Web Tokens)
- Control de acceso basado en **roles** (ADMIN, MANAGER, USER)
- Encriptación de contraseñas con **BCrypt**
- Gestión completa de usuarios

### Gestión de Productos
- **CRUD completo** de productos
- Control automático de **inventario y stock**
- Alertas de stock bajo
- Categorización de productos
- Cálculo automático de márgenes de ganancia
- Búsquedas avanzadas y filtros

### Gestión de Clientes
- Registro de clientes individuales y empresas
- Gestión de documentos (DNI, CIF, NIE, NIF)
- Información de contacto completa
- Búsquedas por nombre, ciudad y tipo
- Estadísticas de clientes

### Sistema de Facturación
- Creación de facturas con múltiples productos
- **Numeración automática** de facturas (FAC-2024-0001)
- Cálculo automático de **subtotales, IVA y totales**
- Control automático de stock al facturar
- Estados de factura (Borrador, Pendiente, Pagada, Vencida, Cancelada)
- Devolución de stock al cancelar facturas
- **Reportes de ventas** entre fechas
- Gestión de facturas vencidas

### Características Adicionales
- **Documentación interactiva** con Swagger/OpenAPI
- Validaciones robustas de datos
- Manejo centralizado de excepciones
- Logging detallado
- Transacciones ACID
- Soft delete en productos y clientes
- Auditoría automática (createdAt, updatedAt)

## Tecnologías

### Backend
- **Java 17** - Lenguaje de programación
- **Spring Boot 3.2.0** - Framework principal
- **Spring Security** - Seguridad y autenticación
- **Spring Data JPA** - Persistencia de datos
- **Hibernate** - ORM
- **JWT (jjwt 0.12.3)** - Tokens de autenticación

### Base de Datos
- **PostgreSQL** - Base de datos en producción
- **H2 Database** - Base de datos en memoria para desarrollo

### Herramientas
- **Maven** - Gestión de dependencias
- **Lombok** - Reducción de código boilerplate
- **Swagger/OpenAPI** - Documentación de API
- **SLF4J + Logback** - Sistema de logs

## Requisitos Previos

- **Java 17** o superior
- **Maven 3.6+**
- **PostgreSQL 12+** (opcional, se puede usar H2)
- **Git**

## Instalación

### 1. Clonar el repositorio

```bash
git clone https://github.com/DevModrego/businesshub-erp.git
cd businesshub-erp
```

### 2. Configurar la base de datos

#### Opción A: PostgreSQL (Producción)

```sql
-- Crear la base de datos
CREATE DATABASE businesshub_db;
```

Edita `src/main/resources/application.properties`:

```properties
# PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/businesshub_db
spring.datasource.username=admin
spring.datasource.password=admin123
```

#### Opción B: H2 (Desarrollo)

La aplicación viene configurada con H2 por defecto. No requiere configuración adicional.

### 3. Compilar el proyecto

```bash
mvn clean install
```

### 4. Ejecutar la aplicación

```bash
mvn spring-boot:run
```

O ejecutar el JAR generado:

```bash
java -jar target/erp-backend-1.0.0.jar
```

La aplicación estará disponible en: `http://localhost:8080/api`

## Configuración

### Variables de Entorno

Puedes configurar las siguientes variables:

```properties
# Puerto del servidor
server.port=8080

# Base de datos
spring.datasource.url=jdbc:postgresql://localhost:5432/businesshub_db
spring.datasource.username=postgres
spring.datasource.password=tu_password

# JWT
jwt.secret=tu_clave_secreta_muy_segura_de_256_bits
jwt.expiration=86400000

# Logging
logging.level.com.bussineshub.erp=DEBUG
```

### Generar clave JWT segura

```bash
openssl rand -hex 32
```

## Uso

### 1. Acceder a Swagger UI

Abre tu navegador en:

```
http://localhost:8080/api/swagger-ui.html
```

### 2. Registrar un usuario

**POST** `/api/auth/register`

```json
{
  "username": "admin",
  "email": "admin@businesshub.com",
  "password": "admin123",
  "fullName": "Administrador",
  "role": "ADMIN"
}
```

### 3. Iniciar sesión

**POST** `/api/auth/login`

```json
{
  "username": "admin",
  "password": "admin123"
}
```

Respuesta:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "id": 1,
  "username": "admin",
  "role": "ADMIN"
}
```

### 4. Autorizar en Swagger

1. Haz clic en el botón **"Authorize"** 
2. Pega el **token** (sin "Bearer")
3. Click en **"Authorize"** y **"Close"**
4. ¡Ya puedes usar todos los endpoints! 

### 5. Crear un producto

**POST** `/api/products`

```json
{
  "code": "LAPTOP001",
  "name": "Portátil HP Pavilion 15",
  "description": "Intel Core i5, 8GB RAM, 256GB SSD",
  "price": 699.99,
  "cost": 500.00,
  "stock": 15,
  "minStock": 3,
  "category": "Informática",
  "unit": "unidad",
  "active": true
}
```

### 6. Crear un cliente

**POST** `/api/customers`

```json
{
  "name": "Juan Pérez García",
  "documentNumber": "12345678A",
  "documentType": "DNI",
  "email": "juan@example.com",
  "phone": "666555444",
  "address": "Calle Principal 123",
  "city": "Sevilla",
  "postalCode": "41001",
  "customerType": "INDIVIDUAL"
}
```

### 7. Crear una factura

**POST** `/api/invoices`

```json
{
  "customerId": 1,
  "issueDate": "2024-12-10",
  "dueDate": "2025-01-10",
  "items": [
    {
      "productId": 1,
      "quantity": 2
    }
  ],
  "discount": 0,
  "notes": "Factura de ejemplo"
}
```

La factura se creará automáticamente con:
- ✅ Número de factura único (FAC-2024-0001)
- ✅ Cálculo de totales e IVA (21%)
- ✅ Reducción automática del stock

## Endpoints API

### Autenticación

| Método | Endpoint | Descripción | Auth |
|--------|----------|-------------|------|
| POST | `/api/auth/register` | Registrar usuario | ❌ |
| POST | `/api/auth/login` | Iniciar sesión | ❌ |
| GET | `/api/auth/me` | Usuario actual | ✅ |
| GET | `/api/auth/test` | Test público | ❌ |

### Productos

| Método | Endpoint | Descripción | Rol |
|--------|----------|-------------|-----|
| GET | `/api/products` | Listar todos | USER |
| GET | `/api/products/{id}` | Obtener por ID | USER |
| GET | `/api/products/search?name=xxx` | Buscar | USER |
| GET | `/api/products/low-stock` | Stock bajo | USER |
| POST | `/api/products` | Crear | MANAGER |
| PUT | `/api/products/{id}` | Actualizar | MANAGER |
| PATCH | `/api/products/{id}/stock` | Actualizar stock | MANAGER |
| DELETE | `/api/products/{id}` | Eliminar | ADMIN |

### Clientes

| Método | Endpoint | Descripción | Rol |
|--------|----------|-------------|-----|
| GET | `/api/customers` | Listar todos | USER |
| GET | `/api/customers/{id}` | Obtener por ID | USER |
| GET | `/api/customers/search?name=xxx` | Buscar | USER |
| GET | `/api/customers/stats` | Estadísticas | USER |
| POST | `/api/customers` | Crear | MANAGER |
| PUT | `/api/customers/{id}` | Actualizar | MANAGER |
| DELETE | `/api/customers/{id}` | Eliminar | ADMIN |

### Facturas

| Método | Endpoint | Descripción | Rol |
|--------|----------|-------------|-----|
| GET | `/api/invoices` | Listar todas | USER |
| GET | `/api/invoices/{id}` | Obtener por ID | USER |
| GET | `/api/invoices/customer/{id}` | Por cliente | USER |
| GET | `/api/invoices/overdue` | Vencidas | USER |
| GET | `/api/invoices/sales?start=&end=` | Reporte ventas | USER |
| POST | `/api/invoices` | Crear | MANAGER |
| PATCH | `/api/invoices/{id}/mark-paid` | Marcar pagada | MANAGER |
| PATCH | `/api/invoices/{id}/cancel` | Cancelar | ADMIN |

## Arquitectura

El proyecto sigue una **arquitectura en capas**:

```
businesshub-erp/
├── src/main/java/com/bussineshub/erp/
│   ├── config/              # Configuraciones (Seguridad, Swagger, etc.)
│   ├── controller/          # Controladores REST
│   ├── dto/                 # Data Transfer Objects
│   ├── model/               # Entidades JPA
│   ├── repository/          # Repositorios Spring Data
│   ├── security/            # Filtros JWT
│   └── service/             # Lógica de negocio
├── src/main/resources/
│   └── application.properties
└── pom.xml
```

### Flujo de una petición

```
Cliente → Controller → Service → Repository → Database
                ↓         ↓
              DTO    Validaciones
                      Lógica
```

## Seguridad

- **JWT** para autenticación stateless
- **BCrypt** para encriptación de contraseñas
- **CORS** configurado
- **Protección CSRF** deshabilitada (API REST stateless)
- **Control de acceso** basado en roles
- **Validaciones** en todos los inputs
- **Manejo seguro** de excepciones

### Roles y Permisos

| Rol | Permisos |
|-----|----------|
| **ADMIN** | Acceso total, puede eliminar registros |
| **MANAGER** | Crear/editar productos, clientes y facturas |
| **USER** | Solo lectura |


## Roadmap

- [ ] Dashboard con estadísticas
- [ ] Exportar facturas a PDF
- [ ] Sistema de notificaciones
- [ ] Reportes avanzados con gráficos
- [ ] Integración con pasarelas de pago
- [ ] App móvil con React Native
- [ ] Sistema de permisos más granular
- [ ] Auditoría completa de cambios

## Contribuir

Las contribuciones son bienvenidas. Por favor:

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

## Autor

**Maria Modrego Galeote**

- GitHub: [@DevModrego](https://github.com/DevModrego)
- Email: maariamoodrego@gmail.com

## Licencia

Este proyecto está bajo la Licencia MIT. Ver el archivo [LICENSE](LICENSE) para más detalles.

---

⭐ Si te ha gustado este proyecto, ¡dale una estrella en GitHub!

**Desarrollado con ❤️ usando Spring Boot**