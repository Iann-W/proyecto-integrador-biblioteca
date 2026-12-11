# Sistema Integrador de Biblioteca (Microservicios + Bot de Telegram)

Proyecto integrador compuesto por tres componentes desacoplados comunicados vía HTTP/REST, desplegado en la nube con **Railway** y **MySQL**.

## Arquitectura del Sistema

1. **`servicio-biblioteca` (Servicio Principal):** API REST desarrollada en Spring Boot 3 con persistencia en **MySQL** (relación `1:N` entre `Autor` y `Libro`), DTOs, tolerancia a fallos mediante `RestClient` y seguridad **Spring Security (HTTP Basic Auth)** para operaciones de escritura (`POST`, `PUT`, `DELETE`). Los endpoints `GET` son públicos.
2. **`servicio-multas` (Servicio Auxiliar):** Microservicio stateless en Spring Boot encargado exclusivamente de calcular tarifas de multa diaria por atraso según la sección del libro (INFANTIL: $5.0, NOVELA: $10.0, TECNICO: $20.0, general: $8.0).
3. **`base-bot-telegram-web` (Cliente / Bot de Telegram):** Bot interactivo en Java que consume la API pública desplegada en Railway y permite gestionar el catálogo desde Telegram.

## URLs de Despliegue en Producción (Railway)

- **Servicio Principal (`servicio-biblioteca`):** `https://servicio-biblioteca-production.up.railway.app`
- **Servicio Auxiliar (`servicio-multas`):** `https://servicio-multas-production-59859fd3.up.railway.app`

## Endpoints Principales (`servicio-biblioteca`)

| Método | Endpoint | Autenticación | Descripción |
| :--- | :--- | :--- | :--- |
| `GET` | `/autores` | Pública | Lista todos los autores con sus libros asociados |
| `POST` | `/autores` | Basic Auth | Registra un nuevo autor |
| `GET` | `/libros` | Pública | Lista todos los libros e incluye la multa calculada por `servicio-multas` |
| `GET` | `/libros/{id}` | Pública | Consulta el detalle de un libro específico por ID |
| `POST` | `/libros` | Basic Auth | Registra un nuevo libro vinculado a un `autorId` |
| `DELETE` | `/libros/{id}` | Basic Auth | Elimina un libro del catálogo |

## Comandos Disponibles en el Bot de Telegram

- `listar` — Muestra todos los libros registrados junto con su autor y multa diaria por atraso.
- `buscar <id>` — Busca y muestra la ficha de un libro por su identificador numérico.
- `autores` — Lista los autores registrados y los libros asociados a cada uno.
- `agregar <titulo> | <seccion> | <anio> | <autorId>` — Crea un nuevo libro enviando credenciales Basic Auth a la API.

## Variables de Entorno Requeridas

### `servicio-biblioteca`
- `PORT`: `8080`
- `DB_URL`: Cadena JDBC de conexión a MySQL
- `DB_USER`: Usuario de la base de datos
- `DB_PASSWORD`: Contraseña de la base de datos
- `URL_AUXILIAR`: URL base del microservicio `servicio-multas`
- `API_USER` / `API_PASSWORD`: Credenciales de HTTP Basic Auth