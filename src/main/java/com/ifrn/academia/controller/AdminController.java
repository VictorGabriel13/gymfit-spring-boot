package com.ifrn.academia.controller;

import com.ifrn.academia.Models.*;
import com.ifrn.academia.Repositories.*;
import com.ifrn.academia.entities.OrderStatus;
import com.ifrn.academia.entities.RoleUser;
import com.ifrn.academia.entities.SubscriptionStatus;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/api/admin")
public class AdminController {

    private final OrderRepository orders;
    private final SubscriptionRepository subscriptions;

    private final ProductRepository products;
    private final OrderItemRepository orderItems;
    private final UserRepository users;
    private final TrainerRepository trainers;
    private final WorkoutRepository workouts;


    public AdminController(OrderRepository orders, SubscriptionRepository subscriptions,
                           ProductRepository products, OrderItemRepository orderItems, UserRepository users, TrainerRepository trainers, WorkoutRepository workouts) {
        this.orders = orders;
        this.subscriptions = subscriptions;
        this.products = products;
        this.orderItems = orderItems;
        this.users = users;
        this.trainers = trainers;
        this.workouts = workouts;
    }

    @GetMapping
    public String panel(Model model, Principal principal) {
        model.addAttribute("subscriptions", subscriptions.findByStatusOrderByIdDesc(SubscriptionStatus.PENDING));
        model.addAttribute("orders", orders.findByStatusOrderByIdDesc(OrderStatus.PENDING));

        model.addAttribute("products", products.findAll());
        Map<Long, Long> sold = new HashMap<>();
        for (Object[] row : orderItems.soldByProduct()) {
            sold.put((Long) row[0], (Long) row[1]);
        }
        model.addAttribute("sold", sold);

        model.addAttribute("totalStudents", users.countByRole(RoleUser.STUDENT));
        model.addAttribute("newStudents",
                users.countByRoleAndCreatedAtAfter(RoleUser.STUDENT, LocalDateTime.now().minusDays(7)));
        model.addAttribute("users", users.findAll(Sort.by("name")));
        model.addAttribute("currentEmail", principal.getName());

        return "admin";
    }

    @PostMapping("/subscriptions/{id}/confirm")
    @Transactional
    public String confirmSubscription(@PathVariable Long id, RedirectAttributes redirect) {
        SubscriptionModel subscription = subscriptions.findById(id).orElseThrow();
        if (subscription.getStatus() == SubscriptionStatus.PENDING) {
            subscription.setStatus(SubscriptionStatus.ACTIVE);
            subscription.setStartDate(LocalDate.now());
            subscription.setEndDate(LocalDate.now().plusDays(30));
            redirect.addFlashAttribute("message", "Assinatura ativada.");
        }
        return "redirect:/api/admin";
    }

    @PostMapping("/orders/{id}/confirm")
    @Transactional
    public String confirmOrder(@PathVariable Long id, RedirectAttributes redirect) {
        OrderModel order = orders.findById(id).orElseThrow();
        if (order.getStatus() != OrderStatus.PENDING) return "redirect:/api/admin";

        // confere todo o estoque antes de descontar qualquer item
        for (OrderItemModel item : order.getItems()) {
            if (item.getProduct().getStock() < item.getQuantity()) {
                redirect.addFlashAttribute("message", "Sem estoque para " + item.getProduct().getName());
                return "redirect:/api/admin";
            }
        }
        for (OrderItemModel item : order.getItems()) {
            ProductModel product = item.getProduct();
            product.setStock(product.getStock() - item.getQuantity());
        }
        order.setStatus(OrderStatus.PAID);
        redirect.addFlashAttribute("message", "Pagamento do pedido confirmado.");
        return "redirect:/api/admin";
    }

    @PostMapping("/orders/{id}/cancel")
    @Transactional
    public String cancelOrder(@PathVariable Long id) {
        OrderModel order = orders.findById(id).orElseThrow();
        if (order.getStatus() == OrderStatus.PENDING) order.setStatus(OrderStatus.CANCELED);
        return "redirect:/api/admin";
    }

    @PostMapping("/products/{id}/stock")
    public String updateStock(@PathVariable Long id, @RequestParam int stock, RedirectAttributes redirect) {
        if (stock < 0 || stock > 100000) {
            redirect.addFlashAttribute("message", "Estoque inválido.");
            return "redirect:/api/admin";
        }
        ProductModel product = products.findById(id).orElseThrow();
        product.setStock(stock);
        products.save(product);
        redirect.addFlashAttribute("message", "Estoque de " + product.getName() + " atualizado.");
        return "redirect:/api/admin";
    }

    @PostMapping("/users/{id}/trainer")
    @Transactional
    public String promoteToTrainer(@PathVariable Long id, @RequestParam String specialty,
                                   @RequestParam int years, RedirectAttributes redirect) {
        UserModel user = users.findById(id).orElseThrow();
        if (user.getRole() != RoleUser.STUDENT || specialty.isBlank() || specialty.length() > 100
                || years < 0 || years > 60) {
            redirect.addFlashAttribute("message", "Só alunos podem virar personal. Confira a especialidade e os anos.");
            return "redirect:/api/admin";
        }
        user.setRole(RoleUser.TRAINER);

        TrainerModel trainer = new TrainerModel();
        trainer.setUser(user);
        trainer.setSpecialty(specialty.trim());
        trainer.setYearsOfExperience(years);
        trainers.save(trainer);

        redirect.addFlashAttribute("message", user.getName() + " agora é personal.");
        return "redirect:/api/admin";
    }

    @PostMapping("/users/{id}/admin")
    @Transactional
    public String promoteToAdmin(@PathVariable Long id, RedirectAttributes redirect) {
        UserModel user = users.findById(id).orElseThrow();
        if (user.getRole() == RoleUser.STUDENT) {
            user.setRole(RoleUser.ADMIN);
            redirect.addFlashAttribute("message", user.getName() + " agora é administrador.");
        }
        return "redirect:/api/admin";
    }

    @PostMapping("/users/{id}/student")
    @Transactional
    public String demoteToStudent(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        UserModel user = users.findById(id).orElseThrow();
        boolean isSelf = user.getEmail().equals(principal.getName());
        if (user.getRole() != RoleUser.ADMIN || isSelf || users.countByRole(RoleUser.ADMIN) <= 1) {
            redirect.addFlashAttribute("message", "Não é possível rebaixar este administrador.");
            return "redirect:/api/admin";
        }
        user.setRole(RoleUser.STUDENT);
        redirect.addFlashAttribute("message", user.getName() + " voltou a ser aluno.");
        return "redirect:/api/admin";
    }

    @PostMapping("/users/{id}/demote-trainer")
    @Transactional
    public String demoteTrainer(@PathVariable Long id, RedirectAttributes redirect) {
        UserModel user = users.findById(id).orElseThrow();
        if (user.getRole() != RoleUser.TRAINER) return "redirect:/api/admin";

        if (workouts.existsByTrainerUserId(id)) {
            redirect.addFlashAttribute("message",
                    user.getName() + " já criou treinos. Peça para ele excluí-los antes de remover o cargo.");
            return "redirect:/api/admin";
        }

        trainers.findByUserEmail(user.getEmail()).ifPresent(trainers::delete);
        user.setRole(RoleUser.STUDENT);
        redirect.addFlashAttribute("message", user.getName() + " voltou a ser aluno.");
        return "redirect:/api/admin";
    }
}