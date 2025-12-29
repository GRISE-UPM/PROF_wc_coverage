package es.upm.grise.profundizacion.wc;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class AppTest {

    private static Path testFile = Paths.get("ejemplo.txt");
    private static final String TEXT = "kjdbvws wonvwofjw\n sdnfwijf ooj    kjndfohwouer 21374 vehf\n jgfosj\n\nskfjwoief ewjf\n\n\ndkfgwoihgpw vs wepfjwfin";
    private static final int CHARACTERS = TEXT.length();
    private static final int LINES = 7;
    private static final int WORDS = 20;

    @BeforeAll
    public static void setup() throws IOException {
        Files.writeString(testFile, TEXT);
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
    public void testUsageMessageWhenOneArg() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        App.main(new String[] { "a" });

        assertEquals("Wrong arguments!\n".trim(), output.toString().trim());
    }

    @Test
    public void testUsageMessageWhenMoreThanTwoArgs() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        App.main(new String[] { "a", "b", "c" });

        assertEquals("Wrong arguments!\n".trim(), output.toString().trim());
    }

    @Test
    public void testUsageMessageWhenIncorrectFile() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        String file = "b";
        App.main(new String[] { "a", file });

        assertEquals(("Cannot find file: " + file + "\n").trim(), output.toString().trim());
    }

    @Test
    public void testUsageMessageWhenReadError() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        String file = testFile.toString();

        try(MockedConstruction<BufferedReader> mocked = mockConstruction(BufferedReader.class, (mock, context) -> {when(mock.read()).thenThrow(new IOException("Forced Read exception"));})) {
            App.main(new String[] { "a", file });
        }

        assertEquals(("Error reading file: " + file + "\n").trim(), output.toString().trim());
    }

    @Test
    public void testUsageMessageWhenIncorrectFlags() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        String file = testFile.toString();

        App.main(new String[] { "a", file });

        assertEquals("The commands do not start with -\n".trim(), output.toString().trim());
    }

    @Test
    public void testNoCommands() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        String file = testFile.toString();

        App.main(new String[] { "-", file });

        assertEquals(("\t" + file + "\n").trim(), output.toString().trim());
    }

    @Test
    public void testCharacterCommand() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        String file = testFile.toString();

        App.main(new String[] { "-c", file });

        assertEquals(("\t" + CHARACTERS + "\t" + file + "\n").trim(), output.toString().trim());
    }

    @Test
    public void testMultipleCharacterCommand() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        String file = testFile.toString();
        App.main(new String[] { "-cc", file });

        assertEquals(("\t" + CHARACTERS + "\t" + CHARACTERS + "\t" + file + "\n").trim(), output.toString().trim());
    }

    @Test
    public void testLineCommand() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        String file = testFile.toString();

        App.main(new String[] { "-l", file });

        assertEquals(("\t" + LINES + "\t" + file + "\n").trim(), output.toString().trim());
    }

    @Test
    public void testMultipleLineCommand() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        String file = testFile.toString();

        App.main(new String[] { "-ll", file });

        assertEquals(("\t" + LINES + "\t" + LINES + "\t" + file + "\n").trim(), output.toString().trim());
    }

    @Test
    public void testWordCommand() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        String file = testFile.toString();

        App.main(new String[] { "-w", file });

        assertEquals(("\t" + WORDS + "\t" + file + "\n").trim(), output.toString().trim());
    }

    @Test
    public void testMultipleWordCommand() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        String file = testFile.toString();

        App.main(new String[] { "-ww", file });

        assertEquals(("\t" + WORDS + "\t" + WORDS + "\t" + file + "\n").trim(), output.toString().trim());
    }

    @Test
    public void testAllCommands() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        String file = testFile.toString();

        App.main(new String[] { "-clw", file });

        assertEquals(("\t" + CHARACTERS + "\t" + LINES + "\t" + WORDS + "\t" + file + "\n").trim(),
                output.toString().trim());
    }

    @Test
    public void testUsageMessageWhenIncorrectCommand() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        String file = testFile.toString();

        App.main(new String[] { "-x", file });

        assertEquals("Unrecognized command: x\n".trim(), output.toString().trim());
    }

    @Test
    public void testConstructMain() {
        App mainApp = assertDoesNotThrow(App::new, "Constructing App does not fail");
        assertNotNull(mainApp, "Constructed App is not null");
    }

}
