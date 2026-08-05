package com.gti719.idperso.controller;

import com.gti719.idperso.service.AccountService;
import com.gti719.idperso.web.RegistrationForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class RegistrationController {

    private final AccountService accountService;

    public RegistrationController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/register")
    public String registrationForm(Model model) {
        model.addAttribute("registrationForm", new RegistrationForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute RegistrationForm registrationForm,
                           BindingResult bindingResult) {
        if (!registrationForm.getPassword()
                .equals(registrationForm.getPasswordConfirmation())) {
            bindingResult.rejectValue("passwordConfirmation", "different",
                    "Les deux mots de passe doivent être identiques.");
        }

        if (accountService.emailAlreadyUsed(registrationForm.getEmail())) {
            bindingResult.rejectValue("email", "already-used",
                    "Ce courriel est déjà utilisé.");
        }

        if (bindingResult.hasErrors()) {
            return "register";
        }

        accountService.register(registrationForm);
        return "redirect:/login?registered";
    }
}
