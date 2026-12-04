package mg.hei.prog3.agrifed.service;

import mg.hei.prog3.agrifed.dto.CollectivityInformationRest;
import mg.hei.prog3.agrifed.dto.CollectivityRest;
import mg.hei.prog3.agrifed.dto.CreateCollectivityRest;
import mg.hei.prog3.agrifed.dto.FinancialAccountRest;
import mg.hei.prog3.agrifed.dto.FoundingMemberRest;
import mg.hei.prog3.agrifed.dto.MemberRest;
import mg.hei.prog3.agrifed.dto.MembershipFeeRest;
import mg.hei.prog3.agrifed.dto.TransactionRest;
import mg.hei.prog3.agrifed.exception.BadRequestException;
import mg.hei.prog3.agrifed.exception.ConflictException;
import mg.hei.prog3.agrifed.exception.NotFoundException;
import mg.hei.prog3.agrifed.model.Collectivity;
import mg.hei.prog3.agrifed.model.FeeStatus;
import mg.hei.prog3.agrifed.model.FinancialAccount;
import mg.hei.prog3.agrifed.model.FinancialTransaction;
import mg.hei.prog3.agrifed.model.Member;
import mg.hei.prog3.agrifed.model.Membership;
import mg.hei.prog3.agrifed.model.MembershipFee;
import mg.hei.prog3.agrifed.model.MembershipStatus;
import mg.hei.prog3.agrifed.model.Position;
import mg.hei.prog3.agrifed.repository.CollectivityRepository;
import mg.hei.prog3.agrifed.repository.FinancialAccountRepository;
import mg.hei.prog3.agrifed.repository.FinancialTransactionRepository;
import mg.hei.prog3.agrifed.repository.MemberRepository;
import mg.hei.prog3.agrifed.repository.MembershipFeeRepository;
import mg.hei.prog3.agrifed.repository.MembershipRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class CollectivityService {

    private static final List<Position> SPECIFIC_POSITIONS =
            List.of(Position.PRESIDENT, Position.VICE_PRESIDENT, Position.TREASURER, Position.SECRETARY);

    private final CollectivityRepository collectivityRepository;
    private final MemberRepository memberRepository;
    private final MembershipRepository membershipRepository;
    private final MembershipFeeRepository feeRepository;
    private final FinancialAccountRepository accountRepository;
    private final FinancialTransactionRepository transactionRepository;
    private final RestMapper mapper;

    @Value("${agrifed.collectivity.min-members:10}")
    private int minMembers;

    @Value("${agrifed.collectivity.min-senior-members:5}")
    private int minSeniorMembers;

    @Value("${agrifed.collectivity.seniority-months:6}")
    private int seniorityMonths;

    public CollectivityService(CollectivityRepository collectivityRepository,
                               MemberRepository memberRepository,
                               MembershipRepository membershipRepository,
                               MembershipFeeRepository feeRepository,
                               FinancialAccountRepository accountRepository,
                               FinancialTransactionRepository transactionRepository,
                               RestMapper mapper) {
        this.collectivityRepository = collectivityRepository;
        this.memberRepository = memberRepository;
        this.membershipRepository = membershipRepository;
        this.feeRepository = feeRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.mapper = mapper;
    }

    /* ------------------------------------------------------------------ */
    /* A - Ouverture d'une nouvelle collectivite                          */
    /* ------------------------------------------------------------------ */

    @Transactional
    public List<CollectivityRest> create(List<CreateCollectivityRest> body) {
        if (body == null || body.isEmpty()) {
            throw new BadRequestException("Le corps de la requete doit contenir au moins une collectivite.");
        }
        List<CollectivityRest> created = new ArrayList<>();
        for (CreateCollectivityRest rest : body) {
            created.add(createOne(rest));
        }
        return created;
    }

    private CollectivityRest createOne(CreateCollectivityRest rest) {
        if (rest.city() == null || rest.city().isBlank()) {
            throw new BadRequestException("La localite (city) est obligatoire.");
        }
        if (rest.specialty() == null || rest.specialty().isBlank()) {
            throw new BadRequestException("La specialite agricole (specialty) est obligatoire.");
        }
        List<FoundingMemberRest> founders = rest.foundingMembers() == null ? List.of() : rest.foundingMembers();
        LocalDate creationDate = rest.creationDate() == null ? LocalDate.now() : rest.creationDate();

        validateFounders(founders, creationDate);

        String id = (rest.id() == null || rest.id().isBlank()) ? UUID.randomUUID().toString() : rest.id();
        if (collectivityRepository.existsById(id)) {
            throw new ConflictException("Une collectivite porte deja l'identifiant " + id + ".");
        }

        Collectivity collectivity = new Collectivity();
        collectivity.setId(id);
        collectivity.setCity(rest.city());
        collectivity.setSpecialty(rest.specialty());
        collectivity.setCreationDate(creationDate);
        // number et name restent nuls : ils sont attribues par la federation (fonctionnalite J).
        collectivityRepository.save(collectivity);

        List<Membership> memberships = new ArrayList<>();
        for (FoundingMemberRest founder : founders) {
            Member member = resolveFounderMember(founder, creationDate);
            Membership membership = new Membership();
            membership.setId(UUID.randomUUID().toString());
            membership.setMemberId(member.getId());
            membership.setCollectivityId(collectivity.getId());
            membership.setPosition(founder.position());
            membership.setJoinDate(founder.joinDate() == null ? creationDate : founder.joinDate());
            membership.setStatus(MembershipStatus.ACTIVE);
            memberships.add(membershipRepository.save(membership));
        }
        return mapper.toRest(collectivity, toMemberRests(memberships));
    }

    private void validateFounders(List<FoundingMemberRest> founders, LocalDate creationDate) {
        if (founders.size() < minMembers) {
            throw new BadRequestException("Une collectivite doit compter au moins " + minMembers
                    + " membres inscrits a son ouverture (recu : " + founders.size() + ").");
        }
        for (FoundingMemberRest founder : founders) {
            if (founder.position() == null) {
                throw new BadRequestException("Chaque membre fondateur doit avoir un poste (position).");
            }
        }
        for (Position position : SPECIFIC_POSITIONS) {
            long holders = founders.stream().filter(f -> f.position() == position).count();
            if (holders == 0) {
                throw new BadRequestException("Le poste " + position + " doit etre occupe a l'ouverture.");
            }
            if (holders > 1) {
                throw new BadRequestException("Le poste " + position
                        + " ne peut etre occupe que par un seul membre (recu : " + holders + ").");
            }
        }
        LocalDate seniorityLimit = creationDate.minusMonths(seniorityMonths);
        long seniors = founders.stream()
                .filter(f -> f.existingMemberId() != null && !f.existingMemberId().isBlank())
                .map(f -> memberRepository.findById(f.existingMemberId())
                        .orElseThrow(() -> new NotFoundException("Membre introuvable : " + f.existingMemberId())))
                .filter(m -> !m.getFederationJoinDate().isAfter(seniorityLimit))
                .count();
        if (seniors < minSeniorMembers) {
            throw new BadRequestException("Il faut au moins " + minSeniorMembers + " membres ayant une anciennete de "
                    + seniorityMonths + " mois au sein de la federation (trouves : " + seniors + ").");
        }
    }

    private Member resolveFounderMember(FoundingMemberRest founder, LocalDate creationDate) {
        if (founder.existingMemberId() != null && !founder.existingMemberId().isBlank()) {
            return memberRepository.findById(founder.existingMemberId())
                    .orElseThrow(() -> new NotFoundException("Membre introuvable : " + founder.existingMemberId()));
        }
        if (founder.lastName() == null || founder.email() == null) {
            throw new BadRequestException(
                    "Un membre fondateur doit soit referencer existingMemberId, soit fournir ses informations "
                            + "personnelles (au minimum lastName et email).");
        }
        if (memberRepository.existsByEmail(founder.email())) {
            throw new ConflictException("L'adresse email " + founder.email() + " est deja utilisee.");
        }
        Member member = new Member();
        member.setId((founder.id() == null || founder.id().isBlank())
                ? UUID.randomUUID().toString() : founder.id());
        member.setLastName(founder.lastName());
        member.setFirstName(founder.firstName());
        member.setBirthDate(founder.birthDate());
        member.setGender(founder.gender());
        member.setAddress(founder.address());
        member.setJob(founder.job());
        member.setPhone(founder.phone());
        member.setEmail(founder.email());
        member.setFederationJoinDate(founder.joinDate() == null ? creationDate : founder.joinDate());
        return memberRepository.save(member);
    }

    /* ------------------------------------------------------------------ */
    /* J - Attribution d'un numero et d'un nom                            */
    /* ------------------------------------------------------------------ */

    @Transactional
    public CollectivityRest assignInformations(String collectivityId, CollectivityInformationRest body) {
        Collectivity collectivity = findCollectivity(collectivityId);

        if (body == null || body.number() == null || body.name() == null || body.name().isBlank()) {
            throw new BadRequestException("Le numero (number) et le nom (name) sont tous deux obligatoires.");
        }
        if (body.number() <= 0) {
            throw new BadRequestException("Le numero d'une collectivite doit etre un entier strictement positif.");
        }

        // Une information deja attribuee est definitive.
        if (collectivity.getNumber() != null && !Objects.equals(collectivity.getNumber(), body.number())) {
            throw new ConflictException("Le numero de la collectivite " + collectivityId
                    + " est deja attribue (" + collectivity.getNumber() + ") et ne peut plus etre modifie.");
        }
        if (collectivity.getName() != null && !Objects.equals(collectivity.getName(), body.name())) {
            throw new ConflictException("Le nom de la collectivite " + collectivityId
                    + " est deja attribue (" + collectivity.getName() + ") et ne peut plus etre modifie.");
        }

        // Unicite au niveau de la federation.
        collectivityRepository.findByNumber(body.number()).ifPresent(other -> {
            if (!other.getId().equals(collectivityId)) {
                throw new ConflictException("Le numero " + body.number()
                        + " est deja porte par la collectivite " + other.getId() + ".");
            }
        });
        collectivityRepository.findByName(body.name()).ifPresent(other -> {
            if (!other.getId().equals(collectivityId)) {
                throw new ConflictException("Le nom \"" + body.name()
                        + "\" est deja porte par la collectivite " + other.getId() + ".");
            }
        });

        collectivity.setNumber(body.number());
        collectivity.setName(body.name());
        collectivityRepository.save(collectivity);

        return mapper.toRest(collectivity, toMemberRests(membershipRepository.findByCollectivityId(collectivityId)));
    }

    /* ------------------------------------------------------------------ */
    /* Lecture                                                            */
    /* ------------------------------------------------------------------ */

    @Transactional(readOnly = true)
    public CollectivityRest getById(String collectivityId) {
        Collectivity collectivity = findCollectivity(collectivityId);
        return mapper.toRest(collectivity, toMemberRests(membershipRepository.findByCollectivityId(collectivityId)));
    }

    @Transactional(readOnly = true)
    public List<CollectivityRest> getAll() {
        return collectivityRepository.findAll().stream()
                .sorted(Comparator.comparing(Collectivity::getId))
                .map(c -> mapper.toRest(c, toMemberRests(membershipRepository.findByCollectivityId(c.getId()))))
                .toList();
    }

    /** Resout le membre de chaque appartenance pour construire les MemberRest complets. */
    private List<MemberRest> toMemberRests(List<Membership> memberships) {
        List<MemberRest> members = new ArrayList<>();
        for (Membership membership : memberships) {
            Member member = memberRepository.findById(membership.getMemberId())
                    .orElseThrow(() -> new NotFoundException("Membre introuvable : " + membership.getMemberId()));
            members.add(mapper.toRest(membership, member));
        }
        return members;
    }

    /* ------------------------------------------------------------------ */
    /* C - Cotisations                                                    */
    /* ------------------------------------------------------------------ */

    @Transactional
    public List<MembershipFeeRest> saveFees(String collectivityId, List<MembershipFeeRest> body) {
        Collectivity collectivity = findCollectivity(collectivityId);
        if (body == null || body.isEmpty()) {
            throw new BadRequestException("Le corps de la requete doit contenir au moins une cotisation.");
        }
        List<MembershipFeeRest> saved = new ArrayList<>();
        for (MembershipFeeRest rest : body) {
            if (rest.label() == null || rest.frequency() == null
                    || rest.eligibleSince() == null || rest.amount() == null) {
                throw new BadRequestException(
                        "label, frequency, eligibleSince et amount sont obligatoires pour une cotisation.");
            }
            if (rest.amount().signum() < 0) {
                throw new BadRequestException("Le montant d'une cotisation ne peut pas etre negatif.");
            }
            String id = (rest.id() == null || rest.id().isBlank()) ? UUID.randomUUID().toString() : rest.id();
            MembershipFee fee = feeRepository.findById(id).orElseGet(MembershipFee::new);
            if (fee.getCollectivityId() != null && !fee.getCollectivityId().equals(collectivity.getId())) {
                throw new ConflictException("La cotisation " + id + " appartient a la collectivite "
                        + fee.getCollectivityId() + " et ne peut pas etre deplacee.");
            }
            fee.setId(id);
            fee.setCollectivityId(collectivity.getId());
            fee.setLabel(rest.label());
            fee.setStatus(rest.status() == null ? FeeStatus.ACTIVE : rest.status());
            fee.setFrequency(rest.frequency());
            fee.setEligibleSince(rest.eligibleSince());
            fee.setAmount(rest.amount());
            saved.add(mapper.toRest(feeRepository.save(fee)));
        }
        return saved;
    }

    @Transactional(readOnly = true)
    public List<MembershipFeeRest> getFees(String collectivityId) {
        findCollectivity(collectivityId);
        return feeRepository.findByCollectivityId(collectivityId).stream()
                .sorted(Comparator.comparing(MembershipFee::getId))
                .map(mapper::toRest)
                .toList();
    }

    /* ------------------------------------------------------------------ */
    /* D - Situation de tresorerie                                        */
    /* ------------------------------------------------------------------ */

    @Transactional(readOnly = true)
    public List<FinancialAccountRest> getAccounts(String collectivityId, LocalDate at) {
        findCollectivity(collectivityId);
        LocalDate date = at == null ? LocalDate.now() : at;
        return accountRepository.findByCollectivityId(collectivityId).stream()
                .sorted(Comparator.comparing(FinancialAccount::getId))
                .map(account -> mapper.toRest(account, balanceAt(account, date), date))
                .toList();
    }

    private BigDecimal balanceAt(FinancialAccount account, LocalDate at) {
        BigDecimal balance = account.getInitialBalance() == null ? BigDecimal.ZERO : account.getInitialBalance();
        for (FinancialTransaction transaction :
                transactionRepository.findByAccountIdAndCreatedAtLessThanEqual(account.getId(), at)) {
            balance = balance.add(transaction.getSignedAmount());
        }
        return balance;
    }

    @Transactional(readOnly = true)
    public List<TransactionRest> getTransactions(String collectivityId, LocalDate from, LocalDate to) {
        findCollectivity(collectivityId);
        LocalDate start = from == null ? LocalDate.of(1970, 1, 1) : from;
        LocalDate end = to == null ? LocalDate.of(2999, 12, 31) : to;
        if (end.isBefore(start)) {
            throw new BadRequestException("La date de fin ne peut pas preceder la date de debut.");
        }
        return transactionRepository.findByCollectivityIdAndCreatedAtBetween(collectivityId, start, end).stream()
                .sorted(Comparator.comparing(FinancialTransaction::getCreatedAt)
                        .thenComparing(FinancialTransaction::getId))
                .map(mapper::toRest)
                .toList();
    }

    private Collectivity findCollectivity(String collectivityId) {
        return collectivityRepository.findById(collectivityId)
                .orElseThrow(() -> new NotFoundException("Collectivite introuvable : " + collectivityId));
    }
}
