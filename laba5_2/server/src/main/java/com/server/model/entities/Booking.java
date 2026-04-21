package com.server.model.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Booking implements Serializable {
    private Long id;
    private String eventTitle;         // Наименование мероприятия
    private String date;               // Дата (строкой, чтобы не усложнять)
    private String time;               // Время
    private String userLastName;       // Фамилия бронирующего
    private String culturalCenterName; // Культурный центр
}
