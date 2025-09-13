package com.projectfood.service;

//package com.fooddelivery.service.impl;

import com.projectfood.entity.User;
import com.projectfood.repository.UserRepository;

import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository repo;

    public UserServiceImpl(UserRepository repo) { this.repo = repo; }

    @Override public User register(User u) {
        if (repo.existsByName(u.getName())) throw new IllegalArgumentException("User exists");
        if (repo.existsByEmail(u.getEmail())) throw new IllegalArgumentException("Email exists");
        return repo.save(u);
    }

    @Override public User login(String name, String password) {
        return repo.findByNameAndPassword(name, password)
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
    }

	@Override
	public User findByUsername(String name) {
		// TODO Auto-generated method stub
		return null;
	}
}
