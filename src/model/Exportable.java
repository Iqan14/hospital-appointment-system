package model;

/** Contract for objects that can be exported as printable text (implemented by Receipt and Report). */
public interface Exportable {
    String export();
    String getTitle();
}
