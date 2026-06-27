package bookrental.backend.service;

import bookrental.backend.entity.User;
import bookrental.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SessionManagementService {
    // Map: userEmail -> active session ID (for quick in-memory lookup)
    private final Map<String, String> activeUserSessions = new ConcurrentHashMap<>();
    
    private final UserRepository userRepository;

    public SessionManagementService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Register a new session for a user
     * @return Previous session ID if user had an active session (null if no previous session)
     */
    public String registerSession(String userEmail, String sessionId) {
        System.out.println("🔵 REGISTERING SESSION for: " + userEmail);
        System.out.println("🔵 Session ID: " + sessionId.substring(0, 20) + "...");
        
        // ✅ FIX: Get the previous active session ID before updating
        String previousSessionId = activeUserSessions.get(userEmail);
        System.out.println("🔵 Previous session: " + (previousSessionId != null ? previousSessionId.substring(0, 20) + "..." : "null"));
        
        // ✅ FIX: Store the new session ID in memory (ONCE)
        activeUserSessions.put(userEmail, sessionId);
        System.out.println("🔵 Stored in memory for: " + userEmail);
        
        // ✅ FIX: ALSO update the database with the new session ID
        User user = userRepository.findByEmail(userEmail).orElse(null);
        if (user != null) {
            user.setCurrentSessionId(sessionId);
            userRepository.save(user);
            System.out.println("🔵 Updated database session for: " + userEmail);
        } else {
            System.out.println("⚠️ User not found in database: " + userEmail);
        }
        
        System.out.println("🔵 Active sessions map: " + activeUserSessions);
        return previousSessionId;
    }
    
    /**
     * Check if a session is the current active session for a user
     * Checks both in-memory and database
     */
    public boolean isActiveSession(String userEmail, String sessionId) {
        // First check in-memory
        String activeSessionId = activeUserSessions.get(userEmail);
        
        // If not found in memory, check database
        if (activeSessionId == null) {
            User user = userRepository.findByEmail(userEmail).orElse(null);
            if (user != null) {
                activeSessionId = user.getCurrentSessionId();
                // Update memory if found in database
                if (activeSessionId != null) {
                    activeUserSessions.put(userEmail, activeSessionId);
                }
            }
        }
        
        boolean isActive = activeSessionId != null && activeSessionId.equals(sessionId);
        System.out.println("🔍 isActiveSession for " + userEmail + ": " + isActive);
        return isActive;
    }
    
    /**
     * Get the active session ID for a user
     */
    public String getActiveSessionId(String userEmail) {
        // Check memory first
        String sessionId = activeUserSessions.get(userEmail);
        
        // If not found, check database
        if (sessionId == null) {
            User user = userRepository.findByEmail(userEmail).orElse(null);
            if (user != null) {
                sessionId = user.getCurrentSessionId();
                if (sessionId != null) {
                    activeUserSessions.put(userEmail, sessionId);
                    System.out.println("🔍 Restored from database to memory for: " + userEmail);
                }
            }
        }
        
        System.out.println("🔍 getActiveSessionId for " + userEmail + ": " + (sessionId != null ? sessionId.substring(0, 20) + "..." : "null"));
        return sessionId;
    }
    
    /**
     * Remove a session (logout)
     */
    public void removeSession(String userEmail) {
        System.out.println("🗑️ Removing session for: " + userEmail);
        activeUserSessions.remove(userEmail);
        
        // Also clear database session
        User user = userRepository.findByEmail(userEmail).orElse(null);
        if (user != null) {
            user.setCurrentSessionId(null);
            userRepository.save(user);
            System.out.println("🗑️ Cleared database session for: " + userEmail);
        }
    }
    
    /**
     * Check if user has an active session
     */
    public boolean hasActiveSession(String userEmail) {
        String sessionId = getActiveSessionId(userEmail);
        return sessionId != null;
    }
}