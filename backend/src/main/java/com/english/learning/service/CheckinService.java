package com.english.learning.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.english.learning.entity.CheckinRecord;
import com.english.learning.mapper.CheckinRecordMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class CheckinService {

    private final CheckinRecordMapper checkinRecordMapper;

    public CheckinService(CheckinRecordMapper checkinRecordMapper) {
        this.checkinRecordMapper = checkinRecordMapper;
    }

    public void checkin(Long userId) {
        LocalDate today = LocalDate.now();
        Long count = checkinRecordMapper.selectCount(
                new LambdaQueryWrapper<CheckinRecord>()
                        .eq(CheckinRecord::getUserId, userId)
                        .eq(CheckinRecord::getCheckinDate, today));
        if (count == 0) {
            CheckinRecord record = new CheckinRecord();
            record.setUserId(userId);
            record.setCheckinDate(today);
            checkinRecordMapper.insert(record);
            log.info("打卡成功: userId={}, date={}", userId, today);
        }
    }

    public Map<String, Object> getStreak(Long userId) {
        List<LocalDate> dates = checkinRecordMapper.getDatesByUser(userId);
        Map<String, Object> result = new HashMap<>();

        if (dates.isEmpty()) {
            result.put("currentStreak", 0);
            result.put("longestStreak", 0);
            return result;
        }

        int longestStreak = 1;
        int currentRun = 1;
        for (int i = 1; i < dates.size(); i++) {
            if (dates.get(i).equals(dates.get(i - 1).plusDays(1))) {
                currentRun++;
            } else {
                longestStreak = Math.max(longestStreak, currentRun);
                currentRun = 1;
            }
        }
        longestStreak = Math.max(longestStreak, currentRun);

        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        LocalDate lastCheckin = dates.get(dates.size() - 1);

        int currentStreak = 0;
        if (lastCheckin.equals(today) || lastCheckin.equals(yesterday)) {
            LocalDate expected = lastCheckin;
            for (int i = dates.size() - 1; i >= 0; i--) {
                if (dates.get(i).equals(expected)) {
                    currentStreak++;
                    expected = expected.minusDays(1);
                } else {
                    break;
                }
            }
        }

        result.put("currentStreak", currentStreak);
        result.put("longestStreak", longestStreak);
        return result;
    }

    public long getTodayCheckinCount() {
        return checkinRecordMapper.countTodayCheckinUsers();
    }
}
