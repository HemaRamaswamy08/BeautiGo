package com.beautigo.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.beautigo.order.model.BeauticianDTO;
import com.beautigo.order.model.DesignDTO;

@FeignClient(name = "customer-service", url = "http://localhost:8081")
public interface CustomerClient {

	@GetMapping("/beautician/{id}")
	BeauticianDTO getBeauticianById(@PathVariable("id") Long id);

	@GetMapping("/beautician/design/design/{id}")
	DesignDTO getDesignById(@PathVariable("id") Long id);
}
