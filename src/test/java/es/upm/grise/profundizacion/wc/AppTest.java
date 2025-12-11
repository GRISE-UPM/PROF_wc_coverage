package es.upm.grise.profundizacion.wc;


import java.io.ByteArrayOutputStream;
import java.io.IOException;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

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
		App.main(new String[]{});

		assertEquals("Usage: wc [-clw file]\n".trim(), output.toString().trim());
	}

	@Test
	public void testErrorMessageWhenMoreThan2Args() {
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		System.setOut(new PrintStream(output));
		App.main(new String[]{"One", "Two", "Three"});

		assertEquals("Wrong arguments!".trim(), output.toString().trim());
	}

	@Test
	public void testErrorMessageWhenFileNotFound() {
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		System.setOut(new PrintStream(output));
		App.main(new String[]{"-clw", "missing_file.txt"});

		assertEquals("Cannot find file: missing_file.txt".trim(), output.toString().trim());
	}

	/* A path that can't be tested because there is no way to trigger an IOException automatically.
	If the App class was better modularized, perhaps it could be done with a mock, but not in the current state.

	@Test
	public void testErrorMessageWhenErrorReadingFile() {
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		System.setOut(new PrintStream(output));
		App.main(new String[]{"-clw", testFile.toString()});

		assertEquals("Cannot find file: missing_file.txt".trim(), output.toString().trim());
	}
	 */

	@Test
	public void testErrorMessageWhenCommandsDoNotStartWithHyphen() {
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		System.setOut(new PrintStream(output));
		App.main(new String[]{"clw", testFile.toString()});

		assertEquals("The commands do not start with -".trim(), output.toString().trim());
	}

	@Test
	public void testErrorMessageWhenAWrongCommandIsGiven() {
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		System.setOut(new PrintStream(output));
		App.main(new String[]{"-a", testFile.toString()});

		assertEquals("Unrecognized command: a".trim(), output.toString().trim());
	}

	@Test
	public void testCountCharactersThenLinesThenWords() {
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		System.setOut(new PrintStream(output));
		App.main(new String[]{"-clw", testFile.toString()});

		assertEquals("109	7	20	" + testFile.toString().trim(), output.toString().trim());
	}

	@Test
	public void testCountLinesThenWordsThenCharacters() {
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		System.setOut(new PrintStream(output));
		App.main(new String[]{"-lwc", testFile.toString()});

		assertEquals("7	20	109	" + testFile.toString().trim(), output.toString().trim());
	}

	// The other reason why a 100% coverage can not be met (and only 95%) is because App() has the main method and thus
	// is not instantiated in any way, so the constructor is never called.
}
