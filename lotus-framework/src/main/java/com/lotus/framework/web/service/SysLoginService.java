package com.lotus.framework.web.service;

import javax.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import com.lotus.common.constant.CacheConstants;
import com.lotus.common.constant.Constants;
import com.lotus.common.constant.UserConstants;
import com.lotus.common.core.domain.model.LoginUser;
import com.lotus.common.core.redis.RedisCache;
import com.lotus.common.exception.ServiceException;
import com.lotus.common.exception.user.BlackListException;
import com.lotus.common.exception.user.CaptchaException;
import com.lotus.common.exception.user.CaptchaExpireException;
import com.lotus.common.exception.user.UserNotExistsException;
import com.lotus.common.exception.user.UserPasswordNotMatchException;
import com.lotus.common.utils.DateUtils;
import com.lotus.common.utils.MessageUtils;
import com.lotus.common.utils.StringUtils;
import com.lotus.common.utils.ip.IpUtils;
import com.lotus.common.utils.spring.SpringUtils;
import com.lotus.framework.manager.AsyncManager;
import com.lotus.framework.manager.factory.AsyncFactory;
import com.lotus.framework.security.context.AuthenticationContextHolder;

/**
 * 登录校验方法
 * 
 * @author lotus
 */
@Component
public class SysLoginService
{
    private static final Logger log = LoggerFactory.getLogger(SysLoginService.class);

    @Autowired
    private TokenService tokenService;

    @Resource
    private AuthenticationManager authenticationManager;

    @Autowired
    private RedisCache redisCache;

    /**
     * 登录验证
     * 
     * @param username 用户名
     * @param password 密码
     * @param code 验证码
     * @param uuid 唯一标识
     * @return 结果
     */
    public String login(String username, String password, String code, String uuid)
    {
        // 验证码校验
        validateCaptcha(username, code, uuid);
        // 登录前置校验
        loginPreCheck(username, password);
        // 用户验证
        Authentication authentication = null;
        try
        {
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(username, password);
            AuthenticationContextHolder.setContext(authenticationToken);
            // 该方法会去调用UserDetailsServiceImpl.loadUserByUsername
            authentication = authenticationManager.authenticate(authenticationToken);
        }
        catch (Exception e)
        {
            if (e instanceof BadCredentialsException)
            {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
                throw new UserPasswordNotMatchException();
            }
            else
            {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, e.getMessage()));
                throw new ServiceException(e.getMessage());
            }
        }
        finally
        {
            AuthenticationContextHolder.clearContext();
        }
        AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_SUCCESS, MessageUtils.message("user.login.success")));
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        recordLoginInfo(loginUser.getUserId());
        // 生成token
        return tokenService.createToken(loginUser);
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
        boolean captchaEnabled = selectCaptchaEnabled();
        if (captchaEnabled)
        {
            String verifyKey = CacheConstants.CAPTCHA_CODE_KEY + StringUtils.nvl(uuid, "");
            String captcha = redisCache.getCacheObject(verifyKey);
            if (captcha == null)
            {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.expire")));
                throw new CaptchaExpireException();
            }
            redisCache.deleteObject(verifyKey);
            if (!code.equalsIgnoreCase(captcha))
            {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.error")));
                throw new CaptchaException();
            }
        }
    }

    /**
     * 登录前置校验
     * @param username 用户名
     * @param password 用户密码
     */
    public void loginPreCheck(String username, String password)
    {
        // 用户名或密码为空 错误
        if (StringUtils.isEmpty(username) || StringUtils.isEmpty(password))
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("not.null")));
            throw new UserNotExistsException();
        }
        // 密码如果不在指定范围内 错误
        if (password.length() < UserConstants.PASSWORD_MIN_LENGTH
                || password.length() > UserConstants.PASSWORD_MAX_LENGTH)
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
            throw new UserPasswordNotMatchException();
        }
        // 用户名不在指定范围内 错误
        if (username.length() < UserConstants.USERNAME_MIN_LENGTH
                || username.length() > UserConstants.USERNAME_MAX_LENGTH)
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match")));
            throw new UserPasswordNotMatchException();
        }
        // IP黑名单校验
        String blackStr = selectConfigByKey("sys.login.blackIPList");
        if (IpUtils.isMatchedIp(blackStr, IpUtils.getIpAddr()))
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("login.blocked")));
            throw new BlackListException();
        }
    }

    /**
     * 记录登录信息
     *
     * @param userId 用户ID
     */
    public void recordLoginInfo(Long userId)
    {
        try {
            Class<?> serviceClass = Class.forName("com.lotus.system.service.ISysUserService");
            Object service = SpringUtils.getBean(serviceClass);
            java.lang.reflect.Method method = serviceClass.getMethod("updateLoginInfo", Long.class, String.class, java.util.Date.class);
            method.invoke(service, userId, IpUtils.getIpAddr(), DateUtils.getNowDate());
        } catch (Exception e) {
            log.error("记录登录信息失败", e);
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
     * 根据键名查询参数配置信息（使用反射避免编译时依赖）
     * 
     * @param configKey 参数键名
     * @return 参数键值
     */
    private String selectConfigByKey(String configKey) {
        try {
            Class<?> serviceClass = Class.forName("com.lotus.system.service.ISysConfigService");
            Object service = SpringUtils.getBean(serviceClass);
            java.lang.reflect.Method method = serviceClass.getMethod("selectConfigByKey", String.class);
            return (String) method.invoke(service, configKey);
        } catch (Exception e) {
            log.error("查询配置失败", e);
            return null;
        }
    }
}
