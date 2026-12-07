package com.example.samuraitravel.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.samuraitravel.entity.House;
import com.example.samuraitravel.entity.Review;
import com.example.samuraitravel.entity.User;
import com.example.samuraitravel.form.ReviewEditForm;
import com.example.samuraitravel.form.ReviewRegisterForm;
import com.example.samuraitravel.security.UserDetailsImpl;
import com.example.samuraitravel.service.HouseService;
import com.example.samuraitravel.service.ReviewService;

@Controller
public class ReviewController {
	private final ReviewService reviewService;
	private final HouseService houseService;
	public ReviewController(ReviewService reviewService,HouseService houseService) {
		this.reviewService=reviewService;
		this.houseService=houseService;
	}
	@GetMapping("/houses/{id}/reviews")
	public String index(@PathVariable Integer id,@PageableDefault(size = 10) Pageable pageable,Model model){
		Optional<House> optionalHouse=houseService.findHouseById(id);
		if(!optionalHouse.isPresent()) {
			model.addAttribute("errorMessage","民宿が存在しません。");
			return "houses/show";
		}
	
		House house=optionalHouse.get();
		
		Page<Review> reviews = reviewService.findReviewByHouseOrderCreatedAtDesc(house, pageable);
		List<Review> top6Reviews =
		        reviewService.findTop6ReviewsByHouseOrderByCreatedAtDesc(house);
		model.addAttribute("reviews",reviews);
		model.addAttribute("house", house);
		model.addAttribute("top6Reviews", top6Reviews);

		return "reviews/index";
		
	}
	@GetMapping("/houses/{id}/reviewRegister")
	public String register(@AuthenticationPrincipal UserDetailsImpl userDetailsImpl,@PathVariable Integer id,Model model) {
		Optional<House> optionalHouse=houseService.findHouseById(id);
		if(!optionalHouse.isPresent()) {
			model.addAttribute("errorMessage","民宿が存在しません。");
			return "houses/reviewRegister";
		}
		ReviewRegisterForm reviewRegisterForm=new ReviewRegisterForm();
	
		House house=optionalHouse.get();
		User user=userDetailsImpl.getUser();
		
		model.addAttribute("user",user);
		model.addAttribute("house",house);
		model.addAttribute("reviewRegisterForm",reviewRegisterForm);
		return "reviews/register";
		
	}
	@PostMapping("/houses/{id}/addReview")
	public String create(@AuthenticationPrincipal UserDetailsImpl userDetailsImpl,@PathVariable Integer id, 
			@ModelAttribute @Validated ReviewRegisterForm reviewRegisterForm,
			BindingResult bindingResult,RedirectAttributes redirectAttributes,Model model) {
		Optional<House> optionalHouse=houseService.findHouseById(id);
		if(!optionalHouse.isPresent()) {
			model.addAttribute("errorMessage","民宿が存在しません。");
			return "houses/show";
		}
		House house=optionalHouse.get();
		if(bindingResult.hasErrors()) {
			
			
			
			model.addAttribute("house", house);
			return "reviews/register";
		}
		
		
		User user=userDetailsImpl.getUser();
		if (reviewService.hasUserAlreadyReviewed(house, user)) {
		    model.addAttribute("errorMessage", "この民宿にはすでにレビューを投稿しています。");
		    model.addAttribute("house", house);
		    model.addAttribute("reviewRegisterForm", reviewRegisterForm);
		    return "reviews/register";
		}
		Review newReview=reviewService.createReview(reviewRegisterForm,house,user);
		model.addAttribute("newReview",newReview);
		model.addAttribute("house",house);
		return "redirect:/houses/" + house.getId();		
	}
	@GetMapping("/houses/{id}/reviewEdit")
	public String edit(@PathVariable Integer id,Model model) {
		ReviewEditForm reviewEditForm=new ReviewEditForm();
		
		
		Optional<Review> optionalReview=reviewService.findReviewById(id);
		if (!optionalReview.isPresent()) {
		    model.addAttribute("errorMessage", "レビューが存在しません。");
		    return "houses/show";
		}
		Review review=optionalReview.get();
		House house=review.getHouse();
				
		reviewEditForm.setContent(review.getContent());
		reviewEditForm.setScore(review.getScore());
		
		
		model.addAttribute("review",review);
		model.addAttribute("reviewEditForm",reviewEditForm );
		model.addAttribute("house",house);
		return "reviews/edit";
		
	}
	@PostMapping("/houses/{id}/reviewEdit")
	public String update(@PathVariable Integer id,@ModelAttribute @Validated ReviewEditForm reviewEditForm, BindingResult bindingResult,RedirectAttributes redirectAttributes) {
		if(bindingResult.hasErrors()) {
			redirectAttributes.addFlashAttribute("errorMessage","入力内容に不備があります。");
			return "redirect:/houses/"+id+"/reviewEdit";
		}
		Review review=reviewService.updateReview(id, reviewEditForm);
		return "redirect:/houses/" + review.getHouse().getId();
		
	
		
		
	}
	@PostMapping("/houses/{id}/reviewDelete")
	public String delete(@PathVariable Integer id) {
		Optional<Review> optionalReview=reviewService.findReviewById(id);
		if(!optionalReview.isPresent()) {
			return "redirect:/houses/show";
		}
		Review review=optionalReview.get();
		Integer houseId =review.getHouse().getId();
	reviewService.deleteReview(id);
	
	
	return "redirect:/houses/" + houseId;
		
		
	}
	
	
}


		
	
