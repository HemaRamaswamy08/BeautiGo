package com.beautigo.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.beautigo.order.model.UsersDTO;

@FeignClient(name = "users-service", url = "http://localhost:8082")
public interface UserClient {

	@GetMapping("/customers/{id}")
	UsersDTO getUserById(@PathVariable("id") Long id);
}
