package com.ledgerFlow.common;

import org.springframework.beans.factory.annotation.Value;

public record HealthResponse(String status ,  String app) {
}
