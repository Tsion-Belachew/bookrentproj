package bookrental.backend.service;

import bookrental.backend.entity.Book;
import bookrental.backend.entity.Activity;
import bookrental.backend.repository.ActivityRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import bookrental.backend.entity.User;

// import lombok;
// import lombok.Setter;... scince there is getter and setter we don use lombok

@Service
public class ActivityService {

    private final ActivityRepository activityRepository;

    public ActivityService(ActivityRepository activityRepository) {
        this.activityRepository = activityRepository;
    }

        public void log(User user, Book book, String action, String status, String desc) {
        Activity activity = new Activity();
        activity.setUser(user);
        activity.setBook(book);
        activity.setAction(action);
        activity.setStatus(status);
        activity.setDescription(desc);
        activity.setCreatedAt(LocalDateTime.now());

        activityRepository.save(activity);
    }

    public List<Activity> getAll() {
        return activityRepository.findAll();
    }

    public List<Activity> getRecentActivities() {
    return activityRepository.findTop10ByOrderByCreatedAtDesc();
}
}