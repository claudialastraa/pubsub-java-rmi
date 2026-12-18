// clase Topic
package broker;

import java.util.Queue;
import java.util.LinkedList;
import java.util.List;
import java.util.ArrayList;
import java.util.Collection;
import pubsub.Event;
import pubsub.Subscriber;

class Topic {
    private Queue<Event> colaEventos;
    private List<Subscriber> listaSubscriptores;

    public Topic() {
        colaEventos = new LinkedList<Event>();
        listaSubscriptores = new ArrayList<Subscriber>();
    }

    public void addEvent(Event evento) {
        colaEventos.add(evento);
    }

    public Event getEvent() {
        return colaEventos.poll();
    }

    public boolean addSubscriber(Subscriber subscriptor) {
        if (listaSubscriptores.contains(subscriptor)) {
            return false;
        }

        listaSubscriptores.add(subscriptor);
        return true;
    }

    public boolean removeSubscriber(Subscriber subscriptor) {
        return listaSubscriptores.remove(subscriptor);
    }

    public Collection<Subscriber> getSubscribers() {
        return new ArrayList<Subscriber>(listaSubscriptores);
    }
}