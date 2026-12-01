package com.socoblocks.socoblocks.mapper;

import com.socoblocks.socoblocks.dto.OrderItemResponse;
import com.socoblocks.socoblocks.dto.OrderResponse;
import com.socoblocks.socoblocks.model.Order;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderMapper implements BaseMapper<Order, OrderResponse> {

    @Override
    public Order mapDtoToEntity(OrderResponse dto) {
        throw new UnsupportedOperationException("OrderMapper does not support DTO to entity conversion");
    }

    @Override
    public OrderResponse mapEntityToDTO(Order order) {
        List<OrderItemResponse> items = order.getItems()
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
                order.getTotal());
    }
}