package se.lexicon.e_commerce_platform;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import se.lexicon.e_commerce_platform.entity.Address;
import se.lexicon.e_commerce_platform.entity.Customer;
import se.lexicon.e_commerce_platform.entity.UserProfile;
import se.lexicon.e_commerce_platform.repository.AddressRepository;
import se.lexicon.e_commerce_platform.repository.CustomerRepository;
import se.lexicon.e_commerce_platform.repository.UserProfileRepository;

@DataJpaTest
class ECommerceJpaPart1Test {

	@Autowired
	private TestEntityManager entityManager;

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private UserProfileRepository userProfileRepository;

	@Autowired
	private AddressRepository addressRepository;

	@Test
	void shouldSaveCustomerWithAddressAndProfileAndRunQueries() {
		Address address = Address.builder()
				.street("Storgatan 10")
				.city("Alvesta")
				.postalCode("34230")
				.build();

		UserProfile profile = UserProfile.builder()
				.nickname("alex_dev")
				.phoneNumber("+46701234567")
				.bio("Java & Spring learner")
				.build();

		Customer customer = Customer.builder()
				.firstName("Alex")
				.lastName("Lindqvist")
				.email("alex@example.com")
				.address(address)
				.profile(profile)
				.build();

		Customer saved = customerRepository.saveAndFlush(customer);
		entityManager.clear();

		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getCreatedAt()).isNotNull();

		Optional<Customer> byEmail = customerRepository.findByEmail("alex@example.com");
		assertThat(byEmail).isPresent();
		assertThat(byEmail.get().getAddress().getCity()).isEqualTo("Alvesta");

		List<Customer> inCity = customerRepository.findByAddress_City("Alvesta");
		assertThat(inCity).hasSize(1);

		assertThat(userProfileRepository.findByNickname("alex_dev")).isPresent();
		assertThat(addressRepository.findByPostalCode("34230")).hasSize(1);
	}

	@Test
	void shouldCascadeDeleteAndRemoveOrphanProfile() {
		Address address = Address.builder()
				.street("Torggatan 5")
				.city("Vaxjo")
				.postalCode("35230")
				.build();

		UserProfile profile = UserProfile.builder()
				.nickname("orphan_test")
				.phoneNumber("+46709998877")
				.bio("Temporary profile")
				.build();

		Customer customer = Customer.builder()
				.firstName("Maja")
				.lastName("Berg")
				.email("maja@example.com")
				.address(address)
				.profile(profile)
				.build();

		Customer saved = customerRepository.saveAndFlush(customer);
		Long profileId = saved.getProfile().getId();
		Long addressId = saved.getAddress().getId();

		saved.setProfile(null);
		customerRepository.saveAndFlush(saved);
		entityManager.clear();
		assertThat(userProfileRepository.findById(profileId)).isEmpty();

		Customer reloaded = customerRepository.findById(saved.getId()).orElseThrow();
		customerRepository.delete(reloaded);
		customerRepository.flush();
		entityManager.clear();
		assertThat(addressRepository.findById(addressId)).isEmpty();
	}
}