package com.print_hello_world.lingrow_backend.entity.firestore;

import java.util.Date;

import lombok.Data;

@Data
public class User {
    private String email;
    private String fcmToken;
    private String id;
    private Integer usedToday;
    private Date lastResetDate;
}
