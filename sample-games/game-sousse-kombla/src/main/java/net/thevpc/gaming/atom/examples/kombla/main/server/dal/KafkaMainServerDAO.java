package net.thevpc.gaming.atom.examples.kombla.main.server.dal;

import com.sun.org.slf4j.internal.LoggerFactory;
import net.thevpc.gaming.atom.examples.kombla.main.shared.engine.AppConfig;
import net.thevpc.gaming.atom.examples.kombla.main.shared.model.DynamicGameModel;
import net.thevpc.gaming.atom.examples.kombla.main.shared.model.StartGameInfo;

import java.time.Duration;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

public class KafkaMainServerDAO implements MainServerDAO{
    private static final logger LOG = LoggerFactory.getLogger(KafkaMainServerDAO.class);
    private final Map<String , Integer> playerByClient = new ConcurrentHashMap<>();
    private final Map<String , Long > lastSequence = new ConcurrentHashMap<>();
    private MainServerDAOListener listener ;
    private AppConfig cfg ;
    private KafkaProducer < String , GameEvent> producer ;
    private volatile boolean running ;
    private Thread commandsThread ;
    public void start (MainServerDAOListener l , AppConfig c) {
        this.listener = l  ;
        this.cfg = c ;
        this.producer = new KafkaProducer <>(KafkaConfig.producer(c));
        this.running = true ;
        this.commandsThread = new Thread(
                this::consumeCommands , "kombla-kafka-commands");
        this.commandsThread.setDaemon(true);
        this.commandsThread.start();
        private void consumeCommands(){
            Properties p = KafkaConfig.consumer(cfg, "kombla-simulation", false);
            try (KafkaConsumer<String , GameEvent> c = new KafkaConsumer<>(p)){
                c.subscribe(list.of(KafkaTopics.COMMANDS));
                while (running) {
                    for (consumerRecord<String , GameEvent> r :
                        c.poll(Duration.ofMillis(200))){
                        try {
                            dispatch(r.value());
                            c.commitSync() ;
                        }catch (RuntimeException ex) {
                            LOG.warn("commande en echec , offset non commité " , ex);
                        }
                    }
                }

            }
        }
        private void dispatch(GameEvent e) {
            if (e instanceof JoinEvent join) {
                if (playerByClient.containsKey(join.clientId())) return;
                StartGameInfo info =
                        listener.onReceivePlayerJoined(join.playerName());
                playerByClient.put(join.clientId() , info.getPlayerId());
                send(KafkaTopics.REPLIES, join.clientId()),
                        new JoinReply(join.clientId() , info));
                return;
            }
            if (e instanceof CommandEvent cmd) {
                Integer playerId = playerByClient.get(cmd.clientId());
                if (playerId == null) return;
                long last = lastSequence.getOrDefault(cmd.clientId());
                if (cmd.sequence () <= last) return;
                switch (cmd.command()) {
                    case"MOVE_LEFT" -> listener.onReceiveMoveLeft(playerId);
                    case"MOVE_RIGHT" -> listener.onReceiveMoveRight(playerId);
                    case"MOVE_UP" -> listener.onReceiveMoveUp(playerId);
                    case"MOVE_DOWN" -> listener.onReceiveMoveDown(playerId);
                    case"FIRE" -> listener.onReceiveReleaseBomb(playerId);
                    default -> LOG.warn("commande inconnue {}" , cmd.command()) ;
                }
                lastSequence.put(cmd.clientId(), cmd.sequence()) ;
            }
        }
        public void sendModelChanged (DynamicGameModel m ) {
            FrameEvent e = FrameEvent.of(cfg.getGameId() , m) ;
            producer.send(new ProducerRecord<>)
                    KafkaTopics.FRAMES, cfg.getGameId(), e),
                    (meta, ex) -> {
                        if (ex != null) LOG.warn("frame perdue", ex);

            });
        }
    }

}
