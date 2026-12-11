# AOremake

Remake de [Argentum Online](https://github.com/ao-org) en Java: un servidor propio y un cliente
en [libGDX](https://libgdx.com/), con los gráficos originales del juego.

La idea es un AO para jugar solo o en cooperativo con amigos (el servidor corre en la máquina de
quien hostea), con un mundo reducido y nuevo: un pueblo, sus oficios y un dungeon. El proyecto
avanza de a features chicos, cada uno desarrollado con TDD.

## Estado actual

- Varios jugadores conectados a la vez, viéndose moverse entre sí en tiempo real.
- Movimiento por tiles con velocidad controlada por el servidor: un paso dura 200 ms, y un paso
  pedido a mitad de otro se guarda y se ejecuta al terminar.
- El cliente desliza a los personajes entre tiles y la cámara los sigue.
- Personajes dibujados por capas (cuerpo, cabeza, casco y arma) con los sprites de AO, en el
  orden correcto según hacia dónde miran.
- Mapa en formato Tiled (`.tmx`), con capa de colisiones y punto de aparición.
- Animación al caminar.

## Arquitectura

```
shared   Modelo y protocolo comunes: Position, Pose, Direction, mensajes binarios, hilos y colas.
server   Servidor del juego. Sin dependencias externas.
client   Lógica del cliente sin libGDX: conexión y estado del mundo. Se testea sin OpenGL.
core     Cliente libGDX: pantallas, render e input.
lwjgl3   Lanzador de escritorio del cliente.
```

**Red e hilos.** Cada cliente tiene un hilo que recibe y otro que envía, comunicados con el
juego a través de colas bloqueantes (un monitor con `ReentrantLock` y `Condition`). Un hilo
`Acceptor` acepta conexiones nuevas, y el `GameLoop` corre a ritmo constante (20 ticks por
segundo): procesa los comandos de cada cliente, avanza el tiempo del juego y difunde los eventos.

**Protocolo.** Mensajes binarios con un opcode de un byte. Los comandos del cliente y los eventos
del servidor se despachan con *double dispatch* (`ClientCommand.dispatchTo(CommandHandler)` y
`ServerEvent.dispatchTo(EventHandler)`), así ninguna parte del código pregunta por el tipo de un
mensaje.

**Algunas decisiones de diseño:**

- **Patrón State** para el movimiento del jugador en el servidor (`Standing`, `Walking`,
  `WalkingWithNext`), y para el movimiento visual en el cliente (`Idle`, `Step`).
- **Null Object** para las capas vacías del personaje (`NoPart`): sin casco equipado no hay
  `if`, la capa simplemente no dibuja nada.
- **Flyweight** en el render: todos los jugadores comparten texturas y hojas de sprites; lo que
  cambia por jugador (posición y dirección) se pasa al dibujar.
- **Tiempo como `Duration`**: el servidor avanza el juego en duraciones, no en ticks, y la
  duración del paso está en `shared`, así cliente y servidor nunca se desincronizan.

## Cómo correrlo

Requiere Java 17 o superior para ejecutar Gradle. El JDK 21 del proyecto lo descarga Gradle solo si
no está instalado.

**1. Servidor**, con el mapa y el puerto:

```bash
./gradlew :server:run --args="../assets/maps/rhel.tmx 8080"
```

Para cerrarlo, escribí `q` y Enter.

**2. Cliente**, uno por jugador (se conecta a `localhost:8080`):

```bash
./gradlew :lwjgl3:run
```

En Windows, `gradlew.bat` en lugar de `./gradlew`.

**Controles:** flechas para caminar. Gana la última tecla apretada.

## Tests

```bash
./gradlew test
```

JUnit 5, AssertJ y Mockito. Se mockean los bordes (sockets e hilos); el modelo del juego se testea
con objetos reales.

## Próximos pasos

- El pueblo con las texturas originales de AO.
- Oficios (tala y carpintería), NPCs y el primer dungeon.

## Créditos

Los gráficos son de **Argentum Online © Noland Studios**, bajo licencia
[CC BY-NC-ND 4.0](https://creativecommons.org/licenses/by-nc-nd/4.0/), y se usan sin modificar y
sin fines comerciales. El detalle de cada archivo está en [`assets/ao/CREDITS.md`](assets/ao/CREDITS.md).
