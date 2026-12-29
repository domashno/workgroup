package se.lexicon.e_commerce_platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.lexicon.e_commerce_platform.entity.Product;

import java.math.BigDecimal;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

	// Required queries
	List<Product> findByCategory_NameIgnoreCase(String categoryName);

	List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);

	// Optional / Advanced queries
	List<Product> findByNameContainingIgnoreCase(String keyword);

	List<Product> findByPriceLessThan(BigDecimal price);

	List<Product> findAllByOrderByPriceAsc();

	List<Product> findAllByOrderByPriceDesc();

	long countByCategory_Id(Long categoryId);

	List<Product> findByCategory_Id(Long categoryId);
}