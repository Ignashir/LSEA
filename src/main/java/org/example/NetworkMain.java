package org.example;

import org.example.network.TcpClient;
import org.example.network.TcpServer;
import org.example.network.UdpClient;
import org.example.network.UdpServer;

public class NetworkMain {
    public static void main(String[] args) throws InterruptedException {

        Thread tcpServerThread = new Thread(() -> TcpServer.main(new String[]{}), "tcp-server");
        tcpServerThread.setDaemon(true);
        tcpServerThread.start();

        Thread udpServerThread = new Thread(() -> UdpServer.main(new String[]{}), "udp-server");
        udpServerThread.setDaemon(true);
        udpServerThread.start();

        Thread.sleep(500);

        System.out.println("\nTCP");
        TcpClient.main(new String[]{});

        System.out.println("\nUDP");
        UdpClient.main(new String[]{});
    }
}