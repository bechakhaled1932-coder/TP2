package net.thevpc.gaming.atom.examples.kombla.main.client.dal;

import net.thevpc.gaming.atom.examples.kombla.main.shared.dal.ProtocolCodec;
import net.thevpc.gaming.atom.examples.kombla.main.shared.dal.ProtocolConstants;
import net.thevpc.gaming.atom.examples.kombla.main.shared.engine.AppConfig;
import net.thevpc.gaming.atom.examples.kombla.main.shared.model.DynamicGameModel;
import net.thevpc.gaming.atom.examples.kombla.main.shared.model.StartGameInfo;
import net.thevpc.gaming.atom.examples.kombla.main.client.dal.MainClientDAO;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.Socket;
import java.net.SocketException;

public class SocketMainClientDAO implements MainClientDAO {

    private MainClientDAOListener listener;
    private AppConfig config ;
    private DataOutputStream out ;
    private DataInputStream in ;
    private Socket socket ;

    public void start (MainClientDAOListener listener , AppConfig config){
        this.listener = listener ;
        this.config = config ;
    }

    @Override
    public StartGameInfo connect() {
        openSocket();
        sendConnectAndName() ;
        StartGameInfo info = readAnswer() ;
        startReaderThread() ;
        return info ;
    }
    private void onLoopReceiveModelChanged() {
        try{
            while (!socket.isClosed()){
                int code = in.readInt();
                if (code != ProtocolConstants.OK){
                    throw new IOException("unexpected frame" +code);
                }
                DynamicGameModel model = ProtocolCodec.readDynamicGameModel(in) ;
                listener.onModelChanged(model);
            }
        }catch (EOFException | SocketException e) {
            System.out.println("server gone : " + e);
        }catch (IOException e ) {
            e.printStackTrace();
        }finally {
            closeQuietly() ;
        }
    }
    new Thread (this::onLoopReceiveModelChanged , "kombla-reader").start() ;
}
