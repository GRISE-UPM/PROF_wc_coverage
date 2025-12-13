package es.upm.grise.profundizacion.wc;


import static org.junit.jupiter.api.Assertions.assertEquals;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class AppTest {

    private static Path testFile = Paths.get("ejemplo.txt");

    @BeforeAll
    public static void setup() throws IOException {
        Files.writeString(testFile, "kjdbvws wonvwofjw\n sdnfwijf ooj    kjndfohwouer 21374 vehf\n jgfosj\n\nskfjwoief ewjf\n\n\ndkfgwoihgpw vs wepfjwfin");
    }

    @AfterAll
    public static void teardown() {
        try {
            Files.deleteIfExists(testFile);
        } catch (IOException e) {
            System.err.println("Error deleting test file: " + e.getMessage());
            try {
                Thread.sleep(100);
                Files.deleteIfExists(testFile);
            } catch (IOException | InterruptedException ex) {
                System.err.println("Failed to delete test file on retry: " + ex.getMessage());
            }
        }
    }

    @Test
    public void testUsageMessageWhenNoArgs() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        App.main(new String[] {});
        
        assertEquals("Usage: wc [-clw file]\n".trim(), output.toString().trim());
    }

    @Test
    public void testErrorMessageWhenWrongArgs() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        App.main(new String[] {"arg1"});
        
        assertEquals("Wrong arguments!\n".trim(), output.toString().trim());
    }

    @Test
    public void testErrorMessageWhenNoFile() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        App.main(new String[] {"arg1", "arg2"});
        
        assertEquals("Cannot find file: arg2\n".trim(), output.toString().trim());
    }

    @Test
    public void testErrorMessageWhenArgsNotStartingByHyphen() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        App.main(new String[] {"arg1", testFile.toString()});
        
        assertEquals("The commands do not start with -", output.toString().trim());
    }

    @Test
    public void testErrorMessageUnrecognizedCommand() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        App.main(new String[] {"-a", testFile.toString()});
        
        assertEquals("Unrecognized command: a", output.toString().trim());
    }

    @Test
    public void testCharCount() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        App.main(new String[] {"-c", testFile.toString()});
        
        assertEquals("109\t" + testFile.toString(), output.toString().trim());
    }

    @Test
    public void testLineCount() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        App.main(new String[] {"-l", testFile.toString()});
        
        assertEquals("7\t" + testFile.toString(), output.toString().trim());
    }

    @Test
    public void testWordCount() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        App.main(new String[] {"-w", testFile.toString()});
        
        assertEquals("20\t" + testFile.toString(), output.toString().trim());
    }
}
