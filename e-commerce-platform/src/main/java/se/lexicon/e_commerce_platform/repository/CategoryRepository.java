package se.lexicon.e_commerce_platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.lexicon.e_commerce_platform.entity.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

	// Required queries
	Optional<Category> findByNameIgnoreCase(String name);

	boolean existsByName(String name);

	// Optional / Advanced queries
	List<Category> findByNameContainingIgnoreCase(String keyword);

	long count();
}