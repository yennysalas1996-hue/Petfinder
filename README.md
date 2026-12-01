# Petfinder

Sistema de gestión de adopciones de mascotas desarrollado en **Java 17** con **Maven**,
interfaz gráfica **Swing** y persistencia en **MySQL** mediante **JDBC**.

Proyecto de la evidencia **GA7-220501096-AA2-EV01 – Codificación de módulos del software**.

---

## 1. Descripción

Petfinder permite administrar el proceso básico de adopción de mascotas:

- Registro, consulta, actualización y eliminación de **mascotas**.
- Registro, consulta, actualización y eliminación de **adoptantes**.
- Registro, consulta, actualización y eliminación de **solicitudes de adopción**,
  que relacionan una mascota con un adoptante.

Cada módulo implementa las cuatro operaciones de un CRUD completo sobre la base de datos.

---

## 2. Tecnologías utilizadas

| Elemento | Versión |
|---|---|
| Java (JDK) | 17 |
| Apache NetBeans IDE | 19 |
| Maven | 3.8 o superior (incluido en NetBeans 19) |
| MySQL Server | 8.0 |
| Driver JDBC | mysql-connector-j 8.4.0 |
| Pruebas | JUnit 5 (Jupiter) 5.10.2 |

---

## 3. Estructura del proyecto

```
Petfinder/
├── database/
│   └── petfinder_db.sql              # Script de creación de la base de datos
├── src/
│   ├── main/
│   │   ├── java/com/petfinder/
│   │   │   ├── conexion/
│   │   │   │   └── ConexionBD.java   # Conexión JDBC (Singleton)
│   │   │   ├── dao/
│   │   │   │   ├── MascotaDAO.java
│   │   │   │   ├── AdoptanteDAO.java
│   │   │   │   └── SolicitudAdopcionDAO.java
│   │   │   ├── modelo/
│   │   │   │   ├── Mascota.java
│   │   │   │   ├── Adoptante.java
│   │   │   │   ├── SolicitudAdopcion.java
│   │   │   │   ├── Especie.java
│   │   │   │   ├── Sexo.java
│   │   │   │   ├── EstadoMascota.java
│   │   │   │   └── EstadoSolicitud.java
│   │   │   ├── petfinder/
│   │   │   │   └── Petfinder.java    # Clase principal
│   │   │   └── vista/
│   │   │       ├── VentanaPrincipal.java
│   │   │       ├── PanelMascotas.java
│   │   │       ├── PanelAdoptantes.java
│   │   │       ├── PanelSolicitudes.java
│   │   │       ├── PanelRecargable.java
│   │   │       └── UtilVista.java
│   │   └── resources/
│   │       └── db.properties         # Parámetros de conexión
│   └── test/java/com/petfinder/
│       ├── modelo/MascotaTest.java
│       └── dao/MascotaDAOTest.java
├── .gitignore
├── pom.xml
└── README.md
```

---

## 4. Base de datos

### 4.1 Crear la base de datos

Desde la consola de MySQL o desde MySQL Workbench:

```bash
mysql -u root -p < database/petfinder_db.sql
```

El script crea la base de datos `petfinder_db`, las tablas `mascota`, `adoptante` y
`solicitud_adopcion`, sus llaves foráneas y algunos datos de ejemplo.

### 4.2 Usuario de la aplicación

Se recomienda no usar `root`. El script incluye al final, como comentario, la creación
de un usuario con permisos solo sobre `petfinder_db`:

```sql
CREATE USER 'petfinder_app'@'localhost' IDENTIFIED BY 'Petfinder2026*';
GRANT SELECT, INSERT, UPDATE, DELETE ON petfinder_db.* TO 'petfinder_app'@'localhost';
FLUSH PRIVILEGES;
```

### 4.3 Modelo de datos

```
adoptante (1) ────< solicitud_adopcion >──── (1) mascota
```

- `adoptante`: documento único, nombres, apellidos, teléfono, correo y dirección.
- `mascota`: nombre, especie, raza, edad en meses, sexo, estado y fecha de ingreso.
- `solicitud_adopcion`: mascota, adoptante, fecha, estado y observaciones.

### 4.4 Configurar la conexión

Copie el archivo de ejemplo y ajuste sus datos locales:

```bash
copy src\main\resources\db.properties.example src\main\resources\db.properties
```

Luego edite `src/main/resources/db.properties`:

```properties
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/petfinder_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8
db.usuario=root
db.clave=SU_CONTRASENA
```

> `db.properties` está excluido en `.gitignore` para no publicar credenciales.
> Solo se versiona `db.properties.example`.

También es posible sobrescribir las credenciales con las variables de entorno
`PET_DB_USUARIO` y `PET_DB_CLAVE` sin modificar el archivo.

---

## 5. Ejecución

### Desde Apache NetBeans IDE 19

1. `File > Open Project...` y seleccione la carpeta `Petfinder`.
2. NetBeans reconoce el `pom.xml` como proyecto Maven.
3. Ejecute con `Run > Run Project (F6)`.

### Desde la línea de comandos

```bash
mvn clean compile
mvn exec:java
```

### Pruebas

```bash
mvn test
```

Las pruebas unitarias del modelo siempre se ejecutan. La prueba de integración del
CRUD se ejecuta solo si la base de datos está disponible; de lo contrario se omite.

---

## 6. Funcionalidades

| Módulo | Insertar | Consultar | Actualizar | Eliminar |
|---|---|---|---|---|
| Mascotas | Sí | Sí | Sí | Sí |
| Adoptantes | Sí | Sí | Sí | Sí |
| Solicitudes de adopción | Sí | Sí | Sí | Sí |

La ventana principal organiza los módulos en tres pestañas. Cada pestaña presenta
un formulario, una tabla con los registros y los botones **Insertar**, **Actualizar**,
**Eliminar**, **Limpiar** y **Refrescar**.

---

## 7. Estándares de codificación aplicados

| Elemento | Convención | Ejemplo |
|---|---|---|
| Paquetes | minúsculas, dominio invertido | `com.petfinder.dao` |
| Clases | PascalCase, sustantivos | `MascotaDAO`, `ConexionBD` |
| Métodos | camelCase, verbos | `obtenerConexion()`, `buscarPorId()` |
| Variables | camelCase, descriptivas | `idMascota`, `fechaIngreso` |
| Constantes | MAYÚSCULAS con guion bajo | `INSERTAR`, `BUSCAR_POR_ID` |
| Enumeraciones | MAYÚSCULAS | `EstadoMascota.DISPONIBLE` |

Además se aplican:

- Separación por capas: `modelo`, `conexion`, `dao` y `vista`.
- Uso de `PreparedStatement` para evitar inyección SQL.
- Cierre de recursos con `try-with-resources`.
- Documentación Javadoc en clases y métodos públicos.
- Manejo de excepciones con mensajes claros para el usuario.

---

## 8. Control de versiones

Repositorio en GitHub:

**https://github.com/yennysalas1996-hue/Petfinder**

---

## 9. Autora

**Yenny Salas**
Evidencia GA7-220501096-AA2-EV01
