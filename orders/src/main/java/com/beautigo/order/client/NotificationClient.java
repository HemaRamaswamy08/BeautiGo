package com.beautigo.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.beautigo.order.model.NotificationRequest;

@FeignClient(name = "notification-service", url = "http://localhost:8083")
public interface NotificationClient {

	@PostMapping("/notification/order-confirmed")
	String sendOrderConfirmed(@RequestBody NotificationRequest request);
}
