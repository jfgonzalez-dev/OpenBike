package dev.jfgonzalez.openbike.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@Controller
@RequestMapping("/")
public class MainController {
    @GetMapping("path")
    public String getIndex(@RequestParam String param) {
        return "index";
    }
}
