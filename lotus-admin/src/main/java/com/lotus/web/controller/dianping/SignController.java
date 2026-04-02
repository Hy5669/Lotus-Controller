package com.lotus.web.controller.dianping;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import com.lotus.common.core.controller.BaseController;
import com.lotus.common.core.domain.AjaxResult;
import com.lotus.common.core.redis.RedisCache;
import com.lotus.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.BitFieldSubCommands;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dianping/sign")
public class SignController extends BaseController
{
    @Autowired
    private RedisCache redisCache;

    @PostMapping
    public AjaxResult sign()
    {
        Long userId = SecurityUtils.getUserId();
        LocalDateTime now = LocalDateTime.now();
        String keySuffix = now.format(DateTimeFormatter.ofPattern(":yyyyMM"));
        String key = "sign:" + userId + keySuffix;
        int dayOfMonth = now.getDayOfMonth();
        redisCache.redisTemplate.opsForValue().setBit(key, dayOfMonth - 1, true);
        return AjaxResult.success("签到成功");
    }

    @GetMapping("/count")
    public AjaxResult signCount()
    {
        Long userId = SecurityUtils.getUserId();
        LocalDateTime now = LocalDateTime.now();
        String keySuffix = now.format(DateTimeFormatter.ofPattern(":yyyyMM"));
        String key = "sign:" + userId + keySuffix;
        int dayOfMonth = now.getDayOfMonth();

        List<Long> result = redisCache.redisTemplate.opsForValue().bitField(key,
                BitFieldSubCommands.create()
                        .get(BitFieldSubCommands.BitFieldType.unsigned(dayOfMonth))
                        .valueAt(0));
        if (result == null || result.isEmpty() || result.get(0) == null)
        {
            return AjaxResult.success(0);
        }
        long num = result.get(0);
        int count = 0;
        while ((num & 1) != 0)
        {
            count++;
            num >>>= 1;
        }
        return AjaxResult.success(count);
    }
}
