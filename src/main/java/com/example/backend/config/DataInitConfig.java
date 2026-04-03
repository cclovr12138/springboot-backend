package com.example.backend.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.backend.entity.Permission;
import com.example.backend.entity.Role;
import com.example.backend.entity.RolePermission;
import com.example.backend.entity.User;
import com.example.backend.entity.UserRole;
import com.example.backend.mapper.PermissionMapper;
import com.example.backend.mapper.RoleMapper;
import com.example.backend.mapper.RolePermissionMapper;
import com.example.backend.mapper.UserMapper;
import com.example.backend.mapper.UserRoleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitConfig implements CommandLineRunner {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;
    private final UserRoleMapper userRoleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        initPermissions();
        initRoles();
        initAdminUser();
    }

    private void initPermissions() {
        if (permissionMapper.selectCount(null) == 0) {
            Permission userRead = new Permission();
            userRead.setPermissionName("查看用户");
            userRead.setPermissionKey("user:read");
            permissionMapper.insert(userRead);

            Permission userWrite = new Permission();
            userWrite.setPermissionName("管理用户");
            userWrite.setPermissionKey("user:write");
            permissionMapper.insert(userWrite);

            Permission roleRead = new Permission();
            roleRead.setPermissionName("查看角色");
            roleRead.setPermissionKey("role:read");
            permissionMapper.insert(roleRead);

            Permission roleWrite = new Permission();
            roleWrite.setPermissionName("管理角色");
            roleWrite.setPermissionKey("role:write");
            permissionMapper.insert(roleWrite);

            Permission dashboard = new Permission();
            dashboard.setPermissionName("仪表盘");
            dashboard.setPermissionKey("dashboard:read");
            permissionMapper.insert(dashboard);

            log.info("权限初始化完成");
        }
    }

    private void initRoles() {
        if (roleMapper.selectCount(null) == 0) {
            List<Permission> allPermissions = permissionMapper.selectList(null);
            
            Role admin = new Role();
            admin.setRoleName("管理员");
            admin.setRoleKey("ADMIN");
            admin.setDescription("系统管理员");
            roleMapper.insert(admin);

            for (Permission p : allPermissions) {
                RolePermission rp = new RolePermission();
                rp.setRoleId(admin.getId());
                rp.setPermissionId(p.getId());
                rolePermissionMapper.insert(rp);
            }
            
            Role userRole = new Role();
            userRole.setRoleName("普通用户");
            userRole.setRoleKey("USER");
            userRole.setDescription("普通用户");
            roleMapper.insert(userRole);
            
            for (Permission p : allPermissions) {
                if ("user:read".equals(p.getPermissionKey()) || "dashboard:read".equals(p.getPermissionKey())) {
                    RolePermission rp = new RolePermission();
                    rp.setRoleId(userRole.getId());
                    rp.setPermissionId(p.getId());
                    rolePermissionMapper.insert(rp);
                }
            }
            
            log.info("角色初始化完成");
        }
    }

    private void initAdminUser() {
        if (userMapper.selectCount(null) == 0) {
            Role adminRole = roleMapper.selectList(new LambdaQueryWrapper<Role>().eq(Role::getRoleKey, "ADMIN")).stream().findFirst().orElseThrow();
            
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@example.com");
            admin.setEnabled(true);
            admin.setCreateTime(LocalDateTime.now());
            userMapper.insert(admin);

            UserRole ur = new UserRole();
            ur.setUserId(admin.getId());
            ur.setRoleId(adminRole.getId());
            userRoleMapper.insert(ur);
            
            log.info("默认管理员账号创建完成: admin / admin123");
        }
    }
}
