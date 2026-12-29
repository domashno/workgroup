package se.lexicon.e_commerce_platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import se.lexicon.e_commerce_platform.entity.Promotion;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PromotionRepository   extends JpaRepository<Promotion, Long> {

    // Required Query

    // Find promotions active on a given date
    @Query("SELECT p FROM Promotion p " +
            "WHERE p.startDate <= :date " +
            "AND (p.endDate >= :date OR p.endDate IS NULL)")
    List<Promotion> findActiveOnDate(@Param("date") LocalDate date);


    // Optional / Advanced Queries

    // Find promotion by its unique code
    Optional<Promotion> findByCode(String code);

    // Find promotions starting after a given date
    List<Promotion> findByStartDateAfter(LocalDate date);

    // Find promotions ending before a given date
    List<Promotion> findByEndDateBefore(LocalDate date);

    // Find promotions that have no end date
    List<Promotion> findByEndDateIsNull();

    // Find promotions active today
    default List<Promotion> findActiveToday() {
        return findActiveOnDate(LocalDate.now());
    }
}
