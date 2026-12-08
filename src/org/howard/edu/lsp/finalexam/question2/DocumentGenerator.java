package org.howard.edu.lsp.finalexam.question2;

import java.util.Objects;

/** Uses a factory method to generate documents and record successful results. */
public abstract class DocumentGenerator {
    private final DocumentRegistry registry = DocumentRegistry.getInstance();

    /** Initializes a generator with the application's shared registry. */
    protected DocumentGenerator() {
    }

    /**
     * Creates the format-specific document used by generate.
     * @return a non-null document
     */
    protected abstract Document createDocument();

    /**
     * Generates a document and increments the shared count only on success.
     * @return the exact format-specific generation message
     * @throws NullPointerException if a creator returns no document or message
     */
    public final String generate() {
        Document document = Objects.requireNonNull(createDocument(), "Document is required");
        String result = Objects.requireNonNull(document.generate(), "Generation result is required");
        registry.recordDocument();
        return result;
    }

    /**
     * Reports the count shared by all generators.
     * @return the application's successful-generation count
     */
    public final int getDocumentCount() {
        return registry.getDocumentCount();
    }
}
