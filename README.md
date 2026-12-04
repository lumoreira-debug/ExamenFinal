
# ExamenFinal RutaLimpia

Examen final de desarrollo orientado a objetos.

## 1. Descripción del proyecto

RutaLimpia es una aplicación de escritorio orientada a la gestión de solicitudes de servicios de limpieza especializada, específicamente limpieza de vidrios y limpieza de tapices.

El sistema permitirá registrar contratantes, administrar órdenes de limpieza, controlar sus estados y calcular automáticamente el valor de cada servicio según sus características.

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

Los controladores deberán comunicarse exclusivamente con el Repository para realizar operaciones de negocio y persistencia, sin acceder directamente a los DAO ni ejecutar instrucciones SQL.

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
    │       │   ├── conexion/
    │       │   │   └── ConexionBD.java
    │       │   ├── controller/
    │       │   ├── dao/
    │       │   ├── model/
    │       │   └── repository/
    │       └── resources/
    │           ├── view/
    │           └── css/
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

Para eliminar una orden de limpieza, el DAO deberá eliminar primero el registro de su tabla especializada y luego el registro de orden_limpieza.

Ambas operaciones deberán realizarse en una misma transacción para mantener la integridad de los datos.

### 7.1. Validaciones en Java

Las restricciones SQL se complementarán con las validaciones del modelo y de la persistencia en Java:

- Formato completo de los códigos ENT-0000 y LIM-0000.
- Formato del correo electrónico.
- Campos obligatorios que no estén vacíos ni contengan solo espacios.
- Código de la orden inmutable después del registro.
- Estado inicial Pendiente para las solicitudes nuevas.
- Máximo de cinco solicitudes por contratante, según la variante R2.
- Correspondencia entre el tipo de orden y su registro especializado.

La base de datos verifica la longitud en bytes de los códigos mediante LENGTH y su unicidad mediante PRIMARY KEY, pero no comprueba por sí sola el formato completo de los códigos ni del correo electrónico.

Las reglas de negocio y las operaciones que afectan a varias tablas deberán garantizarse desde Java y la persistencia.

## 8. Reglas de negocio

### 8.1. Variante R2

Cada contratante podrá tener un máximo de cinco solicitudes de limpieza en total.

Las órdenes pendientes, en proceso y finalizadas serán consideradas dentro de este límite.

Cuando se intente superar la cantidad permitida, el sistema deberá rechazar la operación mediante una excepción descriptiva.

### 8.2. Limpieza de vidrios

El valor del servicio se calculará considerando la cantidad de visitas, los metros cuadrados y el tipo de acceso.

| Acceso | Tarifa por metro cuadrado |
|---|---:|
| Normal | $50 |
| Especial | $150 |

**Fórmula:**

Valor = cantidad de visitas × metros cuadrados × tarifa

### 8.3. Limpieza de tapices

El valor del servicio se calculará considerando la cantidad de visitas, el material y el tratamiento seleccionado.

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

Este usuario se utilizará exclusivamente para la conexión de la aplicación con MySQL.

La creación y modificación de las tablas se realiza mediante una conexión administrativa.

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

Los DAO deberán liberar los recursos Connection, PreparedStatement y ResultSet al finalizar cada operación.

Las pruebas de apertura y cierre de la conexión JDBC y su integración con los DAO se encuentran pendientes.

Las credenciales reales deben mantenerse fuera del repositorio. Los archivos publicados deben contener únicamente valores de ejemplo para la contraseña, que cada integrante configurará localmente.

### 9.4. Registros de prueba

La base de datos contiene inicialmente tres contratantes y seis órdenes de limpieza.

| Tabla | Cantidad de registros |
|---|---:|
| contratante | 3 |
| orden_limpieza | 6 |
| limpieza_vidrios | 3 |
| limpieza_tapices | 3 |

La distribución de las solicitudes es la siguiente:

| Contratante | Código | Cantidad de solicitudes |
|---|---|---:|
| Camila Torres | ENT-0001 | 5 |
| Diego Morales | ENT-0002 | 1 |
| Valentina Soto | ENT-0003 | 0 |

Los registros fueron diseñados para facilitar las pruebas de los distintos servicios, estados y de la variante R2.

## 10. Trabajo colaborativo

El desarrollo del proyecto se organiza mediante ramas independientes de Git.

| Rama | Responsabilidad |
|---|---|
| main | Integración del proyecto |
| base-datos | Diseño, implementación y documentación de la base de datos |
| desarrollo-java | Desarrollo del modelo, persistencia e interfaz gráfica |

Cada integrante trabaja desde su respectiva rama, realizando commits descriptivos que permitan identificar los cambios efectuados durante el desarrollo.

Los avances se integrarán de manera coordinada en la rama main.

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
- [ ] Pruebas completas de integridad.
- [ ] Pruebas de apertura y cierre de la conexión JDBC.
- [ ] Integración del modelo Java.
- [ ] Implementación de los DAO concretos.
- [ ] Implementación del Repository.
- [ ] Integración de la conexión JDBC con los DAO.
- [ ] Implementación de la regla R2.
- [ ] Desarrollo de interfaces gráficas.
- [ ] Implementación del tema visual correspondiente a la variante I1.
- [ ] Pruebas generales del sistema.
