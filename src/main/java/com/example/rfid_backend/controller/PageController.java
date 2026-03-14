package com.example.rfid_backend.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class PageController {

    @GetMapping("/activate")
    @ResponseBody
    public String getActivationPage(@RequestParam("token") String token) {
        // Эта ссылка заставит телефон открыть приложение
        String appLink = "rfidapp://activate?token=" + token;

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <title>Активация RFID</title>
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <style>
                    body { font-family: sans-serif; text-align: center; padding: 40px; }
                    .btn {
                        display: inline-block;
                        background-color: #007bff;
                        color: white;
                        padding: 15px 30px;
                        text-decoration: none;
                        border-radius: 5px;
                        font-size: 18px;
                        margin-top: 20px;
                    }
                </style>
            </head>
            <body>
                <h2>Почти готово!</h2>
                <p>Нажмите кнопку ниже, чтобы открыть приложение и задать пароль.</p>
                
                <a href="%s" class="btn">ОТКРЫТЬ ПРИЛОЖЕНИЕ</a>
                
                <p style="margin-top:30px; color: #999; font-size: 12px;">
                    Если ничего не происходит, убедитесь, что приложение установлено.
                </p>
                
                <script>
                    // Пытаемся открыть автоматически
                    window.location.href = "%s";
                </script>
            </body>
            </html>
        """.formatted(appLink, appLink);
    }

    @GetMapping("/reset-password")
    @ResponseBody
    public String getResetPasswordPage(@RequestParam("token") String token) {
        String appLink = "rfidapp://reset-password?token=" + token;

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <title>Сброс пароля RFID</title>
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <style>
                    body { font-family: sans-serif; text-align: center; padding: 40px; }
                    .btn {
                        display: inline-block; background-color: #dc3545; color: white;
                        padding: 15px 30px; text-decoration: none; border-radius: 5px;
                        font-size: 18px; margin-top: 20px;
                    }
                </style>
            </head>
            <body>
                <h2>Сброс пароля</h2>
                <p>Нажмите кнопку ниже, чтобы открыть приложение и задать новый пароль.</p>
                <a href="%s" class="btn">ОТКРЫТЬ ПРИЛОЖЕНИЕ</a>
                <script>window.location.href = "%s";</script>
            </body>
            </html>
        """.formatted(appLink, appLink);
    }
}
