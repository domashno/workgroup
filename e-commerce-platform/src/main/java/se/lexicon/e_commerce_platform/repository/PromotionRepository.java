package se.lexicon.e_commerce_platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import se.lexicon.e_commerce_platform.entity.Promotion;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PromotionRepository extends JpaRepository<Promotion, Long> {

	// Required query: active on a given date (inclusive range, or open-ended if endDate is null)
	@Query("""
            SELECT p FROM Promotion p
            WHERE p.startDate <= :date
              AND (p.endDate IS NULL OR p.endDate >= :date)
            """)
	List<Promotion> findActiveOnDate(@Param("date") LocalDate date);

	// Optional / Advanced queries
	Optional<Promotion> findByCodeIgnoreCase(String code);

	List<Promotion> findByStartDateAfter(LocalDate date);

	List<Promotion> findByEndDateBefore(LocalDate date);

	List<Promotion> findByEndDateIsNull();

	@Query("""
            SELECT p FROM Promotion p
            WHERE p.startDate <= CURRENT_DATE
              AND (p.endDate IS NULL OR p.endDate >= CURRENT_DATE)
            """)
	List<Promotion> findActiveToday();
}