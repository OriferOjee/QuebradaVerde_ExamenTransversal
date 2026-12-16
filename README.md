# Quebrada Verde

Proyecto desarrollado para la Evaluación Final Transversal de la asignatura DSY1102 - Desarrollo Orientado a Objetos.

## Integrantes

- Tomás Orellana Salas
- Orifer Ojeda

## Descripción

Aplicación de escritorio que permite gestionar las actividades del Centro de Educación Ambiental Quebrada Verde, considerando visitas guiadas y talleres asociados a establecimientos o agrupaciones.

El sistema permite registrar, consultar, modificar y eliminar actividades, calcular su valor según sus características y mantener la información almacenada en una base de datos Oracle.

## Tecnologías utilizadas

- Java 17
- JavaFX 21.0.5
- Maven
- Oracle Database XE 21c
- JDBC
- FXML
- CSS
- Git y GitHub

## Funcionalidades

- Registro de visitas guiadas y talleres.
- Registro de establecimientos y agrupaciones.
- Visualización de actividades mediante una tabla.
- Búsqueda en tiempo real por código o nombre del establecimiento.
- Filtrado por tipo de actividad.
- Edición de actividades.
- Eliminación con confirmación.
- Validación de campos obligatorios y rangos numéricos.
- Control de códigos duplicados.
- Cálculo del valor de las actividades.
- Control de estados y descuentos.
- Persistencia de datos en Oracle.

## Estructura del proyecto

El proyecto utiliza el patrón Modelo-Vista-Controlador (MVC), junto con DAO y Repository para el acceso y gestión de los datos.

| Componente | Descripción |
|---|---|
| modelo | Clases, interfaces y enumeraciones que representan las entidades del sistema. |
| vista | Archivos FXML que definen las interfaces gráficas. |
| controlador | Gestión de eventos e interacción entre las vistas y el Repository. |
| dao | Conexión y ejecución de consultas SQL mediante JDBC. |
| repository | Gestión de operaciones, validaciones y reglas de negocio. |
| excepciones | Manejo de excepciones personalizadas. |
| css | Estilos de la interfaz gráfica. |
| sql | Scripts de creación del usuario, tablas y datos iniciales. |
| docs | Documentación del proyecto. |

## Programación orientada a objetos

La clase abstracta `ActividadAmbiental` contiene los atributos y comportamientos comunes de las actividades.

Las clases `VisitaGuiada` y `Taller` heredan de esta clase e implementan su propia lógica de cálculo mediante el método `calcularValor()`, definido en la interfaz `IValorizable`.

Cada actividad se encuentra asociada a un establecimiento o agrupación, permitiendo que un mismo establecimiento registre varias actividades.

## Configuración de la base de datos

El proyecto utiliza Oracle Database XE con la siguiente configuración de conexión.

| Parámetro | Valor |
|---|---|
| Host | localhost |
| Puerto | 1521 |
| Servicio | XEPDB1 |
| Usuario | quebrada |

### Creación de la base de datos

Para realizar la configuración inicial, ejecutar los scripts ubicados en la carpeta `sql` en el siguiente orden:

1. `01_crear_usuario.sql`: ejecutar desde SQL*Plus con permisos de administrador para crear el usuario y asignar los permisos necesarios.
2. `02_tablas.sql`: ejecutar desde el usuario `quebrada`, conectado al servicio XEPDB1, para crear las tablas, restricciones y datos de prueba.

El segundo script incorpora tres establecimientos y cuatro actividades ficticias para comprobar el funcionamiento inicial del sistema.

Estos scripts solo deben ejecutarse durante la configuración inicial de una base de datos nueva.

### Configuración de la contraseña

La contraseña de conexión se obtiene mediante la variable de entorno `QUEBRADA_CLAVE`.

En IntelliJ IDEA se puede configurar desde:

1. Run.
2. Edit Configurations.
3. Seleccionar la configuración de ejecución de Lanzador.
4. Environment variables.
5. Agregar la variable `QUEBRADA_CLAVE` con la contraseña definida al crear el usuario.

La contraseña debe mantenerse fuera del código fuente y del repositorio.

## Ejecución del proyecto

### Desde IntelliJ IDEA

1. Clonar el repositorio.
2. Abrir la carpeta del proyecto que contiene el archivo `pom.xml`.
3. Configurar el JDK 17.
4. Cargar las dependencias de Maven.
5. Verificar que el servicio de Oracle se encuentre disponible.
6. Configurar la variable de entorno `QUEBRADA_CLAVE`.
7. Ejecutar la clase `Lanzador.java`.

### Desde Maven

Con la variable de entorno configurada y desde la carpeta raíz del proyecto, ejecutar:

```bash
mvn clean compile
```

Posteriormente, iniciar la aplicación con:

```bash
mvn javafx:run
```

## Base de datos

El sistema utiliza dos tablas principales:

- `ESTABLECIMIENTO`: almacena los datos de los establecimientos y agrupaciones.
- `ACTIVIDAD`: almacena los datos generales y específicos de las visitas guiadas y talleres.

Ambas tablas se relacionan mediante una clave foránea, estableciendo una relación de uno a muchos.

Las operaciones de registro, consulta, modificación y eliminación se realizan mediante sentencias SQL parametrizadas.

## Documentación

- [Modelo entidad-relación](docs/MER.md)
- [Pruebas funcionales](docs/PRUEBAS.md)
- [Scripts de base de datos](sql/)

## Repositorio

https://github.com/OriferOjee/QuebradaVerde_ExamenTransversal