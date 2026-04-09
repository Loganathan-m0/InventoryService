package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.example.demo.dto.OrderCreatedEvent;
import com.example.demo.dto.OrderItemDto;

@Service
public class OrderCreatedConsumer {

	@Autowired
	private InventoryService inventoryService;

	@KafkaListener(topics = "order-created-topic", groupId = "inventory-group")
	public void consume(OrderCreatedEvent event) {

		if (event == null || event.getItems() == null) {
			System.out.println("Received empty or incomplete OrderCreatedEvent");
			return;
		}

		inventoryService.processOrderInventory(event);
//		for(OrderItemDto item : event.getItems()) {
//			Long productId = item.getProductId();
//			Integer quantity = item.getQuantity();
//			inventoryService.reduceStock(event.getOrderId(), productId, quantity);
//		}
	}
}
