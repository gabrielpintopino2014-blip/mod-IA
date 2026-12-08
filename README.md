# ASISTENTE-7: IA Corrupta (Forge 1.20.1)

Requisitos: JDK 17, Forge 1.20.1 (47.2.0+). El mod debe estar instalado en el servidor Y en los clientes.

## Compilar
1. Copia `gradlew`, `gradlew.bat` y la carpeta `gradle/` del MDK oficial de Forge 1.20.1 a esta carpeta
   (o abre el proyecto con IntelliJ IDEA, que lo importa solo).
2. `./gradlew build`  ->  el .jar queda en `build/libs/`  ->  ponlo en la carpeta `mods/`.

## Comandos (nivel de operador)
- `/corruptai level <0-100>` / `/corruptai add <n>`  cambia la corrupción
- `/corruptai event <nombre>`  fuerza un evento: chat fakemsg shake sky glitch crash infected animals lights doors night sound title hotbar
- `/corruptai purge`  borra infectados y reinicia la corrupción a 0

La corrupción sube sola +1% por minuto de servidor y se guarda con el mundo.

## Sacar el .jar sin instalar nada (GitHub Actions)
1. Crea un repositorio en github.com y sube TODO el contenido de esta carpeta (incluida `.github`).
2. Entra a la pestaña **Actions** -> "Compilar mod" -> espera ~3-5 min a que termine (check verde).
3. Abre la ejecución y descarga el artefacto **corruptai-jar** -> dentro está el `.jar` listo para `mods/`.
