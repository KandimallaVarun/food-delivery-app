package com.fooddelivery.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.fooddelivery.dto.AuthResponse;
import com.fooddelivery.dto.LoginRequest;
import com.fooddelivery.dto.RegisterRequest;
import com.fooddelivery.entity.Role;
import com.fooddelivery.entity.User;
import com.fooddelivery.repository.UserRepository;
import com.fooddelivery.security.CustomUserDetailsService;
import com.fooddelivery.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {
	
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final CustomUserDetailsService customUserDetailsService;
	
	public AuthResponse register(RegisterRequest request) {
		
		if(userRepository.existsByEmail(request.getEmail())) {
			throw new RuntimeException("Email already registered");
		}
		
		User user = new User().builder()
				.name(request.getName())
				.email(request.getEmail())
				.password(passwordEncoder.encode(request.getPassword()))
				.phone(request.getPhone())
				.role(Role.CUSTOMER)
				.build();
		
		User savedUser = userRepository.save(user);
		
		UserDetails userDetails = customUserDetailsService.loadUserByUsername(savedUser.getEmail());
		
		String token = jwtService.generateToken(userDetails, savedUser.getRole().name());
		
		return AuthResponse.builder()
				.message("Registration successful")
				.token(token)
				.userId(savedUser.getId())
				.name(savedUser.getName())
				.email(savedUser.getEmail())
				.role(savedUser.getRole().name())
				.build();
		
	}
	
	public AuthResponse login(LoginRequest request) {

        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(),
                user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        UserDetails userDetails = customUserDetailsService
                .loadUserByUsername(request.getEmail());

        String token = jwtService.generateToken(userDetails,
                user.getRole().name());

        return AuthResponse.builder()
                .message("Login successful")
                .token(token)
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }

}
