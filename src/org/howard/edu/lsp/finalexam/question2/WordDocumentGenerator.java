package org.howard.edu.lsp.finalexam.question2;

/** Creates Word documents through the factory method. */
public class WordDocumentGenerator extends DocumentGenerator {
    /** Creates a generator that uses the shared document registry. */
    public WordDocumentGenerator() {
    }

    /**
     * Creates the product used by the inherited generation operation.
     * @return a new Word document
     */
    @Override
    protected Document createDocument() {
        return new WordDocument();
    }
}
