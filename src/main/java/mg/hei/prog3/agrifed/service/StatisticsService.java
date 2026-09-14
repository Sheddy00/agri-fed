package mg.hei.prog3.agrifed.service;

import mg.hei.prog3.agrifed.dto.CollectivityStatisticsRest;
import mg.hei.prog3.agrifed.dto.FederationStatisticsRest;
import mg.hei.prog3.agrifed.dto.MemberStatisticsRest;
import mg.hei.prog3.agrifed.exception.BadRequestException;
import mg.hei.prog3.agrifed.exception.NotFoundException;
import mg.hei.prog3.agrifed.model.Attendance;
import mg.hei.prog3.agrifed.model.AttendanceStatus;
import mg.hei.prog3.agrifed.model.Collectivity;
import mg.hei.prog3.agrifed.model.FeeStatus;
import mg.hei.prog3.agrifed.model.Member;
import mg.hei.prog3.agrifed.model.Membership;
import mg.hei.prog3.agrifed.model.MembershipFee;
import mg.hei.prog3.agrifed.model.MembershipStatus;
import mg.hei.prog3.agrifed.model.Payment;
import mg.hei.prog3.agrifed.repository.AttendanceRepository;
import mg.hei.prog3.agrifed.repository.CollectivityRepository;
import mg.hei.prog3.agrifed.repository.MemberRepository;
import mg.hei.prog3.agrifed.repository.MembershipFeeRepository;
import mg.hei.prog3.agrifed.repository.MembershipRepository;
import mg.hei.prog3.agrifed.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class StatisticsService {

    private final CollectivityRepository collectivityRepository;
    private final MemberRepository memberRepository;
    private final MembershipRepository membershipRepository;
    private final MembershipFeeRepository feeRepository;
    private final PaymentRepository paymentRepository;
    private final AttendanceRepository attendanceRepository;
    private final FeeCalculator feeCalculator;

    public StatisticsService(CollectivityRepository collectivityRepository,
                             MemberRepository memberRepository,
                             MembershipRepository membershipRepository,
                             MembershipFeeRepository feeRepository,
                             PaymentRepository paymentRepository,
                             AttendanceRepository attendanceRepository,
                             FeeCalculator feeCalculator) {
        this.collectivityRepository = collectivityRepository;
        this.memberRepository = memberRepository;
        this.membershipRepository = membershipRepository;
        this.feeRepository = feeRepository;
        this.paymentRepository = paymentRepository;
        this.attendanceRepository = attendanceRepository;
        this.feeCalculator = feeCalculator;
    }

    /* ------------------------------------------------------------------ */
    /* G - Statistiques detaillees d'une collectivite                     */
    /* ------------------------------------------------------------------ */

    @Transactional(readOnly = true)
    public CollectivityStatisticsRest collectivityStatistics(String collectivityId, LocalDate from, LocalDate to) {
        Collectivity collectivity = collectivityRepository.findById(collectivityId)
                .orElseThrow(() -> new NotFoundException("Collectivite introuvable : " + collectivityId));
        checkPeriod(from, to);

        List<MembershipFee> activeFees =
                feeRepository.findByCollectivityIdAndStatus(collectivityId, FeeStatus.ACTIVE);

        List<Attendance> attendances =
                attendanceRepository.findByActivityCollectivityIdAndActivityDateBetween(collectivityId, from, to);

        List<MemberStatisticsRest> members = new ArrayList<>();
        for (Membership membership : membershipRepository
                .findByCollectivityIdAndStatus(collectivityId, MembershipStatus.ACTIVE)) {
            members.add(memberStatistics(membership, activeFees, attendances, from, to));
        }
        members.sort(Comparator.comparing(MemberStatisticsRest::memberId));

        return new CollectivityStatisticsRest(
                collectivity.getId(),
                collectivity.getNumber(),
                collectivity.getName(),
                from,
                to,
                members);
    }

    private MemberStatisticsRest memberStatistics(Membership membership,
                                                  List<MembershipFee> activeFees,
                                                  List<Attendance> attendances,
                                                  LocalDate from,
                                                  LocalDate to) {
        String memberId = membership.getMemberId();
        String collectivityId = membership.getCollectivityId();
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new NotFoundException("Membre introuvable : " + memberId));

        BigDecimal due = BigDecimal.ZERO;
        for (MembershipFee fee : activeFees) {
            due = due.add(feeCalculator.dueAmount(fee, from, to, membership.getJoinDate()));
        }

        BigDecimal collected = paymentRepository
                .findByMemberIdAndCollectivityIdAndPaymentDateBetween(memberId, collectivityId, from, to).stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal unpaid = due.subtract(collected);
        if (unpaid.signum() < 0) {
            unpaid = BigDecimal.ZERO;
        }

        return new MemberStatisticsRest(
                memberId,
                member.getLastName(),
                member.getFirstName(),
                membership.getPosition(),
                due,
                collected,
                unpaid,
                unpaid.signum() == 0,
                attendanceRate(attendances, memberId));
    }

    /**
     * Taux d'assiduite = presences / (presences + absences non excusees).
     * Les presences enregistrees en tant que visiteur (membre d'une autre collectivite)
     * sont exclues, conformement a la section F du contexte.
     * Retourne null si aucune activite n'a ete relevee pour ce membre sur la periode.
     */
    private Double attendanceRate(List<Attendance> attendances, String memberId) {
        long present = 0;
        long absent = 0;
        for (Attendance attendance : attendances) {
            if (attendance.isVisitor() || !attendance.getMemberId().equals(memberId)) {
                continue;
            }
            if (attendance.getStatus() == AttendanceStatus.PRESENT) {
                present++;
            } else if (attendance.getStatus() == AttendanceStatus.ABSENT) {
                absent++;
            }
        }
        long total = present + absent;
        if (total == 0) {
            return null;
        }
        return BigDecimal.valueOf(present * 100.0 / total)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    /* ------------------------------------------------------------------ */
    /* H - Statistiques de la federation                                  */
    /* ------------------------------------------------------------------ */

    @Transactional(readOnly = true)
    public List<FederationStatisticsRest> federationStatistics(LocalDate from, LocalDate to) {
        checkPeriod(from, to);
        List<FederationStatisticsRest> result = new ArrayList<>();

        for (Collectivity collectivity : collectivityRepository.findAll()) {
            CollectivityStatisticsRest detail = collectivityStatistics(collectivity.getId(), from, to);

            long activeMembers = detail.members().size();
            long upToDate = detail.members().stream().filter(MemberStatisticsRest::upToDate).count();
            Double percentage = activeMembers == 0
                    ? null
                    : BigDecimal.valueOf(upToDate * 100.0 / activeMembers)
                            .setScale(2, RoundingMode.HALF_UP).doubleValue();

            long newMembers = membershipRepository
                    .countByCollectivityIdAndJoinDateBetween(collectivity.getId(), from, to);

            List<Attendance> attendances = attendanceRepository
                    .findByActivityCollectivityIdAndActivityDateBetween(collectivity.getId(), from, to);
            Double globalRate = globalAttendanceRate(attendances);

            result.add(new FederationStatisticsRest(
                    collectivity.getId(),
                    collectivity.getNumber(),
                    collectivity.getName(),
                    from,
                    to,
                    activeMembers,
                    upToDate,
                    percentage,
                    newMembers,
                    globalRate));
        }
        result.sort(Comparator.comparing(FederationStatisticsRest::collectivityId));
        return result;
    }

    private Double globalAttendanceRate(List<Attendance> attendances) {
        long present = 0;
        long absent = 0;
        for (Attendance attendance : attendances) {
            if (attendance.isVisitor()) {
                continue;
            }
            if (attendance.getStatus() == AttendanceStatus.PRESENT) {
                present++;
            } else if (attendance.getStatus() == AttendanceStatus.ABSENT) {
                absent++;
            }
        }
        long total = present + absent;
        if (total == 0) {
            return null;
        }
        return BigDecimal.valueOf(present * 100.0 / total)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private void checkPeriod(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new BadRequestException("Les parametres de requete from et to sont obligatoires.");
        }
        if (to.isBefore(from)) {
            throw new BadRequestException("La date de fin ne peut pas preceder la date de debut.");
        }
    }
}
