package com.lcx.campus.ai.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcx.campus.ai.domain.model.KnowledgeBase;
import com.lcx.campus.ai.domain.model.KnowledgeBaseDetails;
import com.lcx.campus.ai.domain.model.KnowledgeBasePage;
import com.lcx.campus.ai.domain.model.KnowledgeBaseScope;
import com.lcx.campus.ai.port.KnowledgeBaseStorePort;
import com.lcx.campus.ai.infrastructure.persistence.mapper.AiKnowledgeBaseDeptMapper;
import com.lcx.campus.ai.infrastructure.persistence.mapper.AiKnowledgeBaseMapper;
import com.lcx.campus.ai.infrastructure.persistence.mapper.AiKnowledgeBaseRoleMapper;
import com.lcx.campus.ai.infrastructure.persistence.po.AiKnowledgeBaseDeptPo;
import com.lcx.campus.ai.infrastructure.persistence.po.AiKnowledgeBasePo;
import com.lcx.campus.ai.infrastructure.persistence.po.AiKnowledgeBaseRolePo;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class AiKnowledgeBaseRepository implements KnowledgeBaseStorePort {

    private final AiKnowledgeBaseMapper mapper;
    private final AiKnowledgeBaseRoleMapper roleMapper;
    private final AiKnowledgeBaseDeptMapper deptMapper;

    public AiKnowledgeBaseRepository(AiKnowledgeBaseMapper mapper,
                                     AiKnowledgeBaseRoleMapper roleMapper,
                                     AiKnowledgeBaseDeptMapper deptMapper) {
        this.mapper = mapper;
        this.roleMapper = roleMapper;
        this.deptMapper = deptMapper;
    }

    public Optional<KnowledgeBase> findById(Long tenantId, Long knowledgeBaseId) {
        AiKnowledgeBasePo result = mapper.selectOne(new QueryWrapper<AiKnowledgeBasePo>()
                .eq("tenant_id", tenantId)
                .eq("knowledge_base_id", knowledgeBaseId));
        return Optional.ofNullable(result).map(this::toDomain);
    }

    public int insert(AiKnowledgeBasePo knowledgeBase) {
        return mapper.insert(knowledgeBase);
    }

    public int updateByTenantAndId(AiKnowledgeBasePo knowledgeBase) {
        return mapper.update(knowledgeBase, new UpdateWrapper<AiKnowledgeBasePo>()
                .eq("tenant_id", knowledgeBase.getTenantId())
                .eq("knowledge_base_id", knowledgeBase.getKnowledgeBaseId()));
    }

    public int deleteByTenantAndId(Long tenantId, Long knowledgeBaseId) {
        return mapper.delete(new QueryWrapper<AiKnowledgeBasePo>()
                .eq("tenant_id", tenantId)
                .eq("knowledge_base_id", knowledgeBaseId));
    }

    @Override
    public Optional<KnowledgeBaseDetails> findDetails(Long tenantId, Long knowledgeBaseId) {
        return findById(tenantId, knowledgeBaseId).map(value -> new KnowledgeBaseDetails(value,
                new KnowledgeBaseScope(findRoleIds(tenantId, knowledgeBaseId),
                        findDepartmentIds(tenantId, knowledgeBaseId))));
    }

    @Override
    public KnowledgeBasePage page(Long tenantId, String name, Integer status, int pageNo, int pageSize) {
        QueryWrapper<AiKnowledgeBasePo> query = new QueryWrapper<AiKnowledgeBasePo>()
                .eq("tenant_id", tenantId)
                .like(name != null && !name.isBlank(), "name", name)
                .eq(status != null, "status", status)
                .orderByDesc("update_time")
                .orderByDesc("knowledge_base_id");
        Page<AiKnowledgeBasePo> result = mapper.selectPage(Page.of(pageNo, pageSize), query);
        return new KnowledgeBasePage(result.getTotal(), result.getPages(),
                result.getRecords().stream().map(this::toDomain).toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long save(KnowledgeBase knowledgeBase, KnowledgeBaseScope scope) {
        AiKnowledgeBasePo po = toPo(knowledgeBase);
        mapper.insert(po);
        replaceScope(knowledgeBase.tenantId(), po.getKnowledgeBaseId(), scope);
        return po.getKnowledgeBaseId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(KnowledgeBase knowledgeBase, KnowledgeBaseScope scope) {
        updateByTenantAndId(toPo(knowledgeBase));
        replaceScope(knowledgeBase.tenantId(), knowledgeBase.knowledgeBaseId(), scope);
    }

    @Override
    public void updateStatus(Long tenantId, Long knowledgeBaseId, Long updateBy, Integer status) {
        AiKnowledgeBasePo changes = new AiKnowledgeBasePo();
        changes.setStatus(status);
        changes.setUpdateBy(updateBy);
        changes.setUpdateTime(LocalDateTime.now());
        mapper.update(changes, new UpdateWrapper<AiKnowledgeBasePo>()
                .eq("tenant_id", tenantId)
                .eq("knowledge_base_id", knowledgeBaseId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long tenantId, Long knowledgeBaseId) {
        roleMapper.delete(scopeQuery(tenantId, knowledgeBaseId));
        deptMapper.delete(deptScopeQuery(tenantId, knowledgeBaseId));
        deleteByTenantAndId(tenantId, knowledgeBaseId);
    }

    private void replaceScope(Long tenantId, Long knowledgeBaseId, KnowledgeBaseScope scope) {
        roleMapper.delete(scopeQuery(tenantId, knowledgeBaseId));
        deptMapper.delete(deptScopeQuery(tenantId, knowledgeBaseId));
        scope.roleIds().forEach(roleId -> {
            AiKnowledgeBaseRolePo po = new AiKnowledgeBaseRolePo();
            po.setTenantId(tenantId);
            po.setKnowledgeBaseId(knowledgeBaseId);
            po.setRoleId(roleId);
            roleMapper.insert(po);
        });
        scope.departmentIds().forEach(deptId -> {
            AiKnowledgeBaseDeptPo po = new AiKnowledgeBaseDeptPo();
            po.setTenantId(tenantId);
            po.setKnowledgeBaseId(knowledgeBaseId);
            po.setDeptId(deptId);
            deptMapper.insert(po);
        });
    }

    private List<Long> findRoleIds(Long tenantId, Long knowledgeBaseId) {
        return roleMapper.selectList(scopeQuery(tenantId, knowledgeBaseId)).stream()
                .map(AiKnowledgeBaseRolePo::getRoleId).toList();
    }

    private List<Long> findDepartmentIds(Long tenantId, Long knowledgeBaseId) {
        return deptMapper.selectList(deptScopeQuery(tenantId, knowledgeBaseId)).stream()
                .map(AiKnowledgeBaseDeptPo::getDeptId).toList();
    }

    private QueryWrapper<AiKnowledgeBaseRolePo> scopeQuery(Long tenantId, Long knowledgeBaseId) {
        return new QueryWrapper<AiKnowledgeBaseRolePo>()
                .eq("tenant_id", tenantId).eq("knowledge_base_id", knowledgeBaseId);
    }

    private QueryWrapper<AiKnowledgeBaseDeptPo> deptScopeQuery(Long tenantId, Long knowledgeBaseId) {
        return new QueryWrapper<AiKnowledgeBaseDeptPo>()
                .eq("tenant_id", tenantId).eq("knowledge_base_id", knowledgeBaseId);
    }

    private KnowledgeBase toDomain(AiKnowledgeBasePo po) {
        return new KnowledgeBase(po.getKnowledgeBaseId(), po.getTenantId(), po.getName(), po.getDescription(),
                po.getStatus(), po.getIsSchoolWide(), po.getCreateBy(), po.getUpdateBy());
    }

    private AiKnowledgeBasePo toPo(KnowledgeBase value) {
        AiKnowledgeBasePo po = new AiKnowledgeBasePo();
        po.setKnowledgeBaseId(value.knowledgeBaseId());
        po.setTenantId(value.tenantId());
        po.setName(value.name());
        po.setDescription(value.description());
        po.setStatus(value.status());
        po.setIsSchoolWide(value.isSchoolWide());
        po.setCreateBy(value.createBy());
        po.setUpdateBy(value.updateBy());
        return po;
    }
}
