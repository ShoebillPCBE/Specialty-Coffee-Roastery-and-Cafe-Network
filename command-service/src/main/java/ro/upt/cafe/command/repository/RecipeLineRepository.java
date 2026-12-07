package ro.upt.cafe.command.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.upt.cafe.command.domain.RecipeLine;
import java.util.List;

public interface RecipeLineRepository extends JpaRepository<RecipeLine, String> {
    List<RecipeLine> findByMenuItemId(String menuItemId);
}