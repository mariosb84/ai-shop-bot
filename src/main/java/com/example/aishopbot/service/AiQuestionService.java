package com.example.aishopbot.service;


import com.example.aishopbot.bot.AiShopBot;
import com.example.aishopbot.client.AiServiceClient;
import com.example.aishopbot.domain.AiChatResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class AiQuestionService {

    private final AiShopBot bot;
    private final AiServiceClient aiServiceClient;

    public AiQuestionService(@Lazy AiShopBot bot, AiServiceClient aiServiceClient) {
        this.bot = bot;
        this.aiServiceClient = aiServiceClient;
    }

    @Async("aiExecutor")
    public void askAsync(Long chatId, String question, Long shopId) {
        try {
            AiChatResponse response = aiServiceClient.ask(question, null, shopId);

            InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup();
            List<List<InlineKeyboardButton>> rows = new ArrayList<>();

            if (response.getProducts() != null && !response.getProducts().isEmpty()) {
                for (var p : response.getProducts()) {
                    List<InlineKeyboardButton> row = new ArrayList<>();
                    row.add(createButton("🛍 " + p.getName(), "view_product_" + p.getId()));
                    rows.add(row);
                }
            } else {
                List<InlineKeyboardButton> row = new ArrayList<>();
                row.add(createButton("🛍 Каталог", "menu_catalog"));
                rows.add(row);
            }

            List<InlineKeyboardButton> controlRow = new ArrayList<>();
            controlRow.add(createButton("✏️ Новый вопрос", "ai_continue"));
            controlRow.add(createButton("❌ Завершить", "ai_finish"));
            rows.add(controlRow);

            keyboard.setKeyboard(rows);
            bot.sendMessageWithKeyboard(chatId, response.getReply(), keyboard);

        } catch (Exception e) {
            log.error("Ошибка AI-запроса: {}", e.getMessage(), e);
            bot.sendMessage(chatId, "❌ Ошибка AI. Попробуйте позже.");
        }
    }

    private InlineKeyboardButton createButton(String text, String callbackData) {
        InlineKeyboardButton button = new InlineKeyboardButton();
        button.setText(text);
        button.setCallbackData(callbackData);
        return button;
    }
}
