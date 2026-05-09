package com.lotus.framework.web.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.lotus.common.constant.CacheConstants;
import com.lotus.common.constant.Constants;
import com.lotus.common.constant.UserConstants;
import com.lotus.common.core.domain.entity.SysUser;
import com.lotus.common.core.domain.model.RegisterBody;
import com.lotus.common.core.redis.RedisCache;
import com.lotus.common.exception.user.CaptchaException;
import com.lotus.common.exception.user.CaptchaExpireException;
import com.lotus.common.utils.DateUtils;
import com.lotus.common.utils.MessageUtils;
import com.lotus.common.utils.SecurityUtils;
import com.lotus.common.utils.StringUtils;
import com.lotus.common.utils.spring.SpringUtils;
import com.lotus.framework.manager.AsyncManager;
import com.lotus.framework.manager.factory.AsyncFactory;

/**
 * 注册校验方法
 * 
 * @author lotus
 */
@Component
public class SysRegisterService
{
    private static final Logger log = LoggerFactory.getLogger(SysRegisterService.class);

    @Autowired
    private RedisCache redisCache;

    /**
     * 注册
     */
    public String register(RegisterBody registerBody)
    {
        String msg = "", username = registerBody.getUsername(), password = registerBody.getPassword();
        SysUser sysUser = new SysUser();
        sysUser.setUserName(username);

        // 验证码开关（使用反射避免编译时依赖）
        boolean captchaEnabled = selectCaptchaEnabled();
        if (captchaEnabled)
        {
            validateCaptcha(username, registerBody.getCode(), registerBody.getUuid());
        }

        if (StringUtils.isEmpty(username))
        {
            msg = "用户名不能为空";
        }
        else if (StringUtils.isEmpty(password))
        {
            msg = "用户密码不能为空";
        }
        else if (username.length() < UserConstants.USERNAME_MIN_LENGTH
                || username.length() > UserConstants.USERNAME_MAX_LENGTH)
        {
            msg = "账户长度必须在2到20个字符之间";
        }
        else if (password.length() < UserConstants.PASSWORD_MIN_LENGTH
                || password.length() > UserConstants.PASSWORD_MAX_LENGTH)
        {
            msg = "密码长度必须在5到20个字符之间";
        }
        else if (!checkUserNameUnique(sysUser))
        {
            msg = "保存用户'" + username + "'失败，注册账号已存在";
        }
        else
        {
            sysUser.setNickName(username);
            sysUser.setPwdUpdateDate(DateUtils.getNowDate());
            sysUser.setPassword(SecurityUtils.encryptPassword(password));
            boolean regFlag = registerUser(sysUser);
            if (!regFlag)
            {
                msg = "注册失败,请联系系统管理人员";
            }
            else
            {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.REGISTER, MessageUtils.message("user.register.success")));
            }
        }
        return msg;
    }

    /**
     * 校验验证码
     * 
     * @param username 用户名
     * @param code 验证码
     * @param uuid 唯一标识
     * @return 结果
     */
    public void validateCaptcha(String username, String code, String uuid)
    {
        String verifyKey = CacheConstants.CAPTCHA_CODE_KEY + StringUtils.nvl(uuid, "");
        String captcha = redisCache.getCacheObject(verifyKey);
        redisCache.deleteObject(verifyKey);
        if (captcha == null)
        {
            throw new CaptchaExpireException();
        }
        if (!code.equalsIgnoreCase(captcha))
        {
            throw new CaptchaException();
        }
    }

    /**
     * 获取验证码开关（使用反射避免编译时依赖）
     * 
     * @return true开启，false关闭
     */
    private boolean selectCaptchaEnabled() {
        try {
            Class<?> serviceClass = Class.forName("com.lotus.system.service.ISysConfigService");
            Object service = SpringUtils.getBean(serviceClass);
            java.lang.reflect.Method method = serviceClass.getMethod("selectCaptchaEnabled");
            return (Boolean) method.invoke(service);
        } catch (Exception e) {
            log.error("获取验证码开关失败", e);
            return false;
        }
    }

    /**
     * 校验用户名是否唯一（使用反射避免编译时依赖）
     * 
     * @param sysUser 用户信息
     * @return 是否唯一
     */
    private boolean checkUserNameUnique(SysUser sysUser) {
        try {
            Class<?> serviceClass = Class.forName("com.lotus.system.service.ISysUserService");
            Object service = SpringUtils.getBean(serviceClass);
            java.lang.reflect.Method method = serviceClass.getMethod("checkUserNameUnique", SysUser.class);
            return (Boolean) method.invoke(service, sysUser);
        } catch (Exception e) {
            log.error("校验用户名是否唯一失败", e);
            return false;
        }
    }

    /**
     * 注册用户（使用反射避免编译时依赖）
     * 
     * @param sysUser 用户信息
     * @return 是否成功
     */
    private boolean registerUser(SysUser sysUser) {
        try {
            Class<?> serviceClass = Class.forName("com.lotus.system.service.ISysUserService");
            Object service = SpringUtils.getBean(serviceClass);
            java.lang.reflect.Method method = serviceClass.getMethod("registerUser", SysUser.class);
            return (Boolean) method.invoke(service, sysUser);
        } catch (Exception e) {
            log.error("注册用户失败", e);
            return false;
        }
    }
}
