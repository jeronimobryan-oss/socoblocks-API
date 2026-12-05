package com.socoblocks.socoblocks.mapper;

import com.socoblocks.socoblocks.dto.OrderItemResponse;
import com.socoblocks.socoblocks.dto.OrderResponse;
import com.socoblocks.socoblocks.model.Order;
import com.socoblocks.socoblocks.model.OrderItem;
import com.socoblocks.socoblocks.model.Product;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderMapper implements BaseMapper<Order, OrderResponse> {

    @Override
    public Order mapDtoToEntity(OrderResponse dto) {
        throw new UnsupportedOperationException("OrderMapper does not support DTO to entity conversion");
    }

    @Override
    public OrderResponse mapEntityToDTO(Order order) {
        return buildResponse(order, order.getItems(), order.getTotal());
    }

    // Vista del vendedor: solo sus líneas, y el total se calcula con ellas (nunca order.getTotal())
    public OrderResponse mapForSeller(Order order, String sellerUsername) {
        List<OrderItem> ownItems = order.getItems()
                .stream()
                .filter(item -> isSoldBy(item.getProduct(), sellerUsername))
                .toList();

        BigDecimal ownTotal = ownItems.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return buildResponse(order, ownItems, ownTotal);
    }

    // Los sets sin vendedor no pertenecen a nadie
    private boolean isSoldBy(Product product, String sellerUsername) {
        return product.getSeller() != null && product.getSeller().getUsername().equals(sellerUsername);
    }

    private OrderResponse buildResponse(Order order, List<OrderItem> orderItems, BigDecimal total) {
        List<OrderItemResponse> items = orderItems
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getId(),
                        item.getProduct().getId(),   // solo el id: no carga el set
                        item.getProductName(),       // snapshot
                        item.getUnitPrice(),         // snapshot (NO product.getPrice())
                        item.getQuantity(),
                        item.getSubtotal()))
                .toList();

        int totalItems = items.stream().mapToInt(OrderItemResponse::quantity).sum();

        return new OrderResponse(
                order.getId(),
                order.getBuyer().getUsername(),
                order.getStatus().name(),
                order.getCreatedAt(),
                items,
                totalItems,
                total);
    }
}