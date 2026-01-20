package com.print_hello_world.lingrow_backend.entity.revenuecat;

import java.util.Map;

import lombok.Data;

@Data
public class Subscriber {
    private final Map<String, Entitlement> entitlements;
}
