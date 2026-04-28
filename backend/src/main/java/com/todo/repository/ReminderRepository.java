package com.todo.repository;

import com.todo.model.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReminderRepository extends JpaRepository<Reminder, Long> {

    List<Reminder> findByUserId(Long userId);

    List<Reminder> findByUserIdAndStatus(Long userId, String status);

    List<Reminder> findByStatus(String status);

    @Query("SELECT r FROM Reminder r WHERE r.user.id = :userId AND r.date = :date")
    List<Reminder> findByUserIdAndDate(@Param("userId") Long userId, @Param("date") LocalDate date);

    @Query("SELECT COUNT(r) FROM Reminder r WHERE r.user.id = :userId AND r.status = :status")
    long countByUserIdAndStatus(@Param("userId") Long userId, @Param("status") String status);

    @Query("SELECT r FROM Reminder r WHERE r.status = 'PENDING' AND r.notified = false")
    List<Reminder> findPendingUnnotified();
}
