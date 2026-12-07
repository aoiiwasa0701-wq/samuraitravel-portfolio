package com.example.samuraitravel.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.example.samuraitravel.entity.House;
import com.example.samuraitravel.form.HouseEditForm;
import com.example.samuraitravel.form.HouseRegisterForm;
import com.example.samuraitravel.repository.HouseRepository;

@Service
public class HouseService {
	private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp", "avif", "bmp", "ico");
    private final HouseRepository houseRepository;
    private final Path uploadDirectory;
	
	public HouseService(HouseRepository houseRepository,
            @Value("${app.storage.directory}") String uploadDirectory) {
		this.houseRepository=houseRepository;
        this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
	}
	public Page<House> findAllHouses(Pageable pageable){
		return houseRepository.findAll(pageable);
	}
	public Page<House> findHousesByNameLike(String keyword,Pageable pageable){
		return houseRepository.findByNameLike("%"+keyword+"%", pageable);
	}
	public Optional<House> findHouseById(Integer id) {
		return houseRepository.findById(id);
	}
	public long countHouses() {
		return houseRepository.count();
	
	}
	public House findFirstHouseByOrderByDesc() {
		return houseRepository.findFirstByOrderByIdDesc();
	}
	
	public Page<House> findHousesByNameLikeOrAddressLikeOrderByCreatedAtDesc(String nameKeyword,String addressKeyword,Pageable pageable) {
		return houseRepository.findByNameLikeOrAddressLikeOrderByCreatedAtDesc("%"+nameKeyword+"%", "%"+addressKeyword+"%", pageable);
		
	}
	public Page<House> findHousesByNameLikeOrAddressLikeOrderByPriceAsc(String nameKeyword,String addressKeyword,Pageable pageable){
		return houseRepository.findByNameLikeOrAddressLikeOrderByPriceAsc("%"+nameKeyword+"%","%"+ addressKeyword+"%", pageable);
		
	}
	public Page<House> findHousesByAddressLikeOrderByCreatedAtDesc(String area,Pageable pageable){
		return houseRepository.findByAddressLikeOrderByCreatedAtDesc("%"+area+"%", pageable);
	}
	public Page<House> findHousesByAddressLikeOrderByPriceAsc(String area,Pageable pageable){
		return houseRepository.findByAddressLikeOrderByPriceAsc("%"+area+"%", pageable);
	}
	public Page<House> findHousesByPriceLessThanEqualOrderByCreatedAtDesc(Integer price,Pageable pageable){
		return houseRepository.findByPriceLessThanEqualOrderByCreatedAtDesc(price, pageable);
	}
	public Page<House> findHousesByPriceLessThanEqualOrderByPriceAsc(Integer price,Pageable pageable){
		return houseRepository.findByPriceLessThanEqualOrderByPriceAsc(price, pageable);
	}
	public Page<House> findAllHousesByOrderByCreatedAtDesc(Pageable pageable){
		return houseRepository.findAllByOrderByCreatedAtDesc(pageable);
	}
	public Page<House> findAllHousesByOrderByPriceAsc(Pageable pageable){
		return houseRepository.findAllByOrderByPriceAsc(pageable);
	}
	public List<House> findTop8HousesByOrderByCreatedAtDesc(){
		return houseRepository.findTop8ByOrderByCreatedAtDesc();
	}
	public List<House> findTop3HousesByOrderByReservationCountDesc(){
		return houseRepository.findAllByOrderByReservationCountDesc(PageRequest.of(0,3));
	}
	@Transactional
	public void createHouse(HouseRegisterForm houseRegisterForm) {
		House house=new House();
		MultipartFile imageFile=houseRegisterForm.getImageFile();
		if(!imageFile.isEmpty()) {
			house.setImageName(storeImage(imageFile));
		}
		house.setName(houseRegisterForm.getName());
		house.setDescription(houseRegisterForm.getDescription());
		house.setPrice(houseRegisterForm.getPrice());
		house.setCapacity(houseRegisterForm.getCapacity());
		house.setPostalCode(houseRegisterForm.getPostalCode());
		house.setAddress(houseRegisterForm.getAddress());
		house.setPhoneNumber(houseRegisterForm.getPhoneNumber());
		houseRepository.save(house);
	}
	@Transactional
	public void deleteHouse(House house) {
		houseRepository.delete(house);
	}
	@Transactional
	public void updateHouse(HouseEditForm houseEditForm,House house) {
		MultipartFile imageFile=houseEditForm.getImageFile();
		
		if(!imageFile.isEmpty()) {
			house.setImageName(storeImage(imageFile));
		}
		house.setName(houseEditForm.getName());
		house.setDescription(houseEditForm.getDescription());
		house.setPrice(houseEditForm.getPrice());
		house.setCapacity(houseEditForm.getCapacity());
		house.setPostalCode(houseEditForm.getPostalCode());
		house.setAddress(houseEditForm.getAddress());
		house.setPhoneNumber(houseEditForm.getPhoneNumber());
		
		houseRepository.save(house);
	}
    private String storeImage(MultipartFile imageFile) {
        String extension = StringUtils.getFilenameExtension(imageFile.getOriginalFilename());
        if (extension == null || !IMAGE_EXTENSIONS.contains(extension.toLowerCase(Locale.ROOT))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported image extension");
        }

        String fileName = UUID.randomUUID() + "." + extension.toLowerCase(Locale.ROOT);
        try (InputStream input = imageFile.getInputStream()) {
            Files.createDirectories(uploadDirectory);
            Files.copy(input, uploadDirectory.resolve(fileName));
            return fileName;
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Image storage failed", e);
        }
    }
}