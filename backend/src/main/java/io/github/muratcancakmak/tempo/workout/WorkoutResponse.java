package io.github.muratcancakmak.tempo.workout;

import java.time.Instant;

public record WorkoutResponse(
        Long id,
        SportType sportType,
        String title,
        Instant startedAt,
        Integer durationSeconds,
        Integer distanceMeters,
        String notes,
        Instant createdAt
) {
    public static WorkoutResponse from(Workout workout) {
        return new WorkoutResponse(
                workout.getId(),
                workout.getSportType(),
                workout.getTitle(),
                workout.getStartedAt(),
                workout.getDurationSeconds(),
                workout.getDistanceMeters(),
                workout.getNotes(),
                workout.getCreatedAt()
        );
    }
}