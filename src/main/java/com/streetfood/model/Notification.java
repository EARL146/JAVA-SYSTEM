package com.streetfood.model;
import java.time.LocalDateTime;
public record Notification(long id,String type,String title,String message,boolean read,LocalDateTime createdAt) { }
