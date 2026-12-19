package com.soar.system.service;

import com.soar.system.domain.SysMsg;

import java.util.List;

/**
 * 系统消息 Service接口
 *
 * @author admin
 * @date 2024/08/01 11:57
 */
public interface ISysMsgService {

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
    List<SysMsg> selectList(String msgId, Long groupId, String type, Long sender, Long receiver, String content, Long readed);

    /**
     * 用户消息
     *
     * @param msgId
     * @param groupId
     * @param type
     * @param userId
     * @param content
     * @param readed
     * @return java.util.List<com.soar.system.domain.SysMsg>
     * @author Tengyun Tech
     * @date 2024/8/1 18:27
     */
    List<SysMsg> userMsgList(String msgId, Long groupId, String type, Long userId, String content, Long readed);

    /**
     * 新增系统消息
     *
     * @param sysMsg 系统消息信息
     * @return 结果
     */
    boolean insert(SysMsg sysMsg);

    /**
     * 发送系统消息
     *
     * @param receivers
     * @param content
     * @return com.soar.system.domain.SysMsg
     * @author Tengyun Tech
     * @date 2024/8/2 10:03
     */
    boolean sendSystemMsg(Long[] receivers, String content);

    /**
     * 新增异步下载完成消息
     *
     * @param msgId    消息ID
     * @param receiver 接收人
     * @param msg      消息内容
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/8/1 09:50
     */
    SysMsg sendDownloadMsg(String msgId, Long receiver, String msg);

    /**
     * 修改系统消息
     *
     * @param sysMsg 系统消息信息
     * @return 结果
     */
    boolean update(SysMsg sysMsg);

    /**
     * 保存系统消息
     *
     * @param sysMsg 系统消息信息
     * @return 结果
     */
    boolean save(SysMsg sysMsg);

    /**
     * 删除系统消息信息
     *
     * @param id 系统消息ID
     * @return 结果
     */
    boolean deleteById(Long id);

    /**
     * 批量删除系统消息信息
     *
     * @param ids 需要删除的系统消息ID
     * @return 结果
     */
    boolean deleteByIds(Long[] ids);

    /**
     * 阅读全部未读消息
     *
     * @param userId 用户ID
     * @return void
     * @author Tengyun Tech
     * @date 2024/8/1 20:59
     */
    boolean readAll(Long userId);

    /**
     * 根据发送人删除消息
     *
     * @param sender 发送人
     * @return int
     * @author Tengyun Tech
     * @date 2025/8/14 17:47
     */
    int deleteBySender(String sender);
}
