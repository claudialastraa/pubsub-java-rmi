// Clase que implementa la interfaz remota Subscriber
package broker;

import java.rmi.RemoteException;
import java.rmi.NoSuchObjectException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Collection;
import java.util.UUID;
import pubsub.Subscriber;
import pubsub.SubscriberCallback;
import pubsub.Event;
import java.util.List;
import java.util.ArrayList;
import java.util.Queue;
import java.util.LinkedList;
import java.nio.file.FileSystems;
import java.nio.file.PathMatcher;
import java.nio.file.Paths;

class SubscriberImpl extends UnicastRemoteObject implements Subscriber  {
    public static final long serialVersionUID=1234567890L;

    UUID subUUID; // para facilitar depuración
    PubSubImpl ps; // para acceder a funcionalidad del servicio general

    // para notificar al subscriptor de creación y destrucción de temas
    transient SubscriberCallback scbk;

    private List<String> listaTemas;
    private Queue<Event> colaEventos;
    private boolean finalizado;

    public SubscriberImpl(PubSubImpl p, SubscriberCallback s) throws RemoteException {
        scbk = s;
        subUUID = UUID.randomUUID();
        ps = p;
        listaTemas = new ArrayList<String>();
        colaEventos = new LinkedList<Event>();
        finalizado = false;
    }

    private void comprobarFinalizado() throws NoSuchObjectException {
        if (finalizado) {
            throw new NoSuchObjectException("this subscriber has already finished");
        }
    }

    public UUID getUUID() throws RemoteException {
        comprobarFinalizado();
        return subUUID;
    }

    public int subscribe(String topic, boolean glob) throws RemoteException {
        comprobarFinalizado();

        if (glob) {
            int subscripcionesRealizadas = 0;

            PathMatcher comparadorPatron = FileSystems.getDefault().getPathMatcher("glob:" + topic);

            for (String nombreTema : ps.getTopicNames()) {
                if (comparadorPatron.matches(Paths.get(nombreTema))) {
                    Topic tema = ps.getTopic(nombreTema);

                    if (tema != null && !listaTemas.contains(nombreTema)) {
                        boolean anyadido = tema.addSubscriber(this);

                        if (anyadido) {
                            listaTemas.add(nombreTema);
                            subscripcionesRealizadas++;
                        }
                    }
                }
            }

            return subscripcionesRealizadas;
        }

        Topic tema = ps.getTopic(topic);

        if (tema == null) {
            return 0;
        }

        if (listaTemas.contains(topic)) {
            return 0;
        }

        boolean anyadido = tema.addSubscriber(this);

        if (!anyadido) {
            return 0;
        }

        listaTemas.add(topic);
        return 1;
    }

    public Event getEvent() throws RemoteException {
        comprobarFinalizado();
        return colaEventos.poll();
    }

    public void addEvent(Event evento) {
        colaEventos.add(evento);
    }

    public Collection<String> topicListBySubscriber() throws RemoteException {
        comprobarFinalizado();
        return new ArrayList<String>(listaTemas);
    }

    public boolean unsubscribe(String topic) throws RemoteException {
        comprobarFinalizado();

        Topic tema = ps.getTopic(topic);

        if (tema == null) {
            return false;
        }

        if (!listaTemas.contains(topic)) {
            return false;
        }

        boolean eliminado = tema.removeSubscriber(this);

        if (!eliminado) {
            return false;
        }

        listaTemas.remove(topic);
        return true;
    }

    public void exit() throws RemoteException {
        comprobarFinalizado();

        for (String nombreTema : new ArrayList<String>(listaTemas)) {
            Topic tema = ps.getTopic(nombreTema);

            if (tema != null) {
                tema.removeSubscriber(this);
            }
        }

        listaTemas.clear();
        colaEventos.clear();

        ps.removeSubscriber(this);

        finalizado = true;
    }
}