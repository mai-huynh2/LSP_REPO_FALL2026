package org.howard.edu.lsp.finalexam.question2;

/** Represents a PDF document. */
public class PDFDocument implements Document {
    /** Creates a PDF document. */
    public PDFDocument() {
    }

    /**
     * Generates the original PDF message.
     * @return the PDF generation message
     */
    @Override
    public String generate() {
        return "Generating PDF document";
    }
}
