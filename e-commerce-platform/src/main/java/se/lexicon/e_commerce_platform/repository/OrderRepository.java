package se.lexicon.e_commerce_platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import se.lexicon.e_commerce_platform.entity.Order;
import se.lexicon.e_commerce_platform.entity.OrderStatus;
import java.time.Instant;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    // Required Queries

    // Find all orders belonging to a specific customer
    List<Order> findByCustomer_Id(Long customerId);

    // Find orders by status and load their items
    // EntityGraph helps avoid the N+1 problem
    @EntityGraph(attributePaths = "items")
    List<Order> findByStatus(OrderStatus status);


    // Optional / Advanced Queries

    // Find orders created after a specific date
    List<Order> findByOrderDateAfter(Instant date);

    // Find orders created between two dates
    List<Order> findByOrderDateBetween(
            Instant startDate, Instant endDate);

    // Find orders containing a specific product
    List<Order> findDistinctByItems_Product_Id(Long productId);

    // Count orders by status
    long countByStatus(OrderStatus status);

    // Find orders by customer ID and status
    List<Order> findByCustomer_IdAndStatus(
            Long customerId, OrderStatus status);
}
