package com.ifrn.academia.controller;

import com.ifrn.academia.Models.OrderItemModel;
import com.ifrn.academia.Models.OrderModel;
import com.ifrn.academia.Models.ProductModel;
import com.ifrn.academia.Repositories.OrderRepository;
import com.ifrn.academia.Repositories.ProductRepository;
import com.ifrn.academia.Repositories.UserRepository;
import com.ifrn.academia.entities.PaymentMethod;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.security.Principal;

@Controller
@RequestMapping("/api/user/finalizar/pedido")
public class OrderController {

    private final OrderRepository orders;
    private final ProductRepository products;
    private final UserRepository users;

    public OrderController(OrderRepository orders, ProductRepository products, UserRepository users) {
        this.orders = orders;
        this.products = products;
        this.users = users;
    }

    @GetMapping
    public String show(Model model) {
        model.addAttribute("products", products.findByActiveTrueOrderById());
        return "finalizar-pedido";
    }

    @PostMapping
    public String create(@RequestParam String cart, @RequestParam String address,
                         @RequestParam PaymentMethod paymentMethod,
                         Principal principal, RedirectAttributes redirect) {
        OrderModel order = new OrderModel();
        order.setUser(users.findByEmail(principal.getName()).orElseThrow());
        order.setPaymentMethod(paymentMethod);
        order.setAddress(address);

        BigDecimal total = BigDecimal.ZERO;
        for (String entry : cart.split(",")) {
            // o navegador manda só id e quantidade; o preço vem sempre do banco
            if (!entry.matches("\\d{1,9}:\\d{1,4}")) return invalid(redirect);
            String[] parts = entry.split(":");
            ProductModel product = products.findById(Long.parseLong(parts[0])).orElse(null);
            int quantity = Integer.parseInt(parts[1]);
            if (product == null || !product.getActive() || quantity < 1 || quantity > product.getStock()) {
                return invalid(redirect);
            }

            OrderItemModel item = new OrderItemModel();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(quantity);
            item.setUnitPrice(product.getPrice());
            order.getItems().add(item);
            total = total.add(item.getSubtotal());
        }

        order.setTotalValue(total);
        orders.save(order);
        redirect.addFlashAttribute("orderId", order.getId());
        return "redirect:/api/user/finalizar/pedido";
    }

    private String invalid(RedirectAttributes redirect) {
        redirect.addFlashAttribute("error", "Carrinho inválido ou produto sem estoque.");
        return "redirect:/api/user/finalizar/pedido";
    }
}