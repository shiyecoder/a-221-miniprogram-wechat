package com.waimai.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.waimai.common.PageResult;
import com.waimai.entity.BalanceRecord;
import com.waimai.entity.WxUser;
import com.waimai.mapper.BalanceRecordMapper;
import com.waimai.mapper.WxUserMapper;
import com.waimai.service.WxUserService;
import com.waimai.utils.JwtUtils;
import com.waimai.utils.Md5Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 微信用户 Service 实现类
 */
@Service
public class WxUserServiceImpl implements WxUserService {

    @Autowired
    private WxUserMapper wxUserMapper;

    @Autowired
    private BalanceRecordMapper balanceRecordMapper;

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public Map<String, Object> wxLogin(String phone, String nickname, String avatar) {
        WxUser wxUser = wxUserMapper.selectByPhone(phone);
        if (wxUser == null) {
            wxUser = new WxUser();
            wxUser.setPhone(phone);
            wxUser.setNickname(nickname != null ? nickname : "用户" + phone.substring(phone.length() - 4));
            wxUser.setAvatar(avatar != null ? avatar : "");
            wxUser.setOpenid(UUID.randomUUID().toString().replace("-", ""));
            wxUser.setGender(0);
            wxUser.setBalance(BigDecimal.ZERO);
            wxUser.setStatus(1);
            wxUserMapper.insert(wxUser);
        } else {
            if (wxUser.getStatus() != 1) {
                throw new RuntimeException("该账号已被禁用");
            }
            if (nickname != null) {
                wxUser.setNickname(nickname);
            }
            if (avatar != null) {
                wxUser.setAvatar(avatar);
            }
            wxUserMapper.update(wxUser);
        }
        String token = jwtUtils.generateWxToken(wxUser.getId(), wxUser.getPhone());
        WxUser freshUser = wxUserMapper.selectById(wxUser.getId());
        freshUser.setHasPayPassword(freshUser.getPayPassword() != null && !freshUser.getPayPassword().isEmpty());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", sanitizeUser(freshUser));
        return result;
    }

    @Override
    public WxUser getById(Long id) {
        WxUser user = wxUserMapper.selectById(id);
        if (user != null) {
            user.setHasPayPassword(user.getPayPassword() != null && !user.getPayPassword().isEmpty());
            user.setPayPassword(null);
        }
        return user;
    }

    @Override
    public void update(WxUser wxUser) {
        wxUserMapper.update(wxUser);
    }

    @Override
    public PageResult<WxUser> listPage(Integer pageNum, Integer pageSize, String nickname, String phone) {
        PageHelper.startPage(pageNum, pageSize);
        List<WxUser> list = wxUserMapper.selectPageList(nickname, phone);
        list.forEach(u -> u.setPayPassword(null));
        PageInfo<WxUser> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        wxUserMapper.updateStatus(id, status);
    }

    @Override
    public void setPayPassword(Long userId, String payPassword) {
        WxUser user = wxUserMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");
        WxUser update = new WxUser();
        update.setId(userId);
        update.setPayPassword(Md5Utils.md5(payPassword));
        wxUserMapper.update(update);
    }

    @Override
    public boolean verifyPayPassword(Long userId, String payPassword) {
        WxUser user = wxUserMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");
        if (user.getPayPassword() == null || user.getPayPassword().isEmpty()) {
            throw new RuntimeException("请先设置支付密码");
        }
        return Md5Utils.verify(payPassword, user.getPayPassword());
    }

    @Override
    @Transactional
    public void recharge(Long userId, BigDecimal amount, String payPassword) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("充值金额必须大于0");
        }
        WxUser user = wxUserMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");

        BigDecimal beforeBalance = user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO;
        BigDecimal afterBalance = beforeBalance.add(amount);
        wxUserMapper.updateBalance(userId, afterBalance);

        BalanceRecord record = new BalanceRecord();
        record.setUserId(userId);
        record.setType(1);
        record.setAmount(amount);
        record.setBeforeBalance(beforeBalance);
        record.setAfterBalance(afterBalance);
        record.setDescription("余额充值 ¥" + amount);
        balanceRecordMapper.insert(record);
    }

    @Override
    @Transactional
    public void deduct(Long userId, BigDecimal amount, Long orderId) {
        WxUser user = wxUserMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");

        BigDecimal beforeBalance = user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO;
        if (beforeBalance.compareTo(amount) < 0) {
            throw new RuntimeException("余额不足，当前余额 ¥" + beforeBalance);
        }
        BigDecimal afterBalance = beforeBalance.subtract(amount);
        wxUserMapper.updateBalance(userId, afterBalance);

        BalanceRecord record = new BalanceRecord();
        record.setUserId(userId);
        record.setType(2);
        record.setAmount(amount);
        record.setBeforeBalance(beforeBalance);
        record.setAfterBalance(afterBalance);
        record.setOrderId(orderId);
        record.setDescription("订单支付 ¥" + amount);
        balanceRecordMapper.insert(record);
    }

    @Override
    @Transactional
    public void refund(Long userId, BigDecimal amount, Long orderId) {
        WxUser user = wxUserMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");

        BigDecimal beforeBalance = user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO;
        BigDecimal afterBalance = beforeBalance.add(amount);
        wxUserMapper.updateBalance(userId, afterBalance);

        BalanceRecord record = new BalanceRecord();
        record.setUserId(userId);
        record.setType(3);
        record.setAmount(amount);
        record.setBeforeBalance(beforeBalance);
        record.setAfterBalance(afterBalance);
        record.setOrderId(orderId);
        record.setDescription("订单退款 ¥" + amount);
        balanceRecordMapper.insert(record);
    }

    @Override
    public List<BalanceRecord> getBalanceRecords(Long userId) {
        return balanceRecordMapper.selectByUserId(userId);
    }

    private WxUser sanitizeUser(WxUser user) {
        WxUser safe = new WxUser();
        safe.setId(user.getId());
        safe.setOpenid(user.getOpenid());
        safe.setNickname(user.getNickname());
        safe.setAvatar(user.getAvatar());
        safe.setPhone(user.getPhone());
        safe.setGender(user.getGender());
        safe.setBalance(user.getBalance());
        safe.setStatus(user.getStatus());
        safe.setCreateTime(user.getCreateTime());
        safe.setHasPayPassword(user.getHasPayPassword());
        return safe;
    }
}
