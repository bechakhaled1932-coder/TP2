package net.thevpc.gaming.atom.examples.kombla.main.client.dal;

import net.thevpc.gaming.atom.examples.kombla.main.shared.dal.RMIClient;
import net.thevpc.gaming.atom.examples.kombla.main.shared.dal.RMIServer;
import net.thevpc.gaming.atom.examples.kombla.main.shared.engine.AppConfig;
import net.thevpc.gaming.atom.examples.kombla.main.shared.model.StartGameInfo;

import java.rmi.Naming;
import java.rmi.RemoteException;


public class RMIMainClientDAO  implements MainClientDAO {
    private MainClientDAOListener listener ;
    private AppConfig cfg ;
    private CallbackImp callback;
    private RMIServer server ;
    private int playerId ;

    @Override
    public void start (MainClientDAOListener l , AppConfig C){
        this.listener = l ;
        this.cfg = cfg;
        try {
            this.callback = new CallbackImp(l) ;
        }catch (RemoteException e) {
            throw new RuntimeException(e) ;
        }
        public StartGameInfo connect() {
            try {
                server = (GameServer) Naming.lookup("rmi://" + cfg.getServerAddress() + ":" + cfg.getServerPort() + "/kombla-main");
            }
        }
    }
}
