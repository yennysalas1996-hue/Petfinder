# Evidencia GA7-220501096-AA2-EV01
## Codificación de módulos del software — Petfinder

**Aprendiz:** Yenny Salas
**Programa:** Análisis y Desarrollo de Software
**Proyecto:** Petfinder — sistema de gestión de adopciones de mascotas
**Repositorio:** https://github.com/yennysalas1996-hue/Petfinder

---

## 1. Cumplimiento de los elementos solicitados

| Requerimiento de la evidencia | Implementación en el proyecto |
|---|---|
| Codificación del módulo del proyecto | Módulo completo de gestión de mascotas, adoptantes y solicitudes de adopción. |
| Conexión a base de datos por medio de JDBC | `com.petfinder.conexion.ConexionBD` con `DriverManager`, `mysql-connector-j` y `PreparedStatement`. |
| Artefactos previos (diagrama de clases, casos de uso, historias de usuario, diseños, prototipos) | El modelo de clases (`Mascota`, `Adoptante`, `SolicitudAdopcion`) y los tres módulos de la interfaz reflejan los artefactos de análisis y diseño del proyecto. |
| Proyecto creado con herramientas de versionamiento | Repositorio Git publicado en GitHub, con historial de commits. |
| Estándares de codificación | Ver sección 3. |
| Inserción | `insertar(...)` en los tres DAO y botón **Insertar** en cada pestaña. |
| Consulta | `listar()` y `buscarPorId(...)` en los tres DAO y tablas de la interfaz. |
| Actualización | `actualizar(...)` en los tres DAO y botón **Actualizar**. |
| Eliminación | `eliminar(...)` en los tres DAO y botón **Eliminar**. |

---

## 2. Arquitectura por capas

```
┌─────────────────────────────────────────────┐
│  vista      VentanaPrincipal, Paneles Swing │
├─────────────────────────────────────────────┤
│  dao        MascotaDAO, AdoptanteDAO,       │
│             SolicitudAdopcionDAO            │
├─────────────────────────────────────────────┤
│  modelo     Mascota, Adoptante,             │
│             SolicitudAdopcion, enums        │
├─────────────────────────────────────────────┤
│  conexion   ConexionBD (JDBC / Singleton)   │
└─────────────────────────────────────────────┘
                     │
                     ▼
              MySQL 8.0 — petfinder_db
```

La interfaz nunca ejecuta SQL: delega en los DAO, que a su vez obtienen la conexión
desde `ConexionBD`. Esto aplica el principio de responsabilidad única y facilita el
mantenimiento.

---

## 3. Estándares de codificación

| Elemento | Convención aplicada | Ejemplo |
|---|---|---|
| Paquetes | minúsculas, dominio invertido | `com.petfinder.dao` |
| Clases | PascalCase, sustantivo singular | `AdoptanteDAO` |
| Interfaces | PascalCase, adjetivo o sustantivo | `PanelRecargable` |
| Métodos | camelCase, verbo + objeto | `buscarPorId`, `obtenerConexion` |
| Variables | camelCase, sin abreviaturas | `idMascota`, `fechaSolicitud` |
| Constantes | MAYÚSCULAS con guion bajo | `INSERTAR`, `LISTAR` |
| Enumeraciones | MAYÚSCULAS | `EstadoSolicitud.PENDIENTE` |

Buenas prácticas adicionales:

- `PreparedStatement` en todas las sentencias para prevenir inyección SQL.
- `try-with-resources` para cerrar `Connection`, `PreparedStatement` y `ResultSet`.
- Validación de datos en la capa de vista antes de persistir.
- Excepciones `SQLException` capturadas y presentadas con mensajes comprensibles.
- Javadoc en clases y métodos públicos.

---

## 4. Modelo de datos

### Tabla `mascota`

| Campo | Tipo | Restricción |
|---|---|---|
| id_mascota | INT | PK, AUTO_INCREMENT |
| nombre | VARCHAR(60) | NOT NULL |
| especie | ENUM | NOT NULL |
| raza | VARCHAR(60) | NULL |
| edad_meses | INT | NULL |
| sexo | ENUM | NOT NULL |
| estado | ENUM | NOT NULL, DEFAULT 'DISPONIBLE' |
| descripcion | VARCHAR(255) | NULL |
| fecha_ingreso | DATE | NOT NULL |

### Tabla `adoptante`

| Campo | Tipo | Restricción |
|---|---|---|
| id_adoptante | INT | PK, AUTO_INCREMENT |
| documento | VARCHAR(20) | NOT NULL, UNIQUE |
| nombres | VARCHAR(80) | NOT NULL |
| apellidos | VARCHAR(80) | NOT NULL |
| telefono | VARCHAR(20) | NULL |
| correo | VARCHAR(120) | NULL |
| direccion | VARCHAR(150) | NULL |
| fecha_registro | DATE | NOT NULL |

### Tabla `solicitud_adopcion`

| Campo | Tipo | Restricción |
|---|---|---|
| id_solicitud | INT | PK, AUTO_INCREMENT |
| id_mascota | INT | FK → mascota |
| id_adoptante | INT | FK → adoptante |
| fecha_solicitud | DATE | NOT NULL |
| estado | ENUM | NOT NULL, DEFAULT 'PENDIENTE' |
| observaciones | VARCHAR(255) | NULL |

---

## 5. Pruebas

| Prueba | Tipo | Resultado |
|---|---|---|
| `MascotaTest` (3 casos) | Unitaria | Aprobada |
| `MascotaDAOTest` | Integración — CRUD de mascotas | Aprobada |
| `AdoptanteDAOTest` | Integración — CRUD de adoptantes | Aprobada |
| `SolicitudAdopcionDAOTest` | Integración — CRUD de solicitudes | Aprobada |

Ejecución:

```bash
mvn test
```

Resultado obtenido:

```
Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

---

## 6. Instrucciones de ejecución

1. Ejecutar `database/petfinder_db.sql` en MySQL 8.0.
2. Configurar usuario y contraseña en `src/main/resources/db.properties`.
3. Abrir el proyecto en Apache NetBeans IDE 19 (`File > Open Project`).
4. Ejecutar con `Run > Run Project (F6)`.

---

## 7. Entregables

- Archivos del proyecto (código fuente, `pom.xml`, script SQL, documentación).
- `ENLACE_REPOSITORIO.txt` con la URL del repositorio en GitHub.
- Carpeta comprimida `YENNYSALAS GA7-220501096-AA2-EV01`.
