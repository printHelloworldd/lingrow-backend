package com.print_hello_world.lingrow_backend.entity.revenuecat;

import java.util.Date;

import lombok.Data;

@Data
public class Entitlement {
    private final Date expiresDate;
    private final Date gracePeriodExpiresDate;
}
