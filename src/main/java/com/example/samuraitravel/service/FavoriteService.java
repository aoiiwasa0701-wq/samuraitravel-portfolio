package com.example.samuraitravel.service;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.samuraitravel.entity.Favorite;
import com.example.samuraitravel.entity.House;
import com.example.samuraitravel.entity.User;
import com.example.samuraitravel.repository.FavoriteRepository;

@Service

public class FavoriteService {
	
	private final FavoriteRepository favoriteRepository;
	
	public FavoriteService(FavoriteRepository favoriteRepository) {
		this.favoriteRepository=favoriteRepository;
	}
	
	public Optional<Favorite> findFavoriteById(Integer id){
		return favoriteRepository.findById(id);
	}
	public  Optional<Favorite> findFavoriteByHouseAndUser(House house,User user) {
		return favoriteRepository.findByHouseAndUser(house, user);
	}
	public Page<Favorite> findFavoritesByUserOrderbyCreatedAtDesc(User user,Pageable pageable){
		return favoriteRepository.findByUserOrderByCreatedAtDesc(user, pageable);
	}
	public Favorite createFavorite(House house,User user) {
		Favorite favorite=new Favorite();
		
		favorite.setHouse(house);
		favorite.setUser(user);
		
		return favoriteRepository.save(favorite);
	}
	public void deleteFavorite(Integer id) {
		 favoriteRepository.deleteById(id);
	}
	public boolean isFavorite(User user,House house) {
		Optional<Favorite> optionalFavorite=favoriteRepository.findByHouseAndUser(house, user);
		if(optionalFavorite.isPresent()) {
			return true;
		}
		return false;
	}

}
