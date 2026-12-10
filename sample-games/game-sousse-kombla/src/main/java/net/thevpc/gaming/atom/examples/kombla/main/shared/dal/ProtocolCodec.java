package net.thevpc.gaming.atom.examples.kombla.main.shared.dal;
import java.io.*;
import java.io.DataInputStream ;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

import net.thevpc.gaming.atom.examples.kombla.main.shared.model.DynamicGameModel;
import net.thevpc.gaming.atom.examples.kombla.main.shared.model.StartGameInfo;
import net.thevpc.gaming.atom.model.Player;
import net.thevpc.gaming.atom.model.Sprite;


public class ProtocolCodec{

    //StartGameInfo

    public static void writeStartGameInfo(DataOutputStream x , StartGameInfo info){
        throws IOException{
            x.writeInt(info.getPlayerId());
            int[][] maze = info.getMaze();
            x.writeInt(maze.length);
            x.writeInt(maze[0].length);
            for (int i = 0 ; i < maze.length ; i++){
                for (int j = 0 ; j< maze[0].length){
                    x.writeInt(maze[i][j]);
                }
            }
        }

    }

    public static StartGameInfo readStartGameInfo(DataInputStream x){
        throws IOException{
            int playerId = x.readInt();
            int rows = x.readInt();
            int cols = x.readInt();
            int[][] maze = new int[rows][cols];
            for (int i = 0 ; i < rows ; i++){
                for (int j = 0 ; j < cols ; j++){
                    maze[i][j] = x.readInt();
                }
            }
            return new StartGameInfo(playerId , maze);

        }
    }

    //Player

    public static void writePlayer(OutputStream x , Player player){
        throws IOException{

        }
    }

    public static Player readPlayer(InputStream x){
        throws IOException{

        }
    }

    //Sprite

    public static void writeSprite(OutputStream x , Sprite sprite){

        throws IOException{

        }
    }

    public static Sprite readSprite(InputStream x){

        throws IOException{

        }
    }

    //DynamicGameModel

    public static void writeDynamicGameModel(OutputStream x, DynamicGameModel model){

        throws IOException{

        }
    }

    public static DynamicGameModel readDynamicGameModel(InputStream x){

        throws IOException{

        }
    }

}