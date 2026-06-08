package com.english.learning.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.english.learning.entity.CheckinRecord;
import com.english.learning.mapper.CheckinRecordMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Slf4j
@Service
public class CheckinService {

    private final CheckinRecordMapper checkinMapper;

    public CheckinService(CheckinRecordMapper checkinMapper) {
        this.checkinMapper = checkinMapper;
    }

    public void recordCheckin(Long userId, String sourceType, Long sourceId) {
        LocalDate today = LocalDate.now();
        int count = checkinMapper.countByUserAndDate(userId, today);
        if (count > 0) {
            return;
        }

        CheckinRecord record = new CheckinRecord();
        record.setUserId(userId);
        record.setCheckinDate(today);
        record.setSourceType(sourceType);
        record.setSourceId(sourceId);
        checkinMapper.insert(record);

        log.info("打卡成功: userId={}, date={}, source={}-{}", userId, today, sourceType, sourceId);
    }

    public Map<String, Object> getCheckinStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        LocalDate today = LocalDate.now();

        List<CheckinRecord> records = checkinMapper.selectList(
                new LambdaQueryWrapper<CheckinRecord>()
                        .eq(CheckinRecord::getUserId, userId)
                        .orderByDesc(CheckinRecord::getCheckinDate)
        );

        Set<LocalDate> dateSet = new HashSet<>();
        for (CheckinRecord r : records) {
            dateSet.add(r.getCheckinDate());
        }

        int currentStreak = calculateCurrentStreak(dateSet, today);
        int longestStreak = calculateLongestStreak(dateSet);
        boolean checkedInToday = dateSet.contains(today);

        stats.put("currentStreak", currentStreak);
        stats.put("longestStreak", longestStreak);
        stats.put("checkedInToday", checkedInToday);
        stats.put("totalCheckins", records.size());

        return stats;
    }

    public long countTodayCheckinUsers() {
        return checkinMapper.countTodayCheckinUsers();
    }

    private int calculateCurrentStreak(Set<LocalDate> dateSet, LocalDate today) {
        if (dateSet.isEmpty()) {
            return 0;
        }

        int streak = 0;
        LocalDate date = today;

        if (!dateSet.contains(today)) {
            date = today.minusDays(1);
        }

        while (dateSet.contains(date)) {
            streak++;
            date = date.minusDays(1);
        }

        return streak;
    }

    private int calculateLongestStreak(Set<LocalDate> dateSet) {
        if (dateSet.isEmpty()) {
            return 0;
        }

        List<LocalDate> sortedDates = new ArrayList<>(dateSet);
        Collections.sort(sortedDates);

        int longest = 1;
        int current = 1;

        for (int i = 1; i < sortedDates.size(); i++) {
            LocalDate prev = sortedDates.get(i - 1);
            LocalDate curr = sortedDates.get(i);
            if (curr.minusDays(1).equals(prev)) {
                current++;
                longest = Math.max(longest, current);
            } else {
                current = 1;
            }
        }

        return longest;
    }
}
