package es.upm.grise.profundizacion.wc;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import uk.org.webcompere.systemstubs.stream.SystemOut;

import java.io.PrintStream;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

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
    public void testUsageMessageWhithManyArgs() {
    	PrintStream originalOut = System.out;

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        String[] args = {"hola.txt","adios.txt","buenas.txt"};
        App.main(args); 

        System.setOut(originalOut);


        String expected = "Wrong arguments!";
        assertEquals(expected, outContent.toString().trim());    
    }
    
    @Test
    public void testFileReaderSuccessful() throws IOException {
        Path tempFile = Files.createTempFile("testfile", ".txt");

    	Files.writeString(tempFile, "Nueva línea\n de \neste ejercicio");
    	PrintStream originalOut = System.out;
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        String[] args = {"-clw", tempFile.toString()};
        App.main(args);

        System.setOut(originalOut);

        String output = outContent.toString().trim();

        assert(!output.contains("Cannot find file"));

    }
    
    @Test
    public void testFileReaderFail() throws Exception {
    	PrintStream originalOut = System.out;
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        String[] args = {"-clw", "hola.txt"};
        App.main(args);

        System.setOut(originalOut);

        String output = outContent.toString().trim();

        assert(output.contains("Cannot find file"));

    }
    
    @Test
    public void testCounterIOException() {
    	PrintStream originalOut = System.out;
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        String[] args = {"-clw", "hola.txt"};
        App.main(args);
        System.setOut(originalOut);

    }
    
    @Test
    public void testFirstCharArg() throws IOException{
    	Path tempFile = Files.createTempFile("testfile", ".txt");

    	Files.writeString(tempFile, "Nueva línea\n de \neste ejercicio");
    	PrintStream originalOut = System.out;
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        String[] args = {"clw", tempFile.toString()};
        App.main(args);

        System.setOut(originalOut);

        String output = outContent.toString().trim();
        
        String expected = "The commands do not start with -";

        assertEquals(expected,output);


    }
    
    @Test
    public void testSecondCharArg() throws IOException{
    	Path tempFile = Files.createTempFile("testfile", ".txt");

    	Files.writeString(tempFile, "Nueva línea\n de \neste ejercicio");
    	PrintStream originalOut = System.out;
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        String[] args = {"-ylw", tempFile.toString()};
        App.main(args);

        System.setOut(originalOut);

        String output = outContent.toString().trim();
        
        String expected = "Unrecognized command: y";

        assertEquals(expected,output);


    }

    


}
