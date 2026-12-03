package com.Blogging.BloggingProject.Controller;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@Profile("prod")
public class SpaController {

    @GetMapping({
            "/",
            "/login",
            "/register",
            "/verify-email",
            "/resend-verification",
            "/dashboard",
            "/goals",
            "/goals/{id}",
            "/goals/{goalId}/mistakes",
            "/practice",
            "/practice/topics/{topicId}",
            "/revisions",
            "/journal"
    })
    public String serveReact() {
        return "forward:/index.html";
    }
}