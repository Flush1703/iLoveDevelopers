package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.security.Principal;
import java.util.Base64;

@Controller
public class ProfileController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @GetMapping("/profile/{username}")
    public String showProfile(@PathVariable String username, Model model){
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("user", user);
        model.addAttribute("base64Photo", userService.encoderPhotoForUser(user));
        return "profile";
    }

    @PostMapping("/profile/upload-photo")
    public String uploadPhoto(@RequestParam("photo") MultipartFile photo, Principal principal) throws IOException {
        User user = userService.findUserForPrincipal(principal);
        if (!photo.isEmpty()) {
            user.setProfilePhoto(photo.getBytes());
            userService.save(user);
        }
        return "redirect:/profile";
    }

    @GetMapping("/my-profile")
    public String showMyProfile(Model model, Principal principal) {
        User user = userService.findUserForPrincipal(principal);
        model.addAttribute("user", user);
        model.addAttribute("base64Photo", userService.encoderPhotoForPrincipal(principal));
        return "my-profile";
    }

    @PostMapping("/my-profile/update")
    public String updateProfile(@RequestParam String name,
                                @RequestParam String email,
                                @RequestParam(value = "photo", required = false) MultipartFile photo,
                                Principal principal) {
        if (!photo.isEmpty()) {
            if (!"image/png".equals(photo.getContentType())) {
                throw new IllegalArgumentException("Solo immagini PNG sono supportate.");
            }
        }
        try {
            userService.updateUserProfile(principal, name, email, photo);
            return "redirect:/my-profile";
        } catch (Exception e) {
            e.printStackTrace();
            return "error";
        }
    }
}
