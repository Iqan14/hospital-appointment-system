package model;

/** Notes recorded for a completed appointment (Assignment 3: ConsultationNote). */
public class ConsultationNote {
    private String noteId;
    private String noteText;
    private String createdAt;
    private String updatedAt;

    public ConsultationNote(String noteId, String noteText, String createdAt) {
        this.noteId = noteId;
        this.noteText = noteText;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
    }

    public ConsultationNote(String noteId, String noteText) {
        this(noteId, noteText, "2026-11-22");
    }

    public boolean save(String text) {
        if (text != null && text.length() > 0) {
            noteText = text;
            return true;
        }
        return false;
    }

    public boolean update(String text) {
        boolean saved = save(text);
        if (saved) {
            updatedAt = "2026-11-22 (edited)";
        }
        return saved;
    }

    public String getText() { return noteText; }
    public String getNoteId() { return noteId; }
    public String getCreatedAt() { return createdAt; }
    public String getUpdatedAt() { return updatedAt; }
    public void setNoteText(String noteText) { this.noteText = noteText; }
}
