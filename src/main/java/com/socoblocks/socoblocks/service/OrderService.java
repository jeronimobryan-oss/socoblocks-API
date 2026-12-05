package com.socoblocks.socoblocks.service;

import com.socoblocks.socoblocks.dto.OrderResponse;
import com.socoblocks.socoblocks.exception.EmptyCartException;
import com.socoblocks.socoblocks.exception.OrderNotFoundException;
import com.socoblocks.socoblocks.exception.OutOfStockException;
import com.socoblocks.socoblocks.exception.ProductNotFoundException;
import com.socoblocks.socoblocks.mapper.BaseMapper;
import com.socoblocks.socoblocks.mapper.OrderMapper;
import com.socoblocks.socoblocks.model.Cart;
import com.socoblocks.socoblocks.model.CartItem;
import com.socoblocks.socoblocks.model.Order;
import com.socoblocks.socoblocks.model.Product;
import com.socoblocks.socoblocks.repository.CartRepository;
import com.socoblocks.socoblocks.repository.OrderRepository;
import com.socoblocks.socoblocks.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final BaseMapper<Order, OrderResponse> orderMapper;
    private final OrderMapper sellerOrderMapper;

    // POST /api/coleccionista/ordenes
    @Transactional
    public OrderResponse checkout(String username) {
        Cart cart = cartRepository.findByUserUsername(username)
                .filter(c -> !c.getItems().isEmpty())
                .orElseThrow(EmptyCartException::new);

        Order order = new Order(cart.getUser());

        // Siempre en el mismo orden (por id de set) para evitar bloqueos
        List<CartItem> lines = cart.getItems()
                .stream()
                .sorted(Comparator.comparing((CartItem item) -> item.getProduct().getId()))
                .toList();

        for (CartItem item : lines) {
            Product product = item.getProduct();

            // Un set desactivado ya no se puede comprar
            if (!product.isActive()) {
                throw new ProductNotFoundException(product.getId());
            }

            // valida y descuenta en una sola operación
            if (productRepository.discountStock(product.getId(), item.getQuantity()) == 0) {
                throw new OutOfStockException(product.getName(),
                        productRepository.findStockById(product.getId()));
            }

            order.addItem(product, item.getQuantity());   // copia el precio de HOY
        }

        Order saved = orderRepository.save(order);
        cart.clear();

        return orderMapper.mapEntityToDTO(saved);
    }

    // GET /api/coleccionista/ordenes  (RF-015)
    @Transactional(readOnly = true)
    public List<OrderResponse> listMine(String username) {
        return orderRepository.findByBuyerUsernameOrderByCreatedAtDesc(username)
                .stream()
                .map(orderMapper::mapEntityToDTO)
                .toList();
    }

    // GET /api/coleccionista/ordenes/{id}  (RF-016)
    @Transactional(readOnly = true)
    public OrderResponse getMine(String username, Long id) {
        return orderRepository.findByIdAndBuyerUsername(id, username)
                .map(orderMapper::mapEntityToDTO)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    // GET /api/vendedor/ordenes
    @Transactional(readOnly = true)
    public List<OrderResponse> listForSeller(String username) {
        return orderRepository.findAllContainingSellerProducts(username)
                .stream()
                .map(order -> sellerOrderMapper.mapForSeller(order, username))
                .toList();
    }
}