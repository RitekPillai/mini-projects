import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.security.SecureRandom;

public class stunServer {


 public static void main(String[] args) {
      String hostname = "localhost";
     int port = 3470;
     try(DatagramSocket socket = new DatagramSocket()){
            byte[] packet =  new byte[20];
            packet[0] = 0x00;
            packet[1]=0x01;packet[2] = 0x00;
         packet[3] = 0x00;

         // 3. Magic Cookie: 0x2112A442
         packet[4] = 0x21;
         packet[5] = 0x12;
         packet[6] = (byte) 0xA4;
         packet[7] = 0x42;

         byte[] trasactionid = new byte[12];
         SecureRandom secureRandom  = new  SecureRandom(trasactionid);
         System.arraycopy(trasactionid, 0, packet, 8, 12);

         InetAddress address =  InetAddress.getByName(hostname);
         DatagramPacket sendPacket = new DatagramPacket(packet,packet.length,address,port);
         socket.send(sendPacket);

         byte[] buffer = new byte[1024];
         DatagramPacket receivePacket = new DatagramPacket(buffer,buffer.length);
         socket.receive(receivePacket);



         StringBuilder hex = new StringBuilder();
         for(int i=0; i<receivePacket.getLength(); i++){
             hex.append(String.format("%02X",receivePacket.getData()[i]));

         }
         System.out.println("📩 Raw Response (HEX): " + hex.toString());
         System.out.println("\nSUCCESS: You just received a STUN packet in Java!");
         System.out.println("Notice the Magic Cookie (21 12 A4 42) starting at index 4.");
     }catch(Exception e){
         System.err.println("❌ Error: " + e.getMessage() + " (Is your firewall blocking UDP port 19302?)");     }
 }
}
