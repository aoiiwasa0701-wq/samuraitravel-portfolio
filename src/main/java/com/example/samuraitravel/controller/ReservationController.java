package com.example.samuraitravel.controller;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Map;

import org.springframework.core.env.Environment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.WebUtils;

import com.example.samuraitravel.dto.ReservationDTO;
import com.example.samuraitravel.entity.House;
import com.example.samuraitravel.entity.Reservation;
import com.example.samuraitravel.entity.User;
import com.example.samuraitravel.form.ReservationInputForm;
import com.example.samuraitravel.security.UserDetailsImpl;
import com.example.samuraitravel.service.HouseService;
import com.example.samuraitravel.service.ReservationService;
import com.example.samuraitravel.service.StripeService;

import jakarta.servlet.http.HttpSession;

@Controller
public class ReservationController {
	private final ReservationService reservationService;
	private final HouseService houseService;
	private final Optional<StripeService> stripeService;
	private final boolean demo;
	
	public ReservationController(ReservationService reservationService, HouseService houseService,
			Optional<StripeService> stripeService, Environment environment) {
		this.reservationService=reservationService;
		this.houseService=houseService;
		this.stripeService=stripeService;
		this.demo = environment.matchesProfiles("demo");
	
	}
	
	@GetMapping("/reservations")
	public String index(@AuthenticationPrincipal UserDetailsImpl userDetailsImpl,
			@PageableDefault(page=0,size=10,sort="id",direction=Direction.ASC)Pageable pageable,
			Model model) {
		User user=userDetailsImpl.getUser();
		Page<Reservation> reservationPage=reservationService.findReservationsByUserOrderByCreatedAtDesc(user,pageable);
		
			model.addAttribute("reservationPage",reservationPage);
			return "reservations/index";
			
		}
	@PostMapping("/houses/{id}/reservations/input")
	public String input(@PathVariable(name="id")Integer id,
			@ModelAttribute @Validated ReservationInputForm reservationInputForm,
			BindingResult bindingResult,
			RedirectAttributes redirectAttributes,
			HttpSession httpSession,
			Model model) {
		Optional<House> optionalHouse=houseService.findHouseById(id);
		
		if(optionalHouse.isEmpty()) {
			redirectAttributes.addFlashAttribute("errorMessage","民宿が存在しません。");
			return "redirect:/houses";
		}
		LocalDate checkinDate=reservationInputForm.getCheckinDate();
		LocalDate checkoutDate=reservationInputForm.getCheckoutDate();
		
		House house=optionalHouse.get();
		
		Integer numberOfPeople=reservationInputForm.getNumberOfPeople();
		Integer capacity=house.getCapacity();
		
		if(checkinDate !=null&& checkoutDate !=null&& !reservationService.isCheckinBeforeCheckout(checkinDate,checkoutDate)) {
			FieldError fieldError=new FieldError(bindingResult.getObjectName(),"checkinDate","チェックイン日はチェックアウト日よりも前の日付を選択してください。");
			bindingResult.addError(fieldError);
			
		}
		if(numberOfPeople !=null&& !reservationService.isWithinCapacity(numberOfPeople, capacity)) {
			FieldError fieldError=new FieldError(bindingResult.getObjectName(),"numberOfPeople" , "宿泊人数が定員を超えています。");
			bindingResult.addError(fieldError);
		}
		
		if(bindingResult.hasErrors()) {
			String previousDates=reservationService.getPreviousDates(checkinDate, checkoutDate, bindingResult);
			model.addAttribute("house",house);
			model.addAttribute("reservationInputForm", reservationInputForm);
			model.addAttribute("previousDates",previousDates);
			model.addAttribute("errorMessage","予約内容に不備があります。");
			
			return "houses/show";
		}
			Integer price=house.getPrice();
			Integer amount=reservationService.calculateAmount(checkinDate, checkoutDate, price);
			ReservationDTO reservationDTO=new ReservationDTO(house.getId(),checkinDate,checkoutDate,numberOfPeople,amount);
			httpSession.setAttribute("reservationDTO",reservationDTO);
			
			return "redirect:/reservations/confirm";
		}
	
	@GetMapping("/reservations/confirm")
	public String confirm(@AuthenticationPrincipal UserDetailsImpl userDetailsImpl,
			RedirectAttributes redirectAttributes,HttpSession httpSession,Model model) {
		ReservationDTO reservationDTO=(ReservationDTO)httpSession.getAttribute("reservationDTO");
		if(reservationDTO==null) {
			redirectAttributes.addFlashAttribute("errorMessage","セッションがタイムアウトしました。もう一度予約内容を入力してください。");
			return "redirect:/houses";
		}
		model.addAttribute("reservationDTO", reservationDTO);
		if (!demo) {
			User user = userDetailsImpl.getUser();
			model.addAttribute("checkoutUrl", stripeService.orElseThrow().createCheckoutUrl(reservationDTO, user));
		}
		return "reservations/confirm";
	}

	@PostMapping("/reservations/demo")
	public String reserveDemo(@AuthenticationPrincipal UserDetailsImpl userDetails, HttpSession session) {
		synchronized (WebUtils.getSessionMutex(session)) {
			ReservationDTO reservation = (ReservationDTO) session.getAttribute("reservationDTO");
			if (reservation == null) {
				return "redirect:/houses";
			}
			reservationService.createReservation(Map.of(
					"houseId", reservation.getHouseId().toString(),
					"userId", userDetails.getUser().getId().toString(),
					"checkinDate", reservation.getCheckinDate().toString(),
					"checkoutDate", reservation.getCheckoutDate().toString(),
					"numberOfPeople", reservation.getNumberOfPeople().toString(),
					"amount", reservation.getAmount().toString()));
			session.removeAttribute("reservationDTO");
		}
		return "redirect:/reservations?demoReserved";
	}
	}
	
			


