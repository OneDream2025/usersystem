package com.example.usersystem.service;

import com.example.usersystem.entity.User;
import com.example.usersystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        User user = userRepository.findByUsernameOrEmail(login, login)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + login));

        checkAndUnlockAccount(user);

        return user;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void checkAndUnlockAccount(User user) {
        if (!user.isAccountNonLocked() && user.getLockTime() != null) {
            if (user.getLockTime().plusMinutes(30).isBefore(LocalDateTime.now())) {
                userRepository.unlockAccount(user.getId());
                user.setAccountNonLocked(true);
                user.setFailedAttempts(0);
                user.setLockTime(null);
            }
        }
    }
}
