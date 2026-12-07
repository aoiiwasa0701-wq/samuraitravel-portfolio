package com.example.samuraitravel.event;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import com.example.samuraitravel.entity.User;
import com.example.samuraitravel.service.VerificationTokenService;

@Component
@Profile("!demo")
public class SignupEventListener {
    private final VerificationTokenService verificationTokenService;
    private final JavaMailSender javaMailSender;
    private final String senderAddress;

    public SignupEventListener(
            VerificationTokenService verificationTokenService,
            JavaMailSender javaMailSender,
            @Value("${app.mail.from}") String senderAddress) {

        this.verificationTokenService = verificationTokenService;
        this.javaMailSender = javaMailSender;
        this.senderAddress = senderAddress;
    }

    @EventListener
    private void onSignupEvent(SignupEvent signupEvent) {

        // 登録されたユーザーを取得
        User user = signupEvent.getUser();

        // UUIDを使って認証用トークンを作成
        String token = UUID.randomUUID().toString();

        // ユーザーとトークンをDBに保存
        verificationTokenService.create(user, token);

        // メールの設定
        String recipientAddress = user.getEmail();
        String subject = "メール認証";

        // 認証用URLを作成
        String confirmationUrl =
                signupEvent.getRequestUrl()
                + "/verify?token="
                + token;

        String message =
                "以下のリンクをクリックして会員登録を完了してください。";

        // メールを作成
        SimpleMailMessage mailMessage = new SimpleMailMessage();

        mailMessage.setFrom(senderAddress);
        mailMessage.setTo(recipientAddress);
        mailMessage.setSubject(subject);
        mailMessage.setText(message + "\n" + confirmationUrl);

        // メール送信
        javaMailSender.send(mailMessage);
    }
}
