package model;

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

    // Constructor 2 (overloaded)
    public ConsultationNote(String noteId, String noteText) {
        this(noteId, noteText, "2026-11-22");
    }

    public boolean save(String text) {
        if (text == null || text.trim().length() == 0) {
            return false;
        }
        this.noteText = text.trim();
        return true;
    }

    public boolean update(String text) {
        boolean ok = save(text);
        if (ok) {
            updatedAt = "2026-11-22";
        }
        return ok;
    }

    public String getText() { return noteText; }

    public String getNoteId() { return noteId; }
    public void setNoteId(String noteId) { this.noteId = noteId; }
    public String getNoteText() { return noteText; }
    public void setNoteText(String noteText) { this.noteText = noteText; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
