package mg.hei.prog3.agrifed.service;

import mg.hei.prog3.agrifed.dto.CreateMemberRest;
import mg.hei.prog3.agrifed.dto.CreatePaymentRest;
import mg.hei.prog3.agrifed.dto.MemberRest;
import mg.hei.prog3.agrifed.dto.PaymentRest;
import mg.hei.prog3.agrifed.dto.SponsorRest;
import mg.hei.prog3.agrifed.exception.BadRequestException;
import mg.hei.prog3.agrifed.exception.ConflictException;
import mg.hei.prog3.agrifed.exception.NotFoundException;
import mg.hei.prog3.agrifed.model.Collectivity;
import mg.hei.prog3.agrifed.model.FeeFrequency;
import mg.hei.prog3.agrifed.model.FeeStatus;
import mg.hei.prog3.agrifed.model.FinancialAccount;
import mg.hei.prog3.agrifed.model.FinancialTransaction;
import mg.hei.prog3.agrifed.model.Member;
import mg.hei.prog3.agrifed.model.Membership;
import mg.hei.prog3.agrifed.model.MembershipFee;
import mg.hei.prog3.agrifed.model.MembershipStatus;
import mg.hei.prog3.agrifed.model.Payment;
import mg.hei.prog3.agrifed.model.Position;
import mg.hei.prog3.agrifed.model.Sponsorship;
import mg.hei.prog3.agrifed.model.TransactionType;
import mg.hei.prog3.agrifed.repository.CollectivityRepository;
import mg.hei.prog3.agrifed.repository.FinancialAccountRepository;
import mg.hei.prog3.agrifed.repository.FinancialTransactionRepository;
import mg.hei.prog3.agrifed.repository.MemberRepository;
import mg.hei.prog3.agrifed.repository.MembershipFeeRepository;
import mg.hei.prog3.agrifed.repository.MembershipRepository;
import mg.hei.prog3.agrifed.repository.PaymentRepository;
import mg.hei.prog3.agrifed.repository.SponsorshipRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class MemberService {

    private final MemberRepository memberRepository;
    private final CollectivityRepository collectivityRepository;
    private final MembershipRepository membershipRepository;
    private final MembershipFeeRepository feeRepository;
    private final SponsorshipRepository sponsorshipRepository;
    private final FinancialAccountRepository accountRepository;
    private final PaymentRepository paymentRepository;
    private final FinancialTransactionRepository transactionRepository;
    private final RestMapper mapper;

    @Value("${agrifed.membership.admission-fee:50000}")
    private BigDecimal admissionFee;

    @Value("${agrifed.membership.min-sponsors:2}")
    private int minSponsors;

    public MemberService(MemberRepository memberRepository,
                         CollectivityRepository collectivityRepository,
                         MembershipRepository membershipRepository,
                         MembershipFeeRepository feeRepository,
                         SponsorshipRepository sponsorshipRepository,
                         FinancialAccountRepository accountRepository,
                         PaymentRepository paymentRepository,
                         FinancialTransactionRepository transactionRepository,
                         RestMapper mapper) {
        this.memberRepository = memberRepository;
        this.collectivityRepository = collectivityRepository;
        this.membershipRepository = membershipRepository;
        this.feeRepository = feeRepository;
        this.sponsorshipRepository = sponsorshipRepository;
        this.accountRepository = accountRepository;
        this.paymentRepository = paymentRepository;
        this.transactionRepository = transactionRepository;
        this.mapper = mapper;
    }

    /* ------------------------------------------------------------------ */
    /* B-2 - Admission d'un nouveau membre                                */
    /* ------------------------------------------------------------------ */

    @Transactional
    public List<MemberRest> admit(List<CreateMemberRest> body) {
        if (body == null || body.isEmpty()) {
            throw new BadRequestException("Le corps de la requete doit contenir au moins un membre.");
        }
        List<MemberRest> admitted = new ArrayList<>();
        for (CreateMemberRest rest : body) {
            admitted.add(admitOne(rest));
        }
        return admitted;
    }

    private MemberRest admitOne(CreateMemberRest rest) {
        Collectivity collectivity = collectivityRepository.findById(requireText(rest.collectivityId(), "collectivityId"))
                .orElseThrow(() -> new NotFoundException("Collectivite introuvable : " + rest.collectivityId()));

        requireText(rest.lastName(), "lastName");
        requireText(rest.firstName(), "firstName");
        requireText(rest.email(), "email");
        requireText(rest.phone(), "phone");
        requireText(rest.address(), "address");
        requireText(rest.job(), "job");
        if (rest.birthDate() == null) {
            throw new BadRequestException("Le champ birthDate est obligatoire.");
        }
        if (rest.gender() == null) {
            throw new BadRequestException("Le champ gender est obligatoire.");
        }

        LocalDate joinDate = rest.joinDate() == null ? LocalDate.now() : rest.joinDate();

        List<Member> sponsors = validateSponsorship(rest.sponsors(), collectivity);
        BigDecimal required = requiredAmountAtAdmission(collectivity);
        validateAdmissionPayments(rest.payments(), collectivity, required);

        Member member = resolveOrCreateMember(rest, joinDate);

        if (membershipRepository.existsByMemberIdAndCollectivityId(member.getId(), collectivity.getId())) {
            throw new ConflictException("Le membre " + member.getId()
                    + " est deja inscrit dans la collectivite " + collectivity.getId() + ".");
        }

        Membership membership = new Membership();
        membership.setId(UUID.randomUUID().toString());
        membership.setMemberId(member.getId());
        membership.setCollectivityId(collectivity.getId());
        membership.setPosition(Position.JUNIOR);
        membership.setJoinDate(joinDate);
        membership.setStatus(MembershipStatus.ACTIVE);
        membershipRepository.save(membership);

        for (int i = 0; i < sponsors.size(); i++) {
            Sponsorship sponsorship = new Sponsorship();
            sponsorship.setId(UUID.randomUUID().toString());
            sponsorship.setSponsoredId(member.getId());
            sponsorship.setSponsorId(sponsors.get(i).getId());
            sponsorship.setTargetCollectivityId(collectivity.getId());
            sponsorship.setRelationship(rest.sponsors().get(i).relationship());
            sponsorshipRepository.save(sponsorship);
        }

        for (CreatePaymentRest paymentRest : rest.payments()) {
            registerPayment(member, collectivity.getId(), paymentRest, joinDate);
        }

        return mapper.toRest(membership, member);
    }

    /**
     * Regle B-2 : au moins deux parrains confirmes de la federation, et le nombre de parrains
     * issus de la collectivite visee doit etre superieur ou egal au nombre des autres parrains.
     */
    private List<Member> validateSponsorship(List<SponsorRest> sponsorRests, Collectivity collectivity) {
        if (sponsorRests == null || sponsorRests.size() < minSponsors) {
            throw new BadRequestException("Un candidat doit etre parraine par au moins " + minSponsors
                    + " membres confirmes de la federation.");
        }
        Set<String> seen = new HashSet<>();
        List<Member> sponsors = new ArrayList<>();
        int internal = 0;
        int external = 0;

        for (SponsorRest sponsorRest : sponsorRests) {
            String sponsorId = requireText(sponsorRest.memberId(), "sponsors[].memberId");
            if (!seen.add(sponsorId)) {
                throw new BadRequestException("Le parrain " + sponsorId + " est declare plusieurs fois.");
            }
            if (sponsorRest.relationship() == null || sponsorRest.relationship().isBlank()) {
                throw new BadRequestException(
                        "La nature de la relation avec le parrain " + sponsorId + " est obligatoire.");
            }
            Member sponsor = memberRepository.findById(sponsorId)
                    .orElseThrow(() -> new NotFoundException("Parrain introuvable : " + sponsorId));

            List<Membership> memberships = membershipRepository.findByMemberId(sponsorId).stream()
                    .filter(m -> m.getStatus() == MembershipStatus.ACTIVE)
                    .toList();
            boolean confirmed = memberships.stream().anyMatch(m -> m.getPosition().canSponsor());
            if (!confirmed) {
                throw new BadRequestException("Le parrain " + sponsorId
                        + " n'est pas un membre confirme de la federation.");
            }
            boolean fromTarget = memberships.stream()
                    .anyMatch(m -> m.getCollectivityId().equals(collectivity.getId())
                            && m.getPosition().canSponsor());
            if (fromTarget) {
                internal++;
            } else {
                external++;
            }
            sponsors.add(sponsor);
        }

        if (internal < external) {
            throw new BadRequestException("Parrainage invalide : " + internal + " parrain(s) issu(s) de la "
                    + "collectivite visee contre " + external + " parrain(s) exterieur(s). Le nombre de parrains "
                    + "internes doit etre superieur ou egal au nombre de parrains externes.");
        }
        return sponsors;
    }

    /** Frais d'adhesion + integralite des cotisations annuelles actives de la collectivite. */
    private BigDecimal requiredAmountAtAdmission(Collectivity collectivity) {
        BigDecimal annualFees = feeRepository
                .findByCollectivityIdAndStatus(collectivity.getId(), FeeStatus.ACTIVE).stream()
                .filter(fee -> fee.getFrequency() == FeeFrequency.ANNUALLY)
                .map(MembershipFee::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return admissionFee.add(annualFees);
    }

    private void validateAdmissionPayments(List<CreatePaymentRest> payments, Collectivity collectivity,
                                           BigDecimal required) {
        if (payments == null || payments.isEmpty()) {
            throw new BadRequestException("Le candidat doit regler " + required.toPlainString()
                    + " MGA (frais d'adhesion + cotisations annuelles) lors de son admission.");
        }
        BigDecimal total = BigDecimal.ZERO;
        for (CreatePaymentRest payment : payments) {
            if (payment.amount() == null || payment.amount().signum() <= 0) {
                throw new BadRequestException("Le montant d'un paiement doit etre strictement positif.");
            }
            FinancialAccount account = accountRepository.findById(requireText(payment.accountId(), "accountId"))
                    .orElseThrow(() -> new NotFoundException("Compte introuvable : " + payment.accountId()));
            if (!account.getCollectivityId().equals(collectivity.getId())) {
                throw new BadRequestException("Le compte " + account.getId()
                        + " n'appartient pas a la collectivite " + collectivity.getId() + ".");
            }
            total = total.add(payment.amount());
        }
        if (total.compareTo(required) < 0) {
            throw new BadRequestException("Montant insuffisant a l'admission : " + total.toPlainString()
                    + " MGA verses pour " + required.toPlainString() + " MGA attendus.");
        }
    }

    private Member resolveOrCreateMember(CreateMemberRest rest, LocalDate joinDate) {
        if (rest.id() != null && !rest.id().isBlank()) {
            var existing = memberRepository.findById(rest.id());
            if (existing.isPresent()) {
                // Cas d'un membre de la federation qui rejoint une collectivite supplementaire.
                return existing.get();
            }
        }
        memberRepository.findByEmail(rest.email()).ifPresent(m -> {
            throw new ConflictException("L'adresse email " + rest.email() + " est deja utilisee par le membre "
                    + m.getId() + ".");
        });

        Member member = new Member();
        member.setId((rest.id() == null || rest.id().isBlank()) ? UUID.randomUUID().toString() : rest.id());
        member.setLastName(rest.lastName());
        member.setFirstName(rest.firstName());
        member.setBirthDate(rest.birthDate());
        member.setGender(rest.gender());
        member.setAddress(rest.address());
        member.setJob(rest.job());
        member.setPhone(rest.phone());
        member.setEmail(rest.email());
        member.setFederationJoinDate(joinDate);
        return memberRepository.save(member);
    }

    /* ------------------------------------------------------------------ */
    /* C - Paiements                                                      */
    /* ------------------------------------------------------------------ */

    @Transactional
    public List<PaymentRest> registerPayments(String memberId, List<CreatePaymentRest> body) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new NotFoundException("Membre introuvable : " + memberId));
        if (body == null || body.isEmpty()) {
            throw new BadRequestException("Le corps de la requete doit contenir au moins un paiement.");
        }
        List<PaymentRest> saved = new ArrayList<>();
        for (CreatePaymentRest rest : body) {
            FinancialAccount account = accountRepository.findById(requireText(rest.accountId(), "accountId"))
                    .orElseThrow(() -> new NotFoundException("Compte introuvable : " + rest.accountId()));
            String collectivityId = account.getCollectivityId();

            Membership membership = membershipRepository
                    .findByMemberIdAndCollectivityId(memberId, collectivityId)
                    .orElseThrow(() -> new BadRequestException("Le membre " + memberId
                            + " n'est pas inscrit dans la collectivite " + collectivityId + "."));

            LocalDate date = rest.paymentDate() == null ? LocalDate.now() : rest.paymentDate();
            if (date.isBefore(membership.getJoinDate())) {
                throw new BadRequestException("La date de paiement precede la date d'adhesion du membre.");
            }
            saved.add(mapper.toRest(registerPayment(member, collectivityId, rest, membership.getJoinDate())));
        }
        return saved;
    }

    /** Enregistre le paiement et l'ecriture comptable correspondante. */
    private Payment registerPayment(Member member, String collectivityId, CreatePaymentRest rest,
                                    LocalDate fallbackDate) {
        if (rest.amount() == null || rest.amount().signum() <= 0) {
            throw new BadRequestException("Le montant d'un paiement doit etre strictement positif.");
        }
        FinancialAccount account = accountRepository.findById(requireText(rest.accountId(), "accountId"))
                .orElseThrow(() -> new NotFoundException("Compte introuvable : " + rest.accountId()));
        if (!account.getCollectivityId().equals(collectivityId)) {
            throw new BadRequestException("Le compte " + account.getId()
                    + " n'appartient pas a la collectivite " + collectivityId + ".");
        }

        String paymentId = (rest.id() == null || rest.id().isBlank())
                ? UUID.randomUUID().toString() : rest.id();
        if (paymentRepository.existsById(paymentId)) {
            throw new ConflictException("Un paiement porte deja l'identifiant " + paymentId + ".");
        }

        Payment payment = new Payment();
        payment.setId(paymentId);
        payment.setMemberId(member.getId());
        payment.setCollectivityId(collectivityId);
        payment.setAccountId(account.getId());
        payment.setAmount(rest.amount());
        payment.setMethod(rest.method() == null ? defaultMethod(account) : rest.method());
        payment.setPaymentDate(rest.paymentDate() == null ? fallbackDate : rest.paymentDate());
        paymentRepository.save(payment);

        FinancialTransaction transaction = new FinancialTransaction();
        transaction.setId(UUID.randomUUID().toString());
        transaction.setCollectivityId(collectivityId);
        transaction.setMemberId(member.getId());
        transaction.setAccountId(account.getId());
        transaction.setPaymentId(payment.getId());
        transaction.setAmount(payment.getAmount());
        transaction.setType(TransactionType.CREDIT);
        transaction.setMethod(payment.getMethod());
        transaction.setLabel("Paiement du membre " + member.getId());
        transaction.setCreatedAt(payment.getPaymentDate());
        transactionRepository.save(transaction);

        return payment;
    }

    private mg.hei.prog3.agrifed.model.PaymentMethod defaultMethod(FinancialAccount account) {
        return switch (account.getType()) {
            case CASH -> mg.hei.prog3.agrifed.model.PaymentMethod.CASH;
            case BANK -> mg.hei.prog3.agrifed.model.PaymentMethod.BANK;
            case MOBILE_MONEY -> mg.hei.prog3.agrifed.model.PaymentMethod.MOBILE_MONEY;
        };
    }

    @Transactional(readOnly = true)
    public List<PaymentRest> getPayments(String memberId) {
        memberRepository.findById(memberId)
                .orElseThrow(() -> new NotFoundException("Membre introuvable : " + memberId));
        return paymentRepository.findByMemberId(memberId).stream()
                .sorted(Comparator.comparing(Payment::getPaymentDate).thenComparing(Payment::getId))
                .map(mapper::toRest)
                .toList();
    }

    private String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException("Le champ " + field + " est obligatoire.");
        }
        return value;
    }
}
