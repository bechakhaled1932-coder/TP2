package net.thevpc.gaming.atom.examples.kombla.main.client.dal;

import net.thevpc.gaming.atom.examples.kombla.main.shared.dal.RMIClient;
import net.thevpc.gaming.atom.examples.kombla.main.shared.model.DynamicGameModel;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

abstract class RMIClientImp extends UnicastRemoteObject implements RMIClient {

    private MainClientDAOListener listener ;
    public RMIClientImp(MainClientDAOListener listener ) throws RemoteException {
        super();
        this.listener = listener ;
    }
    @Override
    public void OnModelChanged(DynamicGameModel model) throws RemoteException {
        listener.onModelChanged(model);
    }

}