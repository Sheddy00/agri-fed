package mg.hei.prog3.agrifed.model;

import java.time.LocalDate;

/** Activite organisee par une collectivite (bonus 1). */
public class Activity {

    private String id;

    private String collectivityId;

    private String label;

    private ActivityType type;

    private LocalDate date;

    /** true si la presence est obligatoire (pour tous, ou pour targetPosition si renseigne). */
    private boolean attendanceMandatory = true;

    /** Si non nul, seuls les membres ayant ce poste sont concernes (ex. JUNIOR pour la formation). */
    private Position targetPosition;

    public Activity() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCollectivityId() { return collectivityId; }
    public void setCollectivityId(String collectivityId) { this.collectivityId = collectivityId; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public ActivityType getType() { return type; }
    public void setType(ActivityType type) { this.type = type; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public boolean isAttendanceMandatory() { return attendanceMandatory; }
    public void setAttendanceMandatory(boolean attendanceMandatory) { this.attendanceMandatory = attendanceMandatory; }

    public Position getTargetPosition() { return targetPosition; }
    public void setTargetPosition(Position targetPosition) { this.targetPosition = targetPosition; }
}
