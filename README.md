# Alerta muslo

Mod de Minecraft **1.21.1 (Fabric)**, solo cliente, sin Fabric API. Avisa cuando te toca comer para regenerar vida.

## Cuando avisa

- Tu vida no esta completa (aunque falte medio corazon), **y**
- tu hambre esta por debajo de **18** (menos de 9 muslos). Con 18 o mas el juego regenera la vida solo; por debajo, no.

No avisa en creativo ni espectador.

## Como avisa

- Los **muslos** de la barra de hambre parpadean en rojo suave (ciclo de 1 s, el rojo sube y baja), tengas o no comida en la barra.
- Si tienes comida en la barra: ademas, el borde de ese slot parpadea en **rojo suave**. Si la comida es el slot seleccionado, el marco de seleccion parpadea en rojo mas marcado.

Cuenta como comida cualquier item con el componente `food` del juego (nutricion > 0) y sin efectos daninos al comerlo (asi no parpadea por pez globo o carne podrida). No hay lista fija de items.

## Instalacion

Fabric Loader para 1.21.1, y `alerta-muslo-x.y.z.jar` en `.minecraft/mods`.

## Compilar

Java 21: `./gradlew build`; el jar queda en `build/libs/`.
