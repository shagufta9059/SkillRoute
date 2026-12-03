package com.Blogging.BloggingProject.BlogRepo;


import org.springframework.data.jpa.repository.JpaRepository;

import com.Blogging.BloggingProject.model.Post;

import java.util.List;

public interface BlogRepo extends JpaRepository<Post, Integer>{
    List<Post> findByUser_UsernameOrderByIdDesc(String username);

}
