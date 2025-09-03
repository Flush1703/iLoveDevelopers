package com.example.demo.service;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.security.Principal;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Service
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<User> getAllUsers(){
        return userRepository.findAll();
    }

    //Logger per debug
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        User user = userRepository.findByUsername(username)
                .or(() -> userRepository.findByEmail(username))
                .orElseThrow(() -> {
                    logger.warn("User not found with username or email: {}", username);
                    return new UsernameNotFoundException("User not found with username or email: " + username);
                });

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(), user.getPassword(), new ArrayList<>());
    }

    public void save(User user){
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setEmail(user.getEmail());
        user.setUsername(user.getUsername());
        userRepository.save(user);
    }

    public User getCurrentUser(Principal principal) {
        return userRepository.findByUsername(principal.getName())
                .or(() -> userRepository.findByEmail(principal.getName()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    //Recupero l'utente dall'oggetto Principal
    public User findUserForPrincipal(Principal principal) {
        return userRepository.findByUsername(principal.getName())
                .or(() -> userRepository.findByEmail(principal.getName()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }


    @Transactional
    public void updateUserProfile(Principal principal, String name, String email, MultipartFile photo) throws IOException {
        User user = findUserForPrincipal(principal);
        user.setName(name);
        user.setEmail(email);

        if (photo != null && !photo.isEmpty()) {
            String contentType = photo.getContentType();
            if (!"image/png".equalsIgnoreCase(contentType)) {
                throw new IllegalArgumentException("Formato immagine non valido. Solo PNG supportato.");
            }
            user.setProfilePhoto(photo.getBytes());
        }

        userRepository.save(user);
    }

    public String encoderPhotoForPrincipal(Principal principal){
        User user = findUserForPrincipal(principal);
        if (user.getProfilePhoto() != null) {
            String base64 = Base64.getEncoder().encodeToString(user.getProfilePhoto());
            return base64;
        }
        return null;
    }

    public String encoderPhotoForUser(User user){
        if (user.getProfilePhoto() != null) {
            String base64 = Base64.getEncoder().encodeToString(user.getProfilePhoto());
            return base64;
        }
        return null;
    }
}
