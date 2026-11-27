package com.primegym.controller;

import com.primegym.repository.PlanRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@Controller
public class AuthController {
    private final PlanRepository planes;

    public AuthController(PlanRepository planes) {
        this.planes = planes;
    }

    @GetMapping("/")
    String inicio(Model model) {
        model.addAttribute("planes", planes.findByActivoTrueOrderByNombreAsc());
        return "index";
    }

    @GetMapping("/login")
    String login() {
        return "auth/login";
    }

    @RequestMapping(value = "/acceso-denegado", method = {RequestMethod.GET, RequestMethod.POST})
    String denegado() {
        return "errors/403";
    }
}
