
package es.upm.grise.profundizacion.wc;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class AppTest {

    private static final Path testFile = Paths.get("ejemplo.txt");
    private static final String FILE_CONTENT =
        "kjdbvws wonvwofjw\n sdnfwijf ooj    kjndfohwouer 21374 vehf\n jgfosj\n\nskfjwoief ewjf\n\n\ndkfgwoihgpw vs wepfjwfin";

    @BeforeAll
    public static void setup() throws IOException {
        Files.writeString(testFile, FILE_CONTENT);
    }

    @AfterAll
    public static void teardown() throws IOException {
        final int maxRetries = 10;
        IOException lastError = null;
        for (int i = 0; i < maxRetries; i++) {
            try {
                if (!Files.exists(testFile) || Files.deleteIfExists(testFile)) {
                    return;
                }
            } catch (IOException e) {
                lastError = e;
                System.gc();
                try { Thread.sleep(200); } catch (InterruptedException ignored) {}
            }
        }
        try { testFile.toFile().deleteOnExit(); } catch (Throwable ignored) {}
        if (lastError != null) {
            System.err.println("No se pudo borrar el fichero de pruebas. Se ha marcado deleteOnExit(). Último error: "
                    + lastError.getMessage());
        }
    }

    private String runApp(String... args) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(output));
            App.main(args);
        } finally {
            System.setOut(originalOut);
        }
        return output.toString().trim();
    }

    //Declaración de clase
    @Test
    public void coversClassDeclarationViaDefaultConstructor() {
        App app = new App();
        assertEquals(App.class, app.getClass());
    }

    //args.length == 0
    @Test
    public void printsUsageWhenNoArgs() {
        assertEquals("Usage: wc [-clw file]", runApp());
    }

    //args.length != 2 (un argumento)
    @Test
    public void printsWrongArgumentsWhenOneArg() {
        assertEquals("Wrong arguments!", runApp("-c"));
    }

    //Fichero inexistente
    @Test
    public void printsCannotFindFileWhenMissing() {
        assertEquals("Cannot find file: no_existe.txt", runApp("-c", "no_existe.txt"));
    }

    //Comandos sin '-'
    @Test
    public void printsErrorWhenCommandsDoNotStartWithDash() {
        assertEquals("The commands do not start with -", runApp("c", testFile.toString()));
    }

    //Comando no reconocido
    @Test
    public void printsUnrecognizedCommand() {
        assertEquals("Unrecognized command: x", runApp("-x", testFile.toString()));
    }

    //Flujo correcto: combinación representativa -clw
    @Test
    public void countsCharactersLinesAndWords_orderCLW() {
        long chars = FILE_CONTENT.length();
        long lines = FILE_CONTENT.chars().filter(ch -> ch == '\n').count();
        long words = FILE_CONTENT.chars()
                .filter(ch -> ch == ' ' || ch == '\t' || ch == '\n')
                .count();

        String expected = chars + "\t" + lines + "\t" + words + "\t" + testFile.toString();
        assertEquals(expected, runApp("-clw", testFile.toString()));
    }

    //IOException durante conteo (FileLock exclusivo)
    @Test
    public void printsErrorReadingFileWhenLocked() throws Exception {
        String fileName = testFile.toString();
        try (java.nio.channels.FileChannel channel =
                 java.nio.channels.FileChannel.open(testFile, java.nio.file.StandardOpenOption.WRITE)) {
            try (java.nio.channels.FileLock lock = channel.lock()) {
                assertEquals("Error reading file: " + fileName, runApp("-c", fileName));
            }
        }
    }
}