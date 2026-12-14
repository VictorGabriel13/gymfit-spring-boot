package com.ifrn.academia.dto;

import com.ifrn.academia.entities.Goal;

public record ProfileRequest(String name, String telephone, Goal goal) {
}