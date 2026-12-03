package com.Blogging.BloggingProject.service;

import com.Blogging.BloggingProject.BlogRepo.BlogRepo;
import com.Blogging.BloggingProject.BlogRepo.UserRepo;
import com.Blogging.BloggingProject.model.Post;
import com.Blogging.BloggingProject.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PostServiceTest {

    private BlogRepo repo;
    private UserRepo userRepo;
    private PostService service;

    @BeforeEach
    void setup() {
        repo = mock(BlogRepo.class);
        userRepo = mock(UserRepo.class);

        service = new PostService(repo, userRepo);
    }

    private Post createOwnedPost() {
        User user = new User();
        user.setUsername("user1");

        Post post = new Post();
        post.setId(1);
        post.setTitle("Learning Java");
        post.setContent("Java collections");
        post.setUser(user);
        post.setAuthor("user1");

        when(repo.findById(1))
                .thenReturn(Optional.of(post));

        return post;
    }

    @Test
    void createsPostForAuthenticatedUser() {
        User user = new User();
        user.setUsername("user1");

        Post post = new Post();
        post.setId(99);
        post.setTitle("Learning Java");
        post.setAuthor("user2");

        when(userRepo.findByUsername("user1"))
                .thenReturn(Optional.of(user));

        service.createPost(post, "user1");

        assertEquals(0, post.getId());
        assertEquals(user, post.getUser());
        assertEquals("user1", post.getAuthor());

        verify(repo).save(post);
    }

    @Test
    void updatesOwnedPost() {
        Post existing = createOwnedPost();

        Post updated = new Post();
        updated.setId(1);
        updated.setTitle("Learning Spring Boot");
        updated.setContent("Building REST APIs");
        updated.setAuthor("user2");

        service.updatePost(updated, "user1");

        assertEquals("Learning Spring Boot",
                existing.getTitle());

        assertEquals("Building REST APIs",
                existing.getContent());

        assertEquals("user1", existing.getAuthor());
        assertEquals("user1",
                existing.getUser().getUsername());

        verify(repo).save(existing);
    }

    @Test
    void preventsUnauthorizedUpdate() {
        Post existing = createOwnedPost();

        Post updated = new Post();
        updated.setId(1);
        updated.setTitle("Unauthorized change");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.updatePost(updated, "user2")
        );

        assertEquals(403, exception.getStatusCode().value());
        assertEquals("Learning Java", existing.getTitle());

        verify(repo, never()).save(any(Post.class));
    }

    @Test
    void deletesOwnedPost() {
        Post post = createOwnedPost();

        service.deletePost(1, "user1");

        verify(repo).delete(post);
    }

    @Test
    void preventsUnauthorizedDeletion() {
        createOwnedPost();

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.deletePost(1, "user2")
        );

        assertEquals(403, exception.getStatusCode().value());

        verify(repo, never()).delete(any(Post.class));
    }

    @Test
    void preventsModificationOfUnownedPost() {
        Post post = new Post();
        post.setId(1);

        when(repo.findById(1))
                .thenReturn(Optional.of(post));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.deletePost(1, "user1")
        );

        assertEquals(403, exception.getStatusCode().value());

        verify(repo, never()).delete(any(Post.class));
    }
}