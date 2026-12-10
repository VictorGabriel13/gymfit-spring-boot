package com.ifrn.academia.Models;

import jakarta.persistence.*;

@Entity
public class WorkoutExerciseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "workout_id", nullable = false)
    private WorkoutModel workout;

    @ManyToOne
    @JoinColumn(name = "exercise_id", nullable = false)
    private ExerciseModel exercise;

    private Integer position;
    private Integer sets;
    private Integer reps;
    private Integer restSeconds;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public WorkoutModel getWorkout() {
        return workout;
    }

    public void setWorkout(WorkoutModel workout) {
        this.workout = workout;
    }

    public ExerciseModel getExercise() {
        return exercise;
    }

    public void setExercise(ExerciseModel exercise) {
        this.exercise = exercise;
    }

    public Integer getPosition() {
        return position;
    }

    public void setPosition(Integer position) {
        this.position = position;
    }

    public Integer getSets() {
        return sets;
    }

    public void setSets(Integer sets) {
        this.sets = sets;
    }

    public Integer getReps() {
        return reps;
    }

    public void setReps(Integer reps) {
        this.reps = reps;
    }

    public Integer getRestSeconds() {
        return restSeconds;
    }

    public void setRestSeconds(Integer restSeconds) {
        this.restSeconds = restSeconds;
    }
}