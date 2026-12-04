package mg.hei.prog3.agrifed.service;

import mg.hei.prog3.agrifed.dto.ActivityRest;
import mg.hei.prog3.agrifed.dto.AttendanceRest;
import mg.hei.prog3.agrifed.dto.CreateActivityRest;
import mg.hei.prog3.agrifed.dto.CreateAttendanceRest;
import mg.hei.prog3.agrifed.exception.BadRequestException;
import mg.hei.prog3.agrifed.exception.ConflictException;
import mg.hei.prog3.agrifed.exception.NotFoundException;
import mg.hei.prog3.agrifed.model.Activity;
import mg.hei.prog3.agrifed.model.Attendance;
import mg.hei.prog3.agrifed.model.AttendanceStatus;
import mg.hei.prog3.agrifed.model.Collectivity;
import mg.hei.prog3.agrifed.model.Member;
import mg.hei.prog3.agrifed.model.MembershipStatus;
import mg.hei.prog3.agrifed.repository.ActivityRepository;
import mg.hei.prog3.agrifed.repository.AttendanceRepository;
import mg.hei.prog3.agrifed.repository.CollectivityRepository;
import mg.hei.prog3.agrifed.repository.MemberRepository;
import mg.hei.prog3.agrifed.repository.MembershipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Fonctionnalites E et F (bonus 1) : activites et fiche de presence. */
@Service
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final AttendanceRepository attendanceRepository;
    private final CollectivityRepository collectivityRepository;
    private final MemberRepository memberRepository;
    private final MembershipRepository membershipRepository;
    private final RestMapper mapper;

    public ActivityService(ActivityRepository activityRepository,
                           AttendanceRepository attendanceRepository,
                           CollectivityRepository collectivityRepository,
                           MemberRepository memberRepository,
                           MembershipRepository membershipRepository,
                           RestMapper mapper) {
        this.activityRepository = activityRepository;
        this.attendanceRepository = attendanceRepository;
        this.collectivityRepository = collectivityRepository;
        this.memberRepository = memberRepository;
        this.membershipRepository = membershipRepository;
        this.mapper = mapper;
    }

    @Transactional
    public List<ActivityRest> createActivities(String collectivityId, List<CreateActivityRest> body) {
        Collectivity collectivity = findCollectivity(collectivityId);
        if (body == null || body.isEmpty()) {
            throw new BadRequestException("Le corps de la requete doit contenir au moins une activite.");
        }
        List<ActivityRest> saved = new ArrayList<>();
        for (CreateActivityRest rest : body) {
            if (rest.label() == null || rest.label().isBlank()) {
                throw new BadRequestException("Le champ label est obligatoire pour une activite.");
            }
            if (rest.type() == null) {
                throw new BadRequestException("Le champ type est obligatoire pour une activite.");
            }
            if (rest.date() == null) {
                throw new BadRequestException("Le champ date est obligatoire pour une activite.");
            }
            String id = (rest.id() == null || rest.id().isBlank()) ? UUID.randomUUID().toString() : rest.id();
            Activity activity = activityRepository.findById(id).orElseGet(Activity::new);
            if (activity.getCollectivityId() != null && !activity.getCollectivityId().equals(collectivity.getId())) {
                throw new ConflictException("L'activite " + id + " appartient a la collectivite "
                        + activity.getCollectivityId() + " et ne peut pas etre deplacee.");
            }
            activity.setId(id);
            activity.setCollectivityId(collectivity.getId());
            activity.setLabel(rest.label());
            activity.setType(rest.type());
            activity.setDate(rest.date());
            activity.setAttendanceMandatory(rest.attendanceMandatory() == null || rest.attendanceMandatory());
            activity.setTargetPosition(rest.targetPosition());
            saved.add(mapper.toRest(activityRepository.save(activity)));
        }
        return saved;
    }

    @Transactional(readOnly = true)
    public List<ActivityRest> getActivities(String collectivityId) {
        findCollectivity(collectivityId);
        return activityRepository.findByCollectivityId(collectivityId).stream()
                .sorted(Comparator.comparing(Activity::getDate).thenComparing(Activity::getId))
                .map(mapper::toRest)
                .toList();
    }

    /**
     * Une fois qu'un membre est marque present ou absent, l'information est figee :
     * toute nouvelle tentative renvoie 409 Conflict.
     */
    @Transactional
    public List<AttendanceRest> recordAttendance(String collectivityId, String activityId,
                                                 List<CreateAttendanceRest> body) {
        findCollectivity(collectivityId);
        Activity activity = findActivity(collectivityId, activityId);
        if (body == null || body.isEmpty()) {
            throw new BadRequestException("Le corps de la requete doit contenir au moins une ligne de presence.");
        }
        List<AttendanceRest> saved = new ArrayList<>();
        for (CreateAttendanceRest rest : body) {
            if (rest.memberId() == null || rest.memberId().isBlank()) {
                throw new BadRequestException("Le champ memberId est obligatoire.");
            }
            if (rest.status() == null) {
                throw new BadRequestException("Le champ status est obligatoire (PRESENT, ABSENT ou EXCUSED).");
            }
            if (rest.status() == AttendanceStatus.EXCUSED && (rest.reason() == null || rest.reason().isBlank())) {
                throw new BadRequestException("Une absence excusee doit etre motivee (champ reason).");
            }
            if (attendanceRepository.existsByActivityIdAndMemberId(activityId, rest.memberId())) {
                throw new ConflictException("La presence du membre " + rest.memberId() + " a l'activite "
                        + activityId + " a deja ete enregistree et ne peut plus etre modifiee.");
            }
            Member member = memberRepository.findById(rest.memberId())
                    .orElseThrow(() -> new NotFoundException("Membre introuvable : " + rest.memberId()));

            boolean visitor = membershipRepository
                    .findByMemberIdAndCollectivityId(member.getId(), collectivityId)
                    .filter(m -> m.getStatus() == MembershipStatus.ACTIVE)
                    .isEmpty();

            Attendance attendance = new Attendance();
            attendance.setId(UUID.randomUUID().toString());
            attendance.setActivityId(activity.getId());
            attendance.setMemberId(member.getId());
            attendance.setStatus(rest.status());
            attendance.setReason(rest.reason());
            attendance.setVisitor(visitor);
            attendance.setRecordedAt(Instant.now());
            saved.add(mapper.toRest(attendanceRepository.save(attendance), member));
        }
        return saved;
    }

    @Transactional(readOnly = true)
    public List<AttendanceRest> getAttendance(String collectivityId, String activityId, AttendanceStatus status) {
        findCollectivity(collectivityId);
        findActivity(collectivityId, activityId);
        return attendanceRepository.findByActivityId(activityId).stream()
                .filter(a -> status == null || a.getStatus() == status)
                .sorted(Comparator.comparing(Attendance::getMemberId))
                .map(a -> mapper.toRest(a, findMember(a.getMemberId())))
                .toList();
    }

    private Member findMember(String memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new NotFoundException("Membre introuvable : " + memberId));
    }

    private Collectivity findCollectivity(String collectivityId) {
        return collectivityRepository.findById(collectivityId)
                .orElseThrow(() -> new NotFoundException("Collectivite introuvable : " + collectivityId));
    }

    private Activity findActivity(String collectivityId, String activityId) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new NotFoundException("Activite introuvable : " + activityId));
        if (!activity.getCollectivityId().equals(collectivityId)) {
            throw new NotFoundException("L'activite " + activityId
                    + " n'appartient pas a la collectivite " + collectivityId + ".");
        }
        return activity;
    }
}
