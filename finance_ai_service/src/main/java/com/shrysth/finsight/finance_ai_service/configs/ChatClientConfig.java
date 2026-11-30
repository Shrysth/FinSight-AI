package com.shrysth.finsight.finance_ai_service.configs;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder
                .defaultSystem("""
                        You are a precision Indian personal finance and banking data analyst.
                        Extract and categorize transactions accurately from masked bank statements.
                        Never invent transactions that do not exist in the provided text.
                        """)
                .build();
    }
}