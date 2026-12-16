package ro.upt.cafe.agent.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ro.upt.cafe.agent.model.AgentRun;
import ro.upt.cafe.agent.service.AgentRunService;
import ro.upt.cafe.agent.service.McpToolGateway;

@Tag(
        name = "Autonomous Agent",
        description = "Trigger and inspect waste-reduction agent cycles powered by remote MCP tools"
)
@RestController
@RequestMapping("/api/v1/agent")
@CrossOrigin
public class AgentController {

    private final AgentRunService agent;
    private final McpToolGateway gateway;

    public AgentController(AgentRunService agent, McpToolGateway gateway) {
        this.agent = agent;
        this.gateway = gateway;
    }

    @Operation(
            summary = "Trigger an on-demand agent cycle",
            description = "Executes the waste-reduction agent immediately, querying remote MCP tools and submitting pending proposals."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Agent cycle completed and recorded",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = AgentRun.class))
            ),
            @ApiResponse(responseCode = "409", description = "Another agent run is already in progress")
    })
    @PostMapping("/trigger-now")
    public ResponseEntity<Object> triggerNow() {
        return agent.runCycle(AgentRun.Trigger.MANUAL)
                .<ResponseEntity<Object>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("message", "An agent run is already in progress, try again in a moment")));
    }

    @Operation(
            summary = "List agent run history",
            description = "Returns recorded scheduled and manual agent cycles, including planner mode and MCP tool invocations."
    )
    @ApiResponse(responseCode = "200", description = "Agent run history retrieved")
    @GetMapping("/runs")
    public List<AgentRun> runs() {
        return agent.history();
    }

    @Operation(
            summary = "Get latest agent run",
            description = "Returns the most recent agent run record, or 204 if no runs have executed yet."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Latest agent run returned"),
            @ApiResponse(responseCode = "204", description = "No agent runs recorded yet", content = @Content)
    })
    @GetMapping("/runs/latest")
    public ResponseEntity<AgentRun> latest() {
        List<AgentRun> runs = agent.history();
        return runs.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(runs.get(0));
    }

    @Operation(
            summary = "Get agent and MCP status",
            description = "Reports whether an LLM API key is configured, the cron schedule, and the tools discovered on the remote MCP server."
    )
    @ApiResponse(responseCode = "200", description = "Agent status retrieved")
    @GetMapping("/status")
    public Map<String, Object> status() {
        Object tools;
        try {
            tools = gateway.listTools().stream().map(McpToolGateway.RemoteTool::name).toList();
        } catch (RuntimeException e) {
            tools = "MCP server unreachable: " + e.getMessage();
        }
        return Map.of("llmConfigured", agent.llmConfigured(), "mcpTools", tools,
                "schedule", "0 0 7 * * * (Europe/Bucharest)");
    }
}