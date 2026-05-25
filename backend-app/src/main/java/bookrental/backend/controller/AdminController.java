package bookrental.backend.controller;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import bookrental.backend.service.ActivityService;
import java.util.List;
import bookrental.backend.entity.Activity;
@RestController
@RequestMapping("/api/admin")
@CrossOrigin
public class AdminController {

    private final ActivityService activityService;

    public AdminController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping("/activities")
@PreAuthorize("hasRole('ADMIN')")
public List<Activity> getActivities() {
    return activityService.getAll();
}

@GetMapping("/activities/recent")
public List<Activity> getRecentActivities() {
    return activityService.getRecentActivities();
}
}