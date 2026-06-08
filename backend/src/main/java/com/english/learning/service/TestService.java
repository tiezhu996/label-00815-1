package com.english.learning.service;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.english.learning.common.BusinessException;
import com.english.learning.dto.SubmitTestRequest;
import com.english.learning.entity.Question;
import com.english.learning.entity.TestRecord;
import com.english.learning.mapper.QuestionMapper;
import com.english.learning.mapper.TestRecordMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class TestService {

    private final QuestionMapper questionMapper;
    private final TestRecordMapper testRecordMapper;

    public TestService(QuestionMapper questionMapper, TestRecordMapper testRecordMapper) {
        this.questionMapper = questionMapper;
        this.testRecordMapper = testRecordMapper;
    }

    public List<Question> getQuestions(String materialType, Long materialId) {
        return questionMapper.selectList(
                new LambdaQueryWrapper<Question>()
                        .eq(Question::getMaterialType, materialType)
                        .eq(Question::getMaterialId, materialId)
                        .orderByAsc(Question::getSortOrder));
    }

    /** 管理端分页：keyword 搜 questionText，type=questionType，materialType/materialId/difficulty 筛选 */
    public IPage<Question> pageQuestions(int current, int size, String keyword, String type,
                                        String materialType, Long materialId, Integer difficulty) {
        Page<Question> page = new Page<>(current, size);
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like(Question::getQuestionText, keyword.trim());
        }
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Question::getQuestionType, type);
        }
        if (materialType != null && !materialType.isEmpty()) {
            wrapper.eq(Question::getMaterialType, materialType);
        }
        if (materialId != null) {
            wrapper.eq(Question::getMaterialId, materialId);
        }
        wrapper.orderByAsc(Question::getMaterialType).orderByAsc(Question::getMaterialId).orderByAsc(Question::getSortOrder);
        return questionMapper.selectPage(page, wrapper);
    }

    public TestRecord submitTest(Long userId, SubmitTestRequest request) {
        List<Question> questions = getQuestions(request.getMaterialType(), request.getMaterialId());
        if (questions.isEmpty()) {
            throw new BusinessException("该材料暂无测试题");
        }

        // 构建题目ID到题目的映射
        Map<Long, Question> questionMap = new HashMap<>();
        for (Question q : questions) {
            questionMap.put(q.getId(), q);
        }

        int totalScore = 0;
        int earnedScore = 0;
        int correctCount = 0;
        List<Map<String, Object>> answerResults = new ArrayList<>();

        for (SubmitTestRequest.AnswerItem item : request.getAnswers()) {
            Question question = questionMap.get(item.getQuestionId());
            if (question == null) {
                continue;
            }

            totalScore += question.getScore();
            boolean isCorrect = question.getCorrectAnswer().equalsIgnoreCase(item.getAnswer());
            if (isCorrect) {
                earnedScore += question.getScore();
                correctCount++;
            }

            Map<String, Object> result = new HashMap<>();
            result.put("questionId", item.getQuestionId());
            result.put("answer", item.getAnswer());
            result.put("correct", isCorrect);
            result.put("correctAnswer", question.getCorrectAnswer());
            result.put("explanation", question.getExplanation());
            answerResults.add(result);
        }

        TestRecord record = new TestRecord();
        record.setUserId(userId);
        record.setMaterialType(request.getMaterialType());
        record.setMaterialId(request.getMaterialId());
        record.setTotalScore(totalScore);
        record.setEarnedScore(earnedScore);
        record.setTotalQuestions(questions.size());
        record.setCorrectCount(correctCount);
        record.setAnswers(JSON.toJSONString(answerResults));
        record.setTimeSpent(request.getTimeSpent() != null ? request.getTimeSpent() : 0);

        testRecordMapper.insert(record);
        log.info("测试提交: userId={}, type={}, materialId={}, score={}/{}",
                userId, request.getMaterialType(), request.getMaterialId(), earnedScore, totalScore);

        return record;
    }

    public boolean hasCompleted(Long userId, String materialType, Long materialId) {
        return testRecordMapper.selectCount(
                new LambdaQueryWrapper<TestRecord>()
                        .eq(TestRecord::getUserId, userId)
                        .eq(TestRecord::getMaterialType, materialType)
                        .eq(TestRecord::getMaterialId, materialId)) > 0;
    }

    public TestRecord saveRecord(Long userId, TestRecord record) {
        record.setUserId(userId);
        testRecordMapper.insert(record);
        log.info("测试记录保存: userId={}, type={}, materialId={}, score={}/{}",
                userId, record.getMaterialType(), record.getMaterialId(),
                record.getEarnedScore(), record.getTotalScore());
        return record;
    }

    public List<TestRecord> getRecentRecords(Long userId, int limit) {
        return testRecordMapper.findRecentByUser(userId, limit);
    }

    public Map<String, Object> getTestRecordsPage(Long userId, int current, int size) {
        long total = testRecordMapper.countByUser(userId);
        int offset = (current - 1) * size;
        List<TestRecord> records = testRecordMapper.findPageByUser(userId, offset, size);
        Map<String, Object> page = new HashMap<>();
        page.put("records", records);
        page.put("total", total);
        return page;
    }

    public void saveQuestion(Question question) {
        questionMapper.insert(question);
        log.info("测试题新增: materialType={}, materialId={}", question.getMaterialType(), question.getMaterialId());
    }

    public void updateQuestion(Question question) {
        questionMapper.updateById(question);
        log.info("测试题更新: id={}", question.getId());
    }

    public void deleteQuestion(Long id) {
        questionMapper.deleteById(id);
        log.info("测试题删除: id={}", id);
    }
}
