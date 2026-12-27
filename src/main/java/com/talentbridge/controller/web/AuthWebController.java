package com.talentbridge.controller.web;

import com.talentbridge.dto.InscriptionDTO;
import com.talentbridge.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class AuthWebController {

    private final AuthService authService;



    @GetMapping("/login")
    public String login() {
        return "login";
    }



    @GetMapping("/inscription")
    public String inscription(Model model) {
        model.addAttribute("inscription", new InscriptionDTO());
        return "inscription";
    }



    @PostMapping("/inscription")
    public String inscrire(@Valid @ModelAttribute("inscription") InscriptionDTO inscription,
                           BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "inscription";
        }

        try {
            authService.inscrire(inscription);
        } catch (RuntimeException e) {
            model.addAttribute("erreur", e.getMessage());
            return "inscription";
        }

        return "redirect:/login?inscrit";
    }
}
