package com.todo.controller;

import com.todo.model.Reminder;
import com.todo.service.ReminderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reminders")
@CrossOrigin(origins = "*")
public class ReminderController {

    @Autowired
    private ReminderService reminderService;

    // POST /api/reminders/add
    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> addReminder(@RequestBody Map<String, Object> body) {
        Map<String, Object> result = reminderService.addReminder(
            Long.valueOf(body.get("userId").toString()),
            (String) body.get("title"),
            (String) body.get("description"),
            (String) body.get("date"),
            (String) body.get("time"),
            (String) body.get("priority")
        );
        boolean success = (boolean) result.get("success");
        return success ? ResponseEntity.ok(result) : ResponseEntity.badRequest().body(result);
    }

    // GET /api/reminders/user/{userId}
    @GetMapping("/user/{userId}")
    public List<Reminder> getUserReminders(@PathVariable Long userId) {
        return reminderService.getReminders(userId);
    }

    // GET /api/reminders/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Reminder> getReminder(@PathVariable Long id) {
        return reminderService.getReminderById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    // PUT /api/reminders/{id}/complete
    @PutMapping("/{id}/complete")
    public ResponseEntity<Map<String, Object>> completeReminder(@PathVariable Long id) {
        Map<String, Object> result = reminderService.completeReminder(id);
        boolean success = (boolean) result.get("success");
        return success ? ResponseEntity.ok(result) : ResponseEntity.badRequest().body(result);
    }

    // PUT /api/reminders/{id}/snooze
    @PutMapping("/{id}/snooze")
    public ResponseEntity<Map<String, Object>> snoozeReminder(@PathVariable Long id) {
        Map<String, Object> result = reminderService.snoozeReminder(id);
        boolean success = (boolean) result.get("success");
        return success ? ResponseEntity.ok(result) : ResponseEntity.badRequest().body(result);
    }

    // GET /api/reminders/user/{userId}/missed
    @GetMapping("/user/{userId}/missed")
    public List<Reminder> getMissedReminders(@PathVariable Long userId) {
        return reminderService.getMissedReminders(userId);
    }

    // GET /api/reminders/user/{userId}/notifications
    @GetMapping("/user/{userId}/notifications")
    public List<Reminder> checkNotifications(@PathVariable Long userId) {
        return reminderService.checkNotifications(userId);
    }

    // GET /api/reminders/user/{userId}/summary
    @GetMapping("/user/{userId}/summary")
    public Map<String, Object> getDailySummary(@PathVariable Long userId) {
        return reminderService.getDailySummary(userId);
    }

    // GET /api/reminders/user/{userId}/analytics
    @GetMapping("/user/{userId}/analytics")
    public Map<String, Object> getAnalytics(@PathVariable Long userId) {
        return reminderService.getAnalytics(userId);
    }

    // DELETE /api/reminders/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteReminder(@PathVariable Long id) {
        Map<String, Object> result = reminderService.deleteReminder(id);
        boolean success = (boolean) result.get("success");
        return success ? ResponseEntity.ok(result) : ResponseEntity.badRequest().body(result);
    }
}
