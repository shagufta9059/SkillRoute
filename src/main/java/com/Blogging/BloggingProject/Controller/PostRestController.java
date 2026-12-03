package com.Blogging.BloggingProject.Controller;

import com.Blogging.BloggingProject.model.Post;
import com.Blogging.BloggingProject.service.PostService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/posts")
public class PostRestController {

    private final PostService postService;

    public PostRestController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public List<Map<String, Object>> getPosts(
            Principal principal) {

        return postService.getMyPosts(principal.getName())
                .stream()
                .map(post -> toResponse(post, principal.getName()))
                .toList();
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createPost(
            @Valid @RequestBody PostRequest request,
            Principal principal) {

        Post post = new Post();

        post.setTitle(request.title());
        post.setContent(request.content());

        postService.createPost(post, principal.getName());
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updatePost(
            @PathVariable int id,
            @Valid @RequestBody PostRequest request,
            Principal principal) {

        Post post = new Post();

        post.setId(id);
        post.setTitle(request.title());
        post.setContent(request.content());

        postService.updatePost(post, principal.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePost(
            @PathVariable int id,
            Principal principal) {

        postService.deletePost(id, principal.getName());
    }



    private Map<String, Object> toResponse(
            Post post, String username) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("id", post.getId());
        response.put("title", post.getTitle());
        response.put("content", post.getContent());
        response.put("author", post.getAuthor());

        response.put("editable",
                post.getUser() != null &&
                        post.getUser().getUsername().equals(username));

        return response;
    }

    public record PostRequest(
            @NotBlank @Size(max = 150) String title,
            @NotBlank @Size(max = 20000) String content) {
    }
}