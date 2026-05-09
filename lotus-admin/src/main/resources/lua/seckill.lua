--[[
    秒杀核心Lua脚本 - 实现原子化操作
    
    参数说明：
    KEYS[1] = 库存Key: seckill:stock:{voucherId}
    KEYS[2] = 已购买用户Set: seckill:users:{voucherId}
    KEYS[3] = 消息队列Stream: seckill:stream

    ARGV[1] = 用户ID
    ARGV[2] = 优惠券ID
    ARGV[3] = 当前时间戳（毫秒）
    ARGV[4] = 秒杀开始时间
    ARGV[5] = 秒杀结束时间
    ARGV[6] = 消息ID（用于幂等性）
    
    返回值：
    0 = 秒杀成功
    1 = 库存不足
    2 = 重复购买（一人一单限制）
    3 = 秒杀未开始
    4 = 秒杀已结束
    5 = 系统错误
]]

local stockKey = KEYS[1]
local userKey = KEYS[2]
local streamKey = KEYS[3]

local userId = ARGV[1]
local voucherId = ARGV[2]
local currentTime = tonumber(ARGV[3])
local beginTime = tonumber(ARGV[4])
local endTime = tonumber(ARGV[5])
local messageId = ARGV[6]

-- 1. 检查秒杀时间范围
if currentTime < beginTime then
    return 3  -- 秒杀未开始
end

if currentTime > endTime then
    return 4  -- 秒杀已结束
end

-- 2. 检查是否已购买（一人一单限制）
local hasPurchased = redis.call('SISMEMBER', userKey, userId)
if hasPurchased == 1 then
    return 2  -- 重复购买
end

-- 3. 获取当前库存
local stock = redis.call('GET', stockKey)
if not stock then
    return 5  -- 系统错误：库存key不存在
end

stock = tonumber(stock)
if stock <= 0 then
    return 1  -- 库存不足
end

-- 4. 原子扣减库存
local result = redis.call('DECR', stockKey)
if result < 0 then
    return 1  -- 库存不足
end

-- 5. 记录已购买用户
redis.call('SADD', userKey, userId)

-- 6. 发送消息到Stream队列
local message = string.format('{"userId":"%s","voucherId":"%s","messageId":"%s","timestamp":%d}', 
    userId, voucherId, messageId, currentTime)

redis.call('XADD', streamKey, '*', 'data', message)

return 0  -- 秒杀成功