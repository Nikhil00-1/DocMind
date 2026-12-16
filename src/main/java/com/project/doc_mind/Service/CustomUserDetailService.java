package com.project.doc_mind.Service;

import com.project.doc_mind.entity.User;
import com.project.doc_mind.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.boot.models.annotations.spi.AttributeMarker;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomUserDetailService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        Optional<User> user=userRepository.findByUsername(username);

        return new CustomUserDetail(user.orElseThrow(()->new UsernameNotFoundException("Invalid username or password")));
    }
}
