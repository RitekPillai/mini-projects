import java.net.*;

public class UdpSender {
    public static void main(String[] args) throws SocketException, UnknownHostException {
        String hostname = "localhost";
        int port = 9000;
        String data = "Hello udp";
        try{
            byte[] buffer = data.getBytes();
            InetAddress address = InetAddress.getByName(hostname);
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length,address,port);
            DatagramSocket socket = new DatagramSocket();
            socket.send(packet);
            System.out.println("Packet sent to " + hostname + ":" + port);

            byte[] replyBuffer = new byte[1024];
            DatagramPacket replyPacket = new DatagramPacket(replyBuffer,replyBuffer.length);
            socket.receive(replyPacket);
            String response = new String(replyPacket.getData(), 0, replyPacket.getLength());
            System.out.println("Server Replied: " + response);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}