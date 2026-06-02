package com.deliverydispatch.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaController {

    @GetMapping(value = {"/track/{token}", "/checkpoint/{token}", "/app", "/settings"})
    public String app() {
        return "forward:/index.html";
    }
}
