package mg.hei.prog3.agrifed.dto;

import java.time.LocalDate;
import java.util.List;

public record CollectivityRest(
        String id,
        Integer number,
        String name,
        String city,
        String specialty,
        LocalDate creationDate,
        List<MemberRest> members
) {
}
