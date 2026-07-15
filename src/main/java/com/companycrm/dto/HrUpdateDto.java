package com.companycrm.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrUpdateDto {

    private Long id;
    private String updateText;
    private Long companyId;
    private String companyName;
    private Long hrContactId;
    private String hrName;
    private Long createdByUserId;
    private String createdByName;
    private Long timestamp;

}