package com.example.hengtai.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 数据点实体类
 * 对应数据库data_point表，存储寄存器组下的具体数据点信息
 */
@Data
public class DataPoint {
    private Long id;
    private String uuid;
    private String registerGroupUuid;
    private String name;
    private String type;
    private Integer regIdx;
    private Integer bitStart;
    private Integer bitLength;
    private LocalDateTime createTime;
}
