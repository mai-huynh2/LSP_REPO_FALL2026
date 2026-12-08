package org.howard.edu.lsp.finalexam.question2;

/** Creates PDF documents through the factory method. */
public class PDFDocumentGenerator extends DocumentGenerator {
    /** Creates a generator that uses the shared document registry. */
    public PDFDocumentGenerator() {
    }

    /**
     * Creates the product used by the inherited generation operation.
     * @return a new PDF document
     */
    @Override
    protected Document createDocument() {
        return new PDFDocument();
    }
}
