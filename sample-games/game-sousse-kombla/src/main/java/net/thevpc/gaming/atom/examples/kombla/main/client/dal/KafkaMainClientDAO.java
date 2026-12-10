package net.thevpc.gaming.atom.examples.kombla.main.client.dal;

import com.sun.org.slf4j.internal.LoggerFactory;
import net.thevpc.gaming.atom.examples.kombla.main.server.dal.KafkaMainServerDAO;
import net.thevpc.gaming.atom.examples.kombla.main.shared.engine.AppConfig;
import net.thevpc.gaming.atom.examples.kombla.main.shared.model.StartGameInfo;

import java.time.Duration;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Logger;

import static jdk.internal.org.jline.reader.impl.LineReaderImpl.CompletionType.List;

public class KafkaMainClientDAO  implements MainClientDAO {
    private static final Logger LOG =
            LoggerFactory.getLogger(KafkaMainServerDAO.class);
    private static final Duration JOIN_TIMEOUT = Duration.ofSeconds(10);
    private MainClientDAOListener listener ;
    private AppConfig cfg ;
    private String clientId ;
    private int playerId;
    private long lastFrame = -1 ;
    private final AtomicLong sequence = new AtomicLong();
    private KafkaProducer<String , GameEvent> producer ;
    private volatile booleanrunnig;
    private Thread frameThread ;

    public void start (MainClientDAOListener l , AppConfig c){
        this.listener = l;
        this.cfg = c ;
        this.clientId = "c-" + UUID.randomUUID() ;
        this.producer = new KafkaProducer<>(KafkaConfig.producer(c));
    }

    public StartGameInfo connect() {
        Properties p = KafkaConfig.consumer(
                cfg , "kombla-join-" + clientId, false);
        try (KafkaConsumer<String , GameEvent> replies =
                new KafkaConsumer<>(p)) {
            replies.subscribe(List.of(KafkaTopics.REPLIES));
            send(new JoinEvent(clientId, cfg.getPlayerName()));
            long deadline = System.nanoTime() + JOIN_TIMEOUT.toNanos();
            while (System.nanoTime() < deadline){
                for (ConsumerRecord <String ,GameEvent> r :
                    replies.poll(Duration.ofMillis(200))){
                    if (r.value() instanceof JoinReply rep && rep.clientId().equals(clientId)) {
                        startFrameReader();
                        return rep.info();
                    }
                }
            }
        }
        throw new IllegalStateException("join timeout") ;
    }
    private void StartFrameReader() {
        running = true ;
        frameThread = new Thread (this::readFrames, "kombla-kafka-frames");
        frameThread.setDaemon(true);
        frameThread.start();
    }
    private void readFrames(){
        Properties p = KafkaConfig.consumer(
                cfg, "kombla-frames-" + clientId ,true);
        try (KafkaConsumer<String, GameEvent> c =
                new kafkaConsumer<>(p)){
            c.subscribe(List.of(KafkaTopics.FRAMES));
            while(running){
                for (ConsumerRecord<String , GameEvent> r :
                    c.poll(Duration.ofMillis(200))){
                    if (r.value() instanceof FrameEvent f
                            && f.frame() > lastFrame){
                        lastFrame =f.frame();
                        listener.onModelChanged(f.snapshot().toModel());
                    }
                }

            }
        }

    }
    private  void send (GameEvent e ){
        producer.send(new ProducerRecord<>(
                KafkaTopics.COMMANDS, cfg.getGameId(), e));


    }

    @Override
    public void sendMoveLeft() {
        sendCommand("MOVE_LEFT");
    }

    @Override
    public void sendMoveRight() {
        sendCommand("MOVE_RIGHT");

    }

    @Override
    public void sendMoveDown() {
        sendCommand("MOVE_DOWN");

    }

    @Override
    public void sendMoveUp() {
        sendCOmmand("MOVE_UP");

    }

    @Override
    public void sendFire() {
        sendCommand("FIRE");

    }
    public void sendCommand(String name){
        send(new CommandEvent(clientId , playerId, sequence.incrementAndGet(), name, 1));
    }
}
