package org.example.network;

import org.example.analysis.DataGenerator;
import org.example.analysis.SeasonAnalyzer;
import org.example.analysis.SeasonStats;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class TcpServer {
    public static final int PORT = 9001;
    private static final int SEASONS = 5;
    private static final int MATCHES = 200;

    public static void main(String[] args) {
        System.out.println("[TCP Server] Listening on port " + PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket client = serverSocket.accept();
                System.out.println("[TCP Server] Client connected: " + client.getInetAddress());
                handleClient(client);
            }
        } catch (Exception e) {
            System.err.println("[TCP Server] Fatal error: " + e.getMessage());
        }
    }
    private static void handleClient(Socket client) {
        try (ObjectOutputStream out = new ObjectOutputStream(client.getOutputStream());
             ObjectInputStream  in  = new ObjectInputStream(client.getInputStream())) {

            String request = (String) in.readObject();
            System.out.println("[TCP Server] Request: " + request);

            List<SeasonSummary> summaries = buildSummaries();
            out.writeObject(summaries);
            out.flush();
            System.out.println("[TCP Server] Sent " + summaries.size() + " seasons to client.");

        } catch (Exception e) {
            System.err.println("[TCP Server] Client error: " + e.getMessage());
        }
    }

    private static List<SeasonSummary> buildSummaries() throws Exception {
        Map<String, Long> seeds = DataGenerator.generateSeasonSeeds(SEASONS);
        List<SeasonSummary> summaries = new ArrayList<>();

        for (Map.Entry<String, Long> entry : seeds.entrySet()) {
            SeasonAnalyzer analyzer = new SeasonAnalyzer(
                    entry.getKey(), entry.getValue(), MATCHES,
                    new ConcurrentLinkedQueue<>(),
                    new ConcurrentHashMap<>(),
                    new AtomicInteger()
            );
            SeasonStats stats = analyzer.call();
            summaries.add(new SeasonSummary(
                    stats.getSeason(),
                    Map.copyOf(stats.getTeamPoints()),
                    Map.copyOf(stats.getTeamGoalsScored()),
                    Map.copyOf(stats.getTeamFouls())
            ));
        }
        return summaries;
    }
}