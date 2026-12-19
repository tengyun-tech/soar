package com.soar.system.service.impl;

import com.soar.auth.utils.SecurityUtil;
import com.soar.common.model.OperLog;
import com.soar.util.spring.BeanUtils;
import com.soar.system.domain.SysDept;
import com.soar.system.domain.SysOperLog;
import com.soar.system.domain.SysUser;
import com.soar.system.mapper.SysDeptMapper;
import com.soar.system.mapper.SysOperLogMapper;
import com.soar.system.service.ISysOperLogService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 操作日志 服务层处理
 *
 * @author apple
 * @date 2022/03/23
 */
@Service
public class SysOperLogServiceImpl implements ISysOperLogService {

    private static final int JSON_RESULT_MAX_BYTES = 2000;

    private final SysOperLogMapper operLogMapper;
    private final SysDeptMapper sysDeptMapper;

    public SysOperLogServiceImpl(SysOperLogMapper operLogMapper, SysDeptMapper sysDeptMapper) {
        this.operLogMapper = operLogMapper;
        this.sysDeptMapper = sysDeptMapper;
    }

    /**
     * 新增操作日志
     *
     * @param operLog 操作日志对象
     */
    @Override
    public void insert(SysOperLog operLog) {
        SysUser user = SecurityUtil.getUser();
        if(user!=null) {
            if (user.getDept() != null) {
                operLog.setDeptName(user.getDept().getDeptName());
            } else {
                SysDept dept = sysDeptMapper.selectById(user.getDeptId());
                if (dept != null) {
                    operLog.setDeptName(dept.getDeptName());
                }
            }
        }
        trimJsonResult(operLog);
        operLogMapper.insert(operLog);
    }

    private void trimJsonResult(SysOperLog operLog) {
        String jsonResult = operLog.getJsonResult();
        if (jsonResult != null && utf8Length(jsonResult) > JSON_RESULT_MAX_BYTES) {
            operLog.setJsonResult(substringByUtf8Length(jsonResult, JSON_RESULT_MAX_BYTES));
        }
    }

    private int utf8Length(String value) {
        int length = 0;
        for (int i = 0; i < value.length(); ) {
            int codePoint = value.codePointAt(i);
            length += utf8Length(codePoint);
            i += Character.charCount(codePoint);
        }
        return length;
    }

    private String substringByUtf8Length(String value, int maxBytes) {
        int length = 0;
        int endIndex = 0;
        for (int i = 0; i < value.length(); ) {
            int codePoint = value.codePointAt(i);
            int charBytes = utf8Length(codePoint);
            if (length + charBytes > maxBytes) {
                break;
            }
            length += charBytes;
            endIndex = i + Character.charCount(codePoint);
            i = endIndex;
        }
        return value.substring(0, endIndex);
    }

    private int utf8Length(int codePoint) {
        if (codePoint <= 0x7F) {
            return 1;
        }
        if (codePoint <= 0x7FF) {
            return 2;
        }
        if (codePoint <= 0xFFFF) {
            return 3;
        }
        return 4;
    }

    @Override
    public void insert(OperLog operLog) {
        SysOperLog sysOperLog = new SysOperLog();
        BeanUtils.copyProperties(operLog, sysOperLog);
        insert(sysOperLog);
    }

    /**
     * 查询系统操作日志集合
     *
     * @param operLog 操作日志对象
     * @return 操作日志集合
     */
    @Override
    public List<SysOperLog> selectList(SysOperLog operLog) {
        return operLogMapper.selectList(operLog);
    }

    /**
     * 批量删除系统操作日志
     *
     * @param ids 需要删除的数据
     * @return
     */
    @Override
    public int deleteByIds(Integer[] ids) {
        return operLogMapper.deleteByIds(ids);
    }

    /**
     * 查询操作日志详细
     *
     * @param operId 操作ID
     * @return 操作日志对象
     */
    @Override
    public SysOperLog selectById(Integer operId) {
        return operLogMapper.selectById(operId);
    }

    /**
     * 清空操作日志
     */
    @Override
    public void clean() {
        operLogMapper.clean();
    }

}
