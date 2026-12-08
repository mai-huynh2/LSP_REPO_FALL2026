package org.howard.edu.lsp.finalexam.question2;

/** Maintains the application-wide count in a single shared instance. */
public final class DocumentRegistry {
    private static final DocumentRegistry INSTANCE = new DocumentRegistry();
    private int documentCount;

    private DocumentRegistry() {
    }

    /**
     * Returns the one registry created during class initialization.
     * @return the shared registry
     */
    public static DocumentRegistry getInstance() {
        return INSTANCE;
    }

    /** Records one successfully generated document. */
    public synchronized void recordDocument() {
        documentCount++;
    }

    /**
     * Returns the count of successful document generations.
     * @return the current application-wide count
     */
    public synchronized int getDocumentCount() {
        return documentCount;
    }
}
