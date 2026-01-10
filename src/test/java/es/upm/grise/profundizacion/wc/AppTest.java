package es.upm.grise.profundizacion.wc;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.io.FileReader;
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
        String out = runAppAndCapture(new String[] {});
        assertEquals("Usage: wc [-clw file]", out.trim());
    }

    @Test
    public void testWrongArgumentsOneParam() {
        String out = runAppAndCapture(new String[] {"-c"});
        assertEquals("Wrong arguments!", out.trim());
    }

    @Test
    public void testWrongArgumentsThreeParams() {
        String out = runAppAndCapture(new String[] {"-c", "file1", "file2"});
        assertEquals("Wrong arguments!", out.trim());
    }

    @Test
    public void testCannotFindFile() {
        String out = runAppAndCapture(new String[] {"-c", "no-such-file.txt"});
        assertTrue(out.trim().startsWith("Cannot find file:"));
    }

    @Test
    public void testCommandsDoNotStartWithDash() {
        String out = runAppAndCapture(new String[] {"c", testFile.toString()});
        assertEquals("The commands do not start with -", out.trim());
    }

    @Test
    public void testUnrecognizedCommand() {
        String out = runAppAndCapture(new String[] {"-x", testFile.toString()});
        assertTrue(out.trim().startsWith("Unrecognized command:"));
    }

    @Test
    public void testCountsSingleFlags() throws IOException {
        int expectedC;
        int expectedL;
        int expectedW;

        try (BufferedReader br = new BufferedReader(new FileReader(testFile.toFile()))) {
            Counter counter = new Counter(br);
            expectedC = counter.getNumberCharacters();
            expectedL = counter.getNumberLines();
            expectedW = counter.getNumberWords();
        }

        String outC = runAppAndCapture(new String[] {"-c", testFile.toString()}).trim();
        String outL = runAppAndCapture(new String[] {"-l", testFile.toString()}).trim();
        String outW = runAppAndCapture(new String[] {"-w", testFile.toString()}).trim();

        assertEquals(expectedC + "\t" + testFile.toString(), outC);
        assertEquals(expectedL + "\t" + testFile.toString(), outL);
        assertEquals(expectedW + "\t" + testFile.toString(), outW);
    }

    @Test
    public void testCountsMultipleOrder() throws IOException {
        int expectedC;
        int expectedL;
        int expectedW;

        try (BufferedReader br = new BufferedReader(new FileReader(testFile.toFile()))) {
            Counter counter = new Counter(br);
            expectedC = counter.getNumberCharacters();
            expectedL = counter.getNumberLines();
            expectedW = counter.getNumberWords();
        }

        String outLCW = runAppAndCapture(new String[] {"-lcw", testFile.toString()}).trim();
        String outWLC = runAppAndCapture(new String[] {"-wlc", testFile.toString()}).trim();

        assertEquals(expectedL + "\t" + expectedC + "\t" + expectedW + "\t" + testFile.toString(), outLCW);
        assertEquals(expectedW + "\t" + expectedL + "\t" + expectedC + "\t" + testFile.toString(), outWLC);
    }

    private String runAppAndCapture(String[] args) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(output));
            App.main(args);
        } finally {
            System.setOut(originalOut);
        }
        return output.toString();
    }

    //@Test
    //public void testIOExceptionDuringReadIsReported() throws Exception {
    //    // Acquire an exclusive lock shortly after the app starts reading
    //    // This aims to force an IOException while Counter consumes the stream
    //    try (FileChannel channel = FileChannel.open(testFile, StandardOpenOption.READ, StandardOpenOption.WRITE)) {
    //        Thread locker = new Thread(() -> {
    //            try {
    //                // Small delay to let FileReader open and Counter start
    //                Thread.sleep(20);
    //                FileLock lock = channel.lock(0L, Long.MAX_VALUE, false);
    //                // Keep the lock for a bit while the app is reading
    //                Thread.sleep(50);
    //                lock.release();
    //            } catch (Exception ignored) {
    //            }
    //        });
    //        locker.start();
    //        PrintStream originalOut = System.out;
    //        ByteArrayOutputStream output = new ByteArrayOutputStream();
    //        try {
    //            System.setOut(new PrintStream(output));
    //            App.main(new String[] {"-c", testFile.toString()});
    //        } finally {
    //            System.setOut(originalOut);
    //        }
    //        // Ensure locker completes (best-effort)
    //        locker.join(200);
    //        // If an IOException happened during read, App should report it
    //        assertTrue(output.toString().trim().startsWith("Error reading file:"));
    //    }
    //}


}
