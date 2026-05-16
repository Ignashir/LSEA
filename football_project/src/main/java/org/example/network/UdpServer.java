package org.example.network;
import org.example.analysis.DataGenerator;
import org.example.analysis.SeasonAnalyzer;
import org.example.analysis.SeasonStats;
import org.example.match.Match;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;


public class UdpServer {
    public static final int PORT = 9002;

    private static final int BUFFER_IN = 256;

    private static final int MAX_PAYLOAD = 60_000;

    private static final Map<String, Long> SEASON_SEEDS =
            DataGenerator.generateSeasonSeeds(3);
    public static void main(String[] args) {
        System.out.println("[UDP Server] Listening on port " + PORT);

        try (DatagramSocket socket = new DatagramSocket(PORT)) {
            byte[] buf = new byte[BUFFER_IN];

            while (true) {
                DatagramPacket request = new DatagramPacket(buf, buf.length);
                socket.receive(request);

                String teamQuery = new String(request.getData(), 0, request.getLength()).trim();
                System.out.println("[UDP Server] Query for team: " + teamQuery);

                List<MatchResult> results = findMatches(teamQuery);

                byte[] payload = serialize(results);
                if (payload.length > MAX_PAYLOAD) {
                    System.err.println("[UDP Server] Payload too large – truncating");
                    results = results.subList(0, results.size() / 2);
                    payload = serialize(results);
                }

                DatagramPacket response = new DatagramPacket(
                        payload, payload.length,
                        request.getAddress(), request.getPort()
                );
                socket.send(response);
                System.out.println("[UDP Server] Sent " + results.size() + " match results.");
            }

        } catch (Exception e) {
            System.err.println("[UDP Server] Fatal error: " + e.getMessage());
        }
    }
    private static List<MatchResult> findMatches(String team) throws Exception {
        List<MatchResult> results = new ArrayList<>();

        for (Map.Entry<String, Long> entry : SEASON_SEEDS.entrySet()) {
            String season = entry.getKey();
            Random rng = new Random(entry.getValue());

            for (int i = 0; i < 100; i++) {
                Match m = DataGenerator.generateMatch(rng, i);
                if (m.getHost().equalsIgnoreCase(team) || m.getGuest().equalsIgnoreCase(team)) {
                    results.add(new MatchResult(
                            season, m.getHost(), m.getGuest(),
                            m.getHostPoints(), m.getGuestPoints()
                    ));
                }
            }
        }
        return results;
    }
    private static byte[] serialize(Object obj) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(obj);
        }
        return bos.toByteArray();
    }
}