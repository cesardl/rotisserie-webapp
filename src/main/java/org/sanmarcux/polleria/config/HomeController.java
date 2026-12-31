package org.sanmarcux.polleria.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** The first page of each role. */
@Controller
class HomeController {

    @GetMapping("/")
    String home(HttpServletRequest request) {
        return request.isUserInRole("ADMIN") ? "redirect:/admin/dashboard.html" : "forward:/index.html";
    }
}
