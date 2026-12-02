package ro.upt.cafe.command.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.upt.cafe.command.service.OrderCommandService;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderCommandService orderService;

    public OrderController(OrderCommandService orderService) {
        this.orderService = orderService;
    }

    public record OrderResponse(
        String orderId,
        String cafeId,
        String menuItemId,
        int quantity,
        String status
) {}

    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(
            @RequestParam String cafeId,
            @RequestParam String menuItemId,
            @RequestParam(defaultValue = "1") int quantity) {
        
        String orderId = orderService.placeOrder(cafeId, menuItemId, quantity);
        OrderResponse response = new OrderResponse(orderId, cafeId, menuItemId, quantity, "PLACED");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}