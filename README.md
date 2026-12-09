# ExamenFinal RutaLimpia

Examen final de desarrollo orientado a objetos.

## 1. Descripción del proyecto

RutaLimpia es una aplicación de escritorio orientada a la gestión de solicitudes de servicios de limpieza especializada, específicamente limpieza de vidrios y limpieza de tapices.

El sistema permite registrar contratantes, administrar órdenes de limpieza, controlar sus estados y calcular automáticamente el valor de cada servicio según sus características.

El proyecto busca aplicar los conocimientos adquiridos durante el semestre en programación orientada a objetos, arquitectura MVC, persistencia de datos y diseño de bases de datos relacionales.

## 2. Tecnologías utilizadas

| Tecnología | Finalidad |
|---|---|
| Java 21 | Lenguaje de programación |
| JavaFX 21.0.6 | Desarrollo de interfaces gráficas |
| FXML | Definición de vistas |
| Scene Builder | Diseño de interfaces gráficas |
| CSS | Personalización visual |
| Maven | Gestión de dependencias |
| MySQL | Motor de base de datos |
| JDBC | Comunicación entre Java y MySQL |
| IntelliJ IDEA | Entorno de desarrollo |
| Oracle SQL Developer Data Modeler | Modelado de base de datos |
| MySQL Workbench | Implementación y administración de la base de datos |
| Git y GitHub | Control de versiones y trabajo colaborativo |

## 3. Arquitectura del sistema

El proyecto contempla la implementación de la arquitectura Modelo-Vista-Controlador (MVC), complementada con los patrones DAO y Repository.

Esta arquitectura permite separar las responsabilidades de cada componente, facilitando el mantenimiento, la organización y la integración del sistema.

- **Modelo:** representa las entidades y la lógica del negocio.
- **Vista:** presenta la información mediante FXML y CSS.
- **Controlador:** gestiona los eventos de la interfaz gráfica.
- **Repository:** centraliza las operaciones y reglas de negocio.
- **DAO:** gestiona el acceso y la persistencia de los datos.
- **Conexión:** centraliza los parámetros de acceso a MySQL mediante JDBC y proporciona métodos de apertura y cierre de conexiones.

Los controladores se comunican exclusivamente con el Repository para realizar operaciones de negocio y persistencia, sin acceder directamente a los DAO ni ejecutar instrucciones SQL.

La clase `App.java` inicializa el Repository con las implementaciones DAO de MySQL y lo entrega al controlador principal. Ambos controladores utilizan la misma instancia del Repository.

El `MainController` administra la tabla de solicitudes, la búsqueda en tiempo real, la apertura del formulario y la eliminación de registros. El `SolicitudController` se encarga del registro y la edición de solicitudes, la selección o creación de contratantes y la validación de los datos ingresados.

La clase abstracta `OrdenLimpieza` contiene los atributos comunes de las solicitudes. Las clases `LimpiezaVidrios` y `LimpiezaTapices` heredan de ella, incorporan sus atributos específicos y redefinen el método `calcularValor()`.

Ambas clases implementan la interfaz `Resumible`, cuyo método `obtenerResumen()` entrega una descripción de la solicitud con sus datos generales y específicos. Los constructores de las clases hijas utilizan `super()` para inicializar los atributos heredados.

El flujo de las operaciones es el siguiente:

Vista FXML → Controlador → Repository → DAO → Base de datos MySQL.

Una vez realizada la operación de persistencia, se actualiza la información presentada en la tabla.

## 4. Estructura del proyecto

    RutaLimpia/
    ├── docs/
    │   ├── modelo-logico.png
    │   └── modelo-relacional.png
    ├── sql/
    │   ├── rutalimpia.sql
    │   └── usuario.sql
    ├── src/
    │   └── main/
    │       ├── java/
    │       │   ├── app/
    │       │   │   └── App.java
    │       │   ├── conexion/
    │       │   │   └── ConexionBD.java
    │       │   ├── controller/
    │       │   │   ├── MainController.java
    │       │   │   └── SolicitudController.java
    │       │   ├── dao/
    │       │   │   ├── ContratanteDao.java
    │       │   │   ├── ContratanteMySQLDAO.java
    │       │   │   ├── OrdenLimpiezaDAO.java
    │       │   │   ├── OrdenLimpiezaMySQLDAO.java
    │       │   │   └── PersistenciaException.java
    │       │   ├── model/
    │       │   │   ├── Contratante.java
    │       │   │   ├── OrdenLimpieza.java
    │       │   │   ├── LimpiezaVidrios.java
    │       │   │   ├── LimpiezaTapices.java
    │       │   │   ├── Resumible.java
    │       │   │   └── LimiteSolicitudesException.java
    │       │   └── repository/
    │       │       └── RutaLimpiaRepository.java
    │       └── resources/
    │           ├── view/
    │           │   ├── main-view.fxml
    │           │   └── solicitud.fxml
    │           └── css/
    │               └── estilos.css
    ├── pom.xml
    ├── .gitignore
    └── README.md

## 5. Base de datos

La base de datos fue diseñada utilizando Oracle SQL Developer Data Modeler e implementada posteriormente en MySQL Workbench.

El diseño contempla cuatro tablas relacionadas que permiten representar las entidades del negocio y la estructura de herencia definida en los requisitos del sistema.

### 5.1. Modelo Entidad-Relación (MER)

![Modelo lógico de RutaLimpia](docs/modelo-logico.png)

El modelo lógico identifica las entidades, sus atributos, identificadores, relaciones y especializaciones.

Las entidades definidas son:

- CONTRATANTE
- ORDEN_LIMPIEZA
- LIMPIEZA_VIDRIOS
- LIMPIEZA_TAPICES

### 5.2. Modelo relacional

![Modelo relacional de RutaLimpia](docs/modelo-relacional.png)

El modelo relacional representa la transformación de las entidades del modelo lógico en tablas, incorporando claves primarias y foráneas para establecer la integridad referencial.

### 5.3. Descripción de las tablas

| Tabla | Descripción |
|---|---|
| contratante | Almacena la información de los contratantes. |
| orden_limpieza | Contiene los atributos comunes de todas las órdenes de limpieza. |
| limpieza_vidrios | Almacena los atributos específicos de la limpieza de vidrios. |
| limpieza_tapices | Almacena los atributos específicos de la limpieza de tapices. |

### 5.4. Relaciones entre las entidades

#### Contratante y OrdenLimpieza

Existe una relación de uno a muchos (1:N), debido a que un contratante puede solicitar múltiples servicios de limpieza, mientras que cada orden debe pertenecer a un único contratante.

De acuerdo con la variante R2, cada contratante podrá tener un máximo de cinco solicitudes, independientemente de sus estados.

#### OrdenLimpieza y sus especializaciones

Se establece una relación de generalización y especialización entre OrdenLimpieza y sus dos subtipos: LimpiezaVidrios y LimpiezaTapices.

La especialización es total y disjunta, puesto que toda orden debe pertenecer a uno de los dos tipos de limpieza y no puede pertenecer simultáneamente a ambos.

Para representar esta herencia en el modelo relacional, se utilizó una tabla principal para los atributos comunes y dos tablas especializadas para los atributos particulares.

Las tablas especializadas utilizan el código de la orden como clave primaria y, simultáneamente, como clave foránea hacia la tabla orden_limpieza.

El atributo tipo permite identificar la especialización correspondiente a cada orden.

## 6. Normalización de la base de datos

El modelo relacional fue diseñado considerando las tres primeras formas normales, con el objetivo de reducir la redundancia de datos, evitar anomalías y facilitar el mantenimiento de la información.

### 6.1. Primera Forma Normal (1FN)

El modelo cumple con la primera forma normal porque todos sus atributos contienen valores atómicos, es decir, cada campo almacena un único valor.

No existen grupos repetitivos ni listas de solicitudes almacenadas dentro de un mismo atributo.

Cada orden de limpieza se registra de manera independiente y posee un código único que permite identificarla.

### 6.2. Segunda Forma Normal (2FN)

El modelo cumple con la segunda forma normal porque cumple previamente con la primera forma normal y todos los atributos no clave dependen completamente de sus respectivas claves.

Las cuatro tablas poseen claves primarias simples, por lo que no existen dependencias parciales respecto de las claves candidatas identificadas.

Las dependencias funcionales del modelo son:

| Tabla | Determinante | Atributos dependientes |
|---|---|---|
| contratante | codigo | nombre, correo |
| orden_limpieza | codigo | descripcion, cantidad_visitas, estado, tipo, contratante_codigo |
| limpieza_vidrios | codigo | metros_cuadrados, acceso |
| limpieza_tapices | codigo | material, tratamiento |

### 6.3. Tercera Forma Normal (3FN)

El modelo cumple con la tercera forma normal porque cumple con la segunda forma normal y no presenta dependencias transitivas indebidas entre los atributos no clave, según las dependencias funcionales identificadas en el negocio.

Los datos del contratante, como su nombre y correo electrónico, se almacenan únicamente en la tabla contratante.

La tabla orden_limpieza contiene solamente el código del contratante como clave foránea, evitando repetir sus datos personales en cada solicitud.

Asimismo, los atributos comunes de los servicios se almacenan en orden_limpieza, mientras que los atributos específicos se mantienen en sus respectivas tablas especializadas.

El valor de los servicios no se almacena directamente, ya que corresponde a un dato calculado a partir de las características de cada orden.

Esta decisión evita redundancias e inconsistencias cuando se modifican los atributos utilizados en el cálculo.

## 7. Integridad de los datos

La implementación de la base de datos incorpora las siguientes restricciones:

- **PRIMARY KEY:** identificación única de los registros.
- **FOREIGN KEY:** integridad referencial entre las tablas.
- **NOT NULL:** obligatoriedad de los atributos.
- **CHECK:** validación de longitud mediante LENGTH, rangos mediante BETWEEN y valores permitidos mediante IN.
- **DEFAULT:** asignación del estado inicial Pendiente cuando no se especifica un estado al insertar una orden.

Las claves foráneas impiden eliminar registros que tengan otros registros asociados.

Para eliminar una orden de limpieza, el DAO elimina primero el registro de su tabla especializada y luego el registro de orden_limpieza.

Ambas operaciones se realizan en una misma transacción para mantener la integridad de los datos.

### 7.1. Validaciones en Java

Las restricciones SQL se complementan con las validaciones implementadas en el formulario, los métodos del modelo y el Repository de Java. El formulario comprueba los datos ingresados antes de crear y guardar las solicitudes:

- Formato completo de los códigos ENT-0000 y LIM-0000.
- Formato del correo electrónico.
- Unicidad de los códigos de contratantes y solicitudes.
- Campos obligatorios que no estén vacíos ni contengan solo espacios.
- Cantidad de visitas entre 1 y 100.
- Superficie de limpieza de vidrios entre 1 y 500 metros cuadrados.
- Selección de acceso, material y tratamiento según el tipo de servicio.
- Código de la orden inmutable después del registro.
- Estado inicial Pendiente para las solicitudes nuevas.
- Máximo de cinco solicitudes por contratante, según la variante R2.
- Correspondencia entre el tipo de orden y su registro especializado.

La base de datos verifica la longitud en bytes de los códigos mediante LENGTH y su unicidad mediante PRIMARY KEY, pero no comprueba por sí sola el formato completo de los códigos ni del correo electrónico.

Las reglas de negocio y las operaciones que afectan a varias tablas se gestionan desde Java y la persistencia.

Al registrar un contratante nuevo, se deshabilita temporalmente la selección de contratantes existentes. Al cancelar ese registro, la selección vuelve a habilitarse. El formulario solo procesa los campos específicos del tipo de limpieza elegido.

## 8. Reglas de negocio

### 8.1. Variante R2

Cada contratante puede tener un máximo de cinco solicitudes de limpieza en total.

Las órdenes pendientes, en proceso y finalizadas se consideran dentro de este límite.

El Repository comprueba la cantidad de solicitudes asociadas al contratante al registrar una orden y al modificar su contratante. Cuando se intenta superar la cantidad permitida, rechaza la operación mediante `LimiteSolicitudesException`. El controlador captura esta excepción y muestra un mensaje al usuario sin cerrar el formulario.

### 8.2. Limpieza de vidrios

El valor del servicio se calcula considerando la cantidad de visitas, los metros cuadrados y el tipo de acceso.

| Acceso | Tarifa por metro cuadrado |
|---|---:|
| Normal | $50 |
| Especial | $150 |

**Fórmula:**

Valor = cantidad de visitas × metros cuadrados × tarifa

### 8.3. Limpieza de tapices

El valor del servicio se calcula considerando la cantidad de visitas, el material y el tratamiento seleccionado.

| Material | Tarifa |
|---|---:|
| Tela | $2.000 |
| Cuero | $3.500 |

| Tratamiento | Recargo |
|---|---:|
| Normal | $0 |
| Profundo | $500 |

**Fórmula:**

Valor = cantidad de visitas × (tarifa del material + recargo)

### 8.4. Variante I1

Se implementó un tema visual propio mediante la hoja de estilos `estilos.css`, utilizando una paleta de colores acorde al contexto de los servicios de limpieza de RutaLimpia.

La hoja de estilos se aplica tanto a la ventana principal como al formulario de solicitudes.

## 9. Implementación de la base de datos

Los scripts SQL se organizan en la carpeta `sql/`:

- [usuario.sql](sql/usuario.sql): creación de la base de datos, usuario de trabajo y asignación de permisos.
- [rutalimpia.sql](sql/rutalimpia.sql): creación de las tablas, restricciones, relaciones y registros de prueba.

El script rutalimpia.sql contiene las instrucciones necesarias para crear la base de datos si no existe, definir las cuatro tablas y sus restricciones, insertar registros ficticios y consultar la información.

### 9.1. Instrucciones de instalación

1. Abrir MySQL Workbench y conectarse con un usuario administrador.
2. Abrir el archivo `usuario.sql`.
3. Configurar una contraseña local para el usuario `alumno_java_rutalimpia`.
4. Ejecutar el script y comprobar los permisos mediante SHOW GRANTS.
5. Abrir y ejecutar el archivo `rutalimpia.sql` sobre la base de datos vacía, con autocommit activo.
6. Verificar la creación de las cuatro tablas y sus registros mediante las consultas SELECT incluidas al final del script.
7. Crear un perfil de conexión en MySQL Workbench para el usuario de la aplicación.
8. Comprobar el acceso del usuario a la base de datos rutalimpia.
9. Configurar los parámetros de conexión correspondientes en la clase ConexionBD.java.

El script de tablas y registros se ejecuta una sola vez sobre una base vacía. Si se vuelve a ejecutar con los registros existentes, las inserciones pueden generar errores de claves primarias duplicadas.

### 9.2. Usuario y permisos

El usuario `alumno_java_rutalimpia` cuenta con los permisos necesarios para realizar las operaciones CRUD sobre la base de datos.

| Permiso | Operación |
|---|---|
| SELECT | Consultar registros |
| INSERT | Insertar registros |
| UPDATE | Actualizar registros |
| DELETE | Eliminar registros |

### 9.3. Conexión JDBC

La clase `ConexionBD.java`, ubicada en el paquete `conexion`, centraliza los parámetros de conexión a MySQL.

| Parámetro | Configuración |
|---|---|
| Servidor | localhost |
| Puerto | 3306 |
| Base de datos | rutalimpia |
| Usuario | alumno_java_rutalimpia |
| Contraseña | Configuración local |

La clase utiliza DriverManager para establecer la comunicación entre Java y MySQL mediante JDBC.

Los parámetros de conexión se encuentran definidos como constantes privadas dentro de la clase.

Se implementaron los siguientes métodos:

- `getConnection()`: obtiene una conexión a MySQL mediante DriverManager.
- `cerrarConexion(Connection conexion)`: permite cerrar explícitamente una conexión existente, comprobando previamente que no sea nula.

Ambos métodos declaran SQLException para permitir la gestión de excepciones relacionadas con la base de datos.

Los DAO utilizan `try-with-resources` para liberar los recursos Connection, PreparedStatement y ResultSet al finalizar las operaciones correspondientes.

La integración con los DAO se encuentra implementada. Se comprobó la conexión con MySQL al iniciar la aplicación y realizar operaciones de consulta, registro, actualización y eliminación.

Las credenciales reales deben mantenerse fuera del repositorio. Los archivos publicados deben contener únicamente valores de ejemplo para la contraseña, que cada integrante configurará localmente.

### 9.4. Registros de prueba

La base de datos contiene inicialmente tres contratantes y seis órdenes de limpieza.

| Tabla | Cantidad de registros |
|---|---:|
| contratante | 3 |
| orden_limpieza | 6 |
| limpieza_vidrios | 3 |
| limpieza_tapices | 3 |

La distribución inicial de las solicitudes es la siguiente:

| Contratante | Código | Cantidad de solicitudes |
|---|---|---:|
| Camila Torres | ENT-0001 | 5 |
| Diego Morales | ENT-0002 | 1 |
| Valentina Soto | ENT-0003 | 0 |

Los registros fueron diseñados para facilitar las pruebas de los distintos servicios, estados y de la variante R2.

### 9.5. Implementación de DAO y Repository

La persistencia de los datos se realiza exclusivamente mediante MySQL. Las implementaciones anteriores basadas en archivos JSON fueron eliminadas del proyecto.

| Clase o interfaz | Responsabilidad |
|---|---|
| ContratanteDao | Define el contrato de persistencia de contratantes. |
| ContratanteMySQLDAO | Implementa las operaciones CRUD de contratantes mediante JDBC. |
| OrdenLimpiezaDAO | Define el contrato de persistencia de solicitudes. |
| OrdenLimpiezaMySQLDAO | Implementa las operaciones CRUD de solicitudes y sus especializaciones mediante JDBC. |
| RutaLimpiaRepository | Centraliza las operaciones y aplica las reglas de negocio. |
| PersistenciaException | Permite comunicar errores relacionados con la persistencia. |
| LimiteSolicitudesException | Permite informar que un contratante alcanzó el límite de solicitudes definido en R2. |

Las operaciones SQL utilizan PreparedStatement para asignar los parámetros de las consultas. Las inserciones, actualizaciones y eliminaciones de órdenes que afectan a la tabla principal y sus tablas especializadas se realizan mediante transacciones, utilizando commit cuando la operación se completa y rollback cuando ocurre un error.

### 9.6. Ejecución de la aplicación

Para ejecutar RutaLimpia se requiere tener instalado Java 21, Maven y MySQL, además de haber realizado la configuración indicada en la sección 9.1.

Desde la carpeta raíz del proyecto, donde se encuentra el archivo `pom.xml`, ejecutar:

```bash
mvn clean javafx:run
```

Al iniciar la aplicación, se recuperan los contratantes y las solicitudes almacenadas en MySQL. La ventana principal muestra el código, tipo de limpieza, contratante, estado y valor calculado de cada solicitud.

## 10. Trabajo colaborativo

El desarrollo del proyecto se organiza mediante ramas independientes de Git.

| Rama | Responsabilidad |
|---|---|
| main | Integración del proyecto |
| base-datos | Diseño, implementación y documentación de la base de datos |
| desarrollo-java | Desarrollo del modelo, persistencia e interfaz gráfica |

Los avances se integran de manera coordinada en la rama main.

## 11. Estado del proyecto

- [x] Configuración del proyecto Maven.
- [x] Configuración del repositorio GitHub.
- [x] Diseño del modelo lógico.
- [x] Diseño del modelo relacional.
- [x] Normalización hasta 3FN.
- [x] Creación de la base de datos MySQL.
- [x] Creación del usuario de trabajo.
- [x] Asignación de permisos CRUD.
- [x] Definición de restricciones SQL.
- [x] Inserción de registros de prueba.
- [x] Actualización y simplificación de los scripts SQL.
- [x] Creación de la clase ConexionBD.
- [x] Implementación del método de apertura de conexión.
- [x] Implementación del método de cierre de conexión.
- [x] Integración del modelo Java.
- [x] Implementación de los DAO concretos.
- [x] Implementación del Repository.
- [x] Integración de la conexión JDBC con los DAO.
- [x] Implementación de la regla R2.
- [x] Desarrollo de interfaces gráficas.
- [x] Implementación del MainController y SolicitudController.
- [x] Implementación del tema visual correspondiente a la variante I1.
- [x] Integración de la aplicación con MySQL.
- [x] Eliminación de los DAO de archivos JSON.
- [x] Implementación de las validaciones de los formularios.
- [x] Ajuste de los constructores de la clase abstracta y sus clases hijas.
- [x] Implementación de la interfaz Resumible y actualización de los métodos obtenerResumen().
- [x] Implementación y manejo de LimiteSolicitudesException.
- [x] Ajuste de la selección de contratantes en el formulario.
