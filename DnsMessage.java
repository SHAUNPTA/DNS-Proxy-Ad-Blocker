import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.io.IOException;

public class DnsMessage{
    private int transactionId;
    private String queriedDomain;
    private byte [] rawQuestionSection;

    public DnsMessage(int transactionId, String queriedDomain, byte [] rawQuestionSection){
        this.transactionId = transactionId;
        this.queriedDomain = queriedDomain;
        this.rawQuestionSection = rawQuestionSection; 
    }

    public static DnsMessage parse (byte[] rawPacket){
        int transactionId =((rawPacket[0] & 0xFF) << 8)  | (rawPacket[1] & 0xFF);
        int position = 12;
        StringBuilder domainBuilder = new StringBuilder ();
        while (true){
            int length = rawPacket[position] & 0xFF;
            if (length == 0){
                position += 1;
                break;
            }
            if (domainBuilder.length ()> 0){
                domainBuilder.append(".");

            }
            String label = new String (rawPacket, position +1 , length);
            domainBuilder.append(label);

            position += 1 + length;


        }
        String queriedDomain = domainBuilder.toString();

        byte[] rawQuestionSection = Arrays.copyOfRange(rawPacket, 12, position + 4);
        return new DnsMessage (transactionId, queriedDomain, rawQuestionSection);

    }

    public int getTransactionId(){
        return transactionId;
    }
    public String getQueriedDomain(){
        return queriedDomain;
    }
    public byte[] getRawQuestionSection(){
        return rawQuestionSection;
    }

    public byte [] buildBlockedResponse(){
        ByteArrayOutputStream response = new ByteArrayOutputStream();
        try{
             response.write((transactionId >> 8) & 0xFF);
        response.write(transactionId & 0xFF);    
        response.write(0x81);
        response.write(0x80);
        response.write(0x00);
        response.write(0x01);
        response.write(0x00);
        response.write(0x01);
         response.write(0x00);
        response.write(0x00);
        response.write(0x00);
        response.write(0x00);
        response.write(rawQuestionSection);
        response.write(0xC0);
        response.write(0x0C);
        response.write(0x00);
        response.write(0x01);
        response.write(0x00);
        response.write(0x01);
        response.write(0x00);
        response.write(0x00);
        response.write(0x00);
        response.write(0x3C);
        response.write(0x00);
        response.write(0x04);
        response.write(0x00);
        response.write(0x00);
        response.write(0x00);
        response.write(0x00);

    } catch (IOException e) {
        e.printStackTrace();
    }

    return response.toByteArray();



 }

}