package com.ifrn.academia.controller;

import com.ifrn.academia.Models.*;
import com.ifrn.academia.Repositories.*;
import com.ifrn.academia.entities.RoleUser;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/api/trainer")
public class TrainerController {

    private final UserRepository users;
    private final TrainerRepository trainers;
    private final ExerciseRepository exercises;
    private final WorkoutRepository workouts;
    private final WorkoutLogRepository logs;
    private final ClassBookingRepository bookings;

    public TrainerController(UserRepository users, TrainerRepository trainers,
                             ExerciseRepository exercises, WorkoutRepository workouts, WorkoutLogRepository logs, ClassBookingRepository bookings) {
        this.users = users;
        this.trainers = trainers;
        this.exercises = exercises;
        this.workouts = workouts;
        this.logs = logs;
        this.bookings = bookings;
    }

    @GetMapping
    public String panel(Principal principal, Model model) {
        model.addAttribute("students", users.findByRoleOrderByName(RoleUser.STUDENT));
        model.addAttribute("exercises", exercises.findAll());
        model.addAttribute("workouts", workouts.findByTrainerUserEmailOrderByIdDesc(principal.getName()));

        model.addAttribute("logs", logs.findByWorkoutTrainerUserEmailOrderByCompletedAtDesc(principal.getName()));

        model.addAttribute("bookings", bookings.findByTrainerUserEmailOrderByScheduledAtAsc(principal.getName()));

        return "trainer";
    }

    @PostMapping("/workouts")
    public String create(@RequestParam Long studentId, @RequestParam String name,
                         @RequestParam(required = false) String notes,
                         @RequestParam List<Long> exerciseId, @RequestParam List<Integer> sets,
                         @RequestParam List<Integer> reps, @RequestParam List<Integer> rest,
                         Principal principal, RedirectAttributes redirect) {
        TrainerModel trainer = trainers.findByUserEmail(principal.getName()).orElse(null);
        UserModel student = users.findById(studentId).orElse(null);

        boolean sizesOk = exerciseId.size() == sets.size() && sets.size() == reps.size() && reps.size() == rest.size();
        if (trainer == null || student == null || student.getRole() != RoleUser.STUDENT
                || name.isBlank() || exerciseId.isEmpty() || !sizesOk) {
            redirect.addFlashAttribute("error", "Confira o aluno, o nome e os exercícios (só personais podem montar treinos).");
            return "redirect:/api/trainer";
        }

        WorkoutModel workout = new WorkoutModel();
        workout.setName(name.trim());
        workout.setNotes(notes);
        workout.setStudent(student);
        workout.setTrainer(trainer);
        workout.setStartDate(LocalDate.now());

        for (int i = 0; i < exerciseId.size(); i++) {
            ExerciseModel exercise = exercises.findById(exerciseId.get(i)).orElse(null);
            if (exercise == null || sets.get(i) < 1 || reps.get(i) < 1 || rest.get(i) < 0) {
                redirect.addFlashAttribute("error", "Exercício ou números inválidos.");
                return "redirect:/api/trainer";
            }
            WorkoutExerciseModel item = new WorkoutExerciseModel();
            item.setWorkout(workout);
            item.setExercise(exercise);
            item.setPosition(i + 1);
            item.setSets(sets.get(i));
            item.setReps(reps.get(i));
            item.setRestSeconds(rest.get(i));
            workout.getExercises().add(item);
        }

        workouts.save(workout);
        redirect.addFlashAttribute("message", "Treino criado para " + student.getName() + ".");
        return "redirect:/api/trainer";
    }

    @PostMapping("/workouts/{id}/delete")
    public String delete(@PathVariable Long id, Principal principal) {
        // só apaga treinos do próprio personal
        workouts.findById(id)
                .filter(w -> w.getTrainer().getUser().getEmail().equals(principal.getName()))
                .ifPresent(workouts::delete);
        return "redirect:/api/trainer";
    }

    @GetMapping("/workouts/{id}/edit")
    public String editPage(@PathVariable Long id, Principal principal, Model model) {
        WorkoutModel workout = workouts.findById(id)
                .filter(w -> w.getTrainer().getUser().getEmail().equals(principal.getName()))
                .orElse(null);
        if (workout == null) return "redirect:/api/trainer";

        model.addAttribute("workout", workout);
        model.addAttribute("exercises", exercises.findAll());
        return "trainer-edit";
    }

    @PostMapping("/workouts/{id}")
    @Transactional
    public String update(@PathVariable Long id, @RequestParam String name,
                         @RequestParam(required = false) String notes,
                         @RequestParam List<Long> exerciseId, @RequestParam List<Integer> sets,
                         @RequestParam List<Integer> reps, @RequestParam List<Integer> rest,
                         Principal principal, RedirectAttributes redirect) {
        // só edita treinos do próprio personal
        WorkoutModel workout = workouts.findById(id)
                .filter(w -> w.getTrainer().getUser().getEmail().equals(principal.getName()))
                .orElse(null);
        if (workout == null) return "redirect:/api/trainer";

        boolean sizesOk = exerciseId.size() == sets.size() && sets.size() == reps.size() && reps.size() == rest.size();
        if (name.isBlank() || exerciseId.isEmpty() || !sizesOk) {
            redirect.addFlashAttribute("error", "Confira o nome e os exercícios.");
            return "redirect:/api/trainer/workouts/" + id + "/edit";
        }

        // monta a lista nova antes de mexer no treino, para não perder nada se algo estiver errado
        List<WorkoutExerciseModel> novos = new ArrayList<>();
        for (int i = 0; i < exerciseId.size(); i++) {
            ExerciseModel exercise = exercises.findById(exerciseId.get(i)).orElse(null);
            if (exercise == null || sets.get(i) < 1 || reps.get(i) < 1 || rest.get(i) < 0) {
                redirect.addFlashAttribute("error", "Exercício ou números inválidos.");
                return "redirect:/api/trainer/workouts/" + id + "/edit";
            }
            WorkoutExerciseModel item = new WorkoutExerciseModel();
            item.setWorkout(workout);
            item.setExercise(exercise);
            item.setPosition(i + 1);
            item.setSets(sets.get(i));
            item.setReps(reps.get(i));
            item.setRestSeconds(rest.get(i));
            novos.add(item);
        }

        workout.setName(name.trim());
        workout.setNotes(notes);
        workout.getExercises().clear();
        workout.getExercises().addAll(novos);
        workouts.save(workout);

        redirect.addFlashAttribute("message", "Treino atualizado.");
        return "redirect:/api/trainer";
    }
}