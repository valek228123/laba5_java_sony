package com.server.model.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Event implements Serializable {
    private Long id;
    private String title;
    private String date; // например "2026-04-07"
    private String time; // например "18:30"
    private Long culturalCenterId;
}
