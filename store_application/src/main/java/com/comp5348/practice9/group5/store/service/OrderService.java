package com.comp5348.practice9.group5.store.service;

import com.comp5348.practice9.group5.store.dto.InventoryTransactionDTO;
import com.comp5348.practice9.group5.store.dto.OrderDTO;
import com.comp5348.practice9.group5.store.model.DeliveryStatus;
import com.comp5348.practice9.group5.store.model.Inventory;
import com.comp5348.practice9.group5.store.model.Order;
import com.comp5348.practice9.group5.store.model.Product;
import com.comp5348.practice9.group5.store.model.User;
import com.comp5348.practice9.group5.store.repository.InventoryRepository;
import com.comp5348.practice9.group5.store.repository.OrderRepository;
import com.comp5348.practice9.group5.store.repository.ProductRepository;
import com.comp5348.practice9.group5.store.repository.UserRepository;
import com.comp5348.practice9.group5.store.util.ServiceResult;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final InventoryTransactionService inventoryTransactionService;

    public OrderService(OrderRepository orderRepository,
                        UserRepository userRepository,
                        ProductRepository productRepository,
                        InventoryRepository inventoryRepository,
                        InventoryTransactionService inventoryTransactionService) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
        this.inventoryTransactionService = inventoryTransactionService;
    }

    @Transactional
    public ServiceResult<List<OrderDTO>> getAllOrdersInfo(Long userId) {
        if (!userRepository.existsById(userId)) {
            return ServiceResult.failure("User not found");
        }

        List<Order> orders = orderRepository.findAllByUser_Id(userId);
        List<OrderDTO> orderDTOs = orders.stream().map(order -> new OrderDTO(order, true)).toList();
        return ServiceResult.success(orderDTOs);
    }

    @Transactional
    public ServiceResult<OrderDTO> getOrderInfo(Long userId, Long orderId) {
        Optional<User> userOptional = userRepository.findById(userId);
        Optional<Order> orderOptional = orderRepository.findById(orderId);

        if (userOptional.isEmpty()) {
            return ServiceResult.failure("User not found");
        }
        if (orderOptional.isEmpty()) {
            return ServiceResult.failure("Order not found");
        }

        User user = userOptional.get();
        Order order = orderOptional.get();
        if (!order.getUser().equals(user)) {
            return ServiceResult.failure("Forbidden");
        }

        return ServiceResult.success(new OrderDTO(order, true));
    }

    @Transactional
    public ServiceResult<OrderDTO> createOrder(Long userId, Long productId, int quantity) {
        Optional<User> userOptional = userRepository.findById(userId);
        Optional<Product> productOptional = productRepository.findById(productId);

        if (userOptional.isEmpty()) {
            return ServiceResult.failure("User not found");
        }
        if (productOptional.isEmpty()) {
            return ServiceResult.failure("Product not found");
        }

        User user = userOptional.get();
        Product product = productOptional.get();
        List<Inventory> inventories = inventoryRepository.findByProductId(productId);
        int totalQuantity = inventories.stream().mapToInt(Inventory::getQuantity).sum();
        if (totalQuantity < quantity) {
            return ServiceResult.failure("Inventories are not enough");
        }

        Order order = new Order(new Date(), quantity, user, product);
        orderRepository.save(order);

        ServiceResult<List<InventoryTransactionDTO>> consolidationResult = inventoryTransactionService.launchConsolidation(userId, order.getId());
        if (!consolidationResult.isSuccess()) {
            return ServiceResult.failure(consolidationResult.getErrorMessage());
        }

        return ServiceResult.success(new OrderDTO(order, true));
    }

    @Transactional
    public ServiceResult<OrderDTO> updateOrder(Long orderId, Integer deliveryStatus) {
        Optional<Order> orderOptional = orderRepository.findById(orderId);
        if (orderOptional.isEmpty()) {
            return ServiceResult.failure("Order not found");
        }

        Order order = orderOptional.get();
        order.setDeliveryStatus(DeliveryStatus.values()[deliveryStatus]);
        orderRepository.save(order);
        return ServiceResult.success(new OrderDTO(order, true));
    }
}
