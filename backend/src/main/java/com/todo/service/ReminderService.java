package com.todo.service;

import com.todo.model.Reminder;
import com.todo.model.User;
import com.todo.repository.ReminderRepository;
import com.todo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ReminderService {

    @Autowired
    private ReminderRepository reminderRepository;

    @Autowired
    private UserRepository userRepository;

    // ─── ADD REMINDER ───────────────────────────────────────────────────────────
    public Map<String, Object> addReminder(Long userId, String title, String description,
                                            String date, String time, String priority) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return Map.of("success", false, "message", "User not found");
        }

        Reminder r = new Reminder(
            userOpt.get(), title, description,
            LocalDate.parse(date),
            LocalTime.parse(time),
            priority
        );
        Reminder saved = reminderRepository.save(r);

        return Map.of(
            "success", true,
            "message", "Reminder Created Successfully!",
            "reminderId", "R" + saved.getId()
        );
    }

    // ─── VIEW ALL REMINDERS FOR USER ────────────────────────────────────────────
    public List<Reminder> getReminders(Long userId) {
        return reminderRepository.findByUserId(userId);
    }

    // ─── VIEW SINGLE REMINDER ───────────────────────────────────────────────────
    public Optional<Reminder> getReminderById(Long id) {
        return reminderRepository.findById(id);
    }

    // ─── COMPLETE REMINDER ──────────────────────────────────────────────────────
    public Map<String, Object> completeReminder(Long id) {
        Optional<Reminder> opt = reminderRepository.findById(id);
        if (opt.isEmpty()) return Map.of("success", false, "message", "Reminder not found");

        Reminder r = opt.get();
        r.setStatus("COMPLETED");
        r.setCompletionTime(LocalDateTime.now());
        reminderRepository.save(r);

        return Map.of(
            "success", true,
            "message", "Reminder Completed Successfully!",
            "completionTime", r.getCompletionTime().toString()
        );
    }

    // ─── SNOOZE REMINDER ────────────────────────────────────────────────────────
    public Map<String, Object> snoozeReminder(Long id) {
        Optional<Reminder> opt = reminderRepository.findById(id);
        if (opt.isEmpty()) return Map.of("success", false, "message", "Reminder not found");

        Reminder r = opt.get();
        r.setSnoozeCount(r.getSnoozeCount() + 1);
        r.setStatus("SNOOZED");
        reminderRepository.save(r);

        return Map.of(
            "success", true,
            "message", "Reminder Snoozed Successfully!",
            "snoozeCount", r.getSnoozeCount()
        );
    }

    // ─── MISSED REMINDERS ───────────────────────────────────────────────────────
    public List<Reminder> getMissedReminders(Long userId) {
        // First auto-update missed
        updateMissedReminders(userId);
        return reminderRepository.findByUserIdAndStatus(userId, "MISSED");
    }

    public void updateMissedReminders(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        List<Reminder> pending = reminderRepository.findByUserIdAndStatus(userId, "PENDING");
        for (Reminder r : pending) {
            LocalDateTime scheduled = LocalDateTime.of(r.getDate(), r.getTime());
            if (now.isAfter(scheduled)) {
                r.setStatus("MISSED");
                reminderRepository.save(r);
            }
        }
    }

    // ─── DAILY SUMMARY ──────────────────────────────────────────────────────────
    public Map<String, Object> getDailySummary(Long userId) {
        LocalDate today = LocalDate.now();
        List<Reminder> todayReminders = reminderRepository.findByUserIdAndDate(userId, today);

        long total = todayReminders.size();
        long completed = todayReminders.stream().filter(r -> r.getStatus().equals("COMPLETED")).count();
        long pending = todayReminders.stream().filter(r -> r.getStatus().equals("PENDING")).count();
        long missed = todayReminders.stream().filter(r -> r.getStatus().equals("MISSED")).count();

        return Map.of(
            "date", today.toString(),
            "total", total,
            "completed", completed,
            "pending", pending,
            "missed", missed
        );
    }

    // ─── ANALYTICS ──────────────────────────────────────────────────────────────
    public Map<String, Object> getAnalytics(Long userId) {
        List<Reminder> all = reminderRepository.findByUserId(userId);

        long total = all.size();
        long completed = all.stream().filter(r -> r.getStatus().equals("COMPLETED")).count();
        long pending = all.stream().filter(r -> r.getStatus().equals("PENDING")).count();
        long missed = all.stream().filter(r -> r.getStatus().equals("MISSED")).count();
        long snoozed = all.stream().filter(r -> r.getStatus().equals("SNOOZED")).count();
        long highPriority = all.stream().filter(r -> r.getPriority().equalsIgnoreCase("High")).count();
        long mediumPriority = all.stream().filter(r -> r.getPriority().equalsIgnoreCase("Medium")).count();
        long lowPriority = all.stream().filter(r -> r.getPriority().equalsIgnoreCase("Low")).count();

        return Map.of(
            "totalReminders", total,
            "completed", completed,
            "pending", pending,
            "missed", missed,
            "snoozed", snoozed,
            "highPriority", highPriority,
            "mediumPriority", mediumPriority,
            "lowPriority", lowPriority
        );
    }

    // ─── CHECK NOTIFICATIONS (for due reminders) ────────────────────────────────
    public List<Reminder> checkNotifications(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        List<Reminder> reminders = reminderRepository.findByUserIdAndStatus(userId, "PENDING");
        List<Reminder> due = new java.util.ArrayList<>();

        for (Reminder r : reminders) {
            LocalDateTime scheduled = LocalDateTime.of(r.getDate(), r.getTime());
            if (now.isAfter(scheduled) && !r.isNotified()) {
                r.setNotified(true);
                reminderRepository.save(r);
                due.add(r);
            }
        }
        return due;
    }

    // ─── DELETE REMINDER ────────────────────────────────────────────────────────
    public Map<String, Object> deleteReminder(Long id) {
        if (!reminderRepository.existsById(id)) {
            return Map.of("success", false, "message", "Reminder not found");
        }
        reminderRepository.deleteById(id);
        return Map.of("success", true, "message", "Reminder deleted successfully");
    }
}
