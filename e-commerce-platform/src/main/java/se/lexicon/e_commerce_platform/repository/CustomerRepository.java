package se.lexicon.e_commerce_platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.lexicon.e_commerce_platform.entity.Customer;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Required queries

    // Find a customer by unique email
    Optional<Customer> findByEmail(String email);

    // Find customers by last name, ignoring case
    List<Customer> findByLastNameIgnoreCase(String lastName);

    // Find customers living in a specific city
    List<Customer> findByAddress_City(String city);

    // Optional / Advanced queries

    // Find customers whose email contains a given keyword
    List<Customer> findByEmailContaining(String keyword);

    // Find customers created after a specific date and time
    List<Customer> findByCreatedAtAfter(Instant date);

    // Find customers created between two dates and times
    List<Customer> findByCreatedAtBetween(Instant start, Instant end);

    // Count how many customers live in a specific city
    long countByAddress_City(String city);

    // Check whether a customer exists by email
    boolean existsByEmail(String email);

}
