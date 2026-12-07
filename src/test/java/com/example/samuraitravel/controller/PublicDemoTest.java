package com.example.samuraitravel.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.example.samuraitravel.repository.HouseRepository;
import com.example.samuraitravel.service.StripeService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class PublicDemoTest {
    @Autowired MockMvc mvc;
    @Autowired ApplicationContext context;
    @Autowired HouseRepository houses;
    @Value("${app.demo.public-password}") String password;

    @Test
    void sampleDataAndDemoReservationWorkWithoutPaymentOrMail() throws Exception {
        assertThat(context.getBeansOfType(StripeService.class)).isEmpty();
        assertThat(context.getBeansOfType(JavaMailSender.class)).isEmpty();
        assertThat(houses.count()).isEqualTo(57);
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(containsString("<title>SAMURAI Travel</title>")));
        mvc.perform(get("/houses")).andExpect(status().isOk())
                .andExpect(content().string(containsString("SAMURAIの宿")));
        mvc.perform(get("/houses/57")).andExpect(status().isOk())
                .andExpect(content().string(containsString("民宿 サムライ")))
                .andExpect(content().string(containsString("/storage/house07.jpg")));
        mvc.perform(get("/login")).andExpect(status().isOk())
                .andExpect(content().string(containsString("member@example.test")));

        MockHttpSession session = (MockHttpSession) mvc.perform(formLogin()
                .user("member@example.test").password(password))
                .andExpect(authenticated().withRoles("GENERAL"))
                .andReturn().getRequest().getSession(false);
        LocalDate checkin = LocalDate.now().plusDays(2);
        mvc.perform(post("/houses/1/reservations/input").session(session).with(csrf())
                .param("checkinDate", checkin.toString())
                .param("checkoutDate", checkin.plusDays(1).toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("宿泊人数を入力してください。")))
                .andExpect(content().string(containsString("name=\"checkinDate\" value=\"" + checkin + "\"")))
                .andExpect(content().string(containsString("name=\"checkoutDate\" value=\"" + checkin.plusDays(1) + "\"")))
                .andExpect(content().string(containsString("/vendor/flatpickr/flatpickr.min.css")))
                .andExpect(content().string(containsString("/vendor/flatpickr/flatpickr.min.js")))
                .andExpect(content().string(containsString("/vendor/flatpickr/l10n/ja.js")));
        mvc.perform(post("/houses/1/reservations/input").session(session).with(csrf())
                .param("checkinDate", checkin.toString())
                .param("checkoutDate", checkin.plusDays(1).toString())
                .param("numberOfPeople", "2"))
                .andExpect(redirectedUrl("/reservations/confirm"));
        mvc.perform(get("/reservations/confirm").session(session)).andExpect(status().isOk())
                .andExpect(content().string(containsString("デモ予約する")));
        mvc.perform(post("/reservations/demo").session(session)).andExpect(status().isForbidden());
        mvc.perform(post("/reservations/demo").session(session).with(csrf()))
                .andExpect(redirectedUrl("/reservations?demoReserved"));
        mvc.perform(post("/reservations/demo").session(session).with(csrf()))
                .andExpect(redirectedUrl("/houses"));
        mvc.perform(get("/reservations").session(session)).andExpect(status().isOk())
                .andExpect(content().string(containsString(checkin.toString())));
        mvc.perform(formLogin().user("admin@example.test").password(password)).andExpect(unauthenticated());
    }

    @Test
    void calendarAssetsAreServedWithoutCdnOrAuthentication() throws Exception {
        for (String path : new String[]{"flatpickr.min.css", "flatpickr.min.js", "l10n/ja.js"}) {
            mvc.perform(get("/vendor/flatpickr/" + path)).andExpect(status().isOk());
        }
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void demoBlocksAdminConsoleAndExternalIntegrationRoutes() throws Exception {
        for (String url : new String[]{"/admin/houses", "/h2-console", "/signup", "/user/edit"}) {
            mvc.perform(get(url)).andExpect(status().isForbidden());
        }
        for (String url : new String[]{"/stripe/webhook", "/signup", "/user/update"}) {
            mvc.perform(post(url).with(csrf())).andExpect(status().isForbidden());
        }
    }
}
