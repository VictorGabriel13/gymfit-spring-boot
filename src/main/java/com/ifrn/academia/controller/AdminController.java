package com.ifrn.academia.controller;

import com.ifrn.academia.Models.OrderItemModel;
import com.ifrn.academia.Models.OrderModel;
import com.ifrn.academia.Models.ProductModel;
import com.ifrn.academia.Models.SubscriptionModel;
import com.ifrn.academia.Repositories.OrderRepository;
import com.ifrn.academia.Repositories.SubscriptionRepository;
import com.ifrn.academia.entities.OrderStatus;
import com.ifrn.academia.entities.SubscriptionStatus;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/api/admin")
public class AdminController {

    private final OrderRepository orders;
    private final SubscriptionRepository subscriptions;

    public AdminController(OrderRepository orders, SubscriptionRepository subscriptions) {
        this.orders = orders;
        this.subscriptions = subscriptions;
    }

    @GetMapping
    public String panel(Model model) {
        model.addAttribute("subscriptions", subscriptions.findByStatusOrderByIdDesc(SubscriptionStatus.PENDING));
        model.addAttribute("orders", orders.findByStatusOrderByIdDesc(OrderStatus.PENDING));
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
}