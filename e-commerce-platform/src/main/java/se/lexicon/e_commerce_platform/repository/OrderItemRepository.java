package se.lexicon.e_commerce_platform.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import se.lexicon.e_commerce_platform.entity.OrderItem;
import java.util.List;

public interface OrderItemRepository  extends JpaRepository<OrderItem, Long> {

    // Find all order items belonging to a specific order
    List<OrderItem> findByOrder_Id(Long orderId);

    // Find all order items for a specific product
    List<OrderItem> findByProduct_Id(Long productId);

    // Find order items with quantity greater than a given value
    List<OrderItem> findByQuantityGreaterThan(Integer quantity);
}
