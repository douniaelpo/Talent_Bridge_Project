package com.talentbridge.controller.web;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(basePackages = "com.talentbridge.controller.web")
public class WebControllerAdvice {

    @ModelAttribute("emailConnecte")
    public String emailConnecte() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return null;
        }
        return auth.getName();
    }



    @ModelAttribute("roleConnecte")
    public String roleConnecte() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return null;
        }
        for (GrantedAuthority authority : auth.getAuthorities()) {
            if (authority.getAuthority().startsWith("ROLE_")) {
                return authority.getAuthority().substring(5);
            }
        }
        return null;
    }



    @ExceptionHandler(RuntimeException.class)
    public String erreur(RuntimeException exception, Model model) {
        model.addAttribute("message", exception.getMessage());
        model.addAttribute("emailConnecte", emailConnecte());
        model.addAttribute("roleConnecte", roleConnecte());
        return "erreur";
    }
}
