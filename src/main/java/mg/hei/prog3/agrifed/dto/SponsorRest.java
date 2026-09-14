package mg.hei.prog3.agrifed.dto;

/** Parrain d'un candidat, avec la nature de la relation (famille, ami, collegue, ...). */
public record SponsorRest(String memberId, String relationship) {
}
