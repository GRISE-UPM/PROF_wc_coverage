
package es.upm.grise.profundizacion.wc;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.BufferedReader;
import java.io.StringReader;

import org.junit.jupiter.api.Test;

import java.io.IOException;

public class CounterTest {

    @Test
    public void testCountCharactersWordsAndLines() throws IOException {
        String content = "Esta frase\nes un ejemplo para\nel test de recuento.\n";
        BufferedReader reader = new BufferedReader(new StringReader(content));

        Counter counter = new Counter(reader);

        assertEquals(51, counter.getNumberCharacters());
        assertEquals(3, counter.getNumberLines());
        assertEquals(10, counter.getNumberWords());
    }

    @Test
    public void testEmptyContent_AllZeros() throws IOException {
        BufferedReader reader = new BufferedReader(new StringReader(""));

        Counter counter = new Counter(reader);

        assertEquals(0, counter.getNumberCharacters());
        assertEquals(0, counter.getNumberLines());
        assertEquals(0, counter.getNumberWords());
    }

    @Test
    public void testOnlySeparators_SpacesAndNewline() throws IOException {
        String content = "   \n";
        BufferedReader reader = new BufferedReader(new StringReader(content));

        Counter counter = new Counter(reader);

        assertEquals(4, counter.getNumberCharacters());
        assertEquals(1, counter.getNumberLines());
        assertEquals(4, counter.getNumberWords());
    }

    @Test
    public void testTabsSpacesAndNewline_AllCountAsWords() throws IOException {
        String content = "uno   dos\t\t tres\n";
        BufferedReader reader = new BufferedReader(new StringReader(content));

        Counter counter = new Counter(reader);

        assertEquals(1, counter.getNumberLines());
        assertEquals(7, counter.getNumberWords()); 
    }

    @Test
    public void testCRLF_WindowsNewlines() throws IOException {
        String content = "uno\r\ndos\r\n";
        BufferedReader reader = new BufferedReader(new StringReader(content));

        Counter counter = new Counter(reader);

        assertEquals(2, counter.getNumberLines());
        assertEquals(2, counter.getNumberWords()); 
    }

    @Test
    public void testNoTrailingNewline_ZeroLines_WordsAreSeparators() throws IOException {
        String content = "texto sin salto de línea";
        BufferedReader reader = new BufferedReader(new StringReader(content));

        Counter counter = new Counter(reader);

        assertEquals(0, counter.getNumberLines());
        assertEquals(4, counter.getNumberWords());        
        assertEquals(4, counter.getNumberWords());
    }
}