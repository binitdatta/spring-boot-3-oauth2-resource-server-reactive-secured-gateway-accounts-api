package com.manh.model;

import java.util.List;

public record User(String id, String email, String firstName, String lastName, List<Account> accounts) {
}

