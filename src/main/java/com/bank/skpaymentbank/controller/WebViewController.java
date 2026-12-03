package com.bank.skpaymentbank.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebViewController {

    @GetMapping({"/"})
    public String indexPage() {
        return "redirect:/index.html";
    }

    @GetMapping({"/admin", "/admin/dashboard"})
    public String adminPage() {
        return "redirect:/index.html";
    }
}
