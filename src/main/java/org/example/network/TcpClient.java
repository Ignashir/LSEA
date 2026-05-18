package org.example.network;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;

public class TcpClient {
    public static void main(String[] args) {
        System.out.println("[TCP Client] Connecting to " + TcpServer.PORT);

        try (Socket socket = new Socket("localhost", TcpServer.PORT);
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream  in  = new ObjectInputStream(socket.getInputStream())) {

            out.writeObject("GET_SEASONS");
            out.flush();

            @SuppressWarnings("unchecked")
            List<SeasonSummary> summaries = (List<SeasonSummary>) in.readObject();
            System.out.println("[TCP Client] Received " + summaries.size() + " seasons:\n");

            for (SeasonSummary s : summaries) {
                String topTeam = s.teamPoints().entrySet().stream()
                        .max(java.util.Map.Entry.comparingByValue())
                        .map(e -> e.getKey() + " (" + e.getValue() + " pts)")
                        .orElse("n/a");
                System.out.println("Season " + s.season() + " leader: " + topTeam);
            }
        } catch (Exception e) {
            System.err.println("[TCP Client] Error: " + e.getMessage());
        }
    }
}