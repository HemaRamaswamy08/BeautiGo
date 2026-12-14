package com.beautigo.order.service.impl;

import org.springframework.stereotype.Service;

import com.beautigo.order.client.CustomerClient;
import com.beautigo.order.client.NotificationClient;
import com.beautigo.order.client.UserClient;
import com.beautigo.order.enums.OrderStatus;
import com.beautigo.order.model.BeauticianDTO;
import com.beautigo.order.model.DesignDTO;
import com.beautigo.order.model.NotificationRequest;
import com.beautigo.order.model.Orders;
import com.beautigo.order.model.UsersDTO;
import com.beautigo.order.repo.OrderRepository;
import com.beautigo.order.service.OrderService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class OrderServiceImpl implements OrderService {

	private final OrderRepository orderRepository;
	private final UserClient userClient;
	private final CustomerClient customerClient;
	private final NotificationClient notificationClient;

	@Override
	public Orders createOrder(Orders order) {

		// 1. Feign Call to Users Service (Port 8082)
		UsersDTO user = userClient.getUserById(order.getUserId());
		if (user == null) {
			throw new RuntimeException("Customer not found with ID: " + order.getUserId());
		}

		// 2. Feign Calls to Customer (Beautician & Design) Service (Port 8081)
		BeauticianDTO beautician = customerClient.getBeauticianById(order.getBeauticianId());
		if (beautician == null) {
			throw new RuntimeException("Beautician not found with ID: " + order.getBeauticianId());
		}

		DesignDTO design = customerClient.getDesignById(order.getDesignId());
		if (design == null) {
			throw new RuntimeException("Design not found with ID: " + order.getDesignId());
		}

		// 3. Set the verified price from design & status and save order
		order.setPrice(design.getPrice());
		order.setStatus(OrderStatus.CREATED);
		Orders savedOrder = orderRepository.save(order);

		// 4. Feign Call to Notification Service (Port 8083)
		NotificationRequest notification = new NotificationRequest(
				savedOrder.getId(),
				user.getId(),
				user.getEmail(),
				beautician.getId(),
				beautician.getEmail()
		);
		String response = notificationClient.sendOrderConfirmed(notification);
		System.out.println("Notification response: " + response);

		return savedOrder;
	}

	@Override
	public Orders getOrderById(Long id) {
		return orderRepository.findById(id).orElse(null);
	}
}
