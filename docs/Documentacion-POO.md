# Imperios: documentación del código

Programación Orientada a Objetos · FES Acatlán, UNAM · Proyecto de videojuego

Integrantes: ______________________________  Grupo: __________  Fecha: __________

## 1. Descripción del proyecto

Imperios es un juego de estrategia por turnos para dos jugadores. Los reinos Azul y Rojo
mueven unidades en un mapa de 12 x 10 casillas, atacan, entrenan soldados y cobran oro.
Gana quien destruye el castillo rival. Está escrito en Java 25 con Swing, usa archivos
`.txt` como base de datos y tiene una versión para navegador.

## 2. Estado respecto al temario

| Unidad o tema | Estado en el proyecto |
|---|---|
| 1. Conceptos básicos | Aplicados en Java |
| 2. Análisis y diseño con UML | Diagramas en `docs/UML.md` |
| 3. Clases y objetos | Cubierto, salvo 3.6: Java no tiene destructores |
| 4.1 Redefinición de operadores | **Pendiente** (Java no lo permite; corresponde a C++) |
| 4.2 Sobrecarga de funciones | Cubierto |
| 4.3 Función amiga | **Pendiente** (no existe en Java; corresponde a C++) |
| 4.4 a 4.6 Copia, parámetros y retornos | Cubierto; el constructor de copia aún no se usa en el juego |
| 5. Herencia | Cubierto en Java; herencia múltiple solo mediante interfaces |
| 6.1 Clases abstractas | Cubierto |
| 6.2 Genericidad | Clase genérica, contenedores, arreglos y diccionarios; sin método genérico propio |
| 6.3 Constantes y objetos compartidos | Cubierto |

**Importante:** el módulo en C++ para la herencia está diseñado en el UML, pero **no está
programado**. No hay archivos C++ en el proyecto.

## 3. Organización del código

Las clases están en `src/Proyecto` y se dividen por responsabilidad:

| Paquete | Responsabilidad | Depende de |
|---|---|---|
| `modelo` | Objetos del juego y su estado | Ningún otro paquete |
| `datos` | Lectura y escritura de los `.txt` | `modelo` |
| `servicio` | Reglas del juego; no muestra nada | `modelo` |
| `consola` | Versión de texto | `modelo`, `datos`, `servicio` |
| `interfaz` | Ventanas, dibujo y animaciones en Swing | `modelo`, `datos`, `servicio` |
| `web` | Arranque dentro del navegador | `Main` |

La consola y la ventana usan la misma clase `ServicioJuego`, así las reglas se escriben una
sola vez.

## 4. Catálogo de clases

### 4.1 Paquete modelo

| Elemento | Tipo | Función |
|---|---|---|
| `Atacable` | Interfaz | Todo lo que puede recibir daño |
| `Unidad` | Clase | Soldado con posición, vida y acciones del turno |
| `Edificio` | Clase abstracta | Base de las construcciones |
| `Castillo`, `Mina` | Subclases | Dan 20 y 30 de oro; si cae el castillo se pierde |
| `Partida` | Clase | Mapa, jugadores, unidades, edificios y turno |
| `Mapa`, `Casilla` | Clases | Matriz de casillas y búsqueda de caminos |
| `Jugador` | Clase | Oro de un reino |
| `TipoUnidad`, `Arma` | Registros | Estadísticas de cada tipo y su arma |
| `Posicion` | Registro | Coordenada (columna, fila) |
| `Bando`, `Terreno` | Enumeraciones | Reinos y tipos de casilla |

Guerrero, Mago y Paladín **no son subclases**: son datos (`TipoUnidad`) leídos de
`unidades.txt`. Todos los soldados son objetos de la clase `Unidad`.

### 4.2 Paquetes datos y servicio

| Elemento | Función |
|---|---|
| `ArchivoTxt` | Lee, escribe y separa campos con `\|`; ignora comentarios |
| `Repositorio<T>` | Carga objetos de cualquier tipo en un diccionario |
| `GestorPartida` | Crea, valida, guarda, lista y carga partidas |
| `ServicioJuego` | Mover, atacar, entrenar y terminar turno |
| `ReglaException` | Explica por qué una jugada no está permitida |

### 4.3 Paquete interfaz

| Elemento | Función |
|---|---|
| `MenuPrincipal`, `FondoMenu` | Menú de inicio y su paisaje |
| `VentanaJuego` | Convierte clics y botones en jugadas |
| `TableroPanel` | Dibuja el mapa y detecta la casilla elegida |
| `PanelInformacion` | Turno, oro, selección, botones e historial |
| `DialogoNombre` | Pide el nombre de la partida; solo letras |
| `Animaciones`, `Victoria` | Movimiento, daño y pantalla final |
| `Dibujos`, `Estilo`, `Moneda`, `BotonMedieval` | Apariencia medieval |

`Main` abre el menú (o la consola con `--consola`) y `MainWeb` prepara los datos en el
navegador.

## 5. Unidad 1: conceptos básicos

| Concepto | Ejemplo en el proyecto |
|---|---|
| Clase y objeto | `Unidad` es la clase; cada soldado del tablero es un objeto |
| Abstracción | `Atacable` describe lo necesario para recibir un ataque |
| Encapsulamiento | La vida es privada y solo cambia con `recibirDano` |
| Sobrecarga | Dos métodos `mover` en `Unidad` |
| Herencia | `Castillo` y `Mina` heredan de `Edificio` |
| Polimorfismo | Cada edificio responde distinto a `getIngreso()` |

## 6. Unidad 2: análisis y diseño con UML

### 6.1 Requisitos

- Iniciar una partida con el primer jugador al azar, o cargar una guardada.
- Mover, atacar, entrenar y terminar el turno respetando las reglas.
- Guardar partidas con un nombre formado solo por letras.
- Registrar las jugadas en un historial.

### 6.2 Diagramas

El archivo `docs/UML.md` contiene, en formato Mermaid (GitHub los dibuja):

| Diagrama | Qué muestra |
|---|---|
| Casos de uso | Acciones del jugador y relaciones de inclusión |
| Clases en Java | Estructura, herencia, composición e interfaces |
| Clases en C++ | Diseño en diamante, todavía no programado |
| Secuencia | Los mensajes entre objetos durante un ataque |
| Estados | Menú, turnos y final de la partida |

### 6.3 Relaciones principales

| Relación | Notación | Ejemplo |
|---|---|---|
| Herencia | Triángulo hueco, línea continua | `Castillo` a `Edificio` |
| Realización | Triángulo hueco, línea punteada | `Unidad` a `Atacable` |
| Composición | Rombo relleno | `Partida` y `Mapa` |
| Asociación o dependencia | Flecha | `ServicioJuego` a `Partida` |

## 7. Unidad 3: implementación de clases y objetos

### 7.1 Clases y creación de objetos (3.1 y 3.2)

Los objetos se crean con `new`. Al cargar una partida, `GestorPartida.leerEdificio`
(línea 160) decide qué objeto construir según el texto del archivo:

```java
return switch (c[1]) {
    case Castillo.CODIGO -> new Castillo(bando, posicion, vida);
    case Mina.CODIGO -> new Mina(bando, posicion, vida);
    default -> throw new IllegalArgumentException("Edificio desconocido: " + c[1]);
};
```

### 7.2 Protección (3.3)

| Nivel | Ejemplo | Quién puede usarlo |
|---|---|---|
| `private` | `Unidad.vida` | Solo la propia clase |
| Sin modificador (paquete) | `VentanaJuego.elegir` | Clases del paquete `interfaz` |
| `protected` | Constructor de `Edificio` | El paquete y las subclases |
| `public` | `Unidad.mover` | Cualquier clase |

`Partida.getUnidades()` devuelve una lista que no se puede modificar; para agregar una
unidad hay que usar `agregar`, que valida la casilla y el identificador.

### 7.3 Datos y funciones miembro (3.4)

`Unidad` tiene atributos de instancia (`id`, `posicion`, `vida`, `haMovido`,
`haAtacado`) y métodos que operan sobre ellos. Los miembros `static`, como
`Castillo.CODIGO` o `GestorPartida.esNombreValido`, pertenecen a la clase.

### 7.4 Constructores e instanciación (3.5)

`Unidad` tiene tres constructores: unidad nueva (línea 14), estado completo (línea 19) y
copia (línea 31). Dos de ellos reutilizan el completo con `this(...)`:

```java
public Unidad(int id, TipoUnidad tipo, Bando bando, Posicion posicion) {
    this(id, tipo, bando, posicion, tipo.vidaMaxima(), false, false);
}
```

El registro `TipoUnidad` usa un constructor compacto (línea 9) que rechaza valores
imposibles. `ArchivoTxt` tiene un constructor privado porque no se deben crear objetos.

### 7.5 Destructores (3.6)

Java no tiene destructores: el recolector de basura libera los objetos. Los recursos se
cierran de forma explícita:

- `try-with-resources` en `Main.iniciarConsola` y `GestorPartida.listarGuardadas`.
- `TableroPanel.removeNotify` y `FondoMenu.removeNotify` detienen sus temporizadores.

El destructor propiamente dicho se mostrará en el módulo C++.

## 8. Unidad 4: sobrecarga, copia y referencia

### 8.1 Redefinición de operadores (4.1) y función amiga (4.3)

**Pendientes.** Java no permite redefinir operadores ni declarar funciones amigas. Lo más
cercano es sobrescribir métodos, como `Posicion.toString`, y el acceso de paquete, pero
**no equivalen** a estos temas. Deben programarse en C++.

### 8.2 Sobrecarga de funciones (4.2)

| Método | Versiones |
|---|---|
| `Unidad.mover` | `(Posicion)` y `(int x, int y)` |
| `Partida.agregar` | `(Jugador)`, `(Unidad)` y `(Edificio)` |
| `GestorPartida.nueva` | Sin parámetros (sorteo) y `(Bando primero)` |
| Constructor de `Partida` | Con tres y con cuatro parámetros |

```java
public void mover(Posicion destino) {
    posicion = destino;
    haMovido = true;
}

public void mover(int x, int y) {
    mover(new Posicion(x, y));
}
```

### 8.3 Asignación y copia de objetos (4.4)

Asignar una variable (`Unidad b = a;`) copia la referencia: ambas señalan al mismo objeto.
El constructor de copia (`Unidad`, línea 31) crea otro objeto independiente:

```java
public Unidad(Unidad otra) {
    this(otra.id, otra.tipo, otra.bando, otra.posicion, otra.vida,
            otra.haMovido, otra.haAtacado);
}
```

Es seguro compartir `tipo` y `posicion` porque son inmutables. El juego todavía no llama a
este constructor.

### 8.4 Objetos como parámetros (4.5)

`ServicioJuego.calcularDano(Unidad atacante, Atacable objetivo)` (línea 161) recibe dos
objetos. Java pasa la referencia por valor: por eso `objetivo.recibirDano(dano)` modifica
el objeto real que está en la partida.

### 8.5 Funciones que retornan objetos (4.6)

| Método | Devuelve |
|---|---|
| `Posicion.vecinas()` | Una lista de posiciones |
| `Partida.objetivoEn(p)` | Un `Atacable` o `null` |
| `GestorPartida.cargar(nombre)` | Una `Partida` completa |
| `Mapa.camino(origen, destino)` | El recorrido entre dos casillas |

## 9. Unidad 5: herencia

### 9.1 Ampliación mediante herencia (5.1)

```
Atacable (interfaz)
 |-- Unidad
 |-- Edificio (abstracta)
      |-- Castillo
      |-- Mina
```

`Castillo` y `Mina` reutilizan los atributos y métodos de `Edificio` y solo definen lo que
cambia. En la interfaz, clases de Swing se amplían: `TableroPanel` extiende `JPanel` y
`MenuPrincipal` extiende `JFrame`.

### 9.2 Herencia y protección (5.2) y constructores (5.3)

Los atributos de `Edificio` son privados: las subclases los consultan con métodos. Su
constructor es `protected` y cada subclase lo invoca con `super`:

```java
public Castillo(Bando bando, Posicion posicion, int vida) {
    super(bando, posicion, vida);
}
```

### 9.3 Funciones virtuales (5.4) y polimorfismo (5.5)

En Java los métodos de instancia son virtuales por omisión: se ejecuta la versión del
objeto real. En `ServicioJuego.terminarTurno` (línea 204) no se pregunta de qué clase es
cada edificio:

```java
int ingreso = partida.getEdificios().stream()
        .filter(e -> e.getBando() == bando)
        .mapToInt(Edificio::getIngreso)
        .sum();
```

Otro caso: `atacar` trabaja con `Atacable`, así sirve igual para unidades y edificios.

### 9.4 Herencia múltiple (5.6)

Java no permite heredar de varias clases, pero sí extender una e implementar interfaces:

```java
public class VentanaJuego extends JFrame
        implements PanelInformacion.Acciones
```

`PanelInformacion` también extiende `JPanel` e implementa `Scrollable`. La herencia
múltiple de clases (Guerrero y Mago heredan virtualmente de Unidad y Paladín hereda de
ambos) está **solo diseñada** para C++.

### 9.5 Herencia y composición (5.7)

La herencia expresa "es un"; la composición, "tiene un".

| Composición | Significado |
|---|---|
| `Partida` tiene `Mapa`, jugadores, unidades y edificios | Forman el estado del juego |
| `Mapa` tiene `Casilla[][]` | Las casillas solo existen en su mapa |
| `TipoUnidad` tiene `Arma` | El daño del arma suma al poder |
| `VentanaJuego` tiene `TableroPanel` y `PanelInformacion` | Partes de la ventana |

## 10. Unidad 6: tópicos abstractos

### 10.1 Clases abstractas (6.1)

`Edificio` no se puede instanciar y obliga a sus subclases a definir:

```java
public abstract String getCodigo();
public abstract int getIngreso();
public abstract char getSimbolo();
```

La interfaz `Atacable` incluye además un método con implementación (`default`):
`estaDestruido()`.

### 10.2 Genericidad (6.2)

`Repositorio<T>` es una clase genérica: recibe una función que convierte una línea en un
objeto de tipo `T` y otra que obtiene su clave.

```java
public Map<String, T> cargar() throws IOException
```

`GestorPartida` la usa para construir el diccionario de tipos de unidad.

| Estructura | Uso |
|---|---|
| `ArrayList`, `List` | Unidades, edificios y destinos |
| `EnumMap` | Jugador de cada bando |
| `LinkedHashMap` | Diccionario de tipos, en el orden del archivo |
| `HashMap`, `HashSet`, `ArrayDeque` | Búsqueda de caminos y animaciones |
| Arreglo `Casilla[][]` | El mapa |

No hay un método genérico declarado por el proyecto (como `static <T> ...`).

### 10.3 Constantes y objetos compartidos (6.3)

- Constantes `static final`: `INGRESO`, `DEFENSA`, `DANO_MINIMO`, `LARGO_MAXIMO`.
- Atributos `final`: no cambian después de construir el objeto.
- Cada `TipoUnidad` existe una vez y **lo comparten** todas las unidades de ese tipo.
- Los valores de `Bando` y `Terreno` son objetos únicos compartidos.

## 11. Base de datos en archivos .txt

Los campos se separan con `|`; se ignoran espacios alrededor, líneas vacías y las que
empiezan con `#`.

| Archivo | Contenido | Campos |
|---|---|---|
| `unidades.txt` | Tipos de unidad | tipo, nombre, vida, ataque, defensa, movimiento, alcance, costo, arma, daño, cruza agua |
| `mapa.txt` | Terreno | `.` llano, `*` bosque, `^` montaña, `~` agua |
| `escenario.txt` | Inicio de partida | Registros TURNO, JUGADOR, EDIFICIO y UNIDAD |
| `partidas/Nombre.txt` | Partida guardada | Mismos registros, más quién empezó |
| `historial.txt` | Jugadas | Texto, una línea por evento |

## 12. Reglas del juego

- Ambos jugadores tienen 100 de oro en su primer turno.
- Cada turno se cobra: castillo +20, mina +30.
- Costos: Guerrero 60, Mago 80, Paladín 110.
- El movimiento se cuenta sin diagonales. Solo el Mago puede saltar agua.
- Daño = ataque + arma - defensa - defensa del terreno (mínimo 1).
- Bosque da +4 de defensa y montaña +8.
- Una unidad entrenada actúa a partir del siguiente turno.

## 13. Manejo de errores

- Una jugada no permitida lanza `ReglaException` y la interfaz muestra el motivo.
- Un `.txt` incorrecto produce `IOException` con el archivo, la línea y la causa.
- Los constructores y `Partida.agregar` rechazan datos imposibles con
  `IllegalArgumentException`.

## 14. Ejecución

- **Eclipse:** abrir `ProyectoPOO` y ejecutar `Proyecto.Main`.
- **Consola:** agregar el argumento `--consola`; el comando `ayuda` lista las órdenes.
- **Navegador:** https://322234017kike.github.io/Proyecto-Videojuego-POO/
- **Código:** https://github.com/322234017kike/Proyecto-Videojuego-POO

## 15. Trabajo pendiente

1. Módulo C++ con herencia: clase abstracta `Unidad`, herencia virtual y múltiple
   (`Paladin`), composición con `Arma`, funciones virtuales, destructores, operadores
   redefinidos y función amiga, leyendo `unidades.txt`.
2. Un método genérico propio en Java.
3. Usar el constructor de copia dentro del juego, por ejemplo para deshacer una jugada.
