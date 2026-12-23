# BusinessHub ERP

API REST para gestionar productos, clientes, inventario y facturación desde una misma aplicación. El proyecto está desarrollado en Java con Spring Boot y utiliza PostgreSQL para almacenar los datos.

## Funcionalidades

- Gestión de productos y control de stock.
- Registro y consulta de clientes.
- Creación de facturas y cálculo de importes.
- Autenticación mediante JWT y acceso por roles.
- Documentación de la API con Swagger.

## Tecnologías

Java 17 · Spring Boot 3.2 · Spring Security · Spring Data JPA · PostgreSQL · Maven · OpenAPI

## Instalación local

Necesitas Java 17, Maven y PostgreSQL.

```bash
git clone https://github.com/DevModrego/bussineshub-erp.git
cd bussineshub-erp
```

Crea una base de datos en PostgreSQL:

```sql
CREATE DATABASE businesshub_db;
```

Configura las credenciales de tu entorno antes de iniciar la aplicación. Por ejemplo, en Bash:

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/businesshub_db
export SPRING_DATASOURCE_USERNAME=postgres
read -rs -p "Contraseña de PostgreSQL: " SPRING_DATASOURCE_PASSWORD
export SPRING_DATASOURCE_PASSWORD
echo
export JWT_SECRET="$(openssl rand -hex 32)"
mvn spring-boot:run
```

La documentación interactiva está configurada en [localhost:8080/api/swagger-ui.html](http://localhost:8080/api/swagger-ui.html).

Para compilar el proyecto:

```bash
mvn clean package
```

## Organización del código

```text
src/main/java/com/bussineshub/erp/
├── config/       Configuración de la aplicación
├── controller/   Endpoints REST
├── dto/          Objetos de transferencia de datos
├── model/        Entidades
├── repository/   Acceso a datos
├── security/     Autenticación
└── service/      Lógica de negocio
```

La separación por capas permite mantener la lógica de negocio independiente de los controladores y del acceso a la base de datos.

## Estado del proyecto

El repositorio contiene el backend. La interfaz web, las pruebas automatizadas y el despliegue público quedan pendientes. Antes de desplegarlo, es necesario revisar los permisos, retirar las credenciales de la configuración versionada y rotar las claves existentes.

## Autora

[María Modrego](https://github.com/DevModrego)

Licencia [MIT](LICENSE).
