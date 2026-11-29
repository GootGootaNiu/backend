package com.delta.rent.mapper;

import com.delta.rent.entity.UserEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户 Mapper。
 *
 * <p>简单查询也统一写在 XML 中，便于维护和审查 SQL。</p>
 */
@Mapper
public interface UserMapper {

    /**
     * 根据账号查询用户。
     *
     * @param username 账号
     * @return 用户
     */
    UserEntity selectByUsername(@Param("username") String username);

    /**
     * 根据主键查询用户。
     *
     * @param id 用户 ID
     * @return 用户
     */
    UserEntity selectById(@Param("id") Long id);

    /**
     * 统计用户总数。
     *
     * @return 总数
     */
    long countAll();

    /**
     * 新增用户。
     *
     * @param user 用户
     * @return 影响行数
     */
    int insert(UserEntity user);

    /**
     * 分页查询用户。
     *
     * @param keyword 关键词
     * @param role    角色
     * @param status  状态
     * @param offset  偏移量
     * @param size    每页条数
     * @return 用户列表
     */
    List<UserEntity> selectPage(@Param("keyword") String keyword,
                          @Param("role") String role,
                          @Param("status") Integer status,
                          @Param("offset") int offset,
                          @Param("size") int size);

    /**
     * 统计用户分页总数。
     *
     * @param keyword 关键词
     * @param role    角色
     * @param status  状态
     * @return 总数
     */
    long countPage(@Param("keyword") String keyword,
                   @Param("role") String role,
                   @Param("status") Integer status);

    /**
     * 修改用户状态（封禁/解封）。
     *
     * @param id     用户 ID
     * @param status 状态
     * @return 影响行数
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 更新用户资料。
     *
     * @param user 用户
     * @return 影响行数
     */
    int update(UserEntity user);

    /**
     * 重置密码。
     *
     * @param id       用户 ID
     * @param password 加密后的密码
     * @return 影响行数
     */
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    /**
     * 删除用户。
     *
     * @param id 用户 ID
     * @return 影响行数
     */
    int delete(@Param("id") Long id);
}
