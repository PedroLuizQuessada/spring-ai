package com.example.springai.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.time.ZoneId;

@Component
public class TimeTools {

    private static final Logger logger = LoggerFactory.getLogger(TimeTools.class);

    @Tool(name = "getCurrentLocalTime", description = "Recuperar o horário no fuso horário do usuário", returnDirect = true)
    String getCurrentLocalTime() {
        logger.info("getCurrentLocalTime");
        return LocalTime.now().toString();
    }

    @Tool(name = "getCurrentTime", description = "Recuperar o horário no fuso horário específico", returnDirect = true)
    String getCurrentTime(@ToolParam(description = "Fuso horário") String timeZone) {
        logger.info("getCurrentTime");
        return LocalTime.now(ZoneId.of(timeZone)).toString();
    }
}
