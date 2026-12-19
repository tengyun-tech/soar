package com.soar.system.service.impl;

import com.soar.auth.utils.SecurityUtil;
import com.soar.core.exception.business.BusinessException;
import com.soar.common.model.TreeData;
import com.soar.util.DataUtil;
import com.soar.util.IdUtils;
import com.soar.util.StringUtils;
import com.soar.system.domain.SysDept;
import com.soar.system.mapper.SysDeptMapper;
import com.soar.system.service.ISysDeptService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 部门管理 服务实现
 *
 * @author apple
 * @date 2022/03/23
 */
@Service
public class SysDeptServiceImpl implements ISysDeptService {
    private final SysDeptMapper deptMapper;

    public SysDeptServiceImpl(SysDeptMapper deptMapper) {
        this.deptMapper = deptMapper;
    }

    @Override
    public List<SysDept> selectList(Long orgId, Long parentId, String deptCode, String deptName, Integer delFlag, Integer status) {
        return deptMapper.selectList(orgId, parentId, deptCode, deptName, delFlag, status);
    }

    @Override
    public boolean checkDeptExistUser(Long deptId) {
        int result = deptMapper.checkDeptExistUser(deptId);
        return result > 0;
    }

    @Override
    public boolean checkDeptCodeUnique(Long id, String deptCode) {
        long deptId = StringUtils.isNull(id) ? -1L : id;
        List<SysDept> deptList = deptMapper.checkDeptCodeUnique(deptCode);
        if (deptList != null) {
            for (SysDept sysDept : deptList) {
                if (StringUtils.isNotNull(sysDept) && sysDept.getId() != deptId) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public boolean checkDeptNameUnique(Long id, Long parentId, String deptName) {
        long deptId = StringUtils.isNull(id) ? -1L : id;
        List<SysDept> deptList = deptMapper.checkDeptNameUnique(deptName, parentId);
        if (deptList != null) {
            for (SysDept sysDept : deptList) {
                if (StringUtils.isNotNull(sysDept) && sysDept.getId() != deptId) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public SysDept selectById(Long deptId) {
        return deptMapper.selectById(deptId);
    }

    @Override
    public List<SysDept> selectByCode(String deptCode) {
        deptCode += "%";
        return deptMapper.selectByCode(deptCode);
    }

    @Override
    @CacheEvict(value = "SysDeptServiceImpl", allEntries = true)
    public boolean insert(SysDept dept) {
        if (dept.getId() == null) {
            dept.setId(IdUtils.nextId());
        }
        //查找上级
        SysDept parent = dept.getParentId() == null ? null : deptMapper.selectById(dept.getParentId());
        if (parent != null) {
            dept.setAncestors(parent.getAncestors() + parent.getId() + ",");
        } else {
            dept.setAncestors("0,");
        }
        dept.setDelFlag(0);
        dept.setCreatedBy(SecurityUtil.getUserId());
        dept.setCreatedAt(new Date());
        dept.setUpdatedBy(dept.getCreatedBy());
        dept.setUpdatedAt(dept.getCreatedAt());
        return deptMapper.insert(dept) > 0;
    }

    @Override
    @Transactional
    @CacheEvict(value = "SysDeptServiceImpl", allEntries = true)
    public boolean update(SysDept dept) {
        SysDept oldDept = dept.getId() == null ? null : deptMapper.selectById(dept.getId());
        if (oldDept == null) {
            return false;
        }
        if (dept.getParentId() == null) {
            dept.setAncestors("0,");
        } else if (!dept.getParentId().equals(oldDept.getParentId())) {
            //上级发生变化，需要更新所有子节点
            SysDept parent = deptMapper.selectById(dept.getParentId());
            if (parent != null) {
                String ancestors = parent.getAncestors() + parent.getId() + ",";
                dept.setAncestors(ancestors);
                updateDeptChildren(dept, ancestors);
            }
        }
        dept.setUpdatedBy(SecurityUtil.getUserId());
        dept.setUpdatedAt(new Date());
        return deptMapper.update(dept) > 0;
    }

    @Override
    @CacheEvict(value = "SysDeptServiceImpl", allEntries = true)
    public boolean deleteById(Long deptId, boolean force) {
        SysDept d = selectById(deptId);
        if (d == null) {
            throw new BusinessException("部门【" + deptId + "】不存在");
        }
        if (hasChildDept(d.getId())) {
            throw new BusinessException("存在下级部门,不允许删除");
        }
        if (checkDeptExistUser(d.getId())) {
            throw new BusinessException("部门存在用户,不允许删除");
        }
        return deptMapper.deleteById(deptId, force) > 0;
    }

    @Override
    @Transactional
    public boolean deleteByIds(Long[] ids, boolean force) {
        for (Long id : ids) {
            if (!this.deleteById(id, force)) {
                throw new BusinessException("删除部门【" + id + "】失败");
            }
        }
        return true;
    }

    @Override
    public List<SysDept> selectChildren(Long parentId) {
        return deptMapper.selectList(null, parentId, null, null, 0, null);
    }

    @Override
    public List<SysDept> deptTreeTableData(Long orgId, Long parentId, String deptCode, String deptName, Integer delFlag, Integer status) {
        List<SysDept> deptList = deptMapper.selectList(orgId, parentId, deptCode, deptName, delFlag, status);
        return buildTreeTableData(deptList);
    }

    @Override
    @Cacheable(value = "SysDeptServiceImpl", keyGenerator = "customKeyGenerator")
    public List<TreeData> deptTreeSelectData() {
        List<SysDept> sysDeptList = deptMapper.selectList(null, null, null, null, 0, null);
        return getTreeData(sysDeptList, null, null);
    }

    @Override
    public List<SysDept> children(Long deptId, Integer level) {
        if (level == null) {
            level = 0;
        }
        if (deptId == null) {
            return deptMapper.selectList(null, null, null, null, null, null);
        }
        SysDept dept = selectById(deptId);
        if (dept != null) {
            String ancestors = dept.getAncestors() + dept.getId() + "," + "%" +
                    ",%,".repeat(Math.max(0, level));
            return deptMapper.selectDeptByAncestor(ancestors);
        }
        return new ArrayList<>();
    }


    @Override
    public boolean hasChildDept(Long parentId) {
        return deptMapper.hasChildDept(parentId) > 0;
    }


    private void updateDeptChildren(SysDept parent, String ancestors) {
        List<SysDept> childrenList = this.selectChildren(parent.getId());
        for (SysDept children : childrenList) {
            children.setAncestors(ancestors + parent.getId() + ",");
            //太慢了，暂时不递归更新子节点
            //updateDeptChildren(children, children.getAncestors());
        }
        if (!childrenList.isEmpty()) {
            deptMapper.updateDeptChildren(childrenList);
        }
    }


    public List<TreeData> getTreeData(List<SysDept> list, String label, String value) {
        List<TreeData> returnList = new ArrayList<>();
        Map<String, TreeData> map = new HashMap<>();
        for (SysDept t : list) {
            TreeData treeData = new TreeData();
            treeData.setId(t.getId());
            String labelValue = StringUtils.isEmpty(label) ? t.getDeptName() : (String) DataUtil.get(t, label, "");
            String valueValue = StringUtils.isEmpty(value) ? String.valueOf(t.getId()) : String.valueOf(DataUtil.get(t, value, ""));
            treeData.setLabel(labelValue);
            treeData.setValue(valueValue);
            treeData.setCode(t.getDeptCode());
            treeData.setOrderNum(t.getOrderNum());
            treeData.setParent(t.getParentId() == null ? null : String.valueOf(t.getParentId()));
            treeData.setData(t);
            map.put(String.valueOf(t.getId()), treeData);
        }

        for (String key : map.keySet()) {
            TreeData item = map.get(key);
            TreeData parent = null;
            if (!StringUtils.isEmpty(item.getParent()) && map.containsKey(item.getParent())) {
                parent = map.get(item.getParent());
            }
            if (parent == null) {
                //没有上级，直接加入返回列表
                returnList.add(item);
                continue;
            }
            parent.addChild(item);
        }
        return returnList;
    }


    /**
     * 根据父节点的ID获取所有子节点
     *
     * @param list 分类表
     * @return String
     */
    public List<SysDept> buildTreeTableData(List<SysDept> list) {
        List<SysDept> returnList = new ArrayList<>();
        Map<String, SysDept> map = new HashMap<>();
        for (SysDept t : list) {
            map.put(String.valueOf(t.getId()), t);
        }
        for (SysDept t : list) {
            String key = t.getParentId() == null ? null : String.valueOf(t.getParentId());
            SysDept parent = null;
            if (map.containsKey(key)) {
                parent = map.get(key);
            }
            if (parent == null) {
                //没有父节点，就做为第一级
                returnList.add(t);
            } else {
                parent.addChild(t);
            }
        }
        return returnList;
    }
}
