package com.example.hengtai.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 规则响应DTO
 * 用于返回规则的完整配置信息给前端展示，包含节点和连接关系
 */
@Data
public class RuleResponse {
    private String uuid;
    private String name;
    private String description;
    private Integer status;
    private String deviceUuid;
    private Integer version;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<RuleNodeDTO> nodes;
    private List<RuleEdgeDTO> edges;

    // 内部类：节点DTO
    @Data
    public static class RuleNodeDTO {
        private String uuid;
        private String nodeType;
        private String nodeName;
        private Integer posX;
        private Integer posY;
        private String config;
    }

    // 内部类：边DTO（节点连接线）
    @Data
    public static class RuleEdgeDTO {
        private String uuid;
        private String sourceNodeUuid;
        private String targetNodeUuid;
        private String sourcePort;
        private String targetPort;
    }
}
