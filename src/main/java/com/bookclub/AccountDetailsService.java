package com.bookclub;

import com.bookclub.entity.User;
import com.bookclub.repository.UserRepository;
import com.bookclub.service.UserService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

@SuppressWarnings("NullableProblems")
@Service
@RequiredArgsConstructor
public class AccountDetailsService implements UserDetailsService {
	private final UserRepository accounts;
	private final UserService service;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User a = accounts.findByEmail(username);
		if (a == null) throw new UsernameNotFoundException("Invalid username");
		return new CustomUserDetails(service, a.getId());
	}
}
