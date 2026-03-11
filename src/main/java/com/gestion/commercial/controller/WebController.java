package com.gestion.commercial.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {

    @GetMapping("/")
    public String index() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }

    @GetMapping("/clients")
    public String clients() {
        return "clients/list";
    }

    @GetMapping("/produits")
    public String produits() {
        return "produits/list";
    }

    @GetMapping("/commandes")
    public String commandes() {
        return "commandes/list";
    }

    @GetMapping("/factures")
    public String factures() {
        return "factures/list";
    }
}
