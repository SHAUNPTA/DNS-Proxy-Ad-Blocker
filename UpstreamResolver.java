import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Arrays;
import java.net.Inet4Address;

public class UpstreamResolver{
    private String upstreamHost;
    private int upstreamPort;

    public UpstreamResolver(String upstreamHost, int upstreamPort){
        this.upstreamHost = upstreamHost;
        this.upstreamPort = upstreamPort;
    }

    public byte[] forward(byte[] originalQueryPacket) throws IOException{

        try( DatagramSocket socket = new DatagramSocket()){
            System.out.println("Socket opened on port: " + socket.getLocalPort());
            InetAddress upstreamAddress = InetAddress.getByName(upstreamHost);
            DatagramPacket sendPacket = new DatagramPacket( originalQueryPacket, originalQueryPacket.length, upstreamAddress, upstreamPort);
            socket.send(sendPacket);
            System.out.println("Packet successfully sent to " + upstreamHost + ":" + upstreamPort);
            byte[] receiveBuffer = new byte[512];
            DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
            socket.receive(receivePacket);
            return Arrays.copyOf(receiveBuffer, receivePacket.getLength());


        }

         

    }

    public String getUpstreamHost(){
        return upstreamHost;
    }

    public int getUpstreamPort(){
        return upstreamPort;
    }
}