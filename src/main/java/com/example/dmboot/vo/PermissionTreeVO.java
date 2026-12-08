package com.example.dmboot.vo;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
public class PermissionTreeVO {
    private Long id;
    private Long parentId;
    private String name;
    private Integer type;
    private String perms;
    private String path;
    private String component;
    private List<PermissionTreeVO> children = new ArrayList<>();
}