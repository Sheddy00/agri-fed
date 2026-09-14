package mg.hei.prog3.agrifed.service;

import mg.hei.prog3.agrifed.dto.ActivityRest;
import mg.hei.prog3.agrifed.dto.AttendanceRest;
import mg.hei.prog3.agrifed.dto.CollectivityRest;
import mg.hei.prog3.agrifed.dto.FinancialAccountRest;
import mg.hei.prog3.agrifed.dto.MemberRest;
import mg.hei.prog3.agrifed.dto.MembershipFeeRest;
import mg.hei.prog3.agrifed.dto.PaymentRest;
import mg.hei.prog3.agrifed.dto.TransactionRest;
import mg.hei.prog3.agrifed.model.Activity;
import mg.hei.prog3.agrifed.model.Attendance;
import mg.hei.prog3.agrifed.model.Collectivity;
import mg.hei.prog3.agrifed.model.FinancialAccount;
import mg.hei.prog3.agrifed.model.FinancialTransaction;
import mg.hei.prog3.agrifed.model.Member;
import mg.hei.prog3.agrifed.model.Membership;
import mg.hei.prog3.agrifed.model.MembershipFee;
import mg.hei.prog3.agrifed.model.Payment;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Sans JPA, les entites ne portent plus que des identifiants pour leurs relations :
 * ces methodes prennent donc en parametre les entites liees deja resolues par l'appelant
 * (voir CollectivityService.toMemberRests, ActivityService.findMember, ...).
 */
@Component
public class RestMapper {

    public MemberRest toRest(Membership membership, Member member) {
        return new MemberRest(
                member.getId(),
                member.getLastName(),
                member.getFirstName(),
                member.getBirthDate(),
                member.getGender(),
                member.getAddress(),
                member.getJob(),
                member.getPhone(),
                member.getEmail(),
                membership.getCollectivityId(),
                membership.getPosition(),
                membership.getJoinDate(),
                membership.getStatus());
    }

    public CollectivityRest toRest(Collectivity collectivity, List<MemberRest> members) {
        return new CollectivityRest(
                collectivity.getId(),
                collectivity.getNumber(),
                collectivity.getName(),
                collectivity.getCity(),
                collectivity.getSpecialty(),
                collectivity.getCreationDate(),
                members == null ? List.of() : members);
    }

    public MembershipFeeRest toRest(MembershipFee fee) {
        return new MembershipFeeRest(
                fee.getId(),
                fee.getCollectivityId(),
                fee.getLabel(),
                fee.getStatus(),
                fee.getFrequency(),
                fee.getEligibleSince(),
                fee.getAmount());
    }

    public FinancialAccountRest toRest(FinancialAccount account, BigDecimal balance, LocalDate at) {
        return new FinancialAccountRest(
                account.getId(),
                account.getCollectivityId(),
                account.getType(),
                account.getHolderName(),
                account.getProvider(),
                account.getPhoneNumber(),
                account.getBankName(),
                account.getFullAccountNumber(),
                balance,
                at);
    }

    public PaymentRest toRest(Payment payment) {
        return new PaymentRest(
                payment.getId(),
                payment.getMemberId(),
                payment.getCollectivityId(),
                payment.getAccountId(),
                payment.getAmount(),
                payment.getMethod(),
                payment.getPaymentDate());
    }

    public TransactionRest toRest(FinancialTransaction transaction) {
        return new TransactionRest(
                transaction.getId(),
                transaction.getCollectivityId(),
                transaction.getMemberId(),
                transaction.getAccountId(),
                transaction.getAmount(),
                transaction.getType(),
                transaction.getMethod(),
                transaction.getLabel(),
                transaction.getCreatedAt());
    }

    public ActivityRest toRest(Activity activity) {
        return new ActivityRest(
                activity.getId(),
                activity.getCollectivityId(),
                activity.getLabel(),
                activity.getType(),
                activity.getDate(),
                activity.isAttendanceMandatory(),
                activity.getTargetPosition());
    }

    public AttendanceRest toRest(Attendance attendance, Member member) {
        return new AttendanceRest(
                attendance.getId(),
                attendance.getActivityId(),
                attendance.getMemberId(),
                member.getLastName(),
                member.getFirstName(),
                attendance.getStatus(),
                attendance.getReason(),
                attendance.isVisitor());
    }
}
