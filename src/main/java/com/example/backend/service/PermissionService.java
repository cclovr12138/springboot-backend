package com.example.backend.service;

import com.example.backend.entity.Permission;
import com.example.backend.mapper.PermissionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PermissionService {

    private final PermissionMapper permissionMapper;

    public List<Permission> getAllPermissions() {
        return permissionMapper.selectList(null);
    }

    public Permission getPermissionById(Long id) {
        return permissionMapper.selectById(id);
    }

    @Transactional
    public Permission createPermission(Permission permission) {
        permissionMapper.insert(permission);
        return permission;
    }

    @Transactional
    public Permission updatePermission(Long id, Permission permission) {
        Permission existing = permissionMapper.selectById(id);
        if (existing == null) return null;
        if (permission.getPermissionName() != null) existing.setPermissionName(permission.getPermissionName());
        if (permission.getPermissionKey() != null) existing.setPermissionKey(permission.getPermissionKey());
        if (permission.getDescription() != null) existing.setDescription(permission.getDescription());
        permissionMapper.updateById(existing);
        return existing;
    }

    @Transactional
    public boolean deletePermission(Long id) {
        permissionMapper.deleteById(id);
        return true;
    }

    public long count() {
        return permissionMapper.selectCount(null);
    }
}
