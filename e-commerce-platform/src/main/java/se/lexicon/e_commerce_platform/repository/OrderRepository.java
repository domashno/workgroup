package se.lexicon.e_commerce_platform.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import se.lexicon.e_commerce_platform.entity.Order;
import se.lexicon.e_commerce_platform.entity.OrderStatus;

import java.time.Instant;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

	// Required queries
	List<Order> findByCustomer_Id(Long customerId);

	@EntityGraph(attributePaths = "items")
	List<Order> findByStatus(OrderStatus status);

	// Optional / Advanced queries
	List<Order> findByOrderDateAfter(Instant date);

	List<Order> findByOrderDateBetween(Instant start, Instant end);

	@Query("SELECT DISTINCT o FROM Order o JOIN o.items i WHERE i.product.id = :productId")
	List<Order> findOrdersContainingProduct(@Param("productId") Long productId);

	long countByStatus(OrderStatus status);

	List<Order> findByCustomer_IdAndStatus(Long customerId, OrderStatus status);
}