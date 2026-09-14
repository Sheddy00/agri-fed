package mg.hei.prog3.agrifed.controller;

import mg.hei.prog3.agrifed.dto.CreateMemberRest;
import mg.hei.prog3.agrifed.dto.CreatePaymentRest;
import mg.hei.prog3.agrifed.dto.MemberRest;
import mg.hei.prog3.agrifed.dto.PaymentRest;
import mg.hei.prog3.agrifed.service.MemberService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    /* B-2 - Admission d'un nouveau membre */
    @PostMapping
    public ResponseEntity<List<MemberRest>> admit(@RequestBody List<CreateMemberRest> body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(memberService.admit(body));
    }

    /* C - Enregistrement des paiements d'un membre */
    @PostMapping("/{id}/payments")
    public ResponseEntity<List<PaymentRest>> registerPayments(@PathVariable("id") String id,
                                                              @RequestBody List<CreatePaymentRest> body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(memberService.registerPayments(id, body));
    }

    @GetMapping("/{id}/payments")
    public List<PaymentRest> getPayments(@PathVariable("id") String id) {
        return memberService.getPayments(id);
    }
}
