package org.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Component
public class TelegramBot extends TelegramLongPollingBot {

    private static final Logger log = LoggerFactory.getLogger(TelegramBot.class);

    private final BotProperties botProperties;

    public TelegramBot(BotProperties botProperties) {
        this.botProperties = botProperties;
    }

    @Override
    public String getBotUsername() {
        return botProperties.getName();
    }

    @Override
    public String getBotToken() {
        return botProperties.getToken();
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String chatId = update.getMessage().getChatId().toString();
            String text = update.getMessage().getText();

            if (text.startsWith("/")) {
                handleCommand(chatId, text);
            } else {
                sendMessage(chatId, "Пока я понимаю только команды. Используйте /start");
            }
        }
    }

    private void handleCommand(String chatId, String command) {
        switch (command) {
            case "/start":
                sendMessage(chatId, "Привет! Я бот для туристов. Чем могу помочь?");
                break;
            case "/help":
                sendMessage(chatId, "Доступные команды:\n/start - начать работу\n/help - помощь");
                break;
            default:
                sendMessage(chatId, "Неизвестная команда. Используйте /help для списка команд");
        }
    }

    private void sendMessage(String chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);

        try {
            execute(message);
            log.info("Сообщение отправлено в чат: {}", chatId);
        } catch (TelegramApiException e) {
            log.error("Ошибка отправки сообщения: {}", e.getMessage());
        }
    }
}