package com.ifrn.academia.controller;

import com.ifrn.academia.Models.WorkoutLogModel;
import com.ifrn.academia.Models.WorkoutModel;
import com.ifrn.academia.Repositories.WorkoutLogRepository;
import com.ifrn.academia.Repositories.WorkoutRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class WorkoutLogController {

    private final WorkoutRepository workouts;
    private final WorkoutLogRepository logs;

    public WorkoutLogController(WorkoutRepository workouts, WorkoutLogRepository logs) {
        this.workouts = workouts;
        this.logs = logs;
    }

    @PostMapping("/api/user/workouts/{id}/done")
    public String done(@PathVariable Long id, @RequestParam(required = false) String notes,
                       Principal principal, RedirectAttributes redirect) {
        // só o próprio aluno pode concluir o treino dele
        WorkoutModel workout = workouts.findById(id)
                .filter(w -> w.getStudent().getEmail().equals(principal.getName()))
                .orElse(null);
        if (workout == null) {
            redirect.addFlashAttribute("error", "Treino não encontrado.");
            return "redirect:/api/user/profile";
        }

        WorkoutLogModel log = new WorkoutLogModel();
        log.setStudent(workout.getStudent());
        log.setWorkout(workout);
        if (notes != null && !notes.isBlank()) {
            log.setNotes(notes.trim().length() > 500 ? notes.trim().substring(0, 500) : notes.trim());
        }
        logs.save(log);

        redirect.addFlashAttribute("success", "Treino marcado como concluído!");
        return "redirect:/api/user/profile";
    }
}