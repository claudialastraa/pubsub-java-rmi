# Publish/Subscribe System with Java RMI

Pair project for the **Distributed Systems** course of the **Bachelor's Degree in Computer Engineering (Universidad Politécnica de Madrid)**.

## Overview

This project implements a **publish/subscribe** system in **Java RMI**, built around a central process that acts as a **broker**. Clients can publish events on a topic and subscribe to the topics they are interested in to receive the matching events.

Each event consists of a topic and a collection of key-value pairs. The system follows a ***pull*** model: the broker stores the events and subscribers fetch them.

The goal of the project is to work with remote method invocation, the design of distributed services and concurrency management in a server accessed by many clients at once.

## Features

- **Dynamic topic creation and deletion**. Every subscriber is notified when a topic is created or removed.
- **Hierarchical topics**, organised like file paths (for example, `sports/football/league`).
- **Glob pattern subscriptions**, to subscribe to several topics in a single operation (for example, `sports/*`).
- Event publishing and retrieval of pending events by each subscriber.
- Unsubscribing and clean subscriber exit.
- **Message queue mode**, where each event is consumed by a single client, as an alternative to the classic publish/subscribe model.

## Technical details

The broker exposes a remote service (`PubSub`) through the RMI registry. Subscribers are created with the **remote factory** pattern: the broker creates a remote `Subscriber` object for each client, which keeps track of its subscriptions and pending events.

Topic creation and deletion notifications are delivered through **callbacks**, that is, the broker invokes remote methods on the client itself.

Since many clients access the broker at the same time, operations on its state are protected with **synchronisation** (`synchronized`). Pattern subscriptions are resolved with Java's `PathMatcher`.

## Technologies

- **Java**
- **Java RMI** (remote objects, registry, callbacks)
- Java concurrency

## Build and run

```bash
./compile_all.sh                  # build common, broker and client

cd broker_node
./start_rmiregistry.sh 1099 &     # start the RMI registry
./execute_broker.sh 1099          # start the broker

# in another terminal
cd client_node
./execute.sh Test localhost 1099  # run the test program
```

## Repository structure

```text
.
├── README.md
├── compile_all.sh
├── common          # shared remote interfaces: PubSub, Subscriber, Event
├── broker_node     # broker: PubSubImpl, SubscriberImpl, Topic
└── client_node     # service access and test programs
```

## Authors

- Claudia Lastra Díaz
- Pablo García Arroyo
