package mg.hei.prog3.agrifed.controller;

import mg.hei.prog3.agrifed.dto.ActivityRest;
import mg.hei.prog3.agrifed.dto.AttendanceRest;
import mg.hei.prog3.agrifed.dto.CollectivityInformationRest;
import mg.hei.prog3.agrifed.dto.CollectivityRest;
import mg.hei.prog3.agrifed.dto.CollectivityStatisticsRest;
import mg.hei.prog3.agrifed.dto.CreateActivityRest;
import mg.hei.prog3.agrifed.dto.CreateAttendanceRest;
import mg.hei.prog3.agrifed.dto.CreateCollectivityRest;
import mg.hei.prog3.agrifed.dto.FederationStatisticsRest;
import mg.hei.prog3.agrifed.dto.FinancialAccountRest;
import mg.hei.prog3.agrifed.dto.MembershipFeeRest;
import mg.hei.prog3.agrifed.dto.TransactionRest;
import mg.hei.prog3.agrifed.model.AttendanceStatus;
import mg.hei.prog3.agrifed.service.ActivityService;
import mg.hei.prog3.agrifed.service.CollectivityService;
import mg.hei.prog3.agrifed.service.StatisticsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/collectivities")
public class CollectivityController {

    private final CollectivityService collectivityService;
    private final StatisticsService statisticsService;
    private final ActivityService activityService;

    public CollectivityController(CollectivityService collectivityService,
                                  StatisticsService statisticsService,
                                  ActivityService activityService) {
        this.collectivityService = collectivityService;
        this.statisticsService = statisticsService;
        this.activityService = activityService;
    }

    /* A - Ouverture d'une nouvelle collectivite */
    @PostMapping
    public ResponseEntity<List<CollectivityRest>> create(@RequestBody List<CreateCollectivityRest> body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(collectivityService.create(body));
    }

    @GetMapping
    public List<CollectivityRest> getAll() {
        return collectivityService.getAll();
    }

    /* H - Statistiques de la federation (declare avant /{id} par lisibilite) */
    @GetMapping("/statistics")
    public List<FederationStatisticsRest> federationStatistics(
            @RequestParam(name = "from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(name = "to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return statisticsService.federationStatistics(from, to);
    }

    @GetMapping("/{id}")
    public CollectivityRest getById(@PathVariable("id") String id) {
        return collectivityService.getById(id);
    }

    /* J - Attribution d'un numero et d'un nom uniques */
    @PutMapping("/{id}/informations")
    public CollectivityRest assignInformations(@PathVariable("id") String id,
                                               @RequestBody CollectivityInformationRest body) {
        return collectivityService.assignInformations(id, body);
    }

    /* C - Cotisations */
    @PostMapping("/{id}/membershipFees")
    public ResponseEntity<List<MembershipFeeRest>> saveFees(@PathVariable("id") String id,
                                                            @RequestBody List<MembershipFeeRest> body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(collectivityService.saveFees(id, body));
    }

    @GetMapping("/{id}/membershipFees")
    public List<MembershipFeeRest> getFees(@PathVariable("id") String id) {
        return collectivityService.getFees(id);
    }

    /* D - Tresorerie */
    @GetMapping("/{id}/financialAccounts")
    public List<FinancialAccountRest> getAccounts(
            @PathVariable("id") String id,
            @RequestParam(name = "at", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate at) {
        return collectivityService.getAccounts(id, at);
    }

    @GetMapping("/{id}/transactions")
    public List<TransactionRest> getTransactions(
            @PathVariable("id") String id,
            @RequestParam(name = "from", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(name = "to", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return collectivityService.getTransactions(id, from, to);
    }

    /* G - Statistiques d'une collectivite */
    @GetMapping("/{id}/statistics")
    public CollectivityStatisticsRest collectivityStatistics(
            @PathVariable("id") String id,
            @RequestParam(name = "from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(name = "to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return statisticsService.collectivityStatistics(id, from, to);
    }

    /* E et F - Activites et assiduite (bonus 1) */
    @PostMapping("/{id}/activities")
    public ResponseEntity<List<ActivityRest>> createActivities(@PathVariable("id") String id,
                                                               @RequestBody List<CreateActivityRest> body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(activityService.createActivities(id, body));
    }

    @GetMapping("/{id}/activities")
    public List<ActivityRest> getActivities(@PathVariable("id") String id) {
        return activityService.getActivities(id);
    }

    @PostMapping("/{id}/activities/{activityId}/attendance")
    public ResponseEntity<List<AttendanceRest>> recordAttendance(@PathVariable("id") String id,
                                                                 @PathVariable("activityId") String activityId,
                                                                 @RequestBody List<CreateAttendanceRest> body) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(activityService.recordAttendance(id, activityId, body));
    }

    @GetMapping("/{id}/activities/{activityId}/attendance")
    public List<AttendanceRest> getAttendance(@PathVariable("id") String id,
                                              @PathVariable("activityId") String activityId,
                                              @RequestParam(name = "status", required = false)
                                              AttendanceStatus status) {
        return activityService.getAttendance(id, activityId, status);
    }
}
