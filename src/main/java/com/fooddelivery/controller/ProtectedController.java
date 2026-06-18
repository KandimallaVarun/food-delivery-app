package com.fooddelivery.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ProtectedController {
	
	@GetMapping("/protected-test1")
	public ResponseEntity<String> protectedTest1() {
		return ResponseEntity.ok("This is a protected endpoint!");
	}

}
