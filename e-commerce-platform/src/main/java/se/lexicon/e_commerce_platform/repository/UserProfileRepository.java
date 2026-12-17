package se.lexicon.e_commerce_platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.lexicon.e_commerce_platform.entity.UserProfile;

import java.util.List;
import java.util.Optional;

public interface UserProfileRepository
        extends JpaRepository<UserProfile, Long> {

    Optional<UserProfile> findByNickname(String nickname);

    List<UserProfile> findByPhoneNumberContaining(String phoneNumber);

    // Optional / Advanced queries
    List<UserProfile> findByBioIsNotNull();

    List<UserProfile> findByNicknameStartingWith(String prefix);

    long countByPhoneNumberStartingWith(String prefix);
}