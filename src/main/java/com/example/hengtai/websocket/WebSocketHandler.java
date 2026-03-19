package com.example.hengtai.websocket;

/**
 * WebSocket处理器
 * 处理实时通信消息，包括心跳检测和全局变量更新
 */
import com.example.hengtai.entity.GlobalVariable;
import com.example.hengtai.service.GlobalVariableService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket 处理器
 * 处理实时通信消息，包括心跳检测和全局变量更新
 */
@Slf4j
@Component
public class WebSocketHandler extends TextWebSocketHandler {

    @Autowired
    private GlobalVariableService globalVariableService;

    @Autowired
    private ObjectMapper objectMapper;

    /** 存储所有活跃的 WebSocket 会话 */
    private static final ConcurrentHashMap<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    /** 时间格式化器 */
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 连接建立后触发
     * @param session WebSocket 会话
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.put(session.getId(), session);
        log.info("WebSocket连接建立: sessionId={}, 当前连接数={}", session.getId(), sessions.size());
    }

    /**
     * 连接关闭后触发
     * @param session WebSocket 会话
     * @param status 关闭状态
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session.getId());
        log.info("WebSocket连接关闭: sessionId={}, status={}, 当前连接数={}", 
                session.getId(), status, sessions.size());
    }

    /**
     * 处理客户端发送的文本消息
     * @param session WebSocket 会话
     * @param message 文本消息
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        log.debug("WebSocket收到消息: sessionId={}, payload={}", session.getId(), payload);

        try {
            JsonNode jsonNode = objectMapper.readTree(payload);
            String type = jsonNode.get("type").asText();

            switch (type) {
                case "ping":
                    handlePing(session);
                    break;
                case "updateGlobalVariable":
                    handleUpdateGlobalVariable(session, jsonNode);
                    break;
                default:
                    log.warn("未知的消息类型: sessionId={}, type={}", session.getId(), type);
                    sendErrorResponse(session, "未知的消息类型: " + type);
            }
        } catch (Exception e) {
            log.error("消息处理失败: sessionId={}, error={}", session.getId(), e.getMessage());
            sendErrorResponse(session, "消息处理失败: " + e.getMessage());
        }
    }

    /**
     * 处理心跳消息
     * 客户端发送 {type: "ping"}，服务端返回 {type: "pong", timestamp: "..."}
     * @param session WebSocket 会话
     */
    private void handlePing(WebSocketSession session) throws IOException {
        ObjectNode response = objectMapper.createObjectNode();
        response.put("type", "pong");
        response.put("timestamp", LocalDateTime.now().format(formatter));
        sendMessage(session, response);
    }

    /**
     * 处理全局变量更新消息
     * 客户端发送 {type: "updateGlobalVariable", uuid: "...", value: "..."}
     * @param session WebSocket 会话
     * @param jsonNode 请求消息体
     */
    private void handleUpdateGlobalVariable(WebSocketSession session, JsonNode jsonNode) throws IOException {
        String uuid = jsonNode.get("uuid").asText();
        String value = jsonNode.get("value").asText();
        log.info("更新全局变量: sessionId={}, uuid={}, value={}", session.getId(), uuid, value);

        GlobalVariable updated = globalVariableService.update(uuid, value);

        ObjectNode response = objectMapper.createObjectNode();
        if (updated != null) {
            response.put("type", "success");
            response.put("message", "全局变量更新成功");
            ObjectNode data = objectMapper.createObjectNode();
            data.put("uuid", updated.getUuid());
            data.put("value", updated.getVariableValue());
            data.put("timestamp", updated.getUpdateTime().format(formatter));
            response.set("data", data);
            log.info("全局变量更新成功: uuid={}", uuid);
        } else {
            response.put("type", "error");
            response.put("message", "全局变量不存在");
            log.warn("全局变量不存在: uuid={}", uuid);
        }
        sendMessage(session, response);
    }

    /**
     * 发送消息到指定会话
     * @param session WebSocket 会话
     * @param message 消息内容
     */
    private void sendMessage(WebSocketSession session, ObjectNode message) throws IOException {
        if (session.isOpen()) {
            session.sendMessage(new TextMessage(message.toString()));
        }
    }

    /**
     * 发送错误响应
     * @param session WebSocket 会话
     * @param errorMessage 错误信息
     */
    private void sendErrorResponse(WebSocketSession session, String errorMessage) throws IOException {
        ObjectNode response = objectMapper.createObjectNode();
        response.put("type", "error");
        response.put("message", errorMessage);
        sendMessage(session, response);
    }

    /**
     * 广播消息到所有连接的客户端
     * @param message 消息内容
     */
    public void broadcastMessage(ObjectNode message) {
        log.debug("广播消息: 当前连接数={}, message={}", sessions.size(), message);
        sessions.values().forEach(session -> {
            try {
                sendMessage(session, message);
            } catch (IOException e) {
                log.error("广播消息失败: sessionId={}, error={}", session.getId(), e.getMessage());
            }
        });
    }
}
