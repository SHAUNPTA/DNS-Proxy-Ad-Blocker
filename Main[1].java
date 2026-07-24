import java.io.IOException;
import java.util.Set;

public class Main{

    public static void main(String [] args) throws IOException{

        Set<String> blockedDomains = BlocklistLoader.loadFromFile("Blocklist.txt");
        DomainFilter filter = new DomainFilter(blockedDomains);
        UpstreamResolver resolver = new UpstreamResolver("8.8.8.8", 53);
        ProxyServer server = new ProxyServer(5300, filter, resolver);
        server.start();


    }
}