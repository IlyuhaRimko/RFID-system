package com.example.rfid_backend.service;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.example.rfid_backend.interfaces.EmailService;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender emailSender;

    @Override
    public void sendActivationEmail(String toEmail, String token) {
        String link = "http://192.168.100.4:8080/activate?token=" + token;
        
        String htmlContent = """
            <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #e0e0e0; border-radius: 8px;">
                <h2 style="color: #333;">Добро пожаловать в RFID System!</h2>
                <p style="font-size: 16px; color: #555;">
                    Вам был предоставлен доступ к системе контроля доступа.
                    Чтобы начать пользоваться мобильным приложением, необходимо создать пароль.
                </p>
                <div style="text-align: center; margin: 30px 0;">
                    <a href="%s" style="background-color: #007bff; color: white; padding: 12px 24px; text-decoration: none; border-radius: 5px; font-weight: bold; font-size: 16px;">
                        Активировать аккаунт
                    </a>
                </div>
                <p style="font-size: 14px; color: #777;">
                    Или скопируйте токен вручную, если кнопка не работает:
                </p>
                <div style="background-color: #f5f5f5; padding: 10px; border-radius: 4px; font-family: monospace; text-align: center; font-size: 18px; letter-spacing: 2px;">
                    %s
                </div>
                <p style="font-size: 12px; color: #999; margin-top: 30px;">
                    Ссылка действительна 24 часа.<br>
                    Если вы не запрашивали доступ, просто проигнорируйте это письмо.
                </p>
            </div>
        """.formatted(link, token);

        sendHtmlEmail(toEmail, "Активация аккаунта RFID System", htmlContent);
    }

    @Override
    public void sendPasswordResetEmail(String toEmail, String token) {
        String link = "http://192.168.100.4:8080/reset-password?token=" + token;
        
        String htmlContent = """
            <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #e0e0e0; border-radius: 8px;">
                <h2 style="color: #333;">Сброс пароля</h2>
                <p style="font-size: 16px; color: #555;">
                    Вы запросили сброс пароля для вашего аккаунта. Нажмите на кнопку ниже, чтобы установить новый пароль.
                </p>
                <div style="text-align: center; margin: 30px 0;">
                    <a href="%s" style="background-color: #dc3545; color: white; padding: 12px 24px; text-decoration: none; border-radius: 5px; font-weight: bold; font-size: 16px;">
                        Сбросить пароль
                    </a>
                </div>
                <p style="font-size: 14px; color: #777;">
                    Или скопируйте токен вручную, если кнопка не работает:
                </p>
                <div style="background-color: #f5f5f5; padding: 10px; border-radius: 4px; font-family: monospace; text-align: center; font-size: 18px; letter-spacing: 2px;">
                    %s
                </div>
                <p style="font-size: 12px; color: #999; margin-top: 30px;">
                    Ссылка действительна 24 часа.<br>
                    Если вы не запрашивали сброс пароля, проигнорируйте это письмо.
                </p>
            </div>
        """.formatted(link, token);

        sendHtmlEmail(toEmail, "Сброс пароля RFID System", htmlContent);
    }

    // <-- НОВОЕ: Информативное письмо о создании аккаунта -->
    @Override
    public void sendWelcomeNewUserEmail(String toEmail, String username) {
        String htmlContent = """
            <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #e0e0e0; border-radius: 8px;">
                <h2 style="color: #333;">Добро пожаловать в систему RFID!</h2>
                <p style="font-size: 16px; color: #555;">
                    Здравствуйте! Администратор добавил ваши данные в систему контроля доступа.
                </p>
                <div style="background-color: #f8f9fa; padding: 15px; border-radius: 5px; margin: 20px 0;">
                    <p style="margin: 0; color: #333; font-size: 16px;"><strong>Ваш логин:</strong> %s</p>
                    <p style="margin: 8px 0 0 0; color: #333; font-size: 16px;"><strong>Ваш Email:</strong> %s</p>
                </div>
                <p style="font-size: 16px; color: #555;">
                    Теперь вы можете использовать наше мобильное приложение. Откройте приложение, выберите <strong>«Регистрация»</strong>, и следуйте инструкциям для установки вашего личного пароля.
                </p>
            </div>
        """.formatted(username, toEmail);

        sendHtmlEmail(toEmail, "Ваш аккаунт создан — RFID System", htmlContent);
    }

    private void sendHtmlEmail(String to, String subject, String htmlContent) {
        try {
            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom("rimkoilya20@security-system.com");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            emailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }
}
