package com.example.samuraitravel.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.samuraitravel.entity.House;
import com.example.samuraitravel.entity.Review;
import com.example.samuraitravel.entity.User;
import com.example.samuraitravel.form.ReviewEditForm;
import com.example.samuraitravel.form.ReviewRegisterForm;
import com.example.samuraitravel.repository.ReviewRepository;

@Service
public class ReviewService {
	
	private ReviewRepository reviewRepository;
	
	public ReviewService(ReviewRepository reviewRepository) {
		this.reviewRepository=reviewRepository;
	}
	public Optional<Review> findReviewById(Integer id) {
		return reviewRepository.findById(id);
	}
	
	public List<Review> findTop6ReviewsByHouseOrderByCreatedAtDesc(House house){
		return reviewRepository.findTop6ByHouseOrderByCreatedAtDesc(house); 
	}
	
	public Optional<Review> findReviewByHouseAndUser(House house,User user) {
		return reviewRepository.findByHouseAndUser(house, user);
	}
	
	public Integer countReviewsByHouse(House house) {
		return reviewRepository.countByHouse(house);
	}
	
	public Page<Review> findReviewByHouseOrderCreatedAtDesc(House house,Pageable pageable){
		return reviewRepository.findByHouseOrderByCreatedAtDesc(house, pageable);
	}
	
	public Review createReview(ReviewRegisterForm reviewRegisterForm,House house,User user) {
		Review review=new Review();
		
		review.setHouse(house);
		review.setUser(user);
		review.setContent(reviewRegisterForm.getContent());
		review.setScore(reviewRegisterForm.getScore());
		
		review.setCreatedAt(LocalDateTime.now());
	    review.setUpdatedAt(LocalDateTime.now());
		return reviewRepository.save(review);
	}
	public Review updateReview(Integer id,ReviewEditForm reviewEditForm) {
		Review review=reviewRepository.findById(id).orElseThrow();
		
		review.setContent(reviewEditForm.getContent());
		review.setScore(reviewEditForm.getScore());
		return reviewRepository.save(review);
	}
	public void deleteReview(Integer id) {
		 reviewRepository.deleteById(id);
		
	}
	
	public boolean hasUserAlreadyReviewed(House house,User user) {
		Optional<Review> optionalReview=reviewRepository.findByHouseAndUser(house, user);
		
		return optionalReview.isPresent();
		
		
	}

}

