package com.example.backend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.backend.entity.Permission;
import com.example.backend.entity.Role;
import com.example.backend.entity.RolePermission;
import com.example.backend.mapper.PermissionMapper;
import com.example.backend.mapper.RoleMapper;
import com.example.backend.mapper.RolePermissionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleMapper roleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final PermissionMapper permissionMapper;

    public List<Role> getAllRoles() {
        List<Role> roles = roleMapper.selectList(null);
        for (Role role : roles) {
            enrichRolePermissions(role);
        }
        return roles;
    }

    public Role getRoleById(Long id) {
        Role role = roleMapper.selectById(id);
        if (role != null) {
            enrichRolePermissions(role);
        }
        return role;
    }

    public Role getRoleByRoleKey(String roleKey) {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Role::getRoleKey, roleKey);
        return roleMapper.selectOne(wrapper);
    }

    private void enrichRolePermissions(Role role) {
        List<Long> permissionIds = rolePermissionMapper.selectPermissionIdsByRoleId(role.getId());
        if (permissionIds != null && !permissionIds.isEmpty()) {
            List<Permission> permissions = permissionMapper.selectBatchIds(permissionIds);
            role.setPermissions(Set.copyOf(permissions));
        } else {
            role.setPermissions(Set.of());
        }
    }

    @Transactional
    public Role createRole(Role role) {
        roleMapper.insert(role);
        return role;
    }

    @Transactional
    public Role updateRole(Long id, Role role) {
        Role existing = roleMapper.selectById(id);
        if (existing == null) return null;
        if (role.getRoleName() != null) existing.setRoleName(role.getRoleName());
        if (role.getRoleKey() != null) existing.setRoleKey(role.getRoleKey());
        if (role.getDescription() != null) existing.setDescription(role.getDescription());
        roleMapper.updateById(existing);
        return existing;
    }

    @Transactional
    public boolean deleteRole(Long id) {
        rolePermissionMapper.delete(new LambdaQueryWrapper<>(new RolePermission()).eq(RolePermission::getRoleId, id));
        roleMapper.deleteById(id);
        return true;
    }

    @Transactional
    public void assignPermissions(Long roleId, List<Long> permissionIds) {
        rolePermissionMapper.delete(new LambdaQueryWrapper<>(new RolePermission()).eq(RolePermission::getRoleId, roleId));
        for (Long permissionId : permissionIds) {
            RolePermission rp = new RolePermission();
            rp.setRoleId(roleId);
            rp.setPermissionId(permissionId);
            rolePermissionMapper.insert(rp);
        }
    }

    public long count() {
        return roleMapper.selectCount(null);
    }
}
