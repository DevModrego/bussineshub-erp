# BusinessHub ERP

[Probar el panel](https://devmodrego-erp.gauzycliff32.chatgpt.site) · [Vista móvil](390.jpg)

La forma más rápida de probarlo es vender dos filtros de aceite. En **Facturas**, pulsa **Añadir**, elige un cliente y selecciona dos unidades del primer producto. La factura queda pendiente por 29,04 € con IVA. Al volver a **Productos** verás que quedan 19 filtros de los 21 iniciales.

![Panel de inventario](1280.jpg)

La demo usa datos ficticios en memoria. Puedes añadir productos y clientes, buscar registros y marcar facturas como pagadas. Al recargar, vuelves al inventario inicial.

## Ejecutar la versión con PostgreSQL

El servidor usa Java 17, Spring Boot 3.2 y Maven. Crea una base de datos local llamada `businesshub_db` y configura un usuario con permisos sobre ella. En Bash, con OpenSSL instalado, ejecuta lo siguiente.

```bash
git clone https://github.com/DevModrego/bussineshub-erp.git
cd bussineshub-erp
export SPRING_DATASOURCE_USERNAME=postgres
read -rs -p "Contraseña de PostgreSQL: " SPRING_DATASOURCE_PASSWORD
export SPRING_DATASOURCE_PASSWORD
echo
export JWT_SECRET="$(openssl rand -hex 32)"
mvn spring-boot:run
```

El [panel local](http://localhost:8080/api/) pide usuario y contraseña. Desde [Swagger](http://localhost:8080/api/swagger-ui.html) puedes crear una cuenta con `POST /auth/register`. Las cuentas nuevas tienen rol `USER` y acceso de lectura. Para probar las altas usa una cuenta con rol `MANAGER` o `ADMIN` asignado por quien administra la base de datos.

La clave del ejemplo cambia en cada arranque de esa secuencia e invalida las sesiones anteriores. Usa una base de pruebas. Hibernate actualiza el esquema al arrancar.

## Código y pruebas

- [Panel conectado a la API](src/main/resources/static) y [demo independiente](docs). El panel conectado conserva el token en memoria mientras la página está abierta.
- [Servicios](src/main/java/com/bussineshub/erp/service). Aquí se gestionan las existencias, las facturas y el acceso de usuarios.
- [Pruebas de inventario y facturación](src/test/java/com/bussineshub/erp/InventoryTest.java). Ejecuta `mvn test` desde la raíz.

[María Modrego](https://github.com/DevModrego) · [Licencia MIT](LICENSE)
