package net.thevpc.gaming.atom.examples.kombla.main.client.dal;

import net.thevpc.gaming.atom.examples.kombla.main.shared.engine.AppConfig;
import net.thevpc.gaming.atom.examples.kombla.main.shared.model.StartGameInfo;
import net.thevpc.gaming.atom.examples.kombla.main.client.dal.MainClientDAO;

public class SocketMainClientDAO implements MainClientDAO {

    private MainClientDAOListener listener;
    private AppConfig config ;

    public void start (MainClientDAOListener listener , AppConfig config){
        this.listener = listener ;
        this.config = config ;
    }

    @Override
    public StartGameInfo connect() {
        openSocket();
        sendConnectAndName();
        StartGameInfo info =readAnswer() ;
    }
}
