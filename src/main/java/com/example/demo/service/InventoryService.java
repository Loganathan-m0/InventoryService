package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.entity.Inventory;
import com.example.demo.repository.InventoryRepository;

@Service
public class InventoryService {

	@Autowired
	InventoryRepository inventoryRepository;
	
	public void reduceStock(Long productId, Integer quantity) {
		Inventory inventory = inventoryRepository.findByProductId(productId);
		if(inventory.getQuantity() < quantity) {
			throw new RuntimeException("Insufficient stock for product : " + productId);
		}
		inventory.setQuantity(inventory.getQuantity() - quantity);
		inventoryRepository.save(inventory);
	}
}
