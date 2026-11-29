package com.portfolio.ecommerce.user;

import com.portfolio.ecommerce.shared.exception.ConflictException;
import com.portfolio.ecommerce.shared.exception.NotFoundException;
import com.portfolio.ecommerce.user.dto.CreateUserRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class UserService {

	private final UserRepository userRepository;

	public UserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Transactional
	public User create(CreateUserRequest request) {
		String email = request.email().trim().toLowerCase(Locale.ROOT);
		if (userRepository.existsByEmail(email)) {
			throw new ConflictException("E-mail já cadastrado: " + email);
		}
		return userRepository.save(new User(request.name().trim(), email));
	}

	@Transactional(readOnly = true)
	public User findById(String id) {
		return userRepository.findById(id).orElseThrow(() -> new NotFoundException("Usuário", id));
	}

	@Transactional(readOnly = true)
	public List<User> findAll() {
		return userRepository.findAll();
	}

}
