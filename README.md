# Práctica 1: Backend para sistema de notificación de incidencias urbanas

📌 **Asignatura:** Desarrollo de Aplicaciones Empresariales  
👩‍💻👨‍💻 **Autores:**
- María Lucía Gómez Gutiérrez
- Javier Martínez González

---

## Introducción

En esta primera práctica vamos a diseñar e implementar una capa de dominio lo más real posible para un **club de socios**.  
Principalmente trabajaremos en la definición de **beans en un contenedor IoC de Spring** y en la **inyección de dependencias**.

Como fase previa se realizará un **diseño UML de las clases involucradas**, aplicando los conocimientos de **ingeniería de software** de asignaturas previas.

---

## Plazo de realización

📅 **20 de octubre**

---

## Descripción de la práctica

El objetivo es **diseñar, implementar y probar un backend** para un **sencillo sistema de notificación de incidencias urbanas** en un ayuntamiento.

El sistema permitirá que los usuarios registren de forma online incidencias como:

- Roturas del mobiliario urbano o parques infantiles
- Agujeros o falta de losetas en las aceras
- Suciedad o acumulación de basuras

### Funcionalidades principales

#### 📌 Gestión de usuarios
- Registro de usuarios con los siguientes datos:  
  *Apellidos, nombre, fecha de nacimiento, dirección, teléfono, e-mail, login y clave de acceso.*
- Autenticación mediante **login y clave**.
- Existirá un **usuario administrador** con permisos especiales, con clave de acceso `"admin"` y contraseña predefinida.

#### 📌 Gestión de incidencias
Cada incidencia incluirá:
- Tipo de incidencia (definible por el administrador)
- Fecha
- Descripción detallada
- Localización (calle, número, etc.)
- Localización GPS (opcional)
- Estado (*pendiente, en evaluación, resuelta*)
- Usuario que la registró

#### 📌 Operaciones de los usuarios normales
- Actualizar sus datos personales
- Crear una nueva incidencia
- Listar las incidencias que ha registrado
- Buscar incidencias existentes por **tipo** y/o **estado**
- Borrar sus propias incidencias (solo si están en estado *pendiente*)

#### 📌 Operaciones del administrador
- Modificar su clave de acceso
- Localizar incidencias por tipo y/o estado
- Modificar el estado de una incidencia
- Borrar incidencias sin importar su estado
- Añadir nuevos tipos de incidencia o eliminarlos (si no están en uso)

---

## Tecnologías a utilizar
- **Java**
- **Spring Framework (IoC y Dependency Injection)**
- **UML para el diseño previo**
