# Sistema editor/subscriptor con Java RMI

Proyecto en pareja realizado para la asignatura **Sistemas Distribuidos** del **Grado en Ingeniería Informática (UPM)**.

## Descripción

Este proyecto consiste en la implementación, en **Java RMI**, de un sistema **editor/subscriptor** (*publish/subscribe*) con un proceso central que actúa como **broker**. Los clientes pueden publicar eventos sobre un tema y subscribirse a los temas que les interesan para recibir los eventos correspondientes.

Cada evento está formado por un tema y una colección de pares clave-valor. El sistema sigue un esquema ***pull***: el broker almacena los eventos y son los subscriptores quienes los van recogiendo.

El objetivo de la práctica es trabajar con la invocación de métodos remotos, el diseño de servicios distribuidos y la gestión de la concurrencia en un servidor al que acceden varios clientes a la vez.

## Funcionalidades implementadas

- **Creación y borrado dinámico de temas**. Todos los subscriptores reciben una notificación cuando se crea o se elimina un tema.
- **Temas jerárquicos**, organizados como rutas de ficheros (por ejemplo, `deportes/futbol/liga`).
- **Subscripción con patrones glob**, que permite subscribirse a varios temas con una sola operación (por ejemplo, `deportes/*`).
- Publicación de eventos y recogida de los eventos pendientes por parte de cada subscriptor.
- Baja de subscripciones y salida ordenada de los subscriptores.
- **Modo cola de mensajes**, en el que cada evento lo consume un único cliente, como alternativa al modelo editor/subscriptor clásico.

## Aspectos técnicos

El broker publica un servicio remoto (`PubSub`) en el registro RMI. Para dar de alta a un subscriptor se usa el patrón **factoría remota**: el broker crea un objeto remoto `Subscriber` para cada cliente, que guarda sus subscripciones y sus eventos pendientes.

Las notificaciones de creación y borrado de temas se envían mediante **callbacks**, es decir, invocando desde el broker métodos remotos del propio cliente.

Como varios clientes acceden al broker a la vez, las operaciones sobre su estado se protegen con **sincronización** (`synchronized`). Las subscripciones con patrón se resuelven con `PathMatcher` de Java.

## Tecnologías utilizadas

- Lenguaje **Java**
- **Java RMI** (objetos remotos, registro, callbacks)
- Concurrencia en Java

## Compilación y ejecución

```bash
./compile_all.sh                  # compila common, broker y cliente

cd broker_node
./start_rmiregistry.sh 1099 &     # arranca el registro RMI
./execute_broker.sh 1099          # arranca el broker

# en otra terminal
cd client_node
./execute.sh Test localhost 1099  # lanza el programa de prueba
```

## Estructura del repositorio

```text
.
├── README.md
├── compile_all.sh
├── common          # interfaces remotas compartidas: PubSub, Subscriber, Event
├── broker_node     # broker: PubSubImpl, SubscriberImpl, Topic
└── client_node     # acceso al servicio y programas de prueba
```

## Autores

- Claudia Lastra Díaz
- Pablo García Arroyo
