package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.AuthRequest;
import com.example.demo.model.User;
import com.example.demo.security.CustomUserDetailsService;
import com.example.demo.security.JwtUtil;

@RestController
@RequestMapping("/auth")
public class AuthController {

	@Autowired
	private AuthenticationManager authManager;

	@Autowired
	private JwtUtil jwtutil;

	@Autowired
	private CustomUserDetailsService userDetailService;

	@PostMapping("/login")
	public String login(@RequestBody AuthRequest req) throws Exception {
		System.out.println(" in the login " + req.getUsername());
		// authManager.authenticate(new
		// UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));

		UserDetails userDetails = userDetailService.loadUserByUsername(req.getUsername());

		System.out.println("name " + userDetails.getUsername());
		return jwtutil.generateToken(userDetails.getUsername());

//		return ResponseEntity.ok(jwtutil.generateToken(userDetails.getUsername()));

	}

}
