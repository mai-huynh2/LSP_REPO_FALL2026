package org.howard.edu.lsp.finalexam.question2;

/** Creates Text documents through the factory method. */
public class TextDocumentGenerator extends DocumentGenerator {
    /** Creates a generator that uses the shared document registry. */
    public TextDocumentGenerator() {
    }

    /**
     * Creates the product used by the inherited generation operation.
     * @return a new Text document
     */
    @Override
    protected Document createDocument() {
        return new TextDocument();
    }
}
