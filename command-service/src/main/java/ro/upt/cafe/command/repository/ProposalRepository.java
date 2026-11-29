package ro.upt.cafe.command.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.upt.cafe.command.domain.AgentProposal;
import java.util.List;

public interface ProposalRepository extends JpaRepository<AgentProposal, String> {
    List<AgentProposal> findByStatusOrderByCreatedAtDesc(String status);
}