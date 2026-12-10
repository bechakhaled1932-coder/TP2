package net.thevpc.gaming.atom.examples.kombla.main.shared.dal;
import java.awt.*;
import java.io.*;
import java.io.DataInputStream ;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

import net.thevpc.gaming.atom.examples.kombla.main.shared.model.DynamicGameModel;
import net.thevpc.gaming.atom.examples.kombla.main.shared.model.StartGameInfo;
import net.thevpc.gaming.atom.model.DefaultPlayer;
import net.thevpc.gaming.atom.model.Player;
import net.thevpc.gaming.atom.model.Sprite;


public class ProtocolCodec{

    //StartGameInfo

    public static void writeStartGameInfo(DataOutputStream x , StartGameInfo info) throws IOException{
            x.writeInt(info.getPlayerId());
            int[][] maze = info.getMaze();
            x.writeInt(maze.length);
            x.writeInt(maze[0].length);
            for (int i = 0 ; i < maze.length ; i++){
                for (int j = 0 ; j< maze[0].length ; j++){
                    x.writeInt(maze[i][j]);
                }
            }
        }



    public static StartGameInfo readStartGameInfo(DataInputStream x) throws IOException{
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

    //Player

    public static void writePlayer(DataOutputStream x , Player p) throws IOException{
            x.writeInt(p.getId());
            x.writeUTF(p.getName());
            Color color = p.getColor();
            String colorSTR = color.toString();
            x.writeUTF(colorSTR);


    }


    public static Player readPlayer(DataInputStream x) throws IOException{
            int id = x.readInt() ;
            String name = x.readUTF();
            String colorSTR = x.readUTF();
            Color color = Color.decode(colorSTR);
            return new DefaultPlayer(id , name , color);


    }


    //Sprite

    public static void writeSprite(DataOutputStream x , Sprite sprite) throws IOException{

        x.writeInt(sprite.getId());
        x.writeUTF(sprite.getName());
        x.writeUTF(sprite.getKind());
        x.writeInt(sprite.getPlayerId());

        x.writeDouble(sprite.getX());
        x.writeDouble(sprite.getY());
        x.writeDouble(sprite.getWidth());
        x.writeDouble(sprite.getHeight());

        x.writeDouble(sprite.getDirection());
        x.writeDouble(sprite.getSpeed());
        x.writeDouble(sprite.getAngularSpeed());

        x.writeInt(sprite.getLife());
        x.writeInt(sprite.getMaxLife());

        x.writeInt(sprite.getLayer());
        x.writeInt(sprite.getStyle());
        x.writeInt(sprite.getSight());
        x.writeInt(sprite.getMovementStyle());

        x.writeBoolean(sprite.isMoving());
        x.writeBoolean(sprite.isCrossable());

    }

    public static Sprite readSprite(DataInputStream x) throws IOException{
        int id = x.readInt();
        String name = x.readUTF();
        String kind = x.readUTF();
        int playerID = x.readInt();

        double X = x.readDouble();
        double Y = x.readDouble();
        double width = x.readDouble();
        double height = x.readDouble();

        double direction = x.readDouble();
        double speed = x.readDouble();
        double angularSpeed = x.readDouble();

        int life = x.readInt();
        int maxLife = x.readInt();

        int layer = x.readInt();
        int style = x.readInt();
        int sight = x.readInt();
        int mouvementStyle = x.readInt();

        boolean moving = x.readBoolean();
        boolean corssable = x.readBoolean();



    }

    //DynamicGameModel

    public static void writeDynamicGameModel(DataOutputStream x, DynamicGameModel model) throws IOException{
        x.writeLong(model.getFrame());
        List<Player> players = model.getPlayers();
        x.writeInt(players.size());
        for (Player p : players){
            writePlayer(x,p);
        }
        List<Sprite> sprites = model.getSprites();
        for (Sprite s : sprites) {
            writeSprite(x , s);
        }


    }

    public static DynamicGameModel readDynamicGameModel(DataInputStream x) throws IOException{
        long frame = x.readLong();
        int nPlayers = x.readInt();
        int nSprites = x.readInt();
        List<Player> players = new ArrayList<>(nPlayers);
        List<Sprite> sprites = new ArrayList<>(nSprites);
        for (int i = 0 ; i < nPlayers ; i++ ){
            players.add(readPlayer(x)) ;
        }
        for (int j = 0 ; j < nSprites ; j++){
            sprites.add(readSprite(x)) ;
        }


    }

}