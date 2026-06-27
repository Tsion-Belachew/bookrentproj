package bookrental.backend.repository;

import bookrental.backend.entity.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import bookrental.backend.repository.ActivityRepository;
import java.util.List;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Integer> {
List<Activity> findTop10ByOrderByCreatedAtDesc();
}