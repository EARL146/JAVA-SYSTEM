package com.streetfood.model;
public record Category(long id, String name, String description, String status) { @Override public String toString() { return name; } }
