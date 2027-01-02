package io.github.muratcancakmak.tempo.workout;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record CreateWorkoutRequest(
        @NotNull SportType sportType,
        @NotBlank @Size(max = 100) String title,
        @NotNull Instant startedAt,
        @NotNull @Positive Integer durationSeconds,
        @PositiveOrZero Integer distanceMeters,
        String notes
) {
}