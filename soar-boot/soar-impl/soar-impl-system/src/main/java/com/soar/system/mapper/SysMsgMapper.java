package com.soar.system.mapper;

import com.soar.system.domain.SysMsg;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统消息 数据层
 *
 * @author admin
 * @date 2024/08/01 11:57
 */
@Mapper
public interface SysMsgMapper {

    /**
     * 查询系统消息信息
     *
     * @param id 系统消息ID
     * @return 系统消息信息
     */
    SysMsg selectById(Long id);

    /**
     * 查询系统消息列表
     *
     * @param msgId    消息ID
     * @param groupId  消息分组
     * @param type     消息类型
     * @param sender   发送人
     * @param receiver 接收人
     * @param content  内容
     * @param readed   已读标志
     * @return 系统消息集合
     */
    List<SysMsg> selectList(@Param("msgId") String msgId, @Param("groupId") Long groupId, @Param("type") String type, @Param("sender") Long sender, @Param("receiver") Long receiver, @Param("content") String content, @Param("readed") Long readed);

    /**
     * 用户消息
     *
     * @param msgId
     * @param groupId
     * @param type
     * @param userId
     * @param content
     * @param readed
     * @return
     * @author Tengyun Tech
     * @date 2024/8/1 18:30
     */
    List<SysMsg> userMsgList(@Param("msgId") String msgId, @Param("groupId") Long groupId, @Param("type") String type, @Param("userId") Long userId, @Param("content") String content, @Param("readed") Long readed);

    /**
     * 新增系统消息
     *
     * @param sysMsg 系统消息信息
     * @return 结果
     */
    int insert(SysMsg sysMsg);

    /**
     * 修改系统消息
     *
     * @param sysMsg 系统消息信息
     * @return 结果
     */
    int updateById(SysMsg sysMsg);

    /**
     * 删除系统消息
     *
     * @param id 系统消息ID
     * @return 结果
     */
    int deleteById(Long id);

    /**
     * 批量删除系统消息
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    int deleteByIds(Long[] ids);

    /**
     * 阅读全部未读消息
     *
     * @param userId 用户ID
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/8/1 21:00
     */
    boolean readAll(@Param("userId") Long userId);

    int deleteBySender(String sender);
}
