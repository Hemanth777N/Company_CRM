package com.companycrm.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrContactDto {

    private Long id;
    private String hrName;
    private String email;
    private String mobile;
    private String linkedin;
    private Long companyId;

}