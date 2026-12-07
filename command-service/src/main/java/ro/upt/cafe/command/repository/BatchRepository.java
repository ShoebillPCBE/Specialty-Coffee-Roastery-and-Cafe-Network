package ro.upt.cafe.command.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.upt.cafe.command.domain.IngredientBatch;
import ro.upt.cafe.command.domain.IngredientCategory;
import java.util.List;

public interface BatchRepository extends JpaRepository<IngredientBatch, String> {
    List<IngredientBatch> findByCafeIdAndCategoryOrderByExpiryDateAsc(
            String cafeId, IngredientCategory category);
}