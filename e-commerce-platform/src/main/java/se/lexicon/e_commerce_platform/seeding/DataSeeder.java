package se.lexicon.e_commerce_platform.seeding;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import se.lexicon.e_commerce_platform.entity.Category;
import se.lexicon.e_commerce_platform.entity.Product;
import se.lexicon.e_commerce_platform.repository.CategoryRepository;
import se.lexicon.e_commerce_platform.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

	private final CategoryRepository categoryRepository;
	private final ProductRepository productRepository;

	@Override
	@Transactional
	public void run(String... args) {
		Category electronics = getOrCreateCategory("Electronics");
		Category books = getOrCreateCategory("Books");
		Category home = getOrCreateCategory("Home & Kitchen");

		createProductIfMissing(
				"Wireless Mechanical Keyboard",
				new BigDecimal("1299.00"),
				electronics,
				List.of("https://example.com/images/keyboard-1.jpg")
		);
		createProductIfMissing(
				"USB-C Hub 7-in-1",
				new BigDecimal("499.00"),
				electronics,
				List.of("https://example.com/images/hub-1.jpg")
		);
		createProductIfMissing(
				"Effective Java",
				new BigDecimal("549.00"),
				books,
				List.of("https://example.com/images/effective-java.jpg")
		);
		createProductIfMissing(
				"Pour-Over Coffee Kettle",
				new BigDecimal("799.00"),
				home,
				List.of("https://example.com/images/kettle-1.jpg")
		);

		log.info("Idempotent catalog seeding completed. Categories: {}, Products: {}",
				categoryRepository.count(), productRepository.count());
	}

	private Category getOrCreateCategory(String name) {
		return categoryRepository.findByNameIgnoreCase(name)
				.orElseGet(() -> categoryRepository.save(
						Category.builder().name(name).build()
				));
	}

	private void createProductIfMissing(
			String name,
			BigDecimal price,
			Category category,
			List<String> imageUrls
	) {
		boolean alreadyExists = productRepository.findByNameContainingIgnoreCase(name).stream()
				.anyMatch(p -> p.getName().equalsIgnoreCase(name));

		if (!alreadyExists) {
			Product product = Product.builder()
					.name(name)
					.price(price)
					.category(category)
					.imageUrls(imageUrls)
					.build();
			productRepository.save(product);
		}
	}
}