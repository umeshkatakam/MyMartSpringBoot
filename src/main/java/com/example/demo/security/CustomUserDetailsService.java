package com.example.demo.security;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

	@Autowired
	private UserRepository userRepository;

	@Override
	public UserDetails loadUserByUsername(String uname) throws UsernameNotFoundException {
		System.out.println("user name " + uname);
		User user = userRepository.findByName(uname).orElseThrow(() -> new UsernameNotFoundException("User not found"));
		System.out.println("email " + user.getEmail());
		return new CustomeUserDetails(user);
	}
}
