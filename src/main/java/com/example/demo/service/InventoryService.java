package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.InventoryEvent;
import com.example.demo.dto.OrderCreatedEvent;
import com.example.demo.dto.OrderItemDto;
import com.example.demo.entity.Inventory;
import com.example.demo.repository.InventoryRepository;

@Service
public class InventoryService {

	@Autowired
	InventoryRepository inventoryRepository;

	@Autowired
	private KafkaTemplate<String, Object> kafkaTemplate;

	private static final String INVENTORY_TOPIC = "inventory-events-topic";

	@Transactional
	public void processOrderInventory(OrderCreatedEvent event) {
		Long orderId = event.getOrderId();
		try {
			for (OrderItemDto item : event.getItems()) {
				Long productId = item.getProductId();
				Integer quantity = item.getQuantity();

				Inventory inventory = inventoryRepository.findByProductId(productId);

				if (inventory == null || inventory.getQuantity() < quantity) {
					throw new RuntimeException("Insufficient stock for product : " + productId);
				}

				inventory.setQuantity(inventory.getQuantity() - quantity);
				inventoryRepository.save(inventory);
			}

			InventoryEvent successEvent = new InventoryEvent(orderId, "ALLOCATED", "Stock reserved successfully");
			kafkaTemplate.send(INVENTORY_TOPIC, successEvent);
			System.out.println("Published ALLOCATED event for Order: " + orderId);

		} catch (Exception e) {
			InventoryEvent failedEvent = new InventoryEvent(orderId, "FAILED", e.getMessage());
			kafkaTemplate.send(INVENTORY_TOPIC, failedEvent);
			System.out.println("Published FAILED event for Order: " + orderId + " Reason: " + e.getMessage());
		}
	}

}
