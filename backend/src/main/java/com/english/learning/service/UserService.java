package com.english.learning.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.english.learning.common.BusinessException;
import com.english.learning.entity.User;
import com.english.learning.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Slf4j
@Service
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public IPage<User> pageUsers(int current, int size, String keyword, String role, Integer status) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getEmail, keyword));
        }
        if (StringUtils.hasText(role)) {
            wrapper.eq(User::getRole, role);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getCreatedAt);
        IPage<User> page = userMapper.selectPage(new Page<>(current, size), wrapper);
        page.getRecords().forEach(u -> u.setPassword(null));
        return page;
    }

    public User getById(Long id) {
        User user = userMapper.selectById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    public void updateUser(User user) {
        User existing = userMapper.selectById(user.getId());
        if (existing == null) {
            throw new BusinessException("用户不存在");
        }
        if (StringUtils.hasText(user.getPassword())) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            user.setPassword(null);
        }
        userMapper.updateById(user);
        log.info("用户信息更新: userId={}", user.getId());
    }

    public void updateStatus(Long userId, Integer status) {
        User user = new User();
        user.setId(userId);
        user.setStatus(status);
        userMapper.updateById(user);
        log.info("用户状态更新: userId={}, status={}", userId, status);
    }

    public void deleteUser(Long userId) {
        userMapper.deleteById(userId);
        log.info("用户删除: userId={}", userId);
    }

    public void resetPassword(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        String defaultPassword = passwordEncoder.encode("123456");
        User update = new User();
        update.setId(userId);
        update.setPassword(defaultPassword);
        userMapper.updateById(update);
        log.info("密码已重置: userId={}", userId);
    }

    public void updateProfile(Long userId, User profile) {
        User user = new User();
        user.setId(userId);
        user.setNickname(profile.getNickname());
        user.setEmail(profile.getEmail());
        user.setPhone(profile.getPhone());
        user.setAvatar(profile.getAvatar());
        user.setVocabularyLevel(profile.getVocabularyLevel());
        userMapper.updateById(user);
        log.info("用户资料更新: userId={}", userId);
    }

    public void updateCheckin(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return;
        }
        LocalDate today = LocalDate.now();
        LocalDate lastCheckin = user.getLastCheckinDate();
        
        if (lastCheckin != null && lastCheckin.equals(today)) {
            return;
        }
        
        int currentStreak = 0;
        if (lastCheckin != null && ChronoUnit.DAYS.between(lastCheckin, today) == 1) {
            currentStreak = (user.getCurrentStreak() != null ? user.getCurrentStreak() : 0) + 1;
        } else {
            currentStreak = 1;
        }
        
        int maxStreak = user.getMaxStreak() != null ? user.getMaxStreak() : 0;
        if (currentStreak > maxStreak) {
            maxStreak = currentStreak;
        }
        
        User update = new User();
        update.setId(userId);
        update.setCurrentStreak(currentStreak);
        update.setMaxStreak(maxStreak);
        update.setLastCheckinDate(today);
        userMapper.updateById(update);
        log.info("用户打卡成功: userId={}, currentStreak={}, maxStreak={}", userId, currentStreak, maxStreak);
    }

    public long getTodayCheckinCount() {
        return userMapper.countTodayCheckinUsers();
    }
}
