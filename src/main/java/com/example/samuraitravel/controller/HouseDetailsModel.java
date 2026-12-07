package com.example.samuraitravel.controller;

import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

import com.example.samuraitravel.entity.House;
import com.example.samuraitravel.entity.User;
import com.example.samuraitravel.security.UserDetailsImpl;
import com.example.samuraitravel.service.FavoriteService;
import com.example.samuraitravel.service.ReviewService;

@Component
class HouseDetailsModel {
    private final FavoriteService favorites;
    private final ReviewService reviews;

    HouseDetailsModel(FavoriteService favorites, ReviewService reviews) {
        this.favorites = favorites;
        this.reviews = reviews;
    }

    void populate(Model model, House house, UserDetailsImpl principal) {
        model.addAttribute("house", house);
        model.addAttribute("top6Reviews", reviews.findTop6ReviewsByHouseOrderByCreatedAtDesc(house));
        model.addAttribute("countReviews", reviews.countReviewsByHouse(house));
        model.addAttribute("hasReview", false);
        model.addAttribute("isFavorite", false);

        if (principal != null) {
            User user = principal.getUser();
            model.addAttribute("user", user);
            model.addAttribute("hasReview", reviews.hasUserAlreadyReviewed(house, user));
            var favorite = favorites.findFavoriteByHouseAndUser(house, user);
            model.addAttribute("isFavorite", favorite.isPresent());
            favorite.ifPresent(value -> model.addAttribute("favoriteId", value.getId()));
        }
    }
}
