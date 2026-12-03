# Guía de demostración de SOMA

Orden sugerido para la sustentación (unos 10 minutos).

## 1. Desplegar en la terminal
```bash
git pull
docker compose up -d --build --force-recreate
docker compose ps          # db, backend y frontend en "running"
```
Frontend en http://localhost:4200 y API en http://localhost:8080.

## 2. Mostrar algo específico: la rúbrica
1. Entrar como docente (`carlos.gomez@institucion.edu.co` / `Clave-Docente-01`).
2. Casos → **Ecos de una decisión** → pestaña de rúbrica: 8 criterios, 14 preguntas y 3 escenarios, cargados del guion real.
3. Programar una sesión y mostrar el código `XXXX-XXXX` que se usa en el juego.

## 3. Ejecutar las pruebas en Postman (flujo completo)
1. Importar `postman/SOMA.postman_collection.json` y `postman/SOMA-local.postman_environment.json`.
2. Elegir el entorno **SOMA-local** y, con la base limpia, ejecutar la colección completa con **Run**.
3. Carpetas: 1 a 6 (módulos del backend y pruebas negativas), 7 (invitaciones, registro y Google) y 8 (Ecos: caso + conexión con el juego).
4. Resultado esperado: 111 requests y 151 aserciones sin fallos.

Por línea de comandos: `newman run postman/SOMA.postman_collection.json -e postman/SOMA-local.postman_environment.json`.

## 4. Ver el documento exportado
1. Con la sesión ya jugada, ir a **Resultados y reportes**.
2. Descargar el PDF (resumen, estado con color, nota oficial resaltada) y el Excel (hojas `evaluacion` y `resumen`, con filtros).
