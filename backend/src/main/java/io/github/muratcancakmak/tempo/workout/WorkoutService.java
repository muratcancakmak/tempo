package io.github.muratcancakmak.tempo.workout;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkoutService {

    private final WorkoutRepository workoutRepository;

    public WorkoutService(WorkoutRepository workoutRepository) {
        this.workoutRepository = workoutRepository;
    }

    @Transactional
    public WorkoutResponse create(CreateWorkoutRequest request) {
        Workout workout = new Workout(
                request.sportType(),
                request.title(),
                request.startedAt(),
                request.durationSeconds(),
                request.distanceMeters(),
                request.notes()
        );
        Workout saved = workoutRepository.save(workout);
        return WorkoutResponse.from(saved);
    }
}