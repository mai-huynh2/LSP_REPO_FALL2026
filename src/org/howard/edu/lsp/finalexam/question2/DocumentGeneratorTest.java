package org.howard.edu.lsp.finalexam.question2;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Tests document messages, singleton identity, and shared counting. */
public class DocumentGeneratorTest {
    /** Creates an independent test instance. */
    public DocumentGeneratorTest() {
    }

    /** Verifies generating PDF produces the expected message. */
    @Test void testPDFGeneration() {
        DocumentGenerator generator = new PDFDocumentGenerator();
        String result = generator.generate();
        assertEquals("Generating PDF document", result);
    }
    /** Verifies generating Word produces the expected message. */
    @Test void testWordGeneration() {
        DocumentGenerator generator = new WordDocumentGenerator();
        String result = generator.generate();
        assertEquals("Generating Word document", result);
    }
    /** Verifies generating Text produces the expected message. */
    @Test void testTextGeneration() {
        DocumentGenerator generator = new TextDocumentGenerator();
        String result = generator.generate();
        assertEquals("Generating Text document", result);
    }
    /** Verifies repeated requests for the registry return the same object. */
    @Test void testSharedRegistryIdentity() {
        DocumentRegistry registry1 = DocumentRegistry.getInstance();
        DocumentRegistry registry2 = DocumentRegistry.getInstance();
        assertNotNull(registry1);
        assertSame(registry1, registry2);
    }
    /** Verifies three documents through different generators increment
     * the shared count by exactly three. Do not assume initial count zero. */
    @Test void testApplicationWideDocumentCount() {
        DocumentGenerator generator1 = new PDFDocumentGenerator();
        DocumentGenerator generator2 = new WordDocumentGenerator();
        DocumentGenerator generator3 = new TextDocumentGenerator();
        int initialCount = generator1.getDocumentCount();
        assertEquals(initialCount, generator2.getDocumentCount());
        assertEquals(initialCount, generator3.getDocumentCount());
        assertEquals("Generating PDF document", generator1.generate());
        assertEquals(initialCount + 1, generator2.getDocumentCount());
        assertEquals("Generating Word document", generator2.generate());
        assertEquals(initialCount + 2, generator3.getDocumentCount());
        assertEquals("Generating Text document", generator3.generate());
        int finalCount = generator1.getDocumentCount();
        assertEquals(3, finalCount - initialCount);
        assertEquals(finalCount, generator2.getDocumentCount());
        assertEquals(finalCount, generator3.getDocumentCount());
        assertEquals(finalCount, DocumentRegistry.getInstance().getDocumentCount());

        // A failed generation must leave the shared count unchanged.
        DocumentGenerator failingGenerator = new DocumentGenerator() {
            @Override
            protected Document createDocument() {
                return () -> { throw new IllegalStateException("Generation failed"); };
            }
        };
        assertThrows(IllegalStateException.class, () -> failingGenerator.generate());
        assertEquals(finalCount, failingGenerator.getDocumentCount());
        assertEquals(finalCount, generator1.getDocumentCount());
    }
}
