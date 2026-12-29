package se.lexicon.e_commerce_platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.lexicon.e_commerce_platform.entity.Category;

import java.util.Optional;
import java.util.List;

public interface CategoryRepository   extends JpaRepository<Category, Long> {

    // Required Queries

    // Find a category by name (case-insensitive)
    Optional<Category> findByNameIgnoreCase(String name);

    // Check whether a category exists by name
    boolean existsByName(String name);


    // Optional / Advanced Queries

    // Find categories whose names contain a given keyword
    List<Category> findByNameContainingIgnoreCase(String keyword);

    // Count all categories
    // count() is already inherited from JpaRepository
}
