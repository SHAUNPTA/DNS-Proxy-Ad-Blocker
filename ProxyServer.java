import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProxyServer {
    private int listenPort;
    private DomainFilter filter;
    private UpstreamResolver resolver;
    private DatagramSocket socket;
    private ExecutorService threadPool;

    public ProxyServer(int listenPort, DomainFilter filter, UpstreamResolver resolver){
        this.listenPort = listenPort;
        this.filter = filter;
        this.resolver = resolver;
       this.threadPool = Executors.newFixedThreadPool(10);


    }

    public void start() throws IOException{
        
        socket = new DatagramSocket(listenPort);
        System.out.println("Proxy listening on port: " + listenPort);

            

        while (true){
            byte[] buffer = new byte[512];
            DatagramPacket receivePacket = new DatagramPacket(buffer, buffer.length);
           socket.receive(receivePacket);
           byte[] rawData = Arrays.copyOf(receivePacket.getData(), receivePacket.getLength());
            int clientPort = receivePacket.getPort();
             var clientAddress = receivePacket.getAddress();


           threadPool.submit(() ->{

           try{
             DnsMessage message = DnsMessage.parse(rawData);
             byte[] responseBytes;
           if(filter.isBlocked(message.getQueriedDomain())){
            responseBytes = message.buildBlockedResponse();
            System.out.println("BLOCKED: " + message.getQueriedDomain());

           }else{
            responseBytes = resolver.forward(rawData);
            System.out.println("ALLOWED: " + message.getQueriedDomain());
           }
            DatagramPacket sendPacket = new DatagramPacket(responseBytes, responseBytes.length, clientAddress, clientPort);
            socket.send(sendPacket);
            
        }catch(IOException e){
            e.printStackTrace();
        }
    });

        }

    }

    public void stop (){
        socket.close();
        threadPool.shutdown();

    }
}