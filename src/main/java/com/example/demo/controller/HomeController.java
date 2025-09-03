package com.example.demo.controller;


import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.Optional;

@Controller
public class HomeController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/home")
    public String home(Model model, Principal principal) {
        Optional<User> optionalUser = userRepository.findByUsernameFetchTeamsAndMembers(principal.getName());
        if (optionalUser.isEmpty()) {
            throw new UsernameNotFoundException("Utente non trovato");
        }
        User user = optionalUser.get();
        model.addAttribute("user", user);
        return "home";
    }
}
