package com.example.samuraitravel.controller;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.annotation.Transactional;

import com.example.samuraitravel.SamuraitravelApplication;
import com.example.samuraitravel.entity.House;
import com.example.samuraitravel.service.HouseService;

@SpringBootTest(classes = SamuraitravelApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class AdminHouseControllerTest {
	@Autowired
	private MockMvc mockMvc;
	
	@Autowired
	private HouseService houseService;
	
	@Test
	public void 未ログインの場合は管理者用の民宿一覧ページからログインページにリダイレクトする() throws Exception{
	 mockMvc.perform(get("/admin/houses"))
			 .andExpect(status().is3xxRedirection())
			 .andExpect(redirectedUrl("http://localhost/login"));
	}
	@Test
	@WithUserDetails("member@example.test")
	public void 一般ユーザーとしてログイン済みの場合は管理者用の民宿一覧ページが表示されずに403エラーが発生する() throws Exception{
	mockMvc.perform(get("/admin/houses"))
	.andExpect(status().isForbidden());
	}
	@Test
	@WithUserDetails("admin@example.test")
	public void 管理者としてログイン済みの場合は管理者用の民宿一覧ページが正しく表示される() throws Exception {
		mockMvc.perform(get("/admin/houses"))
		.andExpect(status().isOk())
		.andExpect(view().name("admin/houses/index"));
	}
	@Test
	public void 未ログインの場合は管理者用の民宿詳細ページからログインページにリダイレクトする() throws Exception{
		mockMvc.perform(get("/admin/houses/1"))
		.andExpect(status().is3xxRedirection())
		.andExpect(redirectedUrl("http://localhost/login"));
		
	}
	@Test
	@WithUserDetails("member@example.test")
	public void 一般ユーザーとしてログイン済みの場合は管理者用の民宿詳細ページが表示されずに403エラーが発生する() throws Exception{
		mockMvc.perform(get("/admin/houses/1"))
		.andExpect(status().isForbidden());
	}
	@Test
	@WithUserDetails("admin@example.test")
	public void 管理者としてログイン済みの場合は管理者用の民宿詳細ページが正しく表示される() throws Exception{
		mockMvc.perform(get("/admin/houses/1"))
		.andExpect(status().isOk())
		.andExpect(view().name("admin/houses/show"));
	}
	@Test
	public void 未ログインの場合は管理者用の民宿登録ページからログインページにリダイレクトする() throws Exception{
		mockMvc.perform(get("/admin/houses/register"))
		.andExpect(status().is3xxRedirection())
		.andExpect(redirectedUrl("http://localhost/login"));
	}
	@Test
	@WithUserDetails("member@example.test")
	public void 一般ユーザーとしてログイン済みの場合は管理者用の民宿登録ページが表示されずに403エラーが発生する() throws Exception{
		mockMvc.perform(get("/admin/houses/register"))
		.andExpect(status().isForbidden());
	}
	@Test
	@WithUserDetails("admin@example.test")
	public void 管理者としてログイン済みの場合は管理者用の民宿登録ページが正しく表示される() throws Exception{
		mockMvc.perform(get("/admin/houses/register"))
		.andExpect(status().isOk())
		.andExpect(view().name("admin/houses/register"));
	}
	@Test
	@Transactional
	public void 未ログインの場合は民宿を登録せずにログインページにリダイレクトする() throws Exception {
		long countBefore =houseService.countHouses();
		
		Path filePath=Paths.get("src/main/resources/static/storage/house01.jpg");
		String fileName=filePath.getFileName().toString();
		String fileType=Files.probeContentType(filePath);
		byte[] fileBytes=Files.readAllBytes(filePath);
		
		MockMultipartFile imageFile=new MockMultipartFile(
				"imageFile",
				fileName,
				fileType,
				fileBytes
				);
		
		mockMvc.perform(MockMvcRequestBuilders.multipart("/admin/houses/create").file(imageFile)
				.with(csrf())
				.param("name","テスト民宿名")
				.param("description","テスト説明")
				.param("price","5000")
				.param("capacity","5")
				.param("postalCode","000-0000")
				.param("address","テスト住所")
				.param("phoneNumber","000-000-000"))
		.andExpect(status().is3xxRedirection())
		.andExpect(redirectedUrl("http://localhost/login"));
		
		long countAfter =houseService.countHouses();
		
		assertThat(countAfter).isEqualTo(countBefore);
		
	}
	@Test
	@WithUserDetails("member@example.test")
	@Transactional
	public void 一般ユーザーとしてログイン済みの場合は民宿を登録せずに403エラーが発生する() throws Exception {
		long countBefore=houseService.countHouses();
		
		Path filePath=Paths.get("src/main/resources/static/storage/house01.jpg");
		String fileName=filePath.getFileName().toString();
		String fileType=Files.probeContentType(filePath);
		byte[] fileBytes=Files.readAllBytes(filePath);
		MockMultipartFile imageFile=new MockMultipartFile(
				"imageFile",
				fileName,
				fileType,
				fileBytes
				);
		mockMvc.perform(MockMvcRequestBuilders.multipart("/admin/houses/create").file(imageFile)
				.with(csrf())
				.param("name","テスト民宿名")
                .param("description", "テスト説明")
                .param("price", "5000")
                .param("capacity", "5")
                .param("postalCode", "000-0000")
                .param("address", "テスト住所")
                .param("phoneNumber", "000-000-000"))
		.andExpect(status().isForbidden());
		long countAfter=houseService.countHouses();
		assertThat(countAfter).isEqualTo(countBefore);
		}
	@Test
	@WithUserDetails("admin@example.test")
	@Transactional
	public void 管理者としてログイン済みの場合は民宿登録後に民宿一覧ページにリダイレクトする() throws Exception {
		long countBefore=houseService.countHouses();
		
		Path filePath=Paths.get("src/main/resources/static/storage/house01.jpg");
		String fileName=filePath.getFileName().toString();
		String fileType=Files.probeContentType(filePath);
		byte[] fileBytes=Files.readAllBytes(filePath);
		
		MockMultipartFile imageFile=new MockMultipartFile(
				"imageFile",
				fileName,
				fileType,
				fileBytes
				);
		mockMvc.perform(MockMvcRequestBuilders.multipart("/admin/houses/create").file(imageFile)
				.with(csrf())
				.param("name", "テスト民宿名")
                .param("description", "テスト説明")
                .param("price", "5000")
                .param("capacity", "5")
                .param("postalCode", "000-0000")
                .param("address", "テスト住所")
                .param("phoneNumber", "000-000-000"))
		.andExpect(status().is3xxRedirection())
		.andExpect(redirectedUrl("/admin/houses"));
		
		long countAfter=houseService.countHouses();
		
		assertThat(countAfter).isEqualTo(countBefore+1);
		
		House house=houseService.findFirstHouseByOrderByDesc();
		assertThat(house.getName()).isEqualTo("テスト民宿名");
        mockMvc.perform(get("/storage/" + house.getImageName())).andExpect(status().isOk());
		assertThat(house.getDescription()).isEqualTo("テスト説明");
		assertThat(house.getPrice()).isEqualTo(5000);
		assertThat(house.getCapacity()).isEqualTo(5);
		assertThat(house.getPostalCode()).isEqualTo("000-0000");
		assertThat(house.getAddress()).isEqualTo("テスト住所");
		assertThat(house.getPhoneNumber()).isEqualTo("000-000-000");
		
	}
	@Test
	public void 未ログインの場合は管理者用の民宿編集ページからログインページにリダイレクトする() throws Exception {
		mockMvc.perform(get("/admin/houses/1/edit"))
		.andExpect(status().is3xxRedirection())
		.andExpect(redirectedUrl("http://localhost/login"));
		
	}
	@Test
	@WithUserDetails("member@example.test")
	public void 一般ユーザーとしてログイン済みの場合は管理者用の民宿編集ページが表示されずに403エラーが発生する() throws Exception {
		mockMvc.perform(get("/admin/houses/1/edit"))
		.andExpect(status().isForbidden());
		
	}
	@Test
	@WithUserDetails("admin@example.test")
	public void 管理者としてログイン済みの場合は管理者用の民宿編集ページが正しく表示される() throws Exception {
		mockMvc.perform(get("/admin/houses/1/edit"))
		.andExpect(status().isOk())
		.andExpect(view().name("admin/houses/edit"));
	}
	@Test
	@Transactional
	public void 未ログインの場合は民宿を更新せずにログインページにリダイレクトする() throws Exception {
		Path filePath =Paths.get("src/main/resources/static/storage/house01.jpg");
		String fileName=filePath.getFileName().toString();
		String fileType=Files.probeContentType(filePath);
		byte[] fileBytes=Files.readAllBytes(filePath);
		
		MockMultipartFile imageFile=new MockMultipartFile(
				"imageFile",
				fileName,
				fileType,
				fileBytes
				);
		
		mockMvc.perform(MockMvcRequestBuilders.multipart("/admin/houses/1/update").file(imageFile)
				.with(csrf())
				.param("name", "テスト民宿名")
				.param("description", "テスト説明")
				.param("price", "5000")
				.param("capacity", "5")
				.param("postalCode", "000-0000")
				.param("address", "テスト住所")
				.param("phoneNumber", "000-000-000"))
		.andExpect(status().is3xxRedirection())
		.andExpect(redirectedUrl("http://localhost/login"));
		
		Optional<House> optionalHouse=houseService.findHouseById(1);
		assertThat(optionalHouse).isPresent();
		House house=optionalHouse.get();
		assertThat(house.getName()).isEqualTo("海辺のテラス");
		assertThat(house.getDescription()).isEqualTo("海を望む木造の宿。潮風が通るテラスから、北海道の海岸を思わせる青い海と草地の広がりを眺められます。");
		assertThat(house.getPrice()).isEqualTo(6000);
		assertThat(house.getCapacity()).isEqualTo(4);
		assertThat(house.getPostalCode()).isEqualTo("000-0000");
		assertThat(house.getAddress()).isEqualTo("北海道架空市宿泊町1");
		assertThat(house.getPhoneNumber()).isEqualTo("000-0000-0000");
	}
	@Test
	@WithUserDetails("member@example.test")
	@Transactional
	public void 一般ユーザーとしてログイン済みの場合は民宿を更新せずに403エラーが発生する() throws Exception {
		Path filePath=Paths.get("src/main/resources/static/storage/house01.jpg");
		String fileName=filePath.getFileName().toString();
		String fileType=Files.probeContentType(filePath);
		byte[] fileBytes=Files.readAllBytes(filePath);
		
		MockMultipartFile imageFile=new MockMultipartFile(
				"imageFile",
				fileName,
				fileType,
				fileBytes
				);
		
		mockMvc.perform(MockMvcRequestBuilders.multipart("/admin/houses/1/update").file(imageFile)
				.with(csrf())
				.param("name","テスト民宿名")
				.param("description","テスト説明")
				.param("price","5000")
			    .param("capacity","5")
			    .param("postalCode","000-0000")
			    .param("address","テスト住所")
			    .param("phoneNumber","000-000-000"))
			    .andExpect(status().isForbidden());
		
				Optional<House> optionalHouse=houseService.findHouseById(1);
				assertThat(optionalHouse).isPresent();
				House house=optionalHouse.get();
				assertThat(house.getName()).isEqualTo("海辺のテラス");
				assertThat(house.getDescription()).isEqualTo("海を望む木造の宿。潮風が通るテラスから、北海道の海岸を思わせる青い海と草地の広がりを眺められます。");
				assertThat(house.getPrice()).isEqualTo(6000);
				assertThat(house.getCapacity()).isEqualTo(4);
				assertThat(house.getPostalCode()).isEqualTo("000-0000");
				assertThat(house.getAddress()).isEqualTo("北海道架空市宿泊町1");
				assertThat(house.getPhoneNumber()).isEqualTo("000-0000-0000");
	}
	@Test
	@WithUserDetails("admin@example.test")
	@Transactional
	public void 管理者としてログイン済みの場合は民宿更新後に民宿詳細ページにリダイレクトする() throws Exception {
	Path filePath=Paths.get("src/main/resources/static/storage/house01.jpg");
	String fileName=filePath.getFileName().toString();
	String fileType=Files.probeContentType(filePath);
	byte[] fileBytes=Files.readAllBytes(filePath);
	MockMultipartFile imageFile =new MockMultipartFile(
			"imageFile",
			fileName,
			fileType,
			fileBytes
			);
	
	mockMvc.perform(MockMvcRequestBuilders.multipart("/admin/houses/1/update").file(imageFile)
			.with(csrf())
			.param("name","テスト民宿名")
			.param("description","テスト説明")
			.param("price","5000")
			.param("capacity","5")
			.param("postalCode","000-0000")
			.param("address","テスト住所")
			.param("phoneNumber","000-000-000"))
	.andExpect(status().is3xxRedirection())
	.andExpect(redirectedUrl("/admin/houses"));
	
	Optional<House> optionalHouse=houseService.findHouseById(1);
	assertThat(optionalHouse).isPresent();
	House house=optionalHouse.get();
	assertThat(house.getName()).isEqualTo("テスト民宿名");
        mockMvc.perform(get("/storage/" + house.getImageName())).andExpect(status().isOk());
	assertThat(house.getDescription()).isEqualTo("テスト説明");
	assertThat(house.getPrice()).isEqualTo(5000);
	assertThat(house.getCapacity()).isEqualTo(5);
	assertThat(house.getPostalCode()).isEqualTo("000-0000");
	assertThat(house.getAddress()).isEqualTo("テスト住所");
	assertThat(house.getPhoneNumber()).isEqualTo("000-000-000");
	}
	
	@Test
	@Transactional
	public void 未ログインの場合は民宿を削除せずにログインページにリダイレクトする() throws Exception {
		mockMvc.perform(post("/admin/houses/1/delete").with(csrf()))
		.andExpect(status().is3xxRedirection())
		.andExpect(redirectedUrl("http://localhost/login"));
		
		Optional<House> optionalHouse=houseService.findHouseById(1);
		assertThat(optionalHouse).isPresent();	
	}
	
	@Test
	@WithUserDetails("member@example.test")
	@Transactional
	public void 一般ユーザーとしてログイン済みの場合は民宿を削除せずに403エラーが発生する() throws Exception {
		mockMvc.perform(post("/admin/houses/1/delete").with(csrf()))
		.andExpect(status().isForbidden());
		
		Optional<House> optionalHouse=houseService.findHouseById(1);
		assertThat(optionalHouse).isPresent();
	}
	
	@Test
	@WithUserDetails("admin@example.test")
	@Transactional
	public void 管理者としてログイン済みの場合は民宿削除後に民宿一覧ページにリダイレクトする() throws Exception {
		mockMvc.perform(post("/admin/houses/1/delete").with(csrf()))
		.andExpect(status().is3xxRedirection())
		.andExpect(redirectedUrl("/admin/houses"));
		
		Optional<House> optionalHouse=houseService.findHouseById(1);
		assertThat(optionalHouse).isEmpty();
		
	}
	

}
