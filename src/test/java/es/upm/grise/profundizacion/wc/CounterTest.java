package es.upm.grise.profundizacion.wc;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.BufferedReader;
import java.io.StringReader;
import java.io.IOException;

import org.junit.jupiter.api.Test;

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
    public void testEmptyContent() throws IOException {
        String content = "";
        BufferedReader reader = new BufferedReader(new StringReader(content));

        Counter counter = new Counter(reader);

        assertEquals(0, counter.getNumberCharacters());
        assertEquals(0, counter.getNumberLines());
        assertEquals(0, counter.getNumberWords());
    }

    @Test
    public void testContentWithTabs() throws IOException {
        String content = "word1\tword2\tword3";
        BufferedReader reader = new BufferedReader(new StringReader(content));

        Counter counter = new Counter(reader);

        assertEquals(17, counter.getNumberCharacters());
        assertEquals(0, counter.getNumberLines());
        assertEquals(2, counter.getNumberWords());
    }

    @Test
    public void testContentWithSpaces() throws IOException {
        String content = "one two three";
        BufferedReader reader = new BufferedReader(new StringReader(content));

        Counter counter = new Counter(reader);

        assertEquals(13, counter.getNumberCharacters());
        assertEquals(0, counter.getNumberLines());
        assertEquals(2, counter.getNumberWords());
    }

    @Test
    public void testContentWithOnlyNewlines() throws IOException {
        String content = "\n\n\n";
        BufferedReader reader = new BufferedReader(new StringReader(content));

        Counter counter = new Counter(reader);

        assertEquals(3, counter.getNumberCharacters());
        assertEquals(3, counter.getNumberLines());
        assertEquals(3, counter.getNumberWords());
    }

    @Test
    public void testSingleWord() throws IOException {
        String content = "hello";
        BufferedReader reader = new BufferedReader(new StringReader(content));

        Counter counter = new Counter(reader);

        assertEquals(5, counter.getNumberCharacters());
        assertEquals(0, counter.getNumberLines());
        assertEquals(0, counter.getNumberWords());
    }
}
