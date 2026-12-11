# Sistema Integrador de Biblioteca (Microservicios + Bot de Telegram)

Proyecto integrador compuesto por tres componentes desacoplados comunicados vía HTTP/REST, desplegado en la nube con **Railway** y **MySQL**.

## URLs de Despliegue y Bot

- **Servicio Principal (`servicio-biblioteca`):** `https://servicio-biblioteca-production.up.railway.app`
- **Servicio Auxiliar (`servicio-multas`):** `https://servicio-multas-production-59859fd3.up.railway.app`
- **Bot de Telegram:** `@Integradora_4a_ianbot`

## Credenciales de Prueba (HTTP Basic Auth)

Para ejecutar operaciones de escritura (`POST` en `/autores` y `/libros`):
- **Usuario:** `admin`
- **Contraseña:** `1234`

## Tarifas de Multa por Atraso (`servicio-multas`)

El servicio auxiliar calcula la multa diaria y total según la sección del libro:
- **`INFANTIL`:** $5.00 por día
- **`NOVELA`:** $10.00 por día
- **`TECNICO`:** $20.00 por día
- **General (cualquier otra sección):** $8.00 por día

## Cómo Ejecutar el Bot de Telegram en Local

1. Entrar a la carpeta `base-bot-telegram-web`.
2. Crear en la raíz de `base-bot-telegram-web` dos archivos locales (ignorados por Git):
   - `token.txt`: con el token del bot proporcionado por `@BotFather`.
   - `credenciales.txt`: con el formato `admin:1234`.
3. Verificar en `ClienteApi.java` que `URL_BASE` apunte a `https://servicio-biblioteca-production.up.railway.app`.
4. Ejecutar la clase `Main.java` con Java 21.

## Endpoints Principales (`servicio-biblioteca`)

| Método | Endpoint | Autenticación | Descripción |
| :--- | :--- | :--- | :--- |
| `GET` | `/autores` | Pública | Lista todos los autores con sus libros (`1:N`) |
| `POST` | `/autores` | Basic Auth | Registra un nuevo autor |
| `GET` | `/libros` | Pública | Lista todos los libros e incluye la multa calculada por `servicio-multas` |
| `GET` | `/libros/{id}` | Pública | Consulta el detalle de un libro por ID (404 si no existe) |
| `POST` | `/libros` | Basic Auth | Registra un nuevo libro vinculado a un `autorId` |

## Comandos del Bot de Telegram

- `listar` — Muestra todos los libros registrados con su autor y multa diaria.
- `buscar <id>` — Busca un libro por ID (muestra aviso claro si no existe).
- `autores` — Muestra los autores con sus libros asociados.
- `agregar <titulo> | <seccion> | <anio> | <autorId>` — Crea un libro enviando Basic Auth.