# Carros F1 — Simulación 2D en Java Swing (POO)

Proyecto final de Programación Orientada a Objetos (POO): simulación 2D cenital (`1000x700` px) con detección de superficies (`ASFALTO`, `CESPED`, `BOXES`, `MURO`), desgaste y pinchazo de neumáticos, integridad del vehículo (`DNF` y reparación), checadores de vuelta y cronómetro cíclico con `START` / `STOP`.

## Estructura del repositorio
- `src/cars/`: Código fuente en Java.
- `assets/`: Recursos gráficos del circuito y monoplaza.
- `presentacion/`: Presentación final de exposición.

## Instalación y ejecución
1. Instalar **JDK** (Java 17 o superior) y contar con **Eclipse IDE** (o compilador `javac`).
2. Abrir el proyecto en Eclipse o compilar los archivos dentro de `src/cars/`.
3. Verificar las rutas de las imágenes en `PanelCarrera.java` si se ejecutan en otro equipo.
4. Ejecutar la clase principal (`VentanaJuego.java` o la clase `main` del proyecto).

## Controles
- **Flechas / WASD:** acelerar, frenar y girar.
- **Botón `START` / `STOP` (o `ENTER`):** iniciar o detener/reiniciar el ciclo del cronómetro.
- **Teclas `1`, `2`, `3`:** cambiar neumático (`Blando`, `Medio`, `Duro`).
- **Tecla `R`:** reparar monoplaza tras `DNF`.
