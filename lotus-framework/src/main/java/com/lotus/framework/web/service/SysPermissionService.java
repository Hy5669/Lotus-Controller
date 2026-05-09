package com.lotus.framework.web.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import com.lotus.common.constant.Constants;
import com.lotus.common.constant.UserConstants;
import com.lotus.common.core.domain.entity.SysRole;
import com.lotus.common.core.domain.entity.SysUser;
import com.lotus.common.utils.StringUtils;
import com.lotus.common.utils.spring.SpringUtils;

/**
 * 用户权限处理
 * 
 * @author lotus
 */
@Component
public class SysPermissionService
{
    private static final Logger log = LoggerFactory.getLogger(SysPermissionService.class);

    /**
     * 获取角色数据权限
     * 
     * @param user 用户信息
     * @return 角色权限信息
     */
    public Set<String> getRolePermission(SysUser user)
    {
        Set<String> roles = new HashSet<String>();
        // 管理员拥有所有权限
        if (user.isAdmin())
        {
            roles.add(Constants.SUPER_ADMIN);
        }
        else
        {
            try {
                Class<?> serviceClass = Class.forName("com.lotus.system.service.ISysRoleService");
                Object service = SpringUtils.getBean(serviceClass);
                java.lang.reflect.Method method = serviceClass.getMethod("selectRolePermissionByUserId", Long.class);
                @SuppressWarnings("unchecked")
                Set<String> rolePerms = (Set<String>) method.invoke(service, user.getUserId());
                roles.addAll(rolePerms);
            } catch (Exception e) {
                log.error("获取角色权限失败", e);
            }
        }
        return roles;
    }

    /**
     * 获取菜单数据权限
     * 
     * @param user 用户信息
     * @return 菜单权限信息
     */
    public Set<String> getMenuPermission(SysUser user)
    {
        Set<String> perms = new HashSet<String>();
        // 管理员拥有所有权限
        if (user.isAdmin())
        {
            perms.add(Constants.ALL_PERMISSION);
        }
        else
        {
            List<SysRole> roles = user.getRoles();
            if (!CollectionUtils.isEmpty(roles))
            {
                // 多角色设置permissions属性，以便数据权限匹配权限
                for (SysRole role : roles)
                {
                    if (StringUtils.equals(role.getStatus(), UserConstants.ROLE_NORMAL) && !role.isAdmin())
                    {
                        Set<String> rolePerms = selectMenuPermsByRoleId(role.getRoleId());
                        role.setPermissions(rolePerms);
                        perms.addAll(rolePerms);
                    }
                }
            }
            else
            {
                perms.addAll(selectMenuPermsByUserId(user.getUserId()));
            }
        }
        return perms;
    }

    /**
     * 根据角色ID查询菜单权限（使用反射避免编译时依赖）
     * 
     * @param roleId 角色ID
     * @return 菜单权限集合
     */
    @SuppressWarnings("unchecked")
    private Set<String> selectMenuPermsByRoleId(Long roleId) {
        try {
            Class<?> serviceClass = Class.forName("com.lotus.system.service.ISysMenuService");
            Object service = SpringUtils.getBean(serviceClass);
            java.lang.reflect.Method method = serviceClass.getMethod("selectMenuPermsByRoleId", Long.class);
            return (Set<String>) method.invoke(service, roleId);
        } catch (Exception e) {
            log.error("根据角色ID查询菜单权限失败", e);
            return new HashSet<String>();
        }
    }

    /**
     * 根据用户ID查询菜单权限（使用反射避免编译时依赖）
     * 
     * @param userId 用户ID
     * @return 菜单权限集合
     */
    @SuppressWarnings("unchecked")
    private Set<String> selectMenuPermsByUserId(Long userId) {
        try {
            Class<?> serviceClass = Class.forName("com.lotus.system.service.ISysMenuService");
            Object service = SpringUtils.getBean(serviceClass);
            java.lang.reflect.Method method = serviceClass.getMethod("selectMenuPermsByUserId", Long.class);
            return (Set<String>) method.invoke(service, userId);
        } catch (Exception e) {
            log.error("根据用户ID查询菜单权限失败", e);
            return new HashSet<String>();
        }
    }
}
