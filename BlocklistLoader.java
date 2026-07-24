import java.io.IOException;
import java.util.Set;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.HashSet;
import java.nio.file.Path;

public class BlocklistLoader{

    public static Set<String> loadFromFile (String path) throws IOException{
        Set<String> uniqueLines = new HashSet<>();
        BufferedReader reader = new BufferedReader(new FileReader(path));
         String line;
        while ((line = reader.readLine()) != null) {
        line = line.trim();
        if (!line.isEmpty()) {
            uniqueLines.add(line);
            }
        }

        reader.close();
        return uniqueLines;

    }

}