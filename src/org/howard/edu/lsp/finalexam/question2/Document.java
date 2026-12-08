package org.howard.edu.lsp.finalexam.question2;

/** Defines the operation provided by every generated document format. */
public interface Document {
    /**
     * Generates the document's representation without producing a file.
     * @return the format-specific generation message
     */
    String generate();
}
