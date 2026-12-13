package com.ifrn.academia.controller;

import com.ifrn.academia.Models.CouponModel;
import com.ifrn.academia.Models.OrderItemModel;
import com.ifrn.academia.Models.OrderModel;
import com.ifrn.academia.Models.ProductModel;
import com.ifrn.academia.Repositories.CouponRepository;
import com.ifrn.academia.Repositories.OrderRepository;
import com.ifrn.academia.Repositories.ProductRepository;
import com.ifrn.academia.Repositories.UserRepository;
import com.ifrn.academia.entities.PaymentMethod;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.Principal;
import java.util.Map;

@Controller
@RequestMapping("/api/user/finalizar/pedido")
public class OrderController {

    private final OrderRepository orders;
    private final ProductRepository products;
    private final UserRepository users;
    private final CouponRepository coupons;

    public OrderController(OrderRepository orders, ProductRepository products, UserRepository users, CouponRepository coupons) {
        this.orders = orders;
        this.products = products;
        this.users = users;
        this.coupons = coupons;
    }

    @GetMapping
    public String show(Model model) {
        model.addAttribute("products", products.findByActiveTrueOrderById());
        return "finalizar-pedido";
    }

    @PostMapping
    public String create(@RequestParam String cart, @RequestParam String address,
                         @RequestParam PaymentMethod paymentMethod,
                         @RequestParam(required = false) String coupon,
                         Principal principal, RedirectAttributes redirect) {
        OrderModel order = new OrderModel();
        order.setUser(users.findByEmail(principal.getName()).orElseThrow());
        order.setPaymentMethod(paymentMethod);
        order.setAddress(address);

        CouponModel couponModel = null;
        if (coupon != null && !coupon.isBlank()) {
            couponModel = coupons.findByCode(coupon.trim().toUpperCase()).orElse(null);
            if (couponModel == null) return fail(redirect, "Cupom inválido.");
            order.setCouponCode(couponModel.getCode());
        }

        BigDecimal total = BigDecimal.ZERO;
        boolean couponUsed = false;
        for (String entry : cart.split(",")) {
            // o navegador manda só id e quantidade; o preço vem sempre do banco
            if (!entry.matches("\\d{1,9}:\\d{1,4}")) return fail(redirect, "Carrinho inválido ou produto sem estoque.");
            String[] parts = entry.split(":");
            ProductModel product = products.findById(Long.parseLong(parts[0])).orElse(null);
            int quantity = Integer.parseInt(parts[1]);
            if (product == null || !product.getActive() || quantity < 1 || quantity > product.getStock()) {
                return fail(redirect, "Carrinho inválido ou produto sem estoque.");
            }

            BigDecimal price = product.getFinalPrice();
            if (couponModel != null && (couponModel.getProduct() == null
                    || couponModel.getProduct().getId().equals(product.getId()))) {
                price = price.multiply(BigDecimal.valueOf(100 - couponModel.getDiscountPercent()))
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                couponUsed = true;
            }

            OrderItemModel item = new OrderItemModel();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(quantity);
            item.setUnitPrice(price);
            order.getItems().add(item);
            total = total.add(item.getSubtotal());
        }
        if (couponModel != null && !couponUsed) {
            return fail(redirect, "Esse cupom não vale para os produtos do carrinho.");
        }

        order.setTotalValue(total);
        orders.save(order);
        redirect.addFlashAttribute("orderId", order.getId());
        return "redirect:/api/user/finalizar/pedido";
    }

    // a tela usa para mostrar o desconto antes de confirmar
    @GetMapping("/coupon")
    @ResponseBody
    public Map<String, Object> checkCoupon(@RequestParam String code) {
        return coupons.findByCode(code.trim().toUpperCase())
                .map(c -> Map.<String, Object>of("valid", true, "percent", c.getDiscountPercent(),
                        "productId", c.getProduct() == null ? 0L : c.getProduct().getId()))
                .orElse(Map.<String, Object>of("valid", false));
    }

    private String fail(RedirectAttributes redirect, String message) {
        redirect.addFlashAttribute("error", message);
        return "redirect:/api/user/finalizar/pedido";
    }
}