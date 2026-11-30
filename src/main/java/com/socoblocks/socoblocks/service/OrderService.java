package com.socoblocks.socoblocks.service;

import com.socoblocks.socoblocks.dto.OrderResponse;
import com.socoblocks.socoblocks.exception.EmptyCartException;
import com.socoblocks.socoblocks.exception.OrderNotFoundException;
import com.socoblocks.socoblocks.exception.OutOfStockException;
import com.socoblocks.socoblocks.exception.ProductNotFoundException;
import com.socoblocks.socoblocks.mapper.BaseMapper;
import com.socoblocks.socoblocks.model.Cart;
import com.socoblocks.socoblocks.model.CartItem;
import com.socoblocks.socoblocks.model.Order;
import com.socoblocks.socoblocks.model.Product;
import com.socoblocks.socoblocks.repository.CartRepository;
import com.socoblocks.socoblocks.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final BaseMapper<Order, OrderResponse> orderMapper;

    // POST /api/coleccionista/ordenes
    @Transactional
    public OrderResponse checkout(String username) {
        Cart cart = cartRepository.findByUserUsername(username)
                .filter(c -> !c.getItems().isEmpty())
                .orElseThrow(EmptyCartException::new);

        Order order = new Order(cart.getUser());

        for (CartItem item : cart.getItems()) {
            Product product = item.getProduct();

            // Un set desactivado ya no se puede comprar
            if (!product.isActive()) {
                throw new ProductNotFoundException(product.getId());
            }
            // El stock pudo cambiar desde que se agregó al carrito
            if (item.getQuantity() > product.getStock()) {
                throw new OutOfStockException(product.getName(), product.getStock());
            }

            product.setStock(product.getStock() - item.getQuantity());
            order.addItem(product, item.getQuantity());   // copia el precio de HOY
        }

        Order saved = orderRepository.save(order);
        cart.clear();

        return orderMapper.mapEntityToDTO(saved);
    }

    // GET /api/coleccionista/ordenes
    public List<OrderResponse> listMine(String username) {
        return orderRepository.findByBuyerUsernameOrderByCreatedAtDesc(username)
                .stream()
                .map(orderMapper::mapEntityToDTO)
                .toList();
    }

    // GET /api/coleccionista/ordenes/{id}
    public OrderResponse getMine(String username, Long id) {
        return orderRepository.findByIdAndBuyerUsername(id, username)
                .map(orderMapper::mapEntityToDTO)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }
}