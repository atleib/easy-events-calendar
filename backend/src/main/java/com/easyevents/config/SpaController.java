package com.easyevents.config;

import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * When the Angular build is bundled into /static, a browser refresh on /calendar
 * must return index.html so Angular's router can take over.
 */
@Controller
public class SpaController {

    @GetMapping({"/login", "/register", "/calendar", "/events", "/events/new"})
    public String forwardToApp() {
        return "forward:/index.html";
    }

    @GetMapping("/api/health")
    @ResponseBody
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}
