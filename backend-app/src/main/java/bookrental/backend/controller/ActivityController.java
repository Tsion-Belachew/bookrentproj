package bookrental.backend.controller;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/activities")
@CrossOrigin(origins = "http://localhost:4200")
public class ActivityController {

    @GetMapping
    public List<String> getActivities() {
        return List.of(
            "User logged in",
            "Book borrowed",
            "Book returned"
        );
    }
}