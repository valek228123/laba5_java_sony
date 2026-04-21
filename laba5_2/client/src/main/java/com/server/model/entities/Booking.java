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
    private String eventTitle;
    private String date;
    private String time;
    private String userLastName;
    private String culturalCenterName;
}
