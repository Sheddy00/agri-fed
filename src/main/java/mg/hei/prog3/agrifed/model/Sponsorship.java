package mg.hei.prog3.agrifed.model;

/** Parrainage d'un candidat par un membre confirme, avec la nature de leur relation (B-2). */
public class Sponsorship {

    private String id;

    private String sponsoredId;

    private String sponsorId;

    private String targetCollectivityId;

    /** Nature de la relation : FAMILY, FRIEND, COLLEAGUE, ... (texte libre). */
    private String relationship;

    public Sponsorship() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSponsoredId() { return sponsoredId; }
    public void setSponsoredId(String sponsoredId) { this.sponsoredId = sponsoredId; }

    public String getSponsorId() { return sponsorId; }
    public void setSponsorId(String sponsorId) { this.sponsorId = sponsorId; }

    public String getTargetCollectivityId() { return targetCollectivityId; }
    public void setTargetCollectivityId(String targetCollectivityId) { this.targetCollectivityId = targetCollectivityId; }

    public String getRelationship() { return relationship; }
    public void setRelationship(String relationship) { this.relationship = relationship; }
}
