// Servidor que implementa la interfaz remota PubSub
package broker;
import java.rmi.RemoteException;
import java.rmi.NoSuchObjectException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Collection;
import pubsub.Event;
import pubsub.PubSub;
import pubsub.Subscriber;
import pubsub.SubscriberCallback;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;

class PubSubImpl extends UnicastRemoteObject implements PubSub  {
    public static final long serialVersionUID=1234567890L;

    private Map<String, Topic> mapaTemas;
    private List<Subscriber> listaSubscriptores;

    public PubSubImpl() throws RemoteException {
        mapaTemas = new HashMap<String, Topic>();
        listaSubscriptores = new ArrayList<Subscriber>();
    }

    public int getVersion() throws RemoteException { // ya programada
        return version;
    }

    public synchronized boolean createTopic(String topic) throws RemoteException {
        if (mapaTemas.containsKey(topic)) {
            return false;
        }

        mapaTemas.put(topic, new Topic());

        for (Subscriber subscriptor : listaSubscriptores) {
            SubscriberImpl subscriptorImpl = (SubscriberImpl) subscriptor;

            if (subscriptorImpl.scbk != null) {
                try {
                    subscriptorImpl.scbk.topicAdded(topic);
                } catch (RemoteException e) {
                }
            }
        }

        return true;
    }

    public synchronized Collection<String> topicList() throws RemoteException {
        return new ArrayList<String>(mapaTemas.keySet());
    }

    public synchronized boolean publish(Event ev) throws RemoteException {
        Topic tema = mapaTemas.get(ev.getTopic());

        if (tema == null) {
            return false;
        }

        tema.addEvent(ev);

        for (Subscriber subscriptor : tema.getSubscribers()) {
            SubscriberImpl subscriptorImpl = (SubscriberImpl) subscriptor;
            subscriptorImpl.addEvent(ev);
        }

        return true;
    }

    public synchronized Event consumeEvent(String topic) throws RemoteException {
        Topic tema = mapaTemas.get(topic);

        if (tema == null) {
            throw new NoSuchObjectException("topic does not exist");
        }

        return tema.getEvent();
    }

    public synchronized Subscriber initSubscriber(SubscriberCallback c) throws RemoteException {
        Subscriber nuevoSubscriptor = new SubscriberImpl(this, c);
        listaSubscriptores.add(nuevoSubscriptor);
        return nuevoSubscriptor;
    }

    public synchronized Collection<Subscriber> subscriberList() throws RemoteException {
        return new ArrayList<Subscriber>(listaSubscriptores);
    }

    public synchronized Collection<Subscriber> subscriberListByTopic(String topic) throws RemoteException {
        Topic tema = mapaTemas.get(topic);

        if (tema == null) {
            return null;
        }

        return tema.getSubscribers();
    }

    synchronized Topic getTopic(String nombreTema) {
        return mapaTemas.get(nombreTema);
    }

    synchronized Collection<String> getTopicNames() {
        return new ArrayList<String>(mapaTemas.keySet());
    }

    synchronized void removeSubscriber(Subscriber subscriptor) {
        listaSubscriptores.remove(subscriptor);
    }

    public synchronized boolean deleteTopic(String topic) throws RemoteException {
       return false;
    }

    static public void main (String args[])  {
        if (args.length!=1) {
            System.err.println("Usage: PubSubImpl registryPortNumber");
            return;
        }
        try {
            PubSub ps = new PubSubImpl();
            Server.init(ps, args[0]);
        }
        catch (Exception e) {
            System.err.println("PubSubImpl exception: " + e.toString());
            System.exit(1);
        }
    }
}