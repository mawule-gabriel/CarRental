package com.crs.authservice.service;
import com.crs.authservice.entity.User;
import com.crs.authservice.entity.UserDetailsAdapter;
import com.crs.authservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class CustomUserDetailsService implements UserDetailsService {

    private  final UserRepository userRepository;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user= userRepository.findUserByEmail(username);


        if (user==null) {
             throw  new UsernameNotFoundException("user not found");
        }

        return   new UserDetailsAdapter(user);
    }
    }






