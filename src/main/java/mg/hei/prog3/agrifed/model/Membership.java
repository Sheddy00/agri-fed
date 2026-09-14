package mg.hei.prog3.agrifed.model;

import java.time.LocalDate;

/**
 * Appartenance d'un membre a une collectivite, avec le poste qu'il y occupe.
 * Un meme membre peut avoir plusieurs Membership (cf. C1-M1 == C2-M1 dans le jeu de test).
 */
public class Membership {

    private String id;

    private String memberId;

    private String collectivityId;

    private Position position;

    private LocalDate joinDate;

    private MembershipStatus status = MembershipStatus.ACTIVE;

    private LocalDate resignationDate;

    public Membership() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }

    public String getCollectivityId() { return collectivityId; }
    public void setCollectivityId(String collectivityId) { this.collectivityId = collectivityId; }

    public Position getPosition() { return position; }
    public void setPosition(Position position) { this.position = position; }

    public LocalDate getJoinDate() { return joinDate; }
    public void setJoinDate(LocalDate joinDate) { this.joinDate = joinDate; }

    public MembershipStatus getStatus() { return status; }
    public void setStatus(MembershipStatus status) { this.status = status; }

    public LocalDate getResignationDate() { return resignationDate; }
    public void setResignationDate(LocalDate resignationDate) { this.resignationDate = resignationDate; }
}
