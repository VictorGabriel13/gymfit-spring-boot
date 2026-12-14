package com.ifrn.academia.controller;

import com.ifrn.academia.Models.ClassBookingModel;
import com.ifrn.academia.Models.TrainerModel;
import com.ifrn.academia.Repositories.ClassBookingRepository;
import com.ifrn.academia.Repositories.TrainerRepository;
import com.ifrn.academia.Repositories.UserRepository;
import com.ifrn.academia.entities.BookingStatus;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDateTime;

@Controller
public class BookingController {

    private final ClassBookingRepository bookings;
    private final TrainerRepository trainers;
    private final UserRepository users;

    public BookingController(ClassBookingRepository bookings, TrainerRepository trainers, UserRepository users) {
        this.bookings = bookings;
        this.trainers = trainers;
        this.users = users;
    }

    @PostMapping("/api/user/bookings")
    public String request(@RequestParam Long trainerId,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateTime,
                          Principal principal, RedirectAttributes redirect) {
        TrainerModel trainer = trainers.findById(trainerId).orElse(null);
        LocalDateTime now = LocalDateTime.now();

        if (trainer == null || trainer.getUser().getEmail().equals(principal.getName())
                || !dateTime.isAfter(now) || dateTime.isAfter(now.plusDays(90))) {
            redirect.addFlashAttribute("error", "Escolha um horário futuro, dentro dos próximos 90 dias.");
            return "redirect:/api/user/profile";
        }

        ClassBookingModel booking = new ClassBookingModel();
        booking.setStudent(users.findByEmail(principal.getName()).orElseThrow());
        booking.setTrainer(trainer);
        booking.setScheduledAt(dateTime);
        bookings.save(booking);

        redirect.addFlashAttribute("success", "Aula solicitada! Aguarde a resposta do personal.");
        return "redirect:/api/user/profile";
    }

    @PostMapping("/api/trainer/bookings/{id}/accept")
    public String accept(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        ClassBookingModel booking = ownPending(id, principal);
        if (booking == null) return "redirect:/api/trainer";

        if (bookings.existsByTrainerIdAndScheduledAtAndStatus(
                booking.getTrainer().getId(), booking.getScheduledAt(), BookingStatus.ACCEPTED)) {
            redirect.addFlashAttribute("error", "Você já tem uma aula aceita nesse horário.");
            return "redirect:/api/trainer";
        }
        booking.setStatus(BookingStatus.ACCEPTED);
        bookings.save(booking);
        return "redirect:/api/trainer";
    }

    @PostMapping("/api/trainer/bookings/{id}/refuse")
    public String refuse(@PathVariable Long id, Principal principal) {
        ClassBookingModel booking = ownPending(id, principal);
        if (booking != null) {
            booking.setStatus(BookingStatus.REFUSED);
            bookings.save(booking);
        }
        return "redirect:/api/trainer";
    }

    // só o próprio personal responde, e só pedidos ainda pendentes
    private ClassBookingModel ownPending(Long id, Principal principal) {
        return bookings.findById(id)
                .filter(b -> b.getTrainer().getUser().getEmail().equals(principal.getName()))
                .filter(b -> b.getStatus() == BookingStatus.PENDING)
                .orElse(null);
    }
}