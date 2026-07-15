package com.companycrm.dto;

import lombok.*;

import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CallingListDto {

    private String companyName;
    private String hrName;
    private String mobile;
    private LocalTime reminderTime;
    private String reminderNote;

}