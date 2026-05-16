package org.example.network;
import java.io.ByteArrayInputStream;
import java.io.ObjectInputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.List;

public class UdpClient {

    private static final int BUFFER_SIZE = 60_000;

    public static void main(String[] args) {
        String teamQuery = "Arsenal";
        System.out.println("[UDP Client] Querying matches for: " + teamQuery);

        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(5000);

            InetAddress address = InetAddress.getByName("localhost");
            byte[] queryBytes = teamQuery.getBytes();
            DatagramPacket request = new DatagramPacket(
                    queryBytes, queryBytes.length, address, UdpServer.PORT
            );
            socket.send(request);

            byte[] buf = new byte[BUFFER_SIZE];
            DatagramPacket response = new DatagramPacket(buf, buf.length);
            socket.receive(response);

            @SuppressWarnings("unchecked")
            List<MatchResult> results = (List<MatchResult>) deserialize(
                    response.getData(), response.getLength()
            );

            System.out.println("[UDP Client] Received " + results.size()
                    + " matches for " + teamQuery + ":\n");
            results.forEach(r -> System.out.println("  " + r));

        } catch (Exception e) {
            System.err.println("[UDP Client] Error: " + e.getMessage());
        }
    }

    private static Object deserialize(byte[] data, int length) throws Exception {
        try (ObjectInputStream ois = new ObjectInputStream(
                new ByteArrayInputStream(data, 0, length))) {
            return ois.readObject();
        }
    }
}