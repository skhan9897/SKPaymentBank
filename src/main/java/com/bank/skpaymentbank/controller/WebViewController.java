package com.bank.skpaymentbank.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebViewController {

    @GetMapping({"/", "/index", "/index.jsp"})
    public String indexPage() {
        return "index";
    }

    @GetMapping({"/admin", "/admin/dashboard"})
    public String adminPage() {
        return "index";
    }
}
