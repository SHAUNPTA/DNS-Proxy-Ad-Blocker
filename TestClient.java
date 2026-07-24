import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.io.ByteArrayOutputStream;

public class TestClient {
    public static void main(String[] args) throws Exception {

        if (args.length < 1) {
            System.out.println("Usage: java TestClient <domain>");
            return;
        }

        String domain = args[0];
        byte[] query = buildQuery(domain);

        DatagramSocket socket = new DatagramSocket();
        InetAddress target = InetAddress.getByName("127.0.0.1");
        DatagramPacket sendPacket = new DatagramPacket(query, query.length, target, 5300);
        socket.send(sendPacket);

        byte[] buffer = new byte[512];
        DatagramPacket receivePacket = new DatagramPacket(buffer, buffer.length);
        socket.receive(receivePacket);

        System.out.println("Response for " + domain + ", " + receivePacket.getLength() + " bytes:");
        for (int i = 0; i < receivePacket.getLength(); i++) {
            System.out.printf("%02X ", buffer[i]);
        }
        System.out.println();

        byte[] ip = new byte[4];
        System.arraycopy(buffer, receivePacket.getLength() - 4, ip, 0, 4);
        System.out.println("IP returned: " + (ip[0]&0xFF) + "." + (ip[1]&0xFF) + "." + (ip[2]&0xFF) + "." + (ip[3]&0xFF));

        socket.close();
    }
    private static byte[] buildQuery(String domain) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(0x12); out.write(0x34); 
        out.write(0x01); out.write(0x00); 
        out.write(0x00); out.write(0x01); 
        out.write(0x00); out.write(0x00);
        out.write(0x00); out.write(0x00);
        out.write(0x00); out.write(0x00);

        for (String label : domain.split("\\.")) {
            out.write(label.length());
            out.write(label.getBytes());
        }
        out.write(0x00); 

        out.write(0x00); out.write(0x01); 
        out.write(0x00); out.write(0x01);

        return out.toByteArray();
    }
}