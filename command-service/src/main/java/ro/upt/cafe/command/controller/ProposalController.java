package ro.upt.cafe.command.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.upt.cafe.command.domain.AgentProposal;
import ro.upt.cafe.command.repository.ProposalRepository;

import java.util.List;

@RestController
@RequestMapping("/api/v1/proposals")
@CrossOrigin(origins = "*")
public class ProposalController {

    private final ProposalRepository proposalRepo;

    public ProposalController(ProposalRepository proposalRepo) {
        this.proposalRepo = proposalRepo;
    }

    public record FlashPromoRequest(
            String cafeId,
            List<String> menuItemIds,
            int discountPct,
            int durationHours,
            String reason,
            String proposedBy) {}

    public record TransferRequest(
            String fromCafeId,
            String toCafeId,
            String batchId,
            double quantityGrams,
            String reason,
            String proposedBy) {}

    public record ProposalResponse(String proposalId, String status, String type) {}

    @PostMapping("/flash-promo")
    public ResponseEntity<ProposalResponse> proposeFlashPromo(@RequestBody FlashPromoRequest req) {
        String items = req.menuItemIds() == null ? "" : String.join(",", req.menuItemIds());
        AgentProposal saved = proposalRepo.save(AgentProposal.createPending(
                "FLASH_PROMO", req.cafeId(), null, items,
                (double) req.discountPct(), req.durationHours(), req.reason(), req.proposedBy()
        ));
        return ResponseEntity.ok(new ProposalResponse(
                saved.getProposalId(), saved.getStatus(), saved.getType()
        ));
    }

    @PostMapping("/inter-cafe-transfer")
    public ResponseEntity<ProposalResponse> proposeTransfer(@RequestBody TransferRequest req) {
        AgentProposal saved = proposalRepo.save(AgentProposal.createPending(
                "INTER_CAFE_TRANSFER", req.fromCafeId(), req.toCafeId(), req.batchId(),
                req.quantityGrams(), null, req.reason(), req.proposedBy()
        ));
        return ResponseEntity.ok(new ProposalResponse(
                saved.getProposalId(), saved.getStatus(), saved.getType()
        ));
    }

    @GetMapping
    public List<AgentProposal> listProposals(@RequestParam(required = false) String status) {
        if (status != null && !status.isBlank()) {
            return proposalRepo.findByStatusOrderByCreatedAtDesc(status.toUpperCase());
        }
        return proposalRepo.findAll();
    }

    @PatchMapping("/{id}/approve")
    public ResponseEntity<AgentProposal> approveProposal(@PathVariable String id) {
        AgentProposal proposal = proposalRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found: " + id));
        proposal.setStatus("APPROVED");
        return ResponseEntity.ok(proposalRepo.save(proposal));
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<AgentProposal> rejectProposal(@PathVariable String id) {
        AgentProposal proposal = proposalRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found: " + id));
        proposal.setStatus("REJECTED");
        return ResponseEntity.ok(proposalRepo.save(proposal));
    }
}