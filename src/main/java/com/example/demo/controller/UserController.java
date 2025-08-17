package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/user")
public class UserController {

	@Autowired
	private UserRepository repo;
	@Autowired
	private PasswordEncoder passwordEncoder;

	@PostMapping("/register")
	public User register(@RequestBody User user) {
		user.setPassword(passwordEncoder.encode(user.getPassword()));

		return repo.save(user);
	}

	@GetMapping("/all")
	public List<User> all() {
		System.out.println(" in the user controller");
			int x = 10 / 0;
		 

		return repo.findAll();
	}

	@GetMapping("/get")
	public Optional<User> get() {
		return repo.findByName("Umesh123");
	}
}
