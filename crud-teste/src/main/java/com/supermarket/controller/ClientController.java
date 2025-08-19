package com.supermarket.controller;

import com.supermarket.model.Product;
import com.supermarket.service.ProductService;
import com.supermarket.service.ShoppingCartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/client")
public class ClientController {

    @Autowired
    private ProductService productService;

    @Autowired
    private ShoppingCartService shoppingCartService;

    private String getSessionId(HttpServletRequest request) {
        return request.getSession().getId();
    }

    @GetMapping("/products")
    public ResponseEntity<List<Product>> getProducts() {
        List<Product> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }

    @PostMapping("/cart/add")
    public ResponseEntity<String> addToCart(
            @RequestParam Long productId,
            @RequestParam Integer quantity,
            HttpServletRequest request) {

        shoppingCartService.addToCart(getSessionId(request), productId, quantity);
        return ResponseEntity.ok("Produto adicionado ao carrinho");
    }

    @GetMapping("/cart")
    public ResponseEntity<Map<String, Object>> getCart(HttpServletRequest request) {
        String sessionId = getSessionId(request);
        List<ShoppingCartService.CartItem> cartItems = shoppingCartService.getCart(sessionId);
        Double total = shoppingCartService.getTotal(sessionId);

        return ResponseEntity.ok(Map.of(
                "cartItems", cartItems,
                "total", total
        ));
    }

    @PostMapping("/cart/update")
    public ResponseEntity<String> updateCartItem(
            @RequestParam Long productId,
            @RequestParam Integer quantity,
            HttpServletRequest request) {

        shoppingCartService.updateQuantity(getSessionId(request), productId, quantity);
        return ResponseEntity.ok("Quantidade atualizada");
    }

    @PostMapping("/cart/remove")
    public ResponseEntity<String> removeFromCart(
            @RequestParam Long productId,
            HttpServletRequest request) {

        shoppingCartService.removeFromCart(getSessionId(request), productId);
        return ResponseEntity.ok("Produto removido do carrinho");
    }

    @PostMapping("/cart/checkout")
    public ResponseEntity<String> checkout(HttpServletRequest request) {
        shoppingCartService.clearCart(getSessionId(request));
        return ResponseEntity.ok("Compra finalizada com sucesso");
    }
}