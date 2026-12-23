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

Con Java 17, Maven y PostgreSQL, crea la base businesshub_db y configura el entorno fuera del repositorio. Usa credenciales nuevas. Si utilizaste las de versiones anteriores, rótalas antes de arrancar.

* DB_PASSWORD es la contraseña de PostgreSQL. El usuario predeterminado es postgres. Para cambiarlo usa SPRING_DATASOURCE_USERNAME y para otra conexión SPRING_DATASOURCE_URL.
* JWT_SECRET debe ser aleatorio. Puedes generarlo con `openssl rand -hex 32`.
* Solo en el primer arranque con la tabla de usuarios vacía, define ERP_INITIAL_PASSWORD con una contraseña única de al menos 12 caracteres. Se crea la cuenta admin. Retira esa variable después del arranque.

Ejecuta `mvn verify` y luego `mvn spring-boot:run`. Abre [el panel](http://localhost:8080/api/) e inicia sesión. El token se mantiene en memoria hasta recargar o salir. Solo ADMIN puede registrar cuentas mediante la API. ADMIN y MANAGER pueden crear facturas.

## Configuración

La interfaz está en src/main/resources/static. Usa la API del mismo servidor. Para una simulación aislada, copia esa carpeta aparte y cambia data-demo a true en el HTML. Sirve la copia con un servidor estático. La demo conserva los datos en el navegador. Usa únicamente datos ficticios.

Antes de actualizar una base existente haz una copia de seguridad y revisa la migración de las columnas version de productos y facturas (bigint con valor inicial 0).

## Uso

### 1. Acceder a Swagger UI

Abre tu navegador en:

```
http://localhost:8080/api/swagger-ui.html
```

### 2. Registrar un usuario (requiere token ADMIN)

**POST** `/api/auth/register`

```json
{
  "username": "operador",
  "email": "admin@businesshub.com",
  "password": "<contraseña segura>",
  "fullName": "Administrador",
  "role": "USER"
}
```

### 3. Iniciar sesión

**POST** `/api/auth/login`

```json
{
  "username": "operador",
  "password": "<contraseña segura>"
}
```

Respuesta:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "id": 1,
  "username": "operador",
  "role": "USER"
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
| POST | `/api/auth/register` | Registrar usuario | ADMIN |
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
