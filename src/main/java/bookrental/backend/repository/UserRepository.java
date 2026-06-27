package bookrental.backend.repository;

import java.util.Optional;
import bookrental.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findFirstByAuthority(String authority);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<User> findByResetOtp(String otp);
List<User> findByAuthority(String authority);

}