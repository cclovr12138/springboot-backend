package com.example.backend.config;

import com.example.backend.entity.Permission;
import com.example.backend.entity.Role;
import com.example.backend.entity.User;
import com.example.backend.repository.PermissionRepository;
import com.example.backend.repository.RoleRepository;
import com.example.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitConfig implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        initPermissions();
        initRoles();
        initAdminUser();
    }

    private void initPermissions() {
        if (permissionRepository.count() == 0) {
            Permission userRead = new Permission(null, "查看用户", "user:read", null);
            Permission userWrite = new Permission(null, "管理用户", "user:write", null);
            Permission roleRead = new Permission(null, "查看角色", "role:read", null);
            Permission roleWrite = new Permission(null, "管理角色", "role:write", null);
            Permission dashboard = new Permission(null, "仪表盘", "dashboard:read", null);
            
            permissionRepository.saveAll(Set.of(userRead, userWrite, roleRead, roleWrite, dashboard));
            log.info("权限初始化完成");
        }
    }

    private void initRoles() {
        if (roleRepository.count() == 0) {
            var permissions = permissionRepository.findAll();
            
            Role admin = new Role(null, "管理员", "ADMIN", "系统管理员");
            admin.setPermissions(Set.copyOf(permissions));
            
            Role user = new Role(null, "普通用户", "USER", "普通用户");
            user.setPermissions(Set.of(
                permissions.stream().filter(p -> p.getPermissionKey().equals("user:read")).findFirst().orElseThrow(),
                permissions.stream().filter(p -> p.getPermissionKey().equals("dashboard:read")).findFirst().orElseThrow()
            ));
            
            roleRepository.saveAll(Set.of(admin, user));
            log.info("角色初始化完成");
        }
    }

    private void initAdminUser() {
        if (userRepository.count() == 0) {
            Role adminRole = roleRepository.findByRoleKey("ADMIN").orElseThrow();
            
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@example.com");
            admin.setEnabled(true);
            admin.setRoles(Set.of(adminRole));
            
            userRepository.save(admin);
            log.info("默认管理员账号创建完成: admin / admin123");
        }
    }
}
