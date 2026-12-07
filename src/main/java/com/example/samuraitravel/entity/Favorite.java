package com.example.samuraitravel.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;

@Entity
@Table(name = "favorites",
	    uniqueConstraints = {
	        @UniqueConstraint(columnNames = {"house_id", "user_id"})
}
)
@Data
public class Favorite {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private  Integer id;
	
	@ManyToOne
	@JoinColumn(name = "house_id")
	private House house;

	@ManyToOne
	@JoinColumn(name = "user_id")
	private User user;

	@Column(name = "created_at", insertable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", insertable = false, updatable = false)
	private LocalDateTime updatedAt;
}
