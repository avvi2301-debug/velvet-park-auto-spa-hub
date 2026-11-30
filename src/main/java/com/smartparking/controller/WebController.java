package com.smartparking.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("appName", "Smart Reservation Parking & Vehicle Service System");
        model.addAttribute("authors", "Surbhi Kokate & Avanti Bitla");
        return "index";
    }
}
