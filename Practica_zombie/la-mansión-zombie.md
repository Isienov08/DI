# La mansión zombie (v1 y v2)

**Lógica, reglas y especificaciones de programación**

* **Autor:** Hugo María Vegas Carrasco - Departamento de Informática
* **Módulo:** Desarrollo de interfaces

---

## Índice

1. [Introducción](#introducci%C3%B3n)
2. [Reglas del juego](#reglas-del-juego)
   * [Inicio del juego y dificultades](#inicio-del-juego-y-dificultades)
   * [Turno y disponibilidad de acciones](#turno-y-disponibilidad-de-acciones)
   * [Combatir contra un zombie](#combatir-contra-un-zombie)
   * [Buscar por la habitación](#buscar-por-la-habitaci%C3%B3n)
   * [Avanzar a otra habitación / Salir de la mansión](#avanzar-a-otra-habitaci%C3%B3n--salir-de-la-mansi%C3%B3n)
   * [Curarse](#curarse)
   * [Fin del juego e histórico de partidas](#fin-del-juego-e-hist%C3%B3rico-de-partidas)
3. [Persistencia de datos (Ficheros)](#persistencia-de-datos-ficheros)
   * [Guardar y cargar partida (Archivo binario)](#guardar-y-cargar-partida-archivo-binario)
   * [Histórico de resultados (Archivo de texto)](#hist%C3%B3rico-de-resultados-archivo-de-texto)
4. [Implementación](#implementaci%C3%B3n)
5. [Ejemplo de ejecución (Consola v1)](#ejemplo-de-ejecuci%C3%B3n-consola-v1)

---

## Introducción

Esta actividad está pensada teniendo en cuenta que los alumnos ya saben:

* Lo que es una clase y las partes que las componen.
* Los operadores aritméticos y lógicos.
* Las secuencias condicionales y los bucles.
* El manejo de excepciones y la herramienta de depuración de código.
* Manejo de ficheros (binarios y de texto) en la versión 2.

En este juego interactivo el usuario irá eligiendo una serie de acciones basadas en la situación actual de la habitación donde se encuentra. Se simula una partida rolera, donde los combates y ciertas decisiones irán de la mano de tiradas de dados.

El superviviente irá avanzando, luchando contra zombies los cuales intentarán que no salga con vida de la mansión.

---

## Reglas del juego

### Inicio del juego y dificultades

Al iniciar una nueva partida se debe seleccionar la dificultad (por defecto será **Fácil**). Las dificultades disponibles son:

1. **Fácil:** la mansión se supera jugando `5` habitaciones.
2. **Medio** *(añadido en v2)*: la mansión se supera jugando `7` habitaciones.
3. **Difícil:** la mansión se supera jugando `10` habitaciones.

Escoja la opción que escoja, se tendrán que inicializar todos los componentes relativos al juego y al superviviente.

#### Estado inicial del juego (entre paréntesis el valor inicial):

* **Número máximo de habitaciones a jugar:** `5`, `7` o `10` (según dificultad).
* **Número de intentos de búsqueda restantes en la habitación actual:** `3`.
* **Habitación actual en la que se encuentra el jugador:** `1`.
* **Número de zombies activos en la habitación:** `1`.

#### Estado inicial del superviviente (entre paréntesis el valor inicial):

* **Número máximo de puntos de vida:** `20`.
* **Puntos de vida actuales:** `20`.
* **Puntos de ataque:** `4`.
* **Lleva botiquín:** `No` (`false`).
* **Cantidad de armas:** `0`.
* **Cantidad de protecciones:** `0`.

*(Nota de control de estado: Ninguno de los atributos de la partida o del jugador puede ser modificado manualmente por el usuario; los valores solo cambian en función de la lógica de las acciones ejecutadas por la aplicación).*

### Turno y disponibilidad de acciones

El turno se desarrolla en base a una serie de acciones cuya disponibilidad depende estrictamente del estado actual de la habitación y del jugador:

1. **Combatir contra un zombie:** sólo disponible si hay al menos un zombie activo en la habitación ($\text{zombies} \ge 1$).
2. **Buscar por la habitación:** sólo disponible si no hay zombies activos en la habitación ($\text{zombies} == 0$) y queda al menos un intento de búsqueda disponible en la habitación actual ($\text{intentos} \ge 1$). Debe indicar los intentos que quedan disponibles.
3. **Avanzar a otra habitación / Salir de la mansión:** sólo disponible cuando no haya zombies activos en la habitación ($\text{zombies} == 0$).
4. **Curarse:** sólo disponible cuando no haya zombies activos en la habitación ($\text{zombies} == 0$) y el superviviente tenga un botiquín encima ($\text{botiquín} == \text{true}$).

### Combatir contra un zombie

Al elegir combatir, el superviviente se enfrenta a un **único zombie**, independientemente de la cantidad total de zombies que haya en la habitación.

#### Generación del zombie

El zombie se genera de forma automática con atributos aleatorios:

* **Puntos de vida actuales.**
* **Puntos de ataque.**

Tanto los puntos de vida como los de ataque se calculan generando un número aleatorio entre $0$ y $1$, sumándole después un incremento de $2 + (\text{Habitación} - 1)$:

$$
\text{Atributo} = \text{numeroAleatorio}(2) + 2 + (\text{Habitación} - 1)
$$

De este modo, a medida que avanza el número de habitación, las características mínimas de los zombies van subiendo.

#### Mecánica de rondas y asignación de daño

Se lucha por rondas hasta que uno de los combatientes muera ($\text{PV} \le 0$). Primero ataca el superviviente y, sólo si el zombie sigue vivo, este responde:

1. **Ataque del superviviente:**
   * Lanza un dado con un valor máximo igual a su atributo de puntos de ataque.
   * Si tiene armas, se suma $+1$ al resultado de la tirada por cada arma que posea (no se modifica el valor base del dado).
   * El zombie recibe el ataque y resta ese valor a sus puntos de vida.
2. **Contraataque del zombie (si sigue vivo):**
   * Lanza un dado con un valor máximo igual a sus puntos de ataque (no suma bonificadores adicionales).
   * El superviviente recibe el ataque y resta el daño a sus puntos de vida, pero por cada protección que lleve encima, el daño recibido se reduce en $1$.

#### Resolución del combate

* Si el zombie muere, se debe **reducir en $1$ el número de zombies activos** en la habitación.
* Todo el daño recibido por el superviviente tras el combate se mantiene persistente en el estado general de la partida.

### Buscar por la habitación

Cuando no hay zombies en la habitación, el jugador puede gastar un intento de búsqueda. Para resolverla se lanza un **dado de 100** ($1\text{-}100$):

* **1-75:** Hacemos ruido (ver tabla de resultados de ruido).
* **76-90:** Encontramos un botiquín.
* **91-95:** Encontramos una protección (`+1`).
* **96-100:** Encontramos un arma (`+1`).

#### Reglas de inventario y ruido:

* **Acumulación:** Las armas y las protecciones se acumulan indefinidamente. Los botiquines **no** se acumulan (es un estado booleano: se tiene o no se tiene; si ya se posee uno y se encuentra otro, no se puede coger).
* **Resolución de ruido (1-75):** Se lanza un segundo **dado de 100** ($1\text{-}100$):
  * **1-40:** No pasa nada.
  * **41-80:** `+1` zombie activo en la habitación.
  * **81-100:** `+2` zombies activos en la habitación.
* **Consumo de intentos:** Independientemente del resultado obtenido, **siempre** se debe reducir en $1$ el número de intentos de búsqueda restantes en la habitación actual.

### Avanzar a otra habitación / Salir de la mansión

Esta acción está disponible una vez eliminados todos los zombies de la habitación (no es obligatorio haber gastado los intentos de búsqueda).

Al avanzar de habitación se deben reiniciar los parámetros de la sala:

* El número de zombies activos pasa a ser `1`.
* Los intentos de búsqueda disponibles vuelven a ser `3`.
* El contador de la habitación actual se incrementa en `1`.

**Control de última habitación:** El sistema debe detectar cuándo el jugador se encuentra en la última habitación ($\text{Habitación actual} == \text{Habitación máxima}$) para diferenciar la acción de avanzar a otra sala frente a la acción de salir de la mansión y ganar la partida.

### Curarse

Disponible cuando no hay zombies activos en la habitación y el jugador dispone de un botiquín.

* El botiquín restaura **$4$ puntos de vida** al superviviente y se consume (pasa a no tener botiquín).
* Se debe permitir usar el botiquín incluso si el superviviente ya tiene su vida al máximo.
* **Control de límite:** Se debe controlar que los puntos de vida actuales nunca superen el máximo establecido para el superviviente (`20`).

### Fin del juego e histórico de partidas

En cada turno/acción se deben comprobar las condiciones de finalización de partida:

* **Derrota (GAME OVER):** El superviviente pierde todos sus puntos de vida ($\text{PV} \le 0$).
* **Victoria:** El superviviente decide salir de la mansión tras superar la última habitación.

En el momento en que finaliza una partida (tanto por victoria como por derrota), el sistema debe **guardar automáticamente el resultado en un archivo de texto** para alimentar el histórico.

---

## Persistencia de datos (Ficheros)

### Guardar y cargar partida (Archivo binario)

Durante el transcurso de una partida el jugador puede guardar su progreso en cualquier momento dentro de la pantalla/menú de acciones.

* **Formato:** Archivo binario.
* **Datos a serializar/guardar:**
  * Dificultad de la partida.
  * Habitación actual.
  * Intentos de búsqueda restantes en la habitación actual.
  * Número de zombies activos en la habitación.
  * Datos del jugador:
    * Puntos de vida actuales.
    * Cantidad de armas.
    * Estado del botiquín (`Sí`/`No` o `boolean`).
    * Cantidad de protecciones.
* **Carga de partida:** Al solicitar cargar partida desde el menú inicial:
  * Si existe el archivo de guardado, se recuperan todos los parámetros y se reanuda la partida exactamente en ese estado.
  * Si **no existe** ningún archivo de guardado, se debe controlar la excepción/ausencia y notificar al usuario (*"No existe ningún archivo de guardado."*).

### Histórico de resultados (Archivo de texto)

* **Formato:** Archivo de texto plano.
* **Escritura:** Se realiza automáticamente al terminar cada partida (victoria o derrota).
* **Estructura de datos por registro:**
  * `Resultado` (`VICTORIA` / `DERROTA`)
  * `Dificultad` (`FACIL` / `MEDIO` / `DIFICIL`)
  * `Habitación` (número de habitación alcanzada)
  * `PV Restantes` (puntos de vida con los que acabó)
  * `¿Botiquín?` (`Sí` / `No`)
  * `Armas` (cantidad)
  * `Protecciones` (cantidad)
* **Lectura y filtrado:** El sistema debe leer el archivo de texto para mostrar el historial y permitir filtrar los registros según el resultado:
  * `TODOS`
  * `VICTORIAS`
  * `DERROTAS`

---

## Implementación

Requisitos técnicos y buenas prácticas exigidas para el desarrollo del código:

* **Control de errores y validación:** Validar todas las entradas de datos. Si se piden números, controlar mediante excepciones/validaciones que no se introduzcan otros tipos de datos y avisar correctamente. Si se eligen opciones, verificar que estén dentro del rango permitido.
* **Arquitectura orientada a objetos:** Identificar y estructurar las clases necesarias (Juego/Partida, Superviviente, Zombie, gestión de ficheros, etc.). Cada clase debe contar con sus constructores, `getters`, `setters` y métodos de lógica propios.
* **Tipos de datos y constantes:** Elegir los tipos de datos más adecuados para cada atributo y definir constantes para valores fijos (vida máxima, curación del botiquín, intentos por sala, etc.).
* **Uso de enumerados (`enum`):** Valorar el uso de tipos enumerados personalizados para controlar estados de la partida, dificultades (`FACIL`, `MEDIO`, `DIFICIL`), filtros (`TODOS`, `VICTORIAS`, `DERROTAS`) o resultados de las acciones.
* **Convenciones de nomenclatura:** Usar nombres claros y descriptivos aplicando estrictamente notación **CamelCase**.
* **Pruebas y depuración:** Realizar pruebas unitarias/individuales por clase para verificar cada método de forma aislada antes de integrarlos, apoyándose en el depurador para comprobar el flujo de ejecución.

---

## Ejemplo de ejecución (Consola v1)

```text
BIENVENIDO A LA MANSIÓN ZOMBIE. ELIGE DIFICULTAD:
1. FÁCIL (5 HABITACIONES)
2. DIFÍCIL (10 HABITACIONES)
> OPCIÓN:
1
** PV: 20 #MAX(20); ARMAS: 0; PROTECCIÓN: 0
** LA HABITACIÓN 1 CONTIENE: 1 ZOMBIES.
* ELIGE UNA DE LAS SIGUIENTES ACCIONES:
1. COMBATIR CONTRA UN ZOMBI.
> OPCIÓN:
1
El zombie tiene 2 puntos de ataque.
El zombie tiene 2 puntos de vida.
>> RONDA: 1
> El superviviente ataca con valor 1
> El zombie ataca con valor 2
>> RONDA: 2
> El superviviente ataca con valor 1
Has eliminado al zombie.
** PV: 17 #MAX(20); ARMAS: 0; PROTECCIÓN: 0
** LA HABITACIÓN 1 CONTIENE: 0 ZOMBIES.
* ELIGE UNA DE LAS SIGUIENTES ACCIONES:
2. BUSCAR POR LA HABITACIÓN (3 INTENTOS).
3. AVANZAR A OTRA HABITACIÓN.
> OPCIÓN:
2
!Has hecho ruido!, ¡cuidado!...
por suerte nadie te escucha al otro lado esta vez.
```