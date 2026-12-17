

package se.lexicon.e_commerce_platform.repository;

import java.util.List;

import se.lexicon.e_commerce_platform.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AddressRepository extends JpaRepository<Address, Long> {
	// Required queries
	List<Address> findByPostalCode(String postalCode);

	// Optional / Advanced queries
	List<Address> findByCity(String city);

	List<Address> findByStreetContainingIgnoreCase(String street);

	@Query("SELECT COUNT(c) FROM Customer c JOIN c.address a WHERE a.postalCode = :postalCode")
	long countCustomersByPostalCode(@Param("postalCode") String postalCode);

	List<Address> findByPostalCodeStartingWith(String prefix);

}
