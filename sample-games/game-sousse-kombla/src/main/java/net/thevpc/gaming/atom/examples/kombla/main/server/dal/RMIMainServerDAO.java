package net.thevpc.gaming.atom.examples.kombla.main.server.dal;

import net.thevpc.gaming.atom.examples.kombla.main.shared.dal.RMIServer;
import net.thevpc.gaming.atom.examples.kombla.main.shared.engine.AppConfig;
import net.thevpc.gaming.atom.examples.kombla.main.shared.model.DynamicGameModel;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

abstract class RMIMainServerDAO implements MainServerDAO {
    private Registry registry ;
    private GameServerImpl servant ;
    public void start(MainServerDAOListener l , AppConfig cfg){
        try {
            registry= LocateRegistry.createRegistry(cfg.getServerPort());
            servant = new GameServerImpl(l) ;
            registry.rebind("kombla-main" , servant);
            System.out.println("bound:" + Arrays.toString(registry.list()));
        } catch (RemoteException e ) {
            throw new RuntimeException("cannot bind" , e) ;
        }
    }
    public void sendModelChanged(DynamicGameModel m) {
        servant.broadcast(m) ;
    }
    void broadcast(DynamicGameModel m ){
        for (GameClientCallback cb : session.values())
            cb.onModelChanged(m);
    }

    private final ExecutorService push = Executors.newSingleThreadExecutor(r -> new Thread(r , "kombla-push"));
    private final AtomicReference<DynamicGameModel> pending = new AtomicReference<>();
    void broadcast (DynamicGameModel m) {
        pending.set(m);
        push.execute(() -> {
            DynamicGameModel s =pending.getAndSet(null);
            if (s == null) return ;
            for (Map.Entry<Integer , GameClientCallback> e : sessions.entrySet()) {
                try {
                    e.getValue().onModelChanged(s) ;
                }
                catch (RemoteException x) {
                    drop(e.getKey()) ;
                }
            }
        });
    }

}
