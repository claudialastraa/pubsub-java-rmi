# 📨 PubSub con Java RMI

Sistema **editor/subscriptor (publish/subscribe)** distribuido desarrollado en **Java RMI**, con un broker central y clientes que publican y consumen eventos por temas. Proyecto en pareja de la asignatura de Sistemas Distribuidos (Grado en Ingeniería Informática, UPM).

---

## 🧩 Descripción

El sistema se basa en un proceso **broker** que almacena los eventos y gestiona los temas, y en clientes que actúan como editores o subscriptores.

Funcionalidades implementadas:

* Creación y borrado dinámico de temas, con **notificación a todos los subscriptores** mediante callbacks RMI
* Temas **jerárquicos** (`deportes/futbol/liga`) y subscripción múltiple con **patrones glob** (`deportes/*`)
* Modelo **pull**: el broker guarda los eventos y cada subscriptor recoge los suyos
* Eventos formados por un tema y una colección de pares clave-valor
* Modo adicional de **cola de mensajes**, en el que cada evento lo consume un único cliente

---

## ⚙️ Aspectos técnicos

* Interfaces remotas compartidas entre broker y clientes
* Patrón **factoría remota** para crear un objeto subscriptor por cliente
* **Callbacks** del broker hacia los clientes
* Acceso concurrente seguro al estado del broker (`synchronized`)
* Batería de pruebas con varios clientes simultáneos

---

## 🛠️ Tecnologías

Java · Java RMI · concurrencia

---

## 🚀 Compilación y ejecución

Requiere Java (JDK) y un sistema Linux.

```bash
./compile_all.sh                          # compila common, broker y cliente
cd broker_node
./start_rmiregistry.sh 1099 &             # arranca el registro RMI
./execute_broker.sh 1099                  # arranca el broker
# en otra terminal:
cd client_node
./execute.sh Test localhost 1099          # lanza el programa de prueba
```

---

## 📁 Estructura

```
common/        # interfaces remotas compartidas (PubSub, Subscriber, Event)
broker_node/   # broker: PubSubImpl, SubscriberImpl, Topic
client_node/   # cliente y programas de prueba
```

---

## 👥 Autores

* Claudia Lastra Díaz
* Pablo García Arroyo

