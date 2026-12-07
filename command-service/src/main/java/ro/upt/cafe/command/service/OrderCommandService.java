package ro.upt.cafe.command.service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.upt.cafe.command.domain.IngredientBatch;
import ro.upt.cafe.command.domain.MenuItem;
import ro.upt.cafe.command.domain.RecipeLine;
import ro.upt.cafe.command.events.BatchStockUpdatedEvent;
import ro.upt.cafe.command.events.OrderPlacedEvent;
import ro.upt.cafe.command.repository.BatchRepository;
import ro.upt.cafe.command.repository.MenuItemRepository;
import ro.upt.cafe.command.repository.RecipeLineRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class OrderCommandService {

    private final MenuItemRepository menuRepository;
    private final BatchRepository batchRepository;
    private final RecipeLineRepository recipeLineRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public OrderCommandService(MenuItemRepository menuRepository,
                               BatchRepository batchRepository,
                               RecipeLineRepository recipeLineRepository,
                               KafkaTemplate<String, Object> kafkaTemplate) {
        this.menuRepository = menuRepository;
        this.batchRepository = batchRepository;
        this.recipeLineRepository = recipeLineRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public String placeOrder(String cafeId, String menuItemId, int quantityCups) {
        // 1. Validate the menu item exists
        MenuItem item = menuRepository.findById(menuItemId)
                .orElseThrow(() -> new IllegalArgumentException("Menu item not found: " + menuItemId));

        // 2. Deduct required ingredients (FEFO: soonest expiry first) and emit stock events
        List<RecipeLine> recipeLines = recipeLineRepository.findByMenuItemId(menuItemId);

        for (RecipeLine line : recipeLines) {
            double needed = line.getQuantityPerCup() * quantityCups;
            List<IngredientBatch> batches = batchRepository
                    .findByCafeIdAndCategoryOrderByExpiryDateAsc(cafeId, line.getCategory());

            IngredientBatch target = batches.stream()
                    .filter(b -> b.getRemainingQuantity() >= needed)
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException(
                            "Insufficient " + line.getCategory() + " stock at " + cafeId));

            target.setRemainingQuantity(target.getRemainingQuantity() - needed);
            IngredientBatch saved = batchRepository.save(target);

            kafkaTemplate.send("cafe.stock.events", cafeId, new BatchStockUpdatedEvent(
                    saved.getBatchId(),
                    saved.getCafeId(),
                    saved.getCategory().name(),
                    saved.getRemainingQuantity(),
                    saved.getRoastOrOpenDate(),
                    saved.getExpiryDate(),
                    Instant.now()
            ));
        }

        // 3. Publish order event to Kafka
        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8);
        OrderPlacedEvent event = new OrderPlacedEvent(
                orderId,
                cafeId,
                item.getItemId(),
                item.getName(),
                item.getBeverageGroup(),
                quantityCups,
                Instant.now()
        );

        kafkaTemplate.send("cafe.order.events", cafeId, event);

        return orderId;
    }
}