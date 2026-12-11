package net.thevpc.gaming.atom.examples.kombla.main.server.dal;

import net.thevpc.gaming.atom.examples.kombla.main.client.dal.MainClientDAOListener;
import net.thevpc.gaming.atom.examples.kombla.main.shared.engine.AppConfig;
import net.thevpc.gaming.atom.examples.kombla.main.shared.model.StartGameInfo;

import java.io.*;
import java.net.Socket;

public class SocketMainServerDAO  implements MainServerDAO{
    private MainClientDAOListener listener ;
    private AppConfig config ;
    private Socket socket ;
    private DataOutputStream out ;
    private DataInputStream in ;
    private Thread reader ;

    @Override
    public void start(MainClientDAOListener listener , AppConfig properties ){
        this.listener = listener ;
        this.config = properties ;
    }

    @Override
    public StartGameInfo connect(){
        try{
            socket = new Socket(config.getServerAddress() , config.getServerPort()) ;
            in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
            out = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
            handshake();
            reader = new Thread(this::onLoopReceiveModelChanged, "kb-read");
            reader.setDaemon(true);
            reader.start();
            return StartGameInfo() ;
        } catch (IOException e){
            closeQuietly() ;
            throw new RuntimeException("cannot join game :" + e.getMessage(), e);
        }
    }
}
