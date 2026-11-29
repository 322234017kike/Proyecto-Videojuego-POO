# Imperios: diagramas UML

Los diagramas están en formato Mermaid. Se ven dibujados en GitHub, en VS Code con una
extensión de Mermaid o pegando cada bloque en https://mermaid.live

## 1. Casos de uso

```mermaid
flowchart LR
    J([Jugador])
    subgraph Imperios
        A(Iniciar partida nueva)
        K(Sortear quién empieza)
        L(Salir)
        B(Mover unidad)
        C(Atacar objetivo)
        D(Entrenar unidad)
        E(Terminar turno)
        F(Guardar partida con nombre)
        G(Elegir y cargar partida)
        H(Cobrar ingreso)
        I(Registrar en historial)
    end
    J --- A
    J --- L
    A -. include .-> K
    J --- B
    J --- C
    J --- D
    J --- E
    J --- F
    J --- G
    E -. include .-> H
    B -. include .-> I
    C -. include .-> I
    D -. include .-> I
    E -. include .-> I
```

## 2. Clases en Java

```mermaid
classDiagram
    class Atacable {
        <<interface>>
        +getBando() Bando
        +getPosicion() Posicion
        +getVida() int
        +getDefensa() int
        +recibirDano(int)
        +estaDestruido() boolean
    }
    class Unidad {
        -int id
        -Posicion posicion
        -int vida
        -boolean haMovido
        -boolean haAtacado
        +Unidad(Unidad otra)
        +mover(Posicion)
        +mover(int, int)
        +getPoder() int
    }
    class Edificio {
        <<abstract>>
        -int vida
        +getCodigo()* String
        +getIngreso()* int
        +getSimbolo()* char
    }
    class Partida {
        -int turno
        -Bando bandoActual
        -Bando primerBando
        +comenzarCon(Bando)
        +objetivoEn(Posicion) Atacable
        +estaLibre(Posicion) boolean
        +getGanador() Bando
        +cambiarTurno()
    }
    class ServicioJuego {
        +mover(int, Posicion) String
        +atacar(int, Posicion) String
        +entrenar(TipoUnidad) String
        +terminarTurno() String
        +destinosPosibles(int) List~Posicion~
        +objetivosPosibles(int) List~Posicion~
    }
    class MenuPrincipal {
        -nuevaPartida()
        -mostrarGuardadas()
    }
    class DialogoNombre {
        +pedir(Component)$ String
    }
    class GestorPartida {
        +nueva() Partida
        +nueva(Bando) Partida
        +listarGuardadas() List~String~
        +guardar(Partida, String)
        +cargar(String) Partida
    }
    class Animaciones {
        +registrar(Partida, double)
        +posicionDe(Unidad, double) double[]
    }
    JButton <|-- BotonMedieval
    JPanel <|-- FondoMenu
    Icon <|.. Moneda
    Scrollable <|.. PanelInformacion
    MainWeb ..> Main : version web
    MenuPrincipal *-- FondoMenu
    MenuPrincipal *-- BotonMedieval
    PanelInformacion *-- BotonMedieval
    PanelInformacion --> Moneda
    TableroPanel *-- Animaciones
    TableroPanel ..> Dibujos
    TableroPanel ..> Victoria
    FondoMenu ..> Dibujos
    Dibujos ..> Estilo
    BotonMedieval ..> Estilo
    JFrame <|-- MenuPrincipal
    MenuPrincipal --> GestorPartida
    MenuPrincipal ..> VentanaJuego : abre
    VentanaJuego ..> MenuPrincipal : regresa al cerrar
    VentanaJuego ..> DialogoNombre
    class VentanaJuego {
        +entrenar(TipoUnidad)
        +terminarTurno()
        +guardar()
    }
    class Acciones {
        <<interface>>
    }
    JFrame <|-- VentanaJuego
    JPanel <|-- TableroPanel
    JPanel <|-- PanelInformacion
    Acciones <|.. VentanaJuego
    VentanaJuego *-- TableroPanel
    VentanaJuego *-- PanelInformacion
    VentanaJuego --> ServicioJuego
    VentanaJuego --> GestorPartida
    PanelInformacion --> Acciones
    class Repositorio~T~ {
        +cargar() Map~String, T~
    }
    Atacable <|.. Unidad
    Atacable <|.. Edificio
    Edificio <|-- Castillo
    Edificio <|-- Mina
    Partida *-- "1" Mapa
    Mapa *-- "many" Casilla
    Casilla --> Terreno
    Partida *-- "2" Jugador
    Partida *-- "many" Unidad
    Partida *-- "many" Edificio
    Unidad --> TipoUnidad
    TipoUnidad *-- Arma
    note for TipoUnidad "cruzaAgua: solo el Mago salta el lago"
    ServicioJuego --> Partida
    JuegoConsola --> ServicioJuego
    JuegoConsola --> VistaConsola
    JuegoConsola --> GestorPartida
    GestorPartida ..> Repositorio~T~
    GestorPartida ..> ArchivoTxt
    GestorPartida ..> Partida
```

## 3. Clases en C++ (diseño pendiente de programar)

```mermaid
classDiagram
    class Unidad {
        <<abstract>>
        #int vida
        +atacar()* int
    }
    class Guerrero
    class Mago
    class Paladin
    class Arma
    Unidad <|-- Guerrero : virtual
    Unidad <|-- Mago : virtual
    Guerrero <|-- Paladin
    Mago <|-- Paladin
    Unidad *-- Arma
```

## 4. Secuencia de un ataque

```mermaid
sequenceDiagram
    actor J as Jugador
    participant C as JuegoConsola
    participant S as ServicioJuego
    participant P as Partida
    participant O as Objetivo (Atacable)
    participant G as GestorPartida
    J->>C: atacar ID X Y
    C->>S: atacar(id, posicion)
    S->>P: buscarUnidad(id)
    S->>P: objetivoEn(posicion)
    P-->>S: objetivo
    alt jugada no permitida
        S-->>C: ReglaException
        C-->>J: No se puede (motivo)
    else jugada válida
        S->>S: calcularDano()
        S->>O: recibirDano(dano)
        S->>P: eliminarDestruidos()
        S-->>C: resultado
        C->>G: registrar(evento)
        C-->>J: mapa y resultado
    end
```

## 5. Estados de la partida

```mermaid
stateDiagram-v2
    [*] --> Menu
    Menu --> TurnoAzul : nueva, sale azul
    Menu --> TurnoRojo : nueva, sale rojo
    Menu --> TurnoAzul : cargar
    Menu --> [*] : salir
    TurnoAzul --> Menu : cerrar ventana
    TurnoRojo --> Menu : cerrar ventana
    Terminada --> Menu : cerrar ventana
    TurnoAzul --> TurnoRojo : fin
    TurnoRojo --> TurnoAzul : fin
    TurnoAzul --> Terminada : cae el castillo rojo
    TurnoRojo --> Terminada : cae el castillo azul
    Terminada --> TurnoAzul : nueva (consola)
    Terminada --> TurnoRojo : nueva (consola)
    Terminada --> [*] : salir
```
