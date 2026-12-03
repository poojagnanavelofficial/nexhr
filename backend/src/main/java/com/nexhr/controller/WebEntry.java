package com.nexhr.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class WebEntry {
    @GetMapping({"/","/login","/register","/recovery"}) public String index(){return "forward:/index.html";}
    @GetMapping("/health") @ResponseBody public String health(){return "ready";}
}
