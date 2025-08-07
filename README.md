# Gadget Plus – Prácticas con Spring Boot y Spring Data JPA

**Gadget Plus** es una pequeña aplicación de catálogo y ventas de productos desarrollada para practicar el uso de **Spring Boot** y **Spring Data JPA**. A través de una API REST se pueden administrar catálogos de productos, categorías, órdenes y facturas. El proyecto muestra cómo definir entidades JPA, relacionarlas, ejecutar operaciones de persistencia y transacciones, y exponer servicios mediante controladores REST. A lo largo del código se usan técnicas como mapeo entre entidades y DTO, consultas derivadas, queries JPQL, llamadas a procedimientos almacenados y manejo de transacciones con diferentes modos de propagación.



---

## Requisitos previos

* **Java 21** (configurado en el `pom.xml`)
* **Maven 3.8+** para compilar y ejecutar el proyecto
* Base de datos **PostgreSQL** (perfil `blue`) o **MariaDB** (perfil `red`). Por defecto se usa PostgreSQL, pero se puede activar el perfil `red` para trabajar con MariaDB.

---

## Estructura del proyecto

```bash
gadget-plus/
├── pom.xml                          # Dependencias y configuración de Maven
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/rulearning/gadget_plus/
│   │   │       ├── controllers/      # Controladores REST
│   │   │       ├── dtos/             # Clases de transferencia de datos
│   │   │       ├── entities/         # Entidades JPA
│   │   │       ├── enums/            # Enumeraciones auxiliares
│   │   │       ├── repositories/     # Interfaces de repositorio
│   │   │       ├── services/         # Servicios y lógica de negocio
│   │   │       └── scripts/          # Script de inserción inicial
│   │   └── resources/
│   │       ├── application.properties       # Configuración base de Spring
│   │       ├── application-blue.properties  # Configuración para PostgreSQL
│   │       └── application-red.properties   # Configuración para MariaDB
│   └── test/                      # Pruebas (no implementadas en este repo)
└── README.md                        # Este documento
```

---

## Dependencias

El proyecto está configurado como una aplicación Spring Boot. El `pom.xml` declara las dependencias de **Spring Boot Starter Data JPA** (`spring-boot-starter-data-jpa`), **Spring Boot Starter Web** para los controladores REST y clientes HTTP, **Lombok** para generar automáticamente código repetitivo (anotaciones `@Getter`, `@Setter`, `@Builder`, etc.), **ModelMapper** para mapear entre entidades y DTO, y los controladores de **PostgreSQL** y **MariaDB**. Mediante perfiles Maven denominados `blue` y `red` se selecciona el driver de base de datos según el entorno.

---

## Configuración de base de datos

El archivo `application.properties` define la configuración por defecto de la base de datos (PostgreSQL), así como el nivel de log de las consultas JPA y de Hibernate. Existen dos archivos adicionales, `application-blue.properties` y `application-red.properties`, que configuran la URL, usuario y contraseña de la base de datos PostgreSQL o MariaDB.

Para activar el perfil de base de datos deseado, se puede iniciar la aplicación con `-Dspring.profiles.active=red` o bien cambiar la propiedad en `application.properties`.

---

## Entidades JPA y conceptos utilizados

El corazón del proyecto lo constituyen las entidades JPA que representan las tablas de la base de datos. A continuación se enumeran las principales clases y los conceptos de JPA que ilustran:

### BillEntity
La clase `BillEntity` representa una factura. Se marca con `@Entity` y `@Table(name = "bill")`. La clave primaria es un `String` anotado con `@Id` y `@Column`. Incluye un campo `totalAmount` y el RFC del cliente. Hay una **relación uno a uno** con `OrderEntity` mediante `@OneToOne(mappedBy = "bill", cascade = CascadeType.ALL, fetch = FetchType.EAGER)`, lo que indica que cada factura pertenece a una orden y que las operaciones sobre la factura se propagan a la orden. La clase además redefine `equals` y `hashCode` para comparar únicamente por el id.

### OrderEntity
`OrderEntity` representa una orden de compra. Define la tabla `orders` y usa clave primaria autogenerada con `@GeneratedValue(strategy = GenerationType.IDENTITY)`. Incluye fechas de creación y actualización, nombre del cliente y relaciones:
* **Uno a uno** con `BillEntity` usando `@OneToOne` y `@JoinColumn` para establecer la columna foránea `id_bill`.
* **Uno a muchos** con `ProductEntity` usando `@OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)`. Esto indica que una orden puede tener varios productos y que al eliminar la orden también se eliminan sus productos.
* **Anotaciones de ciclo de vida**: `@PrePersist`, `@PostPersist`, `@PreUpdate`, `@PostUpdate`, `@PreRemove` y `@PostRemove` ejecutan lógica antes y después de persistir, actualizar o eliminar la entidad. En este proyecto se usan para inicializar fechas y registrar mensajes en el log.
* La anotación `@Transient` marca un campo `isSaved` que no se persiste en la base de datos.

### ProductCatalogEntity
`ProductCatalogEntity` representa un producto disponible para la venta. Se usa `@Entity(name = "ProductCatalog")` y `@Table` con un **índice** en la columna del nombre del producto. La clave primaria es un **UUID** generado automáticamente mediante `GenerationType.UUID`. Incluye campos como nombre, marca, descripción, precio, fecha de lanzamiento, si tiene descuento y calificación. La relación con `CategoryEntity` es **muchos a muchos** (`@ManyToMany`) con una tabla de unión (`@JoinTable`) para registrar las asociaciones. También se define una lista y un método `addCategory` para agregar categorías.

### CategoryEntity y CodeCategoryEnum
`CategoryEntity` define las categorías de producto (ej. `HOME`, `OFFICE`, `NONE`) mediante un campo enumerado `@Enumerated(EnumType.STRING)` que utiliza la enumeración `CodeCategoryEnum`. La clave primaria es autogenerada y la relación con el catálogo es muchos a muchos, mapeada en la otra entidad. Se utiliza la anotación `@JsonIgnore` para evitar recursividad al serializar.

### ProductEntity
`ProductEntity` representa la cantidad comprada de un producto concreto. Contiene un identificador autogenerado, la cantidad (`BigInteger`) y relaciones **muchos a uno** con `OrderEntity` y **uno a uno** con `ProductCatalogEntity`. La columna foránea a la orden se define mediante `@JoinColumn(name = "id_order")` y la referencia al catálogo usa `@JoinColumn(name = "id_product_catalog")`.

### RejectProductEntity y claves compuestas
La clase `RejectProductEntity` ejemplifica el uso de **claves compuestas** en JPA. Se anota con `@IdClass(RejectProductId.class)` y declara dos campos `@Id` (`productName` y `brandName`). La clase auxiliar `RejectProductId` contiene los mismos campos y actúa como clave primaria compuesta.

### Otras características de JPA mostradas
* **Cascadas y tipos de fetch**: Las relaciones definen cascadas (`ALL`, `PERSIST`, `DETACH`, `REFRESH`) y tipo de carga (`EAGER` o `LAZY`).
* **Índices e identificadores UUID**: `ProductCatalogEntity` crea un índice y usa `GenerationType.UUID` para generar claves primarias.
* **Anotaciones de ciclo de vida**: `OrderEntity` implementa métodos anotados para registrar en el log y actualizar campos de auditoría.
* **Campos transitorios**: Campos con `@Transient` no se persisten en la base de datos.
* **Anotaciones @Enumerated**: Se utilizan para almacenar enumeraciones como cadenas.
* **Claves compuestas**: `RejectProductEntity` usa `@IdClass` para definir una clave compuesta.

---

## Repositorios y consultas

Spring Data JPA abstrae el acceso a datos mediante interfaces de repositorio. En el proyecto se utilizan tanto `CrudRepository` como `JpaRepository`:

* **`CrudRepository`**: Se usa en `BillRepository` y `OrderRepository` para exponer operaciones básicas. `OrderRepository` incluye un método anotado con `@Modifying` para borrar órdenes y un método derivado `existsByClientName`.
* **`JpaRepository`**: Amplía `CrudRepository` añadiendo paginación y ordenación. Se utiliza en `CategoryRepository`, `ProductRepository`, `RejectProductsRepository` (con clave compuesta) y en el más completo, `ProductCatalogRepository`, que practica diversas funcionalidades avanzadas:
    * **Consultas derivadas**: Métodos como `findByName`, `findByNameLike`, `findByBrandAndRatingGreaterThan` se traducen automáticamente en consultas JPQL.
    * **Consultas JPQL con `@Query`**: Se escriben consultas JPQL personalizadas para filtrar por rangos de precio, cargar categorías con `LEFT JOIN FETCH`, etc.
    * **Proyecciones DTO**: Una consulta crea un objeto `ReportProduct` a partir de la marca y cálculos de promedio y suma de precios.
    * **Procedimientos almacenados**: Mediante `@Procedure` se ejecuta el procedimiento `count_total_products_by_brand`.
    * **Paginación y ordenación**: El repositorio expone métodos `findAll(Pageable pageable)` utilizados desde el servicio.

---

## Servicios y manejo de transacciones

La lógica de negocio reside en la capa de servicios. Algunos puntos destacados:

* **`OrderCrudServiceImpl`**: Implementa el CRUD de órdenes y demuestra el uso de `@Transactional` a nivel de clase y método. Utiliza **ModelMapper** para mapear entre `OrderDTO` y `OrderEntity`. Muestra el uso de `Propagation.REQUIRES_NEW` para ejecutar un método en una transacción independiente.
* **`ProductCatalogServiceImpl`**: Ofrece métodos de búsqueda con filtros, paginación y ordenación. Se anota con `@Transactional(readOnly = true)`. Delega en el repositorio la ejecución de las consultas.
* **`CatalogBatchImpl`**: Implementa operaciones de inserción y eliminación en lote usando `saveAllAndFlush` y `deleteAllByIdInBatch`, aprovechando la eficiencia de JPA para operaciones masivas.
* **`TransactionServiceImpl`**: Muestra el control fino de transacciones con diferentes propagaciones: `REQUIRES_NEW`, `REQUIRED` y `NOT_SUPPORTED`.

---

## Controladores REST y API

La aplicación expone una API RESTful. A continuación se resumen los principales endpoints:

### OrderController
* `POST /order` – Crea una orden a partir de un `OrderDTO`.
* `GET /order/{id}` – Recupera una orden por su id.
* `PUT /order/{id}` – Actualiza el nombre del cliente y el RFC de la factura.
* `DELETE /order?clientName=...` – Elimina la orden por nombre del cliente.
* `DELETE /order/{id}` – Elimina la orden por id.

### ProductCatalogController
* `GET /product-catalog/{id}` – Busca un producto por id (UUID).
* `GET /product-catalog/name/{name}` – Busca un producto por su nombre.
* `GET /product-catalog/like/{key}?word=...` – Busca productos cuyo nombre contiene una palabra.
* `GET /product-catalog/between?min=x&max=y` – Devuelve productos por rango de precio.
* `GET /product-catalog/category?id=...` – Devuelve los productos de una categoría.
* `GET /product-catalog/date-launch/{key}?date=YYYY-MM-DD` – Busca productos por fecha de lanzamiento.
* `GET /product-catalog/brand-rating?brand=X&rating=Y` – Busca productos por marca y calificación.
* `GET /product-catalog/report` – Genera un reporte agrupado por marca.
* `GET /product-catalog/all?field=name&desc=false&page=0` – Devuelve una página de productos con ordenación.
* `GET /product-catalog/all-by-brand?brand=X&page=0` – Devuelve una página de productos filtrada por marca.
* `GET /product-catalog/brand-count/{brand}` – Llama al procedimiento almacenado para contar productos.

### TransactionController
* `POST /transaction?id=...` – Ejecuta un flujo de transacciones anidadas.

---

## Script de inserción inicial

El archivo `src/main/java/com/rulearning/gadget_plus/scripts/initialInsert.txt` contiene un ejemplo de cómo asignar categorías a productos y generar órdenes de forma aleatoria mediante código Java.

---

## Ejecución del proyecto

1.  **Clonar el repositorio:**
    ```bash
    git clone [https://github.com/OscarRuiz21/gadget_plus.git](https://github.com/OscarRuiz21/gadget_plus.git)
    cd gadget_plus
    ```

2.  **Seleccionar el perfil de base de datos (opcional):**
    Por defecto se usa PostgreSQL. Para usar MariaDB, edite la propiedad `spring.profiles.active` en `application.properties` o inicie la aplicación con el parámetro JVM:
    ```bash
    mvn spring-boot:run -Dspring-boot.run.profiles=red
    ```

3.  **Ejecutar la aplicación:**
    Puede ejecutarse con Maven:
    ```bash
    mvn spring-boot:run
    ```
    La aplicación quedará disponible en `http://localhost:8080`. Use herramientas como Postman o curl para interactuar con los endpoints.

---

## Conclusión

Este repositorio es una guía práctica para aprender Spring Data JPA y conceptos relacionados. A través de las distintas clases se demuestran técnicas como la creación de entidades y relaciones, personalización de consultas, uso de repositorios, control de transacciones, manejo de DTO y exposición de servicios REST. El proyecto puede ampliarse para incluir pruebas unitarias, seguridad y más entidades, pero tal y como está constituye una base sólida para comprender cómo funciona JPA en una aplicación Spring Boot.
