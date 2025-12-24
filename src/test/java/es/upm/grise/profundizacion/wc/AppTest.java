package es.upm.grise.profundizacion.wc;


import java.io.ByteArrayOutputStream;
import java.io.IOException;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.io.PrintStream;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

import static org.junit.jupiter.api.Assertions.*;


//No es posible alcanzar el 100% de cobertura en el bloque catch (IOException) asociado al constructor de Counter.
//Esa excepción no puede ser provocada desde un test unitario sin modificar el código de producción.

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
    public void testUsageMessageWhenMoreThanTwoArgs() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        App.main(new String[] {"asdasd", "asdfasf", "afafa"});

        assertEquals("Wrong arguments!".trim(), output.toString().trim());
    }

    @Test
    public void testUsageNonexistentFileAsArg() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        App.main(new String[] {"-clw", "esto_no_existe.txt"});

        assertEquals("Cannot find file: esto_no_existe.txt".trim(), output.toString().trim());
    }

    @Test
    public void testCommandsWithoutDash() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        App.main(new String[] {"clw", testFile.toString()});

        assertEquals(
                "The commands do not start with -", output.toString().trim());
    }

    @Test
    public void testUnrecognizedCommand() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        App.main(new String[] {"-cx", testFile.toString()});

        assertEquals(
                "Unrecognized command: x",
                output.toString().trim()
        );
    }

    int nLines = 7;
    int nWords = 20;
    int nChars = 109;

    @Test
    public void testCorrectExecutionCLW() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        App.main(new String[] {"-clw", testFile.toString()});

        assertEquals(
                nChars+"\t"+nLines+"\t"+nWords+"\t" + testFile,
                output.toString().trim()
        );
    }




}
