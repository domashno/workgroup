package se.lexicon.e_commerce_platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.lexicon.e_commerce_platform.entity.Product;
import java.math.BigDecimal;
import java.util.List;

public interface ProductRepository  extends JpaRepository<Product, Long> {
    // Required Queries

    // Find products by category name
    List<Product> findByCategory_Name(String name);

    // Find products within a specific price range
    List<Product> findByPriceBetween(
            BigDecimal minPrice, BigDecimal maxPrice);


    // Optional / Advanced Queries

    // Find products whose names contain a keyword
    List<Product> findByNameContainingIgnoreCase(String keyword);

    // Find products cheaper than a given price
    List<Product> findByPriceLessThan(BigDecimal price);

    // Find products ordered by price (ascending)
    List<Product> findAllByOrderByPriceAsc();

    // Find products ordered by price (descending)
    List<Product> findAllByOrderByPriceDesc();

    // Count products in a specific category
    long countByCategory_Name(String name);

    // Find products by category ID
    List<Product> findByCategory_Id(Long id);

    //Check whether a product already exists in a category
    boolean existsByNameIgnoreCaseAndCategory_Id(
            String name, Long categoryId);
}
