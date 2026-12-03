package com.Blogging.BloggingProject.service;

import java.util.List;
import com.Blogging.BloggingProject.model.Post;
import com.Blogging.BloggingProject.model.User;
import org.springframework.stereotype.Service;
import com.Blogging.BloggingProject.BlogRepo.BlogRepo;
import com.Blogging.BloggingProject.BlogRepo.UserRepo;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostService {

    private final BlogRepo repo;
    private final UserRepo userRepo;

    public PostService(BlogRepo repo, UserRepo userRepo) {
        this.repo = repo;
        this.userRepo = userRepo;
    }

    public List<Post> getAllPosts() {
        return repo.findAll();
    }

    @Transactional
    public void deletePost(int id, String username) {

        Post post = getOwnedPost(id, username);

        repo.delete(post);
    }

    @Transactional(readOnly = true)
    public List<Post> getMyPosts(String username) {
        return repo.findByUser_UsernameOrderByIdDesc(username);
    }

    public void createPost(Post post, String username) {

        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        post.setId(0);
        post.setUser(user);
        post.setAuthor(user.getUsername());

        repo.save(post);
    }
    @Transactional
    public void updatePost(Post post, String username) {

        Post existingPost = getOwnedPost(post.getId(), username);

        existingPost.setTitle(post.getTitle());
        existingPost.setContent(post.getContent());

        repo.save(existingPost);
    }

    public Post getPostById(int id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Post not found"));
    }

    @Transactional(readOnly = true)
    public Post getOwnedPost(int id, String username) {

        Post post = getPostById(id);

        if (post.getUser() == null ||
                !post.getUser().getUsername().equals(username)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Access denied");
        }

        return post;
    }
}