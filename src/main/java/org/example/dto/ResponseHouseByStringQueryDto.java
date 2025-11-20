package org.example.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ResponseHouseByStringQueryDto {
    private Integer houseId;
    private String fullAddress;
}
