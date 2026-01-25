import java.io.IOException;
import java.net.*;
import java.security.SecureRandom;

public class NatTypeChecker {
    static String server1 = "localhost";
    static String server2 = "localhost";
    static int port = 3470;

    public static void main(String[] args) {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(3000);


            int publicPort1 = getPublicPort(socket, server1);

            int publicPort2 = getPublicPort(socket, server2);

            System.out.println("\n--- RESULTS ---");
            System.out.println("Port from Server 1: " + publicPort1);
            System.out.println("Port from Server 2: " + publicPort2);

            if (publicPort1 == publicPort2) {
                System.out.println("✅ Result: CONE NAT (Hole Punching will likely work!)");
            } else {
                System.out.println("❌ Result: SYMMETRIC NAT (You will need a TURN server)");
            }

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    public static int getPublicPort(DatagramSocket socket, String hostname) throws IOException {
        byte[] packet = new byte[20];
        packet[0] = 0x00; packet[1] = 0x01;
        packet[4] = 0x21; packet[5] = 0x12; packet[6] = (byte) 0xA4; packet[7] = 0x42;

        byte[] transactionId = new byte[12];
        new SecureRandom().nextBytes(transactionId);
        System.arraycopy(transactionId, 0, packet, 8, 12);

        InetAddress address = InetAddress.getByName(hostname);
        DatagramPacket sendPacket = new DatagramPacket(packet, packet.length, address, port);
        socket.send(sendPacket);


        byte[] buffer = new byte[1024];
        DatagramPacket receivePacket = new DatagramPacket(buffer, buffer.length);
        socket.receive(receivePacket);


        int xPort = ((buffer[26] & 0xFF) << 8) | (buffer[27] & 0xFF);
        int magicCookieFirstTwoBytes = 0x2112;

        return xPort ^ magicCookieFirstTwoBytes;
    }
}