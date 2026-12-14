package com.beautigo.order.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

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
	private final WebClient webClient;

	@Override
	public Orders createOrder(Orders order) {

		// 1. WebClient Call to Users Service (Port 8082) - Synchronous via .block()
		UsersDTO user = webClient.get()
				.uri("http://localhost:8082/customers/{id}", order.getUserId())
				.retrieve()
				.bodyToMono(UsersDTO.class)
				.block();

		if (user == null) {
			throw new RuntimeException("Customer not found with ID: " + order.getUserId());
		}

		// 2. WebClient Call to Customer (Beautician) Service (Port 8081) - Synchronous via .block()
		BeauticianDTO beautician = webClient.get()
				.uri("http://localhost:8081/beautician/{id}", order.getBeauticianId())
				.retrieve()
				.bodyToMono(BeauticianDTO.class)
				.block();

		if (beautician == null) {
			throw new RuntimeException("Beautician not found with ID: " + order.getBeauticianId());
		}

		DesignDTO design = webClient.get()
				.uri("http://localhost:8081/beautician/design/design/{id}", order.getDesignId())
				.retrieve()
				.bodyToMono(DesignDTO.class)
				.block();

		if (design == null) {
			throw new RuntimeException("Design not found with ID: " + order.getDesignId());
		}

		// 3. Set the verified price from design & status and save order
		order.setPrice(design.getPrice());
		order.setStatus(OrderStatus.CREATED);
		Orders savedOrder = orderRepository.save(order);

		// 4. WebClient Call to Notification Service (Port 8083) - Asynchronous (Non-blocking via .subscribe())
		NotificationRequest notification = new NotificationRequest(
				savedOrder.getId(),
				user.getId(),
				user.getEmail(),
				beautician.getId(),
				beautician.getEmail()
		);

		webClient.post()
				.uri("http://localhost:8083/notification/order-confirmed")
				.bodyValue(notification)
				.retrieve()
				.bodyToMono(String.class)
				.subscribe(
						response -> System.out.println("Notification sent successfully: " + response),
						error -> System.err.println("Failed to send notification: " + error.getMessage())
				);

		return savedOrder;
	}

	@Override
	public Orders getOrderById(Long id) {
		return orderRepository.findById(id).orElse(null);
	}
}
