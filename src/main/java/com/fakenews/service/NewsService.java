package com.fakenews.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fakenews.model.News;
import com.fakenews.repository.NewsRepository;

@Service
public class NewsService {
    
    @Autowired
    private NewsRepository newsRepository;
    
    public News analyzeNews(News news) {
        // Simulate advanced AI analysis
        double aiScore = calculateAIScore(news.getTitle(), news.getContent());
        
        // Set analysis results
        news.setConfidenceScore(aiScore);
        news.setAnalyzedAt(LocalDateTime.now());
        
        // Determine status based on AI confidence
        if (aiScore >= 0.75) {
            news.setStatus(News.NewsStatus.REAL);
        } else if (aiScore <= 0.35) {
            news.setStatus(News.NewsStatus.FAKE);
        } else {
            news.setStatus(News.NewsStatus.UNCERTAIN);
        }
        
        // Save to database
        return newsRepository.save(news);
    }
    
    private double calculateAIScore(String title, String content) {
        Random random = new Random();
        
        // Heuristic analysis
        double titleScore = analyzeTitle(title);
        double contentScore = analyzeContent(content);
        double randomFactor = random.nextDouble() * 0.2; // ML variance
        
        // Weighted average
        double finalScore = (titleScore * 0.3) + (contentScore * 0.5) + randomFactor;
        
        // Clamp between 0-1
        return Math.max(0.0, Math.min(1.0, finalScore));
    }
    
    private double analyzeTitle(String title) {
        if (title == null) return 0.5;
        
        String lowerTitle = title.toLowerCase();
        int length = title.length();
        
        // Suspicious keywords reduce score
        if (lowerTitle.contains("breaking") || lowerTitle.contains("shocking")) {
            return 0.4;
        }
        
        // Long titles more credible
        return length > 50 ? 0.7 : 0.6;
    }
    
    private double analyzeContent(String content) {
        if (content == null) return 0.5;
        
        int length = content.length();
        int sentences = content.split("[.!?]").length;
        
        // Quality heuristics
        double lengthScore = length > 500 ? 0.8 : (length > 200 ? 0.6 : 0.3);
        double sentenceScore = sentences > 5 ? 0.7 : 0.4;
        
        return (lengthScore + sentenceScore) / 2.0;
    }
    
    public List<News> getAllNews() {
        return newsRepository.findAll();
    }
    
    public Optional<News> getNewsById(Long id) {
        return newsRepository.findById(id);
    }
    
    public List<News> getRecentNews(int limit) {
        return newsRepository.findAll().stream()
                .sorted((a, b) -> b.getAnalyzedAt().compareTo(a.getAnalyzedAt()))
                .limit(limit)
                .toList();
    }
}