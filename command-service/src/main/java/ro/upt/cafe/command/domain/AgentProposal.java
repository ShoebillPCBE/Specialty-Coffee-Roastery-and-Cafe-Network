package ro.upt.cafe.command.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "agent_proposals")
public class AgentProposal {

    @Id
    private String proposalId;

    private String type;          // FLASH_PROMO or INTER_CAFE_TRANSFER
    private String status;        // PENDING, APPROVED, REJECTED
    private String cafeId;        // Target cafe (or source cafe for transfers)
    private String toCafeId;      // Only used for INTER_CAFE_TRANSFER
    private String targetIds;     // Comma-separated menuItemIds or batchId
    private Double numericValue;  // discountPct or quantityGrams
    private Integer durationHours;

    @Column(length = 1000)
    private String reason;
    private String proposedBy;
    private Instant createdAt;

    public AgentProposal() {}

    public static AgentProposal createPending(String type, String cafeId, String toCafeId,
                                              String targetIds, Double numericValue,
                                              Integer durationHours, String reason, String proposedBy) {
        AgentProposal p = new AgentProposal();
        p.proposalId = "PROP-" + UUID.randomUUID().toString().substring(0, 8);
        p.type = type;
        p.status = "PENDING";
        p.cafeId = cafeId;
        p.toCafeId = toCafeId;
        p.targetIds = targetIds;
        p.numericValue = numericValue;
        p.durationHours = durationHours;
        p.reason = reason;
        p.proposedBy = proposedBy;
        p.createdAt = Instant.now();
        return p;
    }

    // Getters and Setters
    public String getProposalId() { return proposalId; }
    public String getType() { return type; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCafeId() { return cafeId; }
    public String getToCafeId() { return toCafeId; }
    public String getTargetIds() { return targetIds; }
    public Double getNumericValue() { return numericValue; }
    public Integer getDurationHours() { return durationHours; }
    public String getReason() { return reason; }
    public String getProposedBy() { return proposedBy; }
    public Instant getCreatedAt() { return createdAt; }
}