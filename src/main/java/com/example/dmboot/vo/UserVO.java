package com.example.dmboot.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class UserVO {
    private Long id;
    private String username;
    private String nickname;
    private String email;
    private Integer status;
    private LocalDateTime createdAt;
    private List<Long> roleIds;
    private List<String> roleNames;
}