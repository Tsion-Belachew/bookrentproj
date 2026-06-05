package bookrental.backend.service;

import bookrental.backend.entity.Activity;
import bookrental.backend.entity.Book;
import bookrental.backend.entity.User;
import bookrental.backend.repository.ActivityRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ActivityService {

    private final ActivityRepository activityRepository;

    public ActivityService(ActivityRepository activityRepository) {
        this.activityRepository = activityRepository;
    }

    // =========================
    // LOG ACTIVITY
    // =========================
    public void log(User user, Book book, String action, String status, String desc) {

        Activity activity = new Activity();

        activity.setUser(user);
        activity.setBook(book);
        activity.setAction(action);        // BORROW / RETURN / USER / BOOK
        activity.setStatus(status);       // SUCCESS / PENDING / etc
        activity.setDescription(desc);    // readable message

        activity.setCreatedAt(LocalDateTime.now());

        activityRepository.save(activity);
    }

    // =========================
    // GET ALL
    // =========================
    public List<Activity> getAll() {
        return activityRepository.findAll();
    }

    // =========================
    // GET RECENT (TOP 10)
    // =========================
    public List<Activity> getRecentActivities() {
        return activityRepository.findTop10ByOrderByCreatedAtDesc();
    }
}