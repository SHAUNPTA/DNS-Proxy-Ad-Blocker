import java.util.Set;

public class DomainFilter{
    private Set<String> blockedDomains;

    public DomainFilter(Set<String> blockedDomains){
        this.blockedDomains = blockedDomains; 

    }

    public boolean isBlocked(String domain){
        return blockedDomains.contains(domain);

    }
}