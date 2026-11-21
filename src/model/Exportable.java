package model;

/**
 * Interface for objects that can be exported as printable text.
 * Implemented by Receipt and Report (Assignment 3: exportPdf()).
 */
public interface Exportable {
    String export();
    String getTitle();
}
