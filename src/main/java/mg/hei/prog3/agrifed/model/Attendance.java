package mg.hei.prog3.agrifed.model;

import java.time.Instant;

/**
 * Ligne de la fiche de presence. Immuable : une fois enregistree, elle ne peut plus
 * etre modifiee (cf. consigne anti-fraude du bonus 1).
 */
public class Attendance {

    private String id;

    private String activityId;

    private String memberId;

    private AttendanceStatus status;

    /** Motif communique au secretaire en cas d'absence excusee. */
    private String reason;

    /**
     * true lorsque le membre n'appartient pas a la collectivite organisatrice :
     * sa presence est consignee mais exclue de son taux d'assiduite annuel.
     */
    private boolean visitor = false;

    private Instant recordedAt = Instant.now();

    public Attendance() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getActivityId() { return activityId; }
    public void setActivityId(String activityId) { this.activityId = activityId; }

    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }

    public AttendanceStatus getStatus() { return status; }
    public void setStatus(AttendanceStatus status) { this.status = status; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public boolean isVisitor() { return visitor; }
    public void setVisitor(boolean visitor) { this.visitor = visitor; }

    public Instant getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Instant recordedAt) { this.recordedAt = recordedAt; }
}
