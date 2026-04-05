package com.example.demo.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderCreatedEvent {
	private Long orderId;
	private Long userId;
	private List<OrderItemDto> items;
	private Double totalAmount;
	private String status;
}
