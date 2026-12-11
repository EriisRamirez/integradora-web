# Integradora Web — Sistema Multimódulo de Biblioteca

Proyecto multimódulo en **Java 21** y **Spring Boot 3.2.5** con Maven (`integradora-web`), compuesto por:
- `servicio-principal`: API REST principal (autores y libros) con Spring Data JPA y Basic Auth.
- `servicio-auxiliar`: microservicio de cálculo de multas por sección y días de atraso (`/api/multas`).
- `bot-telegram`: bot de Telegram (`bot.Main`).

---

## URLs de los servicios

### Entorno local
- **Servicio Principal (`servicio-principal`):** `http://localhost:8080`
- **Servicio Auxiliar (`servicio-auxiliar`):** `http://localhost:8081`
- **Base de datos MySQL (Railway Proxy):** `sakura.proxy.rlwy.net:19571/railway`

### Entorno desplegado (Railway)
> Actualiza estas URLs si despliegas los servicios en Railway (proyecto actual: `poetic-charm`, entorno: `production`)[cite: 1, 2]:
- **Servicio Principal:** `[https://tu-servicio-principal.up.railway.app]`
- **Servicio Auxiliar:** `[https://tu-servicio-auxiliar.up.railway.app]`

---

## Bot de Telegram

- **Username del bot:** `[@ErisbelBot]` 
- **Clase principal:** `bot.Main`

### Cómo correr el bot

Desde la raíz del proyecto (`integradora-web`) en **PowerShell**:

```powershell
$mvn = "C:\Users\Usuario\.vscode\extensions\oracle.oracle-java-27.0.1\nbcode\java\maven\bin\mvn.cmd"
& $mvn -pl bot-telegram spring-boot:run

principal puerto :8080
$mvn = "C:\Users\Usuario\.vscode\extensions\oracle.oracle-java-27.0.1\nbcode\java\maven\bin\mvn.cmd"
& $mvn -pl servicio-principal spring-boot:run

Auxiliar :8081
$mvn = "C:\Users\Usuario\.vscode\extensions\oracle.oracle-java-27.0.1\nbcode\java\maven\bin\mvn.cmd"
& $mvn -pl servicio-auxiliar spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"

Sección,Tarifa por día (multaPorDia),Fórmula (multaTotal)
infantil,$3.0,3.0 * diasAtraso
general,$5.0,5.0 * diasAtraso
academico,$8.0,8.0 * diasAtraso
referencia,$10.0,10.0 * diasAtraso
Cualquier otra sección (por defecto),$5.0,5.0 * diasAtraso