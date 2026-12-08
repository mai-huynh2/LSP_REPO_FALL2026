package org.howard.edu.lsp.finalexam.question2;

/** Represents a Word document. */
public class WordDocument implements Document {
    /** Creates a Word document. */
    public WordDocument() {
    }

    /**
     * Generates the original Word message.
     * @return the Word generation message
     */
    @Override
    public String generate() {
        return "Generating Word document";
    }
}
