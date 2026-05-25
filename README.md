![Tests](https://github.com/xaqnu/peluqueriaexcheduler/actions/workflows/test.yml/badge.svg)

## ¿Qué es este proyecto?
Es un esquema de app para coger cita, la excusa es una peluquería. El objetivo: **facilitar la búsqueda de huecos con filtrado dinámico** para traducir *"puedo los lunes y martes de esta semana después de las seis"* en un solo endpoint. Por otro lado, se pretende presentar una **API REST sólida con roles para autenticación**.

## Stack y principios de diseño
Mis principales principios en este proyecto y en general cuando desarrollo son los siguientes:

1. **La base de datos** debe cargar con gran parte de la lógica compleja.
2. **Las abstracciones deben ser olvidables** (es decir, si no las entendiera podría usarlas).
3. **Los estados indeseables** deben ser irrepresentables.
4. **Librerías** sobre frameworks.

Estos puntos justifican el stack:

* **Spring:** Aporta inyección de dependencias y abstracciones para endpoints que no requieren entendimiento.
* **jOOQ:** Permite abstraer la base de datos **sin la magia de Hibernate**.
* **Flyway:** La base de datos es importante, debe ir versionada.
* **Docker y GitHub Actions:** Si no es automático, no se hace.

## Decisiones de diseño

* **Roles con Clases Selladas:** He definido tres roles representados por sealed clases: `Peluquero`, `Cliente` y `Admin`. La creación manual de estos objetos es indeseable; se podría refactorizar para no permitirlo o simplemente no hacerlo.
* **Autenticación propia:** He optado por **autenticar vía JWT en cookie directo a base de datos**. Pese a que este método considero que es indeseable frente a delegar a Google, me ha permitido **aprender a hacerlo** (además de evitarme entrar en los esquemas de Spring Security).
* **Gestión de errores:** He optado por **errores específicos con constructores ricos y concretos**. Esto es un antipattern para un REST controller común, por lo que luego se ha optado por **especificar en un YAML** el código de error de tres dígitos y el status. La estructura del código de error se explica en el `.yml`.
* **Filtros dinámicos:** He elegido utilizar **objetos con parámetros opcionales como filtros**. Estos manejan su propia lógica de conversión a condición para las consultas.

## Cómo Iniciar

Recomiendo copiar el properties de test al archivo local, luego se levantará el `docker-compose_tests.yml`. Así no habrá que configurar variables de entorno.

### Paso 1: Levantar Docker

Ejecuta el siguiente comando en la raíz para arrancar la base de datos de pruebas:

```bash
docker compose -f docker-compose_tests.yml up -d
```
### Paso 2: Ejecutar la aplicación
Arranca el backend ejecutando la clase principal desde tu IDE o consola:

Bash
./mvnw spring-boot:run
(O ejecuta directamente el archivo PeluqueriaschedulerApplication.java desde tu IDE).

### Documentación de la API (Swagger)
Una vez que la aplicación esté corriendo, puedes ver y probar todos los endpoints disponibles de forma interactiva en:

http://localhost:8080/swagger-ui.html

## Usuarios de Prueba (Seed Data)

Para que puedas interactuar con la API en Swagger y validar el control de accesos por roles, la base de datos se inicializa con los siguientes usuarios de prueba (todos comparten la misma contraseña):

**Contraseña para todos:** `password123` *(o la correspondiente a tu hash BCrypt)*

| Nombre | Email (Usuario) | Rol / Permisos |
| :--- | :--- | :--- |
| **Admin** | `admin@test.com` | `ADMIN` (Gestión global) |
| **María García** | `maria@test.com` | `PELUQUERO` (Agenda de 4 semanas, L-V 9:00 a 18:00) |
| **Carlos López** | `carlos@test.com` | `PELUQUERO` (Agenda de 6 semanas, L-S 10:00 a 19:00/15:00) |
| **Juan Pérez** | `juan@test.com` | `CLIENTE` (Usuario regular para reserva de citas) |

> ⚠️ **Nota importante sobre los filtros de fecha:** Los datos de prueba contienen citas de ejemplo con fechas fijas ubicadas en **mayo de 2026**.