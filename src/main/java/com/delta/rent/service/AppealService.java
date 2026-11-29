package com.delta.rent.service;

import com.delta.rent.common.PageResult;
import com.delta.rent.dto.AppealCreateDTO;
import com.delta.rent.dto.AppealHandleDTO;
import com.delta.rent.dto.AppealQueryDTO;
import com.delta.rent.vo.AppealVO;

/**
 * 申诉工单服务接口。
 */
public interface AppealService {

    /**
     * 提交申诉。
     *
     * @param userId 发起人 ID
     * @param dto    申诉参数
     * @return 申诉详情
     */
    AppealVO create(Long userId, AppealCreateDTO dto);

    /**
     * 我的申诉。
     *
     * @param userId 用户 ID
     * @param query  查询参数
     * @return 申诉分页
     */
    PageResult<AppealVO> myAppeals(Long userId, AppealQueryDTO query);

    /**
     * 管理员申诉列表。
     *
     * @param query 查询参数
     * @return 申诉分页
     */
    PageResult<AppealVO> adminAppeals(AppealQueryDTO query);

    /**
     * 管理员仲裁。
     *
     * @param adminId  管理员 ID
     * @param appealId 申诉 ID
     * @param dto      仲裁参数
     */
    void handle(Long adminId, Long appealId, AppealHandleDTO dto);
}
