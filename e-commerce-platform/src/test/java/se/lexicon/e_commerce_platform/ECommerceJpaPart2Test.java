package se.lexicon.e_commerce_platform;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.InvalidDataAccessApiUsageException;

import se.lexicon.e_commerce_platform.entity.Address;
import se.lexicon.e_commerce_platform.entity.Category;
import se.lexicon.e_commerce_platform.entity.Customer;
import se.lexicon.e_commerce_platform.entity.Order;
import se.lexicon.e_commerce_platform.entity.OrderItem;
import se.lexicon.e_commerce_platform.entity.OrderStatus;
import se.lexicon.e_commerce_platform.entity.Product;
import se.lexicon.e_commerce_platform.entity.Promotion;
import se.lexicon.e_commerce_platform.repository.CategoryRepository;
import se.lexicon.e_commerce_platform.repository.CustomerRepository;
import se.lexicon.e_commerce_platform.repository.OrderItemRepository;
import se.lexicon.e_commerce_platform.repository.OrderRepository;
import se.lexicon.e_commerce_platform.repository.ProductRepository;
import se.lexicon.e_commerce_platform.repository.PromotionRepository;

@DataJpaTest
class ECommerceJpaPart2Test {

	@Autowired
	private TestEntityManager entityManager;

	@Autowired
	private CategoryRepository categoryRepository;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private PromotionRepository promotionRepository;

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private OrderItemRepository orderItemRepository;

	@Test
	void shouldPersistCatalogAndRunCategoryProductAndPromotionQueries() {
		Category electronics = categoryRepository.save(
				Category.builder().name("Electronics").build());

		Promotion winterSale = promotionRepository.save(
				Promotion.builder()
						.code("WINTER2026")
						.startDate(LocalDate.now().minusDays(2))
						.endDate(LocalDate.now().plusDays(10))
						.build());

		Promotion expiredSale = promotionRepository.save(
				Promotion.builder()
						.code("SUMMER2026")
						.startDate(LocalDate.now().minusDays(60))
						.endDate(LocalDate.now().minusDays(30))
						.build());

		Product keyboard = Product.builder()
				.name("Mechanical Keyboard")
				.price(new BigDecimal("1299.00"))
				.category(electronics)
				.imageUrls(List.of("https://example.com/kb.jpg"))
				.build();
		keyboard.addPromotion(winterSale);
		keyboard.addPromotion(expiredSale);

		Product mouse = Product.builder()
				.name("Wireless Mouse")
				.price(new BigDecimal("599.00"))
				.category(electronics)
				.build();

		productRepository.saveAndFlush(keyboard);
		productRepository.saveAndFlush(mouse);
		entityManager.clear();

		assertThat(categoryRepository.findByNameIgnoreCase("electronics")).isPresent();
		assertThat(categoryRepository.existsByName("Electronics")).isTrue();

		assertThat(productRepository.findByCategory_NameIgnoreCase("electronics")).hasSize(2);
		assertThat(productRepository.findByPriceBetween(
				new BigDecimal("500.00"), new BigDecimal("1000.00"))).hasSize(1);

		List<Promotion> active = promotionRepository.findActiveOnDate(LocalDate.now());
		assertThat(active).extracting(Promotion::getCode).containsExactly("WINTER2026");
	}

	@Test
	void shouldSaveOrderWithItemsLoadViaEntityGraphAndEnforceNonEmptyItems() {
		Address address = Address.builder()
				.street("Storgatan 10")
				.city("Alvesta")
				.postalCode("34230")
				.build();

		Customer customer = customerRepository.save(
				Customer.builder()
						.firstName("Alex")
						.lastName("Lindqvist")
						.email("order_test@example.com")
						.address(address)
						.build());

		Category books = categoryRepository.save(
				Category.builder().name("Books").build());

		Product book = productRepository.save(
				Product.builder()
						.name("Effective Java")
						.price(new BigDecimal("549.00"))
						.category(books)
						.build());

		// Business rule: empty order must fail before saving
		Order emptyOrder = Order.builder()
				.status(OrderStatus.CREATED)
				.customer(customer)
				.build();
		assertThatThrownBy(() -> orderRepository.saveAndFlush(emptyOrder))
				.isInstanceOf(InvalidDataAccessApiUsageException.class)
				.hasCauseInstanceOf(IllegalStateException.class);

		// Valid order with item
		Order order = Order.builder()
				.status(OrderStatus.PAID)
				.customer(customer)
				.build();

		OrderItem item = OrderItem.builder()
				.quantity(2)
				.priceAtPurchase(book.getPrice())
				.product(book)
				.build();
		order.addItem(item);

		Order saved = orderRepository.saveAndFlush(order);
		Long orderId = saved.getId();
		entityManager.clear();

		// Fetch via @EntityGraph to avoid N+1 on items
		List<Order> paidOrders = orderRepository.findByStatus(OrderStatus.PAID);
		assertThat(paidOrders).hasSize(1);
		assertThat(paidOrders.get(0).getItems()).hasSize(1);
		assertThat(paidOrders.get(0).getItems().get(0).getPriceAtPurchase())
				.isEqualByComparingTo("549.00");

		assertThat(orderRepository.findByCustomer_Id(customer.getId())).hasSize(1);
		assertThat(orderRepository.findOrdersContainingProduct(book.getId())).hasSize(1);
		assertThat(orderItemRepository.findByOrder_Id(orderId)).hasSize(1);

		// Cascade delete removes items
		orderRepository.deleteById(orderId);
		orderRepository.flush();
		entityManager.clear();
		assertThat(orderItemRepository.findByOrder_Id(orderId)).isEmpty();
	}
}