package net.thevpc.gaming.atom.examples.kombla.main.server.dal;

import net.thevpc.gaming.atom.examples.kombla.main.shared.dal.RMIServer;
import net.thevpc.gaming.atom.examples.kombla.main.shared.engine.AppConfig;
import net.thevpc.gaming.atom.examples.kombla.main.shared.model.DynamicGameModel;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Arrays;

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

}
