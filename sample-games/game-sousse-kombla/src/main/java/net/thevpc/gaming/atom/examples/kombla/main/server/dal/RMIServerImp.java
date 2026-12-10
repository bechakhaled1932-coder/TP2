package net.thevpc.gaming.atom.examples.kombla.main.server.dal;

import net.thevpc.gaming.atom.examples.kombla.main.shared.dal.RMIClient;
import net.thevpc.gaming.atom.examples.kombla.main.shared.dal.RMIServer;
import net.thevpc.gaming.atom.examples.kombla.main.shared.model.DynamicGameModel;
import net.thevpc.gaming.atom.examples.kombla.main.shared.model.StartGameInfo;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

abstract class RMIServerImp extends UnicastRemoteObject implements RMIServer {
    private MainServerDAOListener listener ;
    private final Map<Integer , RMIClient> callbacks = new ConcurrentHashMap<>();
    public RMIServerImp (MainServerDAOListener listener)throws RemoteException{
        super();
        this.listener = listener ;
    }
    @Override
    public StartGameInfo join(String playerName, RMIClient callback) throws RemoteException {
        StartGameInfo info = listener.onReceivePlayerJoined(playerName);
        callbacks.put(info.getPlayerId(),callback);
        return info ;
    }
    public void broadcastModel(DynamicGameModel model){

    }

    @Override
    public void moveLeft(int playerId) throws RemoteException{
        listener.onReceiveMoveLeft(playerId);
    }
    @Override
    public void moveRight(int playerId) throws RemoteException{
        listener.onReceiveMoveRight(playerId);
    }
    @Override
    public void moveUp(int playerId) throws RemoteException{
        listener.onReceiveMoveUp(playerId);
    }
    @Override
    public void moveDown(int playerId) throws RemoteException{
        listener.onReceiveMoveDown(playerId);
    }
    @Override
     public void releaseBomb(int playerId) throws RemoteException{
        listener.onReceiveReleaseBomb(playerId);
    }

}
