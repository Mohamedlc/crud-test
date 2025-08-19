package com.supermarket.service;

import com.supermarket.model.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ShoppingCartService {

    @Autowired
    private ProductService productService;

    private ConcurrentHashMap<String, List<CartItem>> userCarts;

    public static class CartItem {
        private Long productId;
        private String productName;
        private Double price;
        private Integer quantity;

        public CartItem() {}

        public CartItem(Long productId, String productName, Double price, Integer quantity) {
            this.productId = productId;
            this.productName = productName;
            this.price = price;
            this.quantity = quantity;
        }

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }

        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }

        public Double getPrice() { return price; }
        public void setPrice(Double price) { this.price = price; }

        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }

        public Double getTotal() { return price * quantity; }
    }

    @PostConstruct
    public void init() {
        userCarts = new ConcurrentHashMap<>();
    }

    public void addToCart(String sessionId, Long productId, Integer quantity) {
        Product product = productService.getProductById(productId)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado"));

        List<CartItem> cart = userCarts.getOrDefault(sessionId, new ArrayList<>());

        boolean found = false;
        for (CartItem item : cart) {
            if (item.getProductId().equals(productId)) {
                item.setQuantity(item.getQuantity() + quantity);
                found = true;
                break;
            }
        }

        if (!found) {
            cart.add(new CartItem(productId, product.getName(), product.getPrice(), quantity));
        }

        userCarts.put(sessionId, cart);
    }

    public List<CartItem> getCart(String sessionId) {
        return userCarts.getOrDefault(sessionId, new ArrayList<>());
    }

    public void updateQuantity(String sessionId, Long productId, Integer quantity) {
        List<CartItem> cart = userCarts.get(sessionId);
        if (cart != null) {
            for (CartItem item : cart) {
                if (item.getProductId().equals(productId)) {
                    item.setQuantity(quantity);
                    break;
                }
            }
        }
    }

    public void removeFromCart(String sessionId, Long productId) {
        List<CartItem> cart = userCarts.get(sessionId);
        if (cart != null) {
            cart.removeIf(item -> item.getProductId().equals(productId));
        }
    }

    public void clearCart(String sessionId) {
        userCarts.remove(sessionId);
    }

    public Double getTotal(String sessionId) {
        List<CartItem> cart = userCarts.getOrDefault(sessionId, new ArrayList<>());
        return cart.stream()
                .mapToDouble(CartItem::getTotal)
                .sum();
    }
}