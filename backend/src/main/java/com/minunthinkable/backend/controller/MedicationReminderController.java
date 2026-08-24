package com.minunthinkable.backend.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/medication-reminders")
public class MedicationReminderController {

    private final JdbcTemplate jdbc;

    public MedicationReminderController(
            JdbcTemplate jdbc
    ) {
        this.jdbc = jdbc;
    }

    @PostMapping
    public ResponseEntity<?> create(
            @RequestBody ReminderRequest request
    ) {

        UUID id = UUID.randomUUID();

        jdbc.update(
                """
                INSERT INTO medication_reminders
                (id, prescription_item_id,
                 reminder_time, start_date,
                 end_date, active)
                VALUES (?, ?, ?, ?, ?, true)
                """,
                id,
                request.prescriptionItemId(),
                LocalTime.parse(request.reminderTime()),
                LocalDate.parse(request.startDate()),
                request.endDate() == null
                        ? null
                        : LocalDate.parse(
                                request.endDate()
                        )
        );

        return ResponseEntity.ok(
                Map.of(
                        "id", id,
                        "status", "ACTIVE"
                )
        );
    }

    @GetMapping("/item/{itemId}")
    public ResponseEntity<?> get(
            @PathVariable UUID itemId
    ) {

        List<Map<String, Object>> result =
                jdbc.queryForList(
                        """
                        SELECT *
                        FROM medication_reminders
                        WHERE prescription_item_id = ?
                        ORDER BY reminder_time
                        """,
                        itemId
                );

        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<?> deactivate(
            @PathVariable UUID id
    ) {

        jdbc.update(
                """
                UPDATE medication_reminders
                SET active = false
                WHERE id = ?
                """,
                id
        );

        return ResponseEntity.ok(
                Map.of("status", "INACTIVE")
        );
    }

    public record ReminderRequest(
            UUID prescriptionItemId,
            String reminderTime,
            String startDate,
            String endDate
    ) {}
}