package com.fakenews.controller;

import com.fakenews.model.News;
import com.fakenews.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/news")
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"})
public class NewsController {
    
    @Autowired
    private NewsService newsService;
    
    @PostMapping("/detect")
    public ResponseEntity<News> detectFakeNews(@RequestBody News news) {
        News result = newsService.analyzeNews(news);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping
    public ResponseEntity<List<News>> getAllNews() {
        return ResponseEntity.ok(newsService.getAllNews());
    }
    
    @GetMapping("/recent")
    public ResponseEntity<List<News>> getRecentNews() {
        return ResponseEntity.ok(newsService.getRecentNews(10));
    }
}