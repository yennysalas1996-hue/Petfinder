# Petfinder

Aplicación Java (Maven) del proyecto **Petfinder**.

## Requisitos

- JDK 17
- Maven 3.6+

## Estructura

```
src/main/java/com/petfinder/
├── conexion/   # Acceso a la base de datos
├── dao/        # Objetos de acceso a datos
├── modelo/     # Clases del modelo de dominio
├── petfinder/  # Clase principal
└── vista/      # Interfaz de usuario
```

## Compilar y ejecutar

```bash
mvn clean package
mvn exec:java
```

## Autor

Yenny Salas
