package com.delta.rent.mapper;

import com.delta.rent.entity.UserAccountEntity;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 用户收款账户 Mapper。
 */
@Mapper
public interface UserAccountMapper {

    /**
     * 用户收款账户列表。
     *
     * @param userId 用户 ID
     * @return 列表
     */
    @Select("SELECT * FROM t_user_account WHERE user_id = #{userId} ORDER BY is_default DESC, id DESC")
    List<UserAccountEntity> selectByUser(@Param("userId") Long userId);

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 账户
     */
    @Select("SELECT * FROM t_user_account WHERE id = #{id}")
    UserAccountEntity selectById(@Param("id") Long id);

    /**
     * 新增。
     *
     * @param account 账户
     * @return 影响行数
     */
    @Insert("INSERT INTO t_user_account (user_id, channel, account_name, account_no, qr_url, is_default) " +
            "VALUES (#{userId}, #{channel}, #{accountName}, #{accountNo}, #{qrUrl}, #{isDefault})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserAccountEntity account);

    /**
     * 更新。
     *
     * @param account 账户
     * @return 影响行数
     */
    @Update("UPDATE t_user_account SET channel = #{channel}, account_name = #{accountName}, " +
            "account_no = #{accountNo}, qr_url = #{qrUrl}, is_default = #{isDefault} WHERE id = #{id} AND user_id = #{userId}")
    int update(UserAccountEntity account);

    /**
     * 删除。
     *
     * @param id     主键
     * @param userId 用户 ID
     * @return 影响行数
     */
    @Delete("DELETE FROM t_user_account WHERE id = #{id} AND user_id = #{userId}")
    int delete(@Param("id") Long id, @Param("userId") Long userId);

    /**
     * 清空默认账户。
     *
     * @param userId 用户 ID
     * @return 影响行数
     */
    @Update("UPDATE t_user_account SET is_default = 0 WHERE user_id = #{userId}")
    int clearDefault(@Param("userId") Long userId);
}
