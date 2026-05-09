package com.lotus.framework.web.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import com.lotus.common.core.domain.entity.SysUser;
import com.lotus.common.core.domain.model.LoginUser;
import com.lotus.common.enums.UserStatus;
import com.lotus.common.exception.ServiceException;
import com.lotus.common.utils.MessageUtils;
import com.lotus.common.utils.StringUtils;
import com.lotus.common.utils.spring.SpringUtils;

/**
 * 用户验证处理
 *
 * @author lotus
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService
{
    private static final Logger log = LoggerFactory.getLogger(UserDetailsServiceImpl.class);

    @Autowired
    private SysPasswordService passwordService;

    @Autowired
    private SysPermissionService permissionService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException
    {
        SysUser user = selectUserByUserName(username);
        if (StringUtils.isNull(user))
        {
            log.info("登录用户：{} 不存在.", username);
            throw new ServiceException(MessageUtils.message("user.not.exists"));
        }
        else if (UserStatus.DELETED.getCode().equals(user.getDelFlag()))
        {
            log.info("登录用户：{} 已被删除.", username);
            throw new ServiceException(MessageUtils.message("user.password.delete"));
        }
        else if (UserStatus.DISABLE.getCode().equals(user.getStatus()))
        {
            log.info("登录用户：{} 已被停用.", username);
            throw new ServiceException(MessageUtils.message("user.blocked"));
        }

        passwordService.validate(user);

        return createLoginUser(user);
    }

    public UserDetails createLoginUser(SysUser user)
    {
        return new LoginUser(user.getUserId(), user.getDeptId(), user, permissionService.getMenuPermission(user));
    }

    /**
     * 根据用户名查询用户（使用反射避免编译时依赖）
     * 
     * @param username 用户名
     * @return 用户信息
     */
    private SysUser selectUserByUserName(String username) {
        try {
            Class<?> serviceClass = Class.forName("com.lotus.system.service.ISysUserService");
            Object service = SpringUtils.getBean(serviceClass);
            java.lang.reflect.Method method = serviceClass.getMethod("selectUserByUserName", String.class);
            return (SysUser) method.invoke(service, username);
        } catch (Exception e) {
            log.error("根据用户名查询用户失败", e);
            return null;
        }
    }
}
