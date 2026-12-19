package com.soar.system.service.impl;

import com.soar.auth.utils.SecurityUtil;
import com.soar.socket.domain.MessageType;
import com.soar.util.StringUtils;
import com.soar.system.domain.SysMsg;
import com.soar.system.mapper.SysMsgMapper;
import com.soar.system.service.ISysMsgService;
import com.soar.socket.domain.MessageData;
import com.soar.socket.domain.WebSocketMessage;
import com.soar.web.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 系统消息 服务层实现
 *
 * @author admin
 * @date 2024/08/01 11:57
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class SysMsgServiceImpl implements ISysMsgService {

    private final SysMsgMapper sysMsgMapper;
    private final MessageService messageService;

    /**
     * 查询系统消息信息
     *
     * @param id 系统消息ID
     * @return 系统消息信息
     */
    @Override
    public SysMsg selectById(Long id) {
        return sysMsgMapper.selectById(id);
    }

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
    @Override
    public List<SysMsg> selectList(String msgId, Long groupId, String type, Long sender, Long receiver, String content, Long readed) {
        return sysMsgMapper.selectList(msgId, groupId, type, sender, receiver, content, readed);
    }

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
     * @date 2024/8/1 18:28
     */
    @Override
    public List<SysMsg> userMsgList(String msgId, Long groupId, String type, Long userId, String content, Long readed) {
        return sysMsgMapper.userMsgList(msgId, groupId, type, userId, content, readed);
    }

    /**
     * 新增系统消息
     *
     * @param sysMsg 系统消息信息
     * @return 结果
     */
    @Override
    public boolean insert(SysMsg sysMsg) {
        if (sysMsg.getCreatedAt() == null) sysMsg.setCreatedAt(new Date());
        try {
            if (sysMsg.getCreatedBy() == null) sysMsg.setCreatedBy(SecurityUtil.getUserId());
        } catch (Exception e) {
            log.error("未登录");
        }
        if (StringUtils.isEmpty(sysMsg.getMsgId())) {
            sysMsg.setMsgId(StringUtils.genUUID());
        }
        sysMsg.setReaded(0L);
        sysMsg.setUpdatedAt(sysMsg.getCreatedAt());
        sysMsg.setUpdatedBy(sysMsg.getCreatedBy());
        return sysMsgMapper.insert(sysMsg) > 0;
    }

    /**
     * 发送系统消息
     *
     * @param receivers
     * @param msg
     * @return com.soar.system.domain.SysMsg
     * @author Tengyun Tech
     * @date 2024/8/2 10:06
     */
    @Override
    public boolean sendSystemMsg(Long[] receivers, String msg) {
        if (receivers != null && receivers.length > 0) {
            for (Long receiver : receivers) {
                SysMsg sysMsg = new SysMsg();
                sysMsg.setMsgId(StringUtils.genUUID());
                sysMsg.setGroupId(SysMsg.GROUP_SYSTEM);
                sysMsg.setType(SysMsg.TYPE_TEXT);
                sysMsg.setSender(1L);
                sysMsg.setReceiver(receiver);
                sysMsg.setContent(msg);
                sysMsg.setSenderName("系统消息");
                if (insert(sysMsg)) {
                    //通过websocket发送消息
                    messageService.sendMsg(WebSocketMessage.build().addReceiver(String.valueOf(receiver))
                            .setData(MessageData.build().setType(MessageType.MSG).setData(sysMsg)));
                }
            }
            return true;
        }
        return false;
    }

    /**
     * 新增异步下载完成消息
     *
     * @param receiver
     * @param msgId
     * @param msg
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/8/1 10:00
     */
    @Override
    public SysMsg sendDownloadMsg(String msgId, Long receiver, String msg) {
        SysMsg sysMsg = new SysMsg();
        sysMsg.setMsgId(msgId);
        sysMsg.setGroupId(SysMsg.GROUP_DOWNLOAD);
        sysMsg.setType(SysMsg.TYPE_TEXT);
        sysMsg.setSender(1L);
        sysMsg.setReceiver(receiver);
        sysMsg.setContent(msg);
        sysMsg.setSenderName("系统消息");
        if (insert(sysMsg)) {
            //通过websocket发送消息
            messageService.sendMsg(WebSocketMessage.build().addReceiver(String.valueOf(receiver))
                    .setData(MessageData.build().setType(MessageType.MSG).setData(sysMsg)));
            return sysMsg;
        }
        return null;
    }

    /**
     * 修改系统消息
     *
     * @param sysMsg 系统消息信息
     * @return 结果
     */
    @Override
    public boolean update(SysMsg sysMsg) {
        sysMsg.setUpdatedAt(new Date());
        try {
            sysMsg.setUpdatedBy(SecurityUtil.getUserId());
        } catch (Exception e) {
            log.error("未登录");
        }
        return sysMsgMapper.updateById(sysMsg) > 0;
    }

    /**
     * 保存系统消息
     *
     * @param sysMsg 系统消息信息
     * @return 结果
     */
    @Override
    public boolean save(SysMsg sysMsg) {
        Long id = sysMsg.getId();
        if (StringUtils.isNotNull(id)) {
            return update(sysMsg);
        }
        return insert(sysMsg);
    }

    /**
     * 删除系统消息信息
     *
     * @param id 系统消息ID
     * @return 结果
     */
    @Override
    public boolean deleteById(Long id) {
        return sysMsgMapper.deleteById(id) > 0;
    }

    /**
     * 批量删除系统消息对象
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public boolean deleteByIds(Long[] ids) {
        return sysMsgMapper.deleteByIds(ids) > 0;
    }

    /**
     * 阅读全部未读消息
     *
     * @param userId 用户ID
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/8/1 21:00
     */
    @Override
    public boolean readAll(Long userId) {
        return sysMsgMapper.readAll(userId);
    }

    @Override
    public int deleteBySender(String sender) {
        return sysMsgMapper.deleteBySender(sender);
    }
}
