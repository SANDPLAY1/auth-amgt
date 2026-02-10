package com.example.authamgt.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class HomeController {

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        model.addAttribute("message", "欢迎来到认证管理系统！");
        return "home";
    }

    @GetMapping("/upload")
    public String uploadPage() {
        return "file-upload";
    }

    @GetMapping("/health")
    @ResponseBody
    public String healthCheck() {
        return "System is running!";
    }

    @GetMapping("/api/info")
    @ResponseBody
    public Object apiInfo() {
        return new Info("Authentication Management System", "1.0", "Running");
    }

    // Inner class for API response
    public static class Info {
        private String name;
        private String version;
        private String status;

        public Info(String name, String version, String status) {
            this.name = name;
            this.version = version;
            this.status = status;
        }

        // Getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getVersion() { return version; }
        public void setVersion(String version) { this.version = version; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }
}