package com.example.demo.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {

	@Autowired
	private JwtUtil jwtutil;

	@Autowired
	private CustomUserDetailsService service;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		// TODO Auto-generated method stub
		String authHeader = request.getHeader("Authorization");

		String token = null;
		String uname = null;

		if (authHeader != null && authHeader.startsWith("Bearer")) {

			token = authHeader.substring(7);
			try {
				uname = jwtutil.extractUsername(token);
			} catch (JwtException e) {
				// TODO: handle exception
//				e.printStackTrace();
				System.out.println("invalid token please relogin");
				response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
				response.setContentType("application/json");
				response.getWriter().write("{\"error\": \"Invalid or expired JWT token ...\"}");
				return;
			}

			if (uname != null && SecurityContextHolder.getContext().getAuthentication() == null) {
				UserDetails userDetails = service.loadUserByUsername(uname);

				if (jwtutil.validateToken(token, userDetails.getUsername())) {
					System.out.println("in validated" + userDetails.getAuthorities());
					UsernamePasswordAuthenticationToken aut = new UsernamePasswordAuthenticationToken(userDetails, null,
							userDetails.getAuthorities());
					aut.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

					SecurityContextHolder.getContext().setAuthentication(aut);

				} else {
					System.out.println(" not valid token");
				}
			}

		}

		filterChain.doFilter(request, response);
	}

}
