package ro.upt.cafe.command.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.upt.cafe.command.domain.IngredientBatch;
import ro.upt.cafe.command.domain.MenuItem;
import ro.upt.cafe.command.repository.BatchRepository;
import ro.upt.cafe.command.repository.MenuItemRepository;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/ai")
@CrossOrigin(origins = "*")
public class SommelierController {

    private final ChatClient chatClient;
    private final MenuItemRepository menuRepo;
    private final BatchRepository batchRepo;

    public SommelierController(ChatClient.Builder chatClientBuilder,
                               MenuItemRepository menuRepo,
                               BatchRepository batchRepo) {
        this.chatClient = chatClientBuilder.build();
        this.menuRepo = menuRepo;
        this.batchRepo = batchRepo;
    }

    public record SommelierRequest(String cafeId, String customerPreferences) {}

    public record SommelierResponse(String cafeId, String recommendation, String mode) {}

    @PostMapping("/sommelier")
    public ResponseEntity<SommelierResponse> recommendDrink(@RequestBody SommelierRequest req) {
        String cafeId = (req.cafeId() == null || req.cafeId().isBlank()) ? "CAFE-UNIRII" : req.cafeId();
        String prefs = (req.customerPreferences() == null || req.customerPreferences().isBlank())
                ? "something balanced and fresh"
                : req.customerPreferences();

        List<MenuItem> menu = menuRepo.findAll();
        List<IngredientBatch> cafeBatches = batchRepo.findAll().stream()
                .filter(b -> b.getCafeId().equalsIgnoreCase(cafeId))
                .toList();

        String menuContext = menu.stream()
                .map(m -> String.format("- %s (%s, %s RON, %d%% off)",
                        m.getName(), m.getBeverageGroup(), m.getBasePriceRon(), m.getActiveDiscountPct()))
                .collect(Collectors.joining("\n"));

        String stockContext = cafeBatches.stream()
                .map(b -> String.format("- %s [%s]: %.0f remaining (roast/open: %s, exp: %s)",
                        b.getName(), b.getCategory(), b.getRemainingQuantity(),
                        b.getRoastOrOpenDate(), b.getExpiryDate()))
                .collect(Collectors.joining("\n"));

        String prompt = """
                You are a specialty coffee sommelier at %s.
                Recommend 1-2 drinks strictly from the menu below based on the customer's preferences and the cafe's current stock.
                Keep your answer concise (2-3 sentences), mention the specific bean/ingredient origin if available, and highlight any discounted items.

                Menu:
                %s

                Current Stock at %s:
                %s

                Customer preferences: %s
                """.formatted(cafeId, menuContext, cafeId, stockContext, prefs);

        try {
            String reply = chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();
            return ResponseEntity.ok(new SommelierResponse(cafeId, reply, "AI_LLM"));
        } catch (Exception ex) {
            String fallback = buildFallbackRecommendation(menu, prefs);
            return ResponseEntity.ok(new SommelierResponse(cafeId, fallback, "FALLBACK_NO_API_KEY"));
        }
    }

    private String buildFallbackRecommendation(List<MenuItem> menu, String prefs) {
        String lower = prefs.toLowerCase();
        MenuItem pick = menu.stream()
                .filter(m -> (lower.contains("oat") && m.getName().toLowerCase().contains("oat"))
                        || (lower.contains("matcha") && m.getBeverageGroup().equalsIgnoreCase("MATCHA"))
                        || (lower.contains("decaf") && m.getBeverageGroup().equalsIgnoreCase("DECAF"))
                        || (lower.contains("filter") && m.getBeverageGroup().equalsIgnoreCase("FILTER")))
                .findFirst()
                .orElse(menu.isEmpty() ? null : menu.get(0));

        if (pick == null) {
            return "No menu items available right now.";
        }
        return "Try our " + pick.getName() + " (" + pick.getBasePriceRon() + " RON) — matched to your preferences while LLM mode is offline.";
    }
}