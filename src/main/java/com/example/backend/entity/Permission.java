package com.example.backend.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
public class Permission {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String permissionName;
    private String permissionKey;
    private String description;
}
