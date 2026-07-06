package com.manoj.ars.secure.services;

import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.manoj.ars.entity.User;
import com.manoj.ars.repository.UserRepository;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    UserRepository userrepo;


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<User> optional = userrepo.findByUsername(username);

        if(!optional.isPresent())
            throw new NoSuchElementException("User not exists "+username);

        User user = optional.get();

        return new UserDetailsImpl(user);
    }

}

