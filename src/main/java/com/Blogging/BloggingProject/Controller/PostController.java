package com.Blogging.BloggingProject.Controller;

import com.Blogging.BloggingProject.service.PostService;
import com.Blogging.BloggingProject.model.Post;
import org.springframework.context.annotation.Profile;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.security.Principal;

@Controller
@Profile("!prod")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping("/")
    public String viewHome(Model model, Principal principal) {
        model.addAttribute("listPosts", postService.getMyPosts(principal.getName()));
        model.addAttribute("currentUsername", principal.getName());
        return "index";
    }

    @GetMapping("/new")
    public String addPost(Model model, Principal principal) {

        Post post = new Post();
        post.setAuthor(principal.getName());

        model.addAttribute("post", post);
        return "new_Post";
    }

    @PostMapping("/save")
    public String savePost(
            @Valid @ModelAttribute("post") Post post,
            BindingResult result,
            Principal principal) {

        if (result.hasErrors()) {
            return "new_Post";
        }

        postService.createPost(post, principal.getName());

        return "redirect:/";
    }

    @GetMapping("/edit/{id}")
    public String editPost(@PathVariable int id,
                           Model model,
                           Principal principal) {

        model.addAttribute("post",
                postService.getOwnedPost(id, principal.getName()));

        return "edit_post";
    }
    @PostMapping("/update")
    public String updatePost(
            @Valid @ModelAttribute("post") Post post,
            BindingResult result,
            Principal principal) {

        postService.getOwnedPost(post.getId(), principal.getName());

        if (result.hasErrors()) {
            return "edit_post";
        }

        postService.updatePost(post, principal.getName());

        return "redirect:/";
    }

    @PostMapping("/delete/{id}")
    public String deletePost(@PathVariable int id,
                             Principal principal) {

        postService.deletePost(id, principal.getName());

        return "redirect:/";
    }
}