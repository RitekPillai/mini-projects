import java.net.*;

public class UdpReciver {

    public static void main(String[] args) throws SocketException, UnknownHostException {
        int port = 9000;
        byte[] buffer = new byte[1024];



try(DatagramSocket socket = new DatagramSocket(port)) {System.out.println("Receiver is running and waiting on port " + port + "...");
            while(true){
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                String received = new String(packet.getData(),0,packet.getLength());
                System.out.println("Received: " + received);


                String reply = "hi hello";
                byte[] replyBuffer = reply.getBytes();

                InetAddress address = packet.getAddress();
                int senderPort = packet.getPort();
                DatagramPacket replyPacket = new DatagramPacket(replyBuffer, replyBuffer.length, address, senderPort);
                socket.send(replyPacket);

                if (received.equalsIgnoreCase("exit")) break;            }

}catch(Exception e){
    System.out.printf("Error: %s\n",e.getMessage());
}
    }
}
