package com.projectfood.service;



import com.projectfood.entity.User;

public interface UserService {
    User register(User u);
    User login(String name, String password);
	User findByUsername(String name);
	
}
