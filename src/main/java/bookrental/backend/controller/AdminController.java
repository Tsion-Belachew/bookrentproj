package bookrental.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bookrental.backend.service.ActivityService;
import bookrental.backend.entity.Activity;
import bookrental.backend.repository.UserRepository;
import bookrental.backend.repository.BookRepository;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin
public class AdminController {

    private final ActivityService activityService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    public AdminController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping("/activities/recent")
@PreAuthorize("hasAuthority('ADMIN')")
    public List<Activity> getRecentActivities() {
        return activityService.getRecentActivities();
    }

    // @GetMapping("/test-count")
    // public String testCount() {
    //     return "Users: " + userRepository.count()
    //         + " Books: " + bookRepository.count();
    // }
}