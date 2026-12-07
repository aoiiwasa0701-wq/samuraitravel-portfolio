package com.example.samuraitravel.controller;


import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.samuraitravel.entity.Favorite;
import com.example.samuraitravel.entity.House;
import com.example.samuraitravel.entity.User;
import com.example.samuraitravel.security.UserDetailsImpl;
import com.example.samuraitravel.service.FavoriteService;
import com.example.samuraitravel.service.HouseService;

@Controller
public class FavoriteController {
	
	private final FavoriteService favoriteService;
	private final HouseService houseService;
	
	public FavoriteController(FavoriteService favoriteService,HouseService houseService) {
		this.favoriteService=favoriteService;
		this.houseService=houseService;
	}
	@GetMapping("/favorites/index")
	public String index(@AuthenticationPrincipal UserDetailsImpl userDetailsImpl,@PageableDefault(page = 0, size = 10, sort = "createdAt",
            direction = Sort.Direction.DESC)Pageable pageable,Model model){
		User user=userDetailsImpl.getUser();
		Page<Favorite> favorites=favoriteService.findFavoritesByUserOrderbyCreatedAtDesc(user, pageable);
		 model.addAttribute("favorites",favorites);
		 return "favorites/index";
	}
	@PostMapping("/houses/{id}/addFavorite")
	public String create(@PathVariable(name="id")Integer id,@AuthenticationPrincipal UserDetailsImpl userDetailsImpl,RedirectAttributes redirectAttributes,Model model) {
		Optional<House> optionalHouse=houseService.findHouseById(id);
		if(!optionalHouse.isPresent()) {
			model.addAttribute("errorMessage","民宿が存在しません。");
			return "houses/show";
		}
		House house=optionalHouse.get();
		User user=userDetailsImpl.getUser();
		
		favoriteService.createFavorite(house, user);
		
		redirectAttributes.addFlashAttribute("successMessage", "お気に入りに追加しました。");
		
		return "redirect:/houses/{id}";
		
		
	}
	
	@PostMapping("/houses/{id}/favorite/{favoriteId}/delete")
	public String delete(@PathVariable(name="id")Integer id,@PathVariable(name="favoriteId") Integer favoriteId,@AuthenticationPrincipal UserDetailsImpl userDetailsImpl,RedirectAttributes redirectAttributes,Model model) {
		Optional<House> optionalHouse=houseService.findHouseById(id);
		User user=userDetailsImpl.getUser();
		if(!optionalHouse.isPresent()) {
			model.addAttribute("errorMessage","民宿が存在しません。");
			return "houses/show";
		}
		House house=optionalHouse.get();
		
		boolean  isFavorite=favoriteService.isFavorite(user, house);
		if(isFavorite==false) {
			model.addAttribute("errorMessage","お気に入りが存在しません。");
			return "houses/show";
		}
		
		Optional<Favorite> optionalFavorite=favoriteService.findFavoriteByHouseAndUser(house, user);
		if(!optionalFavorite.isPresent()) {
			model.addAttribute("errorMessage","お気に入りが存在しません。");
			return "houses/show";

		}
				Favorite favorite = optionalFavorite.get();

		if (!user.equals(favorite.getUser())
		        || !favorite.getHouse().getId().equals(id)
		        || !favorite.getId().equals(favoriteId)){
		    model.addAttribute("errorMessage", "お気に入りを解除できません。");
		    return "houses/show";
		}
		
		
		
		favoriteService.deleteFavorite(favoriteId);
		redirectAttributes.addFlashAttribute("successMessage", "お気に入りを解除しました。");
		
		return "redirect:/houses/{id}";
	}
		 

	
}




