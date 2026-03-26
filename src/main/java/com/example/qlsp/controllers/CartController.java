package com.example.qlsp.controllers;

import com.example.qlsp.models.CartItem;
import com.example.qlsp.models.Order;
import com.example.qlsp.models.OrderDetail;
import com.example.qlsp.models.Product;
import com.example.qlsp.repositories.OrderDetailRepository;
import com.example.qlsp.repositories.OrderRepository;
import com.example.qlsp.services.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private ProductService productService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderDetailRepository orderDetailRepository;

    // Hiển thị danh sách sản phẩm đã chọn trong giỏ hàng
    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        // Lấy giỏ hàng từ session
        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new HashMap<>();
        }

        // Tính tổng tiền toàn bộ giỏ hàng
        long totalPrice = 0;
        for (CartItem item : cart.values()) {
            totalPrice += item.getPrice() * item.getQuantity();
        }

        model.addAttribute("cartItems", cart.values());
        model.addAttribute("totalPrice", totalPrice);
        return "product/cart";
    }

    // Thêm vào giỏ hàng
    @GetMapping("/add/{id}")
    public String addToCart(@PathVariable("id") Integer id, HttpSession session) {
        Product product = productService.getProductById(id);

        if (product != null) {
            // 1. Lấy giỏ từ session
            Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");
            if (cart == null) {
                cart = new HashMap<>(); // Chưa có thì tạo giỏ mới
            }

            // 2. Kiểm tra xem sản phẩm đã có trong giỏ chưa
            if (cart.containsKey(id)) {
                // Có rồi thì cộng dồn số lượng
                CartItem item = cart.get(id);
                item.setQuantity(item.getQuantity() + 1);
            } else {
                // Chưa có thì thêm mới vào Map
                cart.put(id, new CartItem(product.getId(), product.getName(), product.getPrice(), 1));
            }

            // 3. CỰC KỲ QUAN TRỌNG: Lưu ngược lại Map vào session
            session.setAttribute("cart", cart);
        }
        return "redirect:/cart";
    }

    // Xử lý Đặt hàng (Checkout)
    @PostMapping("/checkout")
    public String checkout(HttpSession session) {
        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");

        // Nếu giỏ hàng trống thì quay về trang cart
        if (cart == null || cart.isEmpty()) {
            return "redirect:/cart";
        }

        // 1. Tính tổng tiền [cite: 30]
        long total = 0;
        for (CartItem item : cart.values()) {
            total += item.getPrice() * item.getQuantity();
        }

        // 2. Tạo Order và lưu vào DB [cite: 28]
        Order order = new Order();
        order.setTotalAmount(total);
        orderRepository.save(order); // Lưu xong Spring tự lấy ID gắn vào biến order

        // 3. Tạo và Lưu Order Detail cho từng món trong giỏ [cite: 29]
        for (CartItem item : cart.values()) {
            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);

            Product product = productService.getProductById(item.getProductId());
            detail.setProduct(product);

            detail.setQuantity(item.getQuantity());
            detail.setPrice(item.getPrice());

            orderDetailRepository.save(detail); // Lưu chi tiết vào DB
        }

        // 4. Xóa giỏ hàng khỏi session sau khi đặt hàng thành công
        session.removeAttribute("cart");

        // 5. Chuyển hướng tới trang thông báo thành công
        return "redirect:/cart/success";
    }

    // Trang thông báo đặt hàng thành công
    @GetMapping("/success")
    public String checkoutSuccess() {
        return "product/success";
    }
}