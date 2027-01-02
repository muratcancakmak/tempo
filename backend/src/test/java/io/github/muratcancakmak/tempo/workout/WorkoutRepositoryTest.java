package io.github.muratcancakmak.tempo.workout;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.muratcancakmak.tempo.TestcontainersConfiguration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class WorkoutRepositoryTest {

    @Autowired
    private WorkoutRepository repository;

    @Test
    void savesAndLoadsWorkout() {
        Workout saved = repository.save(new Workout(
                SportType.RUNNING, "Morning run",
                Instant.parse("2027-01-02T07:00:00Z"), 1800, 5000, null));

        Workout found = repository.findById(saved.getId()).orElseThrow();

        assertThat(found.getTitle()).isEqualTo("Morning run");
        assertThat(found.getSportType()).isEqualTo(SportType.RUNNING);
        assertThat(found.getCreatedAt()).isNotNull();
    }
}