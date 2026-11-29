package com.delta.rent.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 申诉列表查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AppealQueryDTO extends PageQueryDTO {

    /** 申诉状态，可为空 */
    private String status;
}
