package com.example.hengtai.dto;

import lombok.Data;
import java.util.List;

/**
 * 规则创建/更新请求DTO
 * 用于接收前端提交的规则配置信息，包含节点和连接关系
 */
@Data
public class RuleRequest {
    private String uuid;
    private String name;
    private String description;
    private Integer status;
    private String deviceUuid;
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
