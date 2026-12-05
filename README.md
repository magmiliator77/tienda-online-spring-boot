# Tienda online con Spring Boot

Práctica 5.6 de Desarrollo Web en Entorno Servidor: tienda online con usuarios, roles y pedidos.

- **Web SSR** con Thymeleaf (`/products`, `/pedidos`, `/admin/usuarios`...), con inicio de sesión y permisos por rol.
- **API de solo lectura** en JSON (`/api/...`), pública y solo con GET.

Hecha con Spring Boot 4.2, Java 17, Spring Data JPA, Spring Security, Thymeleaf, Bean Validation, Lombok y MySQL 8.4.

## Cómo arrancarla

Hace falta **Java 17 o superior** y **Docker**. Maven no hace falta: el proyecto trae el wrapper (`mvnw`).

1. Arrancar MySQL y phpMyAdmin:

   ```bash
   docker compose up -d
   ```

2. Arrancar la aplicación:

   ```bash
   ./mvnw spring-boot:run        # Linux / Mac
   mvnw.cmd spring-boot:run      # Windows
   ```

3. Abrir <http://localhost:8080>.

Al arrancar por primera vez, Hibernate crea las tablas y `DataInitializer` mete los datos de prueba. No hay que hacer nada a mano.

Para empezar desde cero (borrando todos los datos): `docker compose down -v` y volver al paso 1.

## Base de datos

| Dato | Valor |
|------|-------|
| Servidor | `localhost:3306` (contenedor `mysql` de `compose.yaml`) |
| Base de datos | `tienda` |
| Usuario / contraseña | `tienda` / `tienda` |
| Contraseña de root | `root` |
| phpMyAdmin | <http://localhost:8082> (entrar con `tienda` / `tienda`) |

Son contraseñas de prueba, solo para desarrollo.

Se crean 10 tablas: las 8 de las entidades (`category`, `brand`, `tag`, `product`, `role`, `app_user`, `orders`, `order_item`) y 2 intermedias (`product_tag` y `user_role`).

## Usuarios de prueba

| Usuario | Contraseña | Rol |
|---------|------------|-----|
| `admin` | `admin123` | ADMIN |
| `gestor` | `gestor123` | GESTOR |
| `cliente` | `cliente123` | CLIENTE (tiene 2 pedidos) |
| `cliente2` | `cliente123` | CLIENTE (tiene 1 pedido; sirve para comprobar que un cliente no ve pedidos ajenos) |

También hay 4 categorías, 4 marcas, 6 etiquetas y 12 productos.

## Permisos

| Recurso | Anónimo | CLIENTE | GESTOR | ADMIN |
|---------|:-------:|:-------:|:------:|:-----:|
| Inicio, login, registro | Sí | Sí | Sí | Sí |
| Listados de productos, categorías, marcas y etiquetas | Sí | Sí | Sí | Sí |
| API `/api/**` | Sí | Sí | Sí | Sí |
| Crear y editar productos, categorías, marcas y etiquetas | No | No | Sí | Sí |
| Eliminar productos, categorías, marcas y etiquetas | No | No | No | Sí |
| Hacer pedidos y ver los propios | No | Sí | No | No |
| Detalle de un pedido y cancelarlo | No | Solo los suyos | Sí | Sí |
| Todos los pedidos y cambiar su estado | No | No | Sí | Sí |
| Administración de usuarios | No | No | No | Sí |

Sin sesión, una ruta protegida manda a `/login`. Con sesión pero sin permiso, sale la página 403.

## API

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/api/products` | Productos (filtros opcionales `?categoryId=`, `?brandId=` y `?q=`) |
| GET | `/api/products/{id}` | Un producto |
| GET | `/api/categories` | Categorías |
| GET | `/api/categories/{id}` | Una categoría |
| GET | `/api/categories/{id}/products` | Productos de una categoría |
| GET | `/api/brands` | Marcas |
| GET | `/api/tags` | Etiquetas |

- Cualquier otro método (POST, PUT, PATCH, DELETE) responde **405**.
- Un recurso que no existe responde **404** con JSON, por ejemplo `{"status": 404, "error": "Producto 99 no encontrado"}`.
- No hay rutas de usuarios ni de pedidos.

### Colección de Postman

`coleccion.json` tiene 28 peticiones con 78 tests. Comprueban el código de estado y también los datos:

- que los filtros devuelven solo lo que piden;
- que el detalle coincide con el listado;
- los campos exactos de cada objeto;
- que no sale ningún dato privado;
- que tras los intentos de PUT, PATCH y DELETE el producto sigue igual.

Para usarla: en Postman, *Import* → `coleccion.json`, y después *Run collection* con la aplicación arrancada.

## Organización del código

```
com.torres.tienda
├── config          SecurityConfig y DataInitializer
├── model           las 8 entidades y el enum OrderStatus
├── repository      repositorios JPA con consultas propias
├── service         lógica de negocio (y OrderPolicy, AppUserDetailsService)
├── dto             records del API y objetos de formulario
├── exception       excepciones propias
└── controller
    ├── web         controladores SSR (devuelven vistas) y WebExceptionHandler
    └── api         controladores REST (devuelven JSON) y ApiExceptionHandler
```

Los controladores solo usan servicios, nunca repositorios.

## Decisiones importantes

- **Pedidos (`OrderService`)**. Es `@Transactional`: si un producto no tiene stock suficiente, se deshace todo el pedido, incluido el stock ya descontado de los productos anteriores.
  - Cada línea guarda el `unitPrice` del momento de la compra.
  - El total no se guarda: se calcula.
  - Al cancelar un pedido pendiente se devuelve el stock.
- **Pedidos ajenos (`OrderPolicy`)**. Funciona como una Policy de Laravel: en un solo sitio se decide si un usuario puede ver o cancelar un pedido. GESTOR y ADMIN pueden con todos; un CLIENTE, solo con los suyos. Si no puede, se lanza `AccessDeniedException` y sale la página 403.
- **Errores en un solo sitio**. Los controladores no tienen `try/catch`, y cada mensaje se escribe una vez, en la excepción que lo lanza.
  - `ResourceNotFoundException` es como el `findOrFail` de Laravel: da la página 404 en la web y JSON 404 en el API.
  - Las `BusinessException` (sin stock, borrar una categoría con productos...) vuelven a la página anterior con el mensaje en rojo, nunca con un error 500.
- **Problema N+1**. Las relaciones son LAZY y se traen con `@EntityGraph` o `JOIN FETCH` donde hacen falta. Además, `spring.jpa.open-in-view=false` hace que una relación olvidada falle en vez de lanzar consultas a escondidas.
  - Medido con `show-sql`, cada página hace 1 o 2 consultas, tenga los productos o pedidos que tenga.
  - Por ejemplo, `/pedidos` antes hacía una consulta más por cada cliente, para cargar sus roles.
- **Seguridad**:
  - Las contraseñas se guardan con BCrypt.
  - `AppUserDetailsService` carga el usuario de MySQL, y una cuenta desactivada no puede entrar.
  - Todo lo que cambia datos va por POST con token CSRF, que `th:action` añade solo.
  - CSRF solo se desactiva en `/api/**` (es público y solo GET). Así, un POST al API llega al controlador y responde 405.
- **API**. Devuelve records (`ProductDto`, `CategoryDto`...) en vez de entidades: se eligen los campos y se evitan los bucles infinitos (categoría → productos → categoría...).

## Capturas del proceso

Recorrido por la aplicación con los datos de prueba (`DataInitializer`), sacado con cada uno de los roles. Las capturas están en `docs/capturas/`.

### 1. Visitante: catálogo, registro e inicio de sesión

Sin iniciar sesión se puede ver el catálogo y filtrarlo. El registro valida los campos y no deja repetir usuario ni email; la cuenta nueva siempre es CLIENTE.

| Página de inicio | Catálogo público |
|---|---|
| ![Página de inicio](docs/capturas/01-inicio.png) | ![Catálogo público](docs/capturas/02-catalogo-publico.png) |

| Filtro por categoría | Registro con errores de validación |
|---|---|
| ![Filtro por categoría](docs/capturas/03-catalogo-filtrado-por-categoria.png) | ![Registro con errores de validación](docs/capturas/04-registro-con-errores.png) |

| Cuenta creada | Login con contraseña incorrecta |
|---|---|
| ![Cuenta creada](docs/capturas/05-registro-correcto.png) | ![Login con contraseña incorrecta](docs/capturas/06-login-incorrecto.png) |

### 2. Gestor: catálogo y validaciones

El gestor mantiene categorías, marcas, etiquetas y productos. Un único formulario sirve para crear y editar, y los errores salen en español.

| Inicio como gestor (menú según el rol) | Categorías |
|---|---|
| ![Inicio como gestor (menú según el rol)](docs/capturas/07-gestor-inicio.png) | ![Categorías](docs/capturas/08-gestor-categorias.png) |

| Validación al crear categoría | Categoría «Jardín» creada |
|---|---|
| ![Validación al crear categoría](docs/capturas/09-categoria-validacion.png) | ![Categoría «Jardín» creada](docs/capturas/10-categoria-creada.png) |

| Marcas | Etiquetas |
|---|---|
| ![Marcas](docs/capturas/11-gestor-marcas.png) | ![Etiquetas](docs/capturas/12-gestor-etiquetas.png) |

| Validación del producto | Editar producto: categoría, marca y etiquetas |
|---|---|
| ![Validación del producto](docs/capturas/13-producto-validacion.png) | ![Editar producto: categoría, marca y etiquetas](docs/capturas/14-producto-editar.png) |

| Listado de productos del gestor |
|---|
| ![Listado de productos del gestor](docs/capturas/15-gestor-productos.png) |

### 3. Pedidos

El cliente hace pedidos desde el catálogo. `OrderService` comprueba el stock en una transacción: si no hay suficiente, no se guarda nada. El gestor ve todos los pedidos y cambia su estado.

| Nuevo pedido | Pedido de 1000 unidades: no hay stock |
|---|---|
| ![Nuevo pedido](docs/capturas/19-cliente-nuevo-pedido.png) | ![Pedido de 1000 unidades: no hay stock](docs/capturas/20-pedido-sin-stock.png) |

| Pedido creado con su total | Mis pedidos (solo los del cliente) |
|---|---|
| ![Pedido creado con su total](docs/capturas/21-pedido-creado.png) | ![Mis pedidos (solo los del cliente)](docs/capturas/22-cliente-mis-pedidos.png) |

| El gestor ve todos los pedidos | Detalle con cambio de estado |
|---|---|
| ![El gestor ve todos los pedidos](docs/capturas/16-gestor-todos-los-pedidos.png) | ![Detalle con cambio de estado](docs/capturas/17-gestor-detalle-cambiar-estado.png) |

### 4. Permisos, errores y administración de usuarios

Cada rol solo entra donde le toca (403), lo que no existe da 404 y los errores de negocio vuelven a la página con el mensaje. El administrador gestiona roles y cuentas; una cuenta desactivada no puede iniciar sesión.

| El gestor no entra en /admin (403) | Un cliente no ve pedidos de otro (OrderPolicy) |
|---|---|
| ![El gestor no entra en /admin (403)](docs/capturas/18-gestor-no-entra-en-admin.png) | ![Un cliente no ve pedidos de otro (OrderPolicy)](docs/capturas/23-cliente-pedido-de-otro-403.png) |

| Un cliente no gestiona el catálogo | Página 404 |
|---|---|
| ![Un cliente no gestiona el catálogo](docs/capturas/24-cliente-no-gestiona-catalogo-403.png) | ![Página 404](docs/capturas/25-pagina-404.png) |

| Administración de usuarios | No se borra una categoría con productos |
|---|---|
| ![Administración de usuarios](docs/capturas/26-admin-usuarios.png) | ![No se borra una categoría con productos](docs/capturas/27-admin-categoria-con-productos-no-se-borra.png) |

| Cambiar los roles de un usuario | Cuenta desactivada |
|---|---|
| ![Cambiar los roles de un usuario](docs/capturas/28-admin-cambiar-roles.png) | ![Cuenta desactivada](docs/capturas/29-admin-cuenta-desactivada.png) |

| La cuenta desactivada no puede entrar |
|---|
| ![La cuenta desactivada no puede entrar](docs/capturas/30-login-cuenta-desactivada.png) |

### 5. API REST y colección de Postman

El API es público y de solo lectura y devuelve DTOs. Los tests de la colección comprueban los datos, no solo el código de estado: 28 peticiones y 78 tests en verde.

| GET /api/products/1 | Producto que no existe: 404 en JSON |
|---|---|
| ![GET /api/products/1](docs/capturas/31-api-producto-json.png) | ![Producto que no existe: 404 en JSON](docs/capturas/32-api-404-json.png) |

| Postman: lista de productos | Tests que validan los datos |
|---|---|
| ![Postman: lista de productos](docs/capturas/33-postman-listar-productos.png) | ![Tests que validan los datos](docs/capturas/34-postman-tests-que-validan-datos.png) |

| Filtro por categoría y sus tests | 404 con mensaje |
|---|---|
| ![Filtro por categoría y sus tests](docs/capturas/35-postman-filtro-por-categoria.png) | ![404 con mensaje](docs/capturas/36-postman-producto-404.png) |

| DELETE: 405 Method Not Allowed | El producto sigue igual tras los intentos |
|---|---|
| ![DELETE: 405 Method Not Allowed](docs/capturas/37-postman-delete-405.png) | ![El producto sigue igual tras los intentos](docs/capturas/38-postman-producto-sigue-igual.png) |

| Run collection: 78 tests, 0 fallos |
|---|
| ![Run collection: 78 tests, 0 fallos](docs/capturas/39-postman-coleccion-78-tests.png) |

### 6. Base de datos y consultas SQL

Las tablas las crea Hibernate a partir de las entidades (phpMyAdmin en el puerto 8082). Las contraseñas están cifradas con BCrypt y cada línea de pedido guarda su precio. Con `show-sql` se ve que cada página hace 1 o 2 consultas: no hay N+1.

| Las 10 tablas en phpMyAdmin | Tabla product con sus claves ajenas |
|---|---|
| ![Las 10 tablas en phpMyAdmin](docs/capturas/40-phpmyadmin-tablas.png) | ![Tabla product con sus claves ajenas](docs/capturas/41-phpmyadmin-tabla-product.png) |

| Contraseñas cifradas con BCrypt | Líneas de pedido con el precio de compra |
|---|---|
| ![Contraseñas cifradas con BCrypt](docs/capturas/42-phpmyadmin-contrasenas-bcrypt.png) | ![Líneas de pedido con el precio de compra](docs/capturas/43-phpmyadmin-lineas-de-pedido.png) |

| Consola SQL: 1 consulta para todos los pedidos |
|---|
| ![Consola SQL: 1 consulta para todos los pedidos](docs/capturas/44-consola-sql-sin-n-mas-1.png) |

