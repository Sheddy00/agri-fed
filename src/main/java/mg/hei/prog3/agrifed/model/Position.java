package mg.hei.prog3.agrifed.model;

/**
 * Hierarchie d'un membre au sein d'une collectivite.
 * PRESIDENT, VICE_PRESIDENT, TREASURER et SECRETARY sont des postes uniques :
 * un seul titulaire par collectivite et par mandat.
 */
public enum Position {
    PRESIDENT,
    VICE_PRESIDENT,
    TREASURER,
    SECRETARY,
    CONFIRMED,
    JUNIOR;

    public boolean isSpecific() {
        return this == PRESIDENT || this == VICE_PRESIDENT || this == TREASURER || this == SECRETARY;
    }

    /** Un "membre confirme" au sens du parrainage : tout sauf un junior. */
    public boolean canSponsor() {
        return this != JUNIOR;
    }
}
