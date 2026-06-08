<template>
  <div class="test-page">
    <!-- No Material Selected -->
    <div v-if="!materialType || !materialId" class="no-test animate-fade-in-up">
      <el-empty description="请从阅读或听力详情页进入测试">
        <div class="empty-actions">
          <el-button type="primary" @click="router.push('/reading')">
            <el-icon><Reading /></el-icon> 去阅读
          </el-button>
          <el-button @click="router.push('/listening')">
            <el-icon><Headset /></el-icon> 去听力
          </el-button>
        </div>
      </el-empty>
    </div>

    <!-- Test In Progress -->
    <div v-else-if="!submitted" class="test-container">
      <!-- Test Header -->
      <div class="test-header animate-fade-in-up">
        <div class="test-info">
          <h1 class="test-title">
            <el-icon :size="24"><EditPen /></el-icon>
            {{ materialType === 'READING' ? '阅读' : '听力' }}理解测试
          </h1>
          <p class="test-subtitle">共 {{ questions.length }} 题，请认真作答</p>
        </div>
        <div class="test-header-right">
          <div class="test-timer">
            <el-icon :size="16"><Clock /></el-icon>
            <span class="timer-text">{{ formatTime(timeSpent) }}</span>
          </div>
          <el-button class="exit-btn" @click="handleExit">
            <el-icon><Close /></el-icon>
            退出
          </el-button>
        </div>
      </div>

      <!-- Questions Loading -->
      <div v-if="questionsLoading" class="questions-loading">
        <el-skeleton :rows="5" animated />
      </div>

      <!-- Questions -->
      <div v-else class="questions-list">
        <div
          v-for="(q, index) in questions"
          :key="q.id"
          class="question-card animate-fade-in-up"
          :style="{ animationDelay: `${index * 80}ms` }"
          :class="{ answered: answers[q.id] }"
        >
          <div class="question-number">
            <span class="q-num">{{ index + 1 }}</span>
            <span class="q-total">/ {{ questions.length }}</span>
          </div>
          <h3 class="question-text">{{ q.questionText }}</h3>
          <el-radio-group v-model="answers[q.id]" class="options-group">
            <div
              v-for="(opt, optIdx) in parseOptions(q.options)"
              :key="optIdx"
              class="option-item"
              :class="{ selected: answers[q.id] === opt.value }"
              @click="answers[q.id] = opt.value"
            >
              <el-radio :value="opt.value" size="large">
                <span class="option-label">{{ opt.label }}</span>
                <span class="option-text">{{ opt.text }}</span>
              </el-radio>
            </div>
          </el-radio-group>
        </div>
      </div>

      <!-- Submit Button -->
      <div class="test-actions animate-fade-in-up" v-if="questions.length > 0">
        <div class="progress-info">
          <span>已答 {{ answeredCount }} / {{ questions.length }} 题</span>
          <el-progress
            :percentage="Math.round((answeredCount / questions.length) * 100)"
            :stroke-width="8"
            :color="'var(--color-primary)'"
            style="width: 200px"
          />
        </div>
        <div class="action-buttons">
          <el-button @click="handleExit">退出</el-button>
          <el-button
            type="primary"
            size="large"
            :loading="submitting"
            :disabled="answeredCount === 0"
            @click="handleSubmit"
          >
            <el-icon><Select /></el-icon>
            交卷
          </el-button>
        </div>
      </div>
    </div>

    <!-- Test Result -->
    <div v-else class="test-result animate-scale-in">
      <div class="result-card">
        <div class="result-header">
          <div class="score-circle" :class="scoreClass">
            <span class="score-value">{{ result.score ?? 0 }}</span>
            <span class="score-unit">分</span>
          </div>
          <h2 class="result-title">{{ resultMessage }}</h2>
          <p class="result-subtitle">
            共 {{ questions.length }} 题，答对 {{ result.correctCount ?? 0 }} 题
          </p>
        </div>

        <!-- Answer Review -->
        <div class="review-section">
          <h3 class="review-title">
            <el-icon :size="18"><View /></el-icon>
            答案解析
          </h3>
          <div
            v-for="(q, index) in questions"
            :key="q.id"
            class="review-item"
            :class="{ correct: isCorrect(q), incorrect: !isCorrect(q) }"
          >
            <div class="review-header">
              <span class="review-num">{{ index + 1 }}</span>
              <el-icon v-if="isCorrect(q)" :size="16" color="var(--color-success)"><CircleCheck /></el-icon>
              <el-icon v-else :size="16" color="var(--color-error)"><CircleClose /></el-icon>
            </div>
            <h4 class="review-question">{{ q.questionText }}</h4>
            <div class="review-answers">
              <p class="your-answer">
                你的答案：<span :class="isCorrect(q) ? 'text-success' : 'text-error'">
                  {{ answers[q.id] ? answers[q.id] + '.' + getOptionText(q, answers[q.id]) : '未作答' }}
                </span>
              </p>
              <p class="correct-answer" v-if="!isCorrect(q) && result.answers">
                正确答案：<span class="text-success">{{ getCorrectAnswer(q.id) }}.{{ getOptionText(q, getCorrectAnswer(q.id)) }}</span>
              </p>
              <p class="explanation" v-if="getExplanation(q.id)">
                <el-icon :size="14"><InfoFilled /></el-icon>
                {{ getExplanation(q.id) }}
              </p>
            </div>
          </div>
        </div>

        <!-- Result Actions -->
        <div class="result-actions">
          <el-button @click="resetTest">
            <el-icon><RefreshRight /></el-icon>
            重新测试
          </el-button>
          <el-button type="success" @click="goBack">
            <el-icon><ArrowLeft /></el-icon>
            返回{{ materialType === 'READING' ? '阅读' : '听力' }}
          </el-button>
          <el-button type="primary" @click="router.push('/')">
            <el-icon><HomeFilled /></el-icon>
            返回首页
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getTestQuestions, submitTest, saveTestRecord } from '@/api/test'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()

const materialType = ref(route.query.materialType || '')
const materialId = ref(route.query.materialId || '')

const questions = ref([])
const questionsLoading = ref(false)
const answers = reactive({})
const submitted = ref(false)
const submitting = ref(false)
const result = ref({})
const timeSpent = ref(0)
const useMockQuestions = ref(false)
let timerInterval = null

const MOCK_READING_QUESTIONS = [
  {
    id: -10,
    questionText: '根据文章，作者主要想表达什么观点？',
    questionType: 'SINGLE_CHOICE',
    options: '[{"key":"A","value":"细节比整体更重要"},{"key":"B","value":"坚持好习惯能带来积极改变"},{"key":"C","value":"应该减少早晨的活动"},{"key":"D","value":"计划对提高效率没有帮助"}]',
    correctAnswer: 'B',
    explanation: '文章围绕习惯与计划对生活的积极影响展开，强调坚持与规划能带来改变。',
    score: 10,
    sortOrder: 1,
  },
  {
    id: -11,
    questionText: '文中提到的“small steps”最可能指什么？',
    questionType: 'SINGLE_CHOICE',
    options: '[{"key":"A","value":"缩短睡眠时间"},{"key":"B","value":"从小的改变开始做起"},{"key":"C","value":"减少每日任务"},{"key":"D","value":"只做重要的事"}]',
    correctAnswer: 'B',
    explanation: 'small steps 指从小处着手、循序渐进，避免一开始就做太大改变。',
    score: 10,
    sortOrder: 2,
  },
  {
    id: -12,
    questionText: '根据文章，下列哪项建议最符合作者的态度？',
    questionType: 'SINGLE_CHOICE',
    options: '[{"key":"A","value":"不必制定计划，顺其自然"},{"key":"B","value":"提前规划一天有助于提高效率"},{"key":"C","value":"早晨适合多睡觉"},{"key":"D","value":"习惯对结果影响很小"}]',
    correctAnswer: 'B',
    explanation: '文章指出提前规划能显著提高效率，与选项 B 一致。',
    score: 10,
    sortOrder: 3,
  },
]

const MOCK_LISTENING_QUESTIONS = [
  {
    id: -1,
    questionText: '根据听力内容，对话主要发生在什么场景？',
    questionType: 'SINGLE_CHOICE',
    options: '[{"key":"A","value":"学校"},{"key":"B","value":"餐厅"},{"key":"C","value":"机场"},{"key":"D","value":"医院"}]',
    correctAnswer: 'B',
    explanation: '对话围绕点餐、菜品展开，为餐厅场景。',
    score: 10,
    sortOrder: 1,
  },
  {
    id: -2,
    questionText: '说话人提到的“the most important thing”指的是什么？',
    questionType: 'SINGLE_CHOICE',
    options: '[{"key":"A","value":"行李"},{"key":"B","value":"勇气"},{"key":"C","value":"地图"},{"key":"D","value":"食物"}]',
    correctAnswer: 'B',
    explanation: '原文：Your courage. That is all anyone needs to start a new adventure.',
    score: 10,
    sortOrder: 2,
  },
  {
    id: -3,
    questionText: '根据听力，以下哪项是对话传达的主要态度？',
    questionType: 'SINGLE_CHOICE',
    options: '[{"key":"A","value":"谨慎保守"},{"key":"B","value":"勇于尝试"},{"key":"C","value":"依赖他人"},{"key":"D","value":"逃避困难"}]',
    correctAnswer: 'B',
    explanation: '对话鼓励迈出舒适区、开始冒险。',
    score: 10,
    sortOrder: 3,
  },
]

const answeredCount = computed(() => {
  return Object.values(answers).filter(v => v).length
})

const scoreClass = computed(() => {
  const s = result.value.score ?? 0
  if (s >= 80) return 'score-excellent'
  if (s >= 60) return 'score-good'
  return 'score-poor'
})

const resultMessage = computed(() => {
  const s = result.value.score ?? 0
  if (s >= 90) return '太棒了！你掌握得很好！'
  if (s >= 80) return '很不错，继续保持！'
  if (s >= 60) return '还不错，仍有提升空间'
  return '需要多练习哦，加油！'
})

function formatTime(seconds) {
  const min = Math.floor(seconds / 60)
  const sec = seconds % 60
  return `${String(min).padStart(2, '0')}:${String(sec).padStart(2, '0')}`
}

function parseOptions(options) {
  if (!options) return []
  if (typeof options === 'string') {
    try {
      options = JSON.parse(options)
    } catch {
      return options.split(/[;；]/).map((text, i) => ({
        value: String.fromCharCode(65 + i),
        label: String.fromCharCode(65 + i),
        text: text.trim(),
      }))
    }
  }
  if (Array.isArray(options)) {
    return options.map((opt, i) => {
      if (typeof opt === 'string') {
        const match = opt.match(/^([A-D])[.、:：]?\s*(.+)/)
        if (match) {
          return { value: match[1], label: match[1], text: match[2] }
        }
        return { value: String.fromCharCode(65 + i), label: String.fromCharCode(65 + i), text: opt }
      }
      // key 是字母(A/B/C/D)，value 是选项文本内容
      const letter = opt.key || opt.label || String.fromCharCode(65 + i)
      return {
        value: letter,
        label: letter,
        text: opt.value || opt.text || opt.content || '',
      }
    })
  }
  return []
}

function isCorrect(question) {
  if (!result.value.answers) return false
  const ra = result.value.answers.find(a => a.questionId === question.id)
  return ra ? ra.correct : false
}

function getOptionText(question, letter) {
  if (!letter) return ''
  const opts = parseOptions(question.options)
  const opt = opts.find(o => o.value === letter)
  return opt ? opt.text : ''
}

function getCorrectAnswer(questionId) {
  if (!result.value.answers) return ''
  const ra = result.value.answers.find(a => a.questionId === questionId)
  return ra?.correctAnswer || ''
}

function getExplanation(questionId) {
  if (!result.value.answers) return ''
  const ra = result.value.answers.find(a => a.questionId === questionId)
  return ra?.explanation || ''
}

async function fetchQuestions() {
  if (!materialType.value || !materialId.value) return
  questionsLoading.value = true
  useMockQuestions.value = false
  try {
    const res = await getTestQuestions({
      materialType: materialType.value,
      materialId: materialId.value,
    })
    const list = Array.isArray(res.data) ? res.data : []
    if (list.length > 0) {
      questions.value = list
    } else if (materialType.value === 'READING') {
      questions.value = MOCK_READING_QUESTIONS.map((q) => ({ ...q }))
      useMockQuestions.value = true
    } else if (materialType.value === 'LISTENING') {
      questions.value = MOCK_LISTENING_QUESTIONS.map((q) => ({ ...q }))
      useMockQuestions.value = true
    } else {
      questions.value = []
    }
  } catch {
    if (materialType.value === 'READING') {
      questions.value = MOCK_READING_QUESTIONS.map((q) => ({ ...q }))
      useMockQuestions.value = true
    } else if (materialType.value === 'LISTENING') {
      questions.value = MOCK_LISTENING_QUESTIONS.map((q) => ({ ...q }))
      useMockQuestions.value = true
    } else {
      questions.value = []
    }
  } finally {
    questionsLoading.value = false
  }
}

function handleExit() {
  ElMessageBox.confirm('确定退出测试吗？当前作答进度将不保存。', '退出测试', {
    confirmButtonText: '确定退出',
    cancelButtonText: '继续作答',
    type: 'warning',
  }).then(() => {
    clearInterval(timerInterval)
    if (materialType.value === 'LISTENING' && materialId.value) {
      router.push({ path: `/listening/${materialId.value}` })
    } else if (materialType.value === 'READING' && materialId.value) {
      router.push({ path: `/reading/${materialId.value}` })
    } else {
      router.push(materialType.value === 'LISTENING' ? '/listening' : '/reading')
    }
  }).catch(() => {})
}

async function handleSubmit() {
  if (answeredCount.value < questions.value.length) {
    try {
      await ElMessageBox.confirm(
        `你还有 ${questions.value.length - answeredCount.value} 题未作答，确定交卷吗？`,
        '确认交卷',
        { confirmButtonText: '确定交卷', cancelButtonText: '继续作答', type: 'warning' }
      )
    } catch {
      return
    }
  }

  if (useMockQuestions.value) {
    let correctCount = 0
    const answerResults = questions.value.map((q) => {
      const userAnswer = answers[q.id] || ''
      const correct = (q.correctAnswer || '').toUpperCase() === (userAnswer || '').toUpperCase()
      if (correct) correctCount++
      return {
        questionId: q.id,
        answer: userAnswer,
        correct,
        correctAnswer: q.correctAnswer,
        explanation: q.explanation,
      }
    })
    const totalScore = questions.value.length * 10
    const earnedScore = correctCount * 10
    result.value = {
      score: totalScore ? Math.round((earnedScore / totalScore) * 100) : 0,
      correctCount,
      answers: answerResults,
    }
    submitted.value = true
    clearInterval(timerInterval)
    ElMessage.success('测试已交卷！')
    // 将测试记录保存到后端，确保首页 testCount 更新
    try {
      await saveTestRecord({
        materialType: materialType.value,
        materialId: materialId.value,
        totalScore,
        earnedScore,
        totalQuestions: questions.value.length,
        correctCount,
        answers: JSON.stringify(answerResults),
        timeSpent: timeSpent.value,
      })
    } catch { /* ignore */ }
    return
  }

  submitting.value = true
  try {
    const answerList = questions.value.map(q => ({
      questionId: q.id,
      answer: answers[q.id] || '',
    }))
    const res = await submitTest({
      materialType: materialType.value,
      materialId: materialId.value,
      answers: answerList,
      timeSpent: timeSpent.value,
    })
    const record = res.data || {}
    let answersArray = []
    if (typeof record.answers === 'string') {
      try { answersArray = JSON.parse(record.answers) } catch { answersArray = [] }
    } else if (Array.isArray(record.answers)) {
      answersArray = record.answers
    }
    const earnedScore = record.earnedScore ?? 0
    const totalScore = record.totalScore ?? 0
    result.value = {
      score: totalScore > 0 ? Math.round((earnedScore / totalScore) * 100) : 0,
      correctCount: record.correctCount ?? 0,
      answers: answersArray,
    }
    submitted.value = true
    clearInterval(timerInterval)
    ElMessage.success('测试提交成功！')
  } catch {
    // handled by interceptor
  } finally {
    submitting.value = false
  }
}

function resetTest() {
  Object.keys(answers).forEach(k => delete answers[k])
  submitted.value = false
  result.value = {}
  timeSpent.value = 0
  startTimer()
  fetchQuestions()
}

function goBack() {
  if (materialType.value === 'LISTENING' && materialId.value) {
    router.push({ path: `/listening/${materialId.value}` })
  } else if (materialType.value === 'READING' && materialId.value) {
    router.push({ path: `/reading/${materialId.value}` })
  } else {
    router.push(materialType.value === 'LISTENING' ? '/listening' : '/reading')
  }
}

function startTimer() {
  clearInterval(timerInterval)
  timerInterval = setInterval(() => {
    timeSpent.value++
  }, 1000)
}

onMounted(() => {
  fetchQuestions()
  startTimer()
})

onBeforeUnmount(() => {
  clearInterval(timerInterval)
})
</script>

<style scoped>
.test-page {
  max-width: 800px;
  margin: 0 auto;
}

.no-test {
  padding: var(--space-12) 0;
}

.empty-actions {
  display: flex;
  gap: var(--space-3);
  margin-top: var(--space-4);
}

/* Test Header */
.test-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-lg);
  padding: var(--space-5) var(--space-6);
  box-shadow: var(--shadow-sm);
  margin-bottom: var(--space-6);
}

.test-header-right {
  display: flex;
  align-items: center;
  gap: var(--space-3);
}

.exit-btn {
  color: var(--text-secondary);
}

.action-buttons {
  display: flex;
  align-items: center;
  gap: var(--space-3);
}

.test-title {
  font-family: var(--font-heading);
  font-size: var(--text-xl);
  font-weight: var(--font-bold);
  display: flex;
  align-items: center;
  gap: var(--space-2);
  margin-bottom: var(--space-1);
}

.test-subtitle {
  font-size: var(--text-sm);
  color: var(--text-tertiary);
}

.test-timer {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  background: var(--color-neutral-100);
  padding: var(--space-2) var(--space-4);
  border-radius: var(--radius-full);
  color: var(--text-secondary);
}

.timer-text {
  font-family: var(--font-mono);
  font-size: var(--text-lg);
  font-weight: var(--font-semibold);
}

/* Questions */
.questions-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-5);
}

.question-card {
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-lg);
  padding: var(--space-6);
  box-shadow: var(--shadow-sm);
  transition: all var(--transition-base);
}

.question-card.answered {
  border-color: var(--color-primary-lighter);
}

.question-number {
  display: flex;
  align-items: baseline;
  gap: var(--space-1);
  margin-bottom: var(--space-3);
}

.q-num {
  font-family: var(--font-heading);
  font-size: var(--text-2xl);
  font-weight: var(--font-bold);
  color: var(--color-primary);
}

.q-total {
  font-size: var(--text-sm);
  color: var(--text-tertiary);
}

.question-text {
  font-size: var(--text-base);
  font-weight: var(--font-medium);
  color: var(--text-primary);
  line-height: var(--leading-relaxed);
  margin-bottom: var(--space-4);
}

.options-group {
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
  width: 100%;
}

.option-item {
  border: 1px solid var(--border-default);
  border-radius: var(--radius-md);
  padding: var(--space-3) var(--space-4);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.option-item:hover {
  background: var(--color-neutral-50);
  border-color: var(--color-primary-lighter);
}

.option-item.selected {
  background: #ECFDF5;
  border-color: var(--color-primary);
}

.option-item :deep(.el-radio) {
  width: 100%;
}

.option-item :deep(.el-radio__label) {
  display: flex;
  align-items: center;
  gap: var(--space-2);
}

.option-label {
  font-weight: var(--font-semibold);
  color: var(--color-primary);
  min-width: 20px;
}

.option-text {
  font-size: var(--text-sm);
  color: var(--text-primary);
}

/* Test Actions */
.test-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-lg);
  padding: var(--space-5) var(--space-6);
  margin-top: var(--space-6);
  box-shadow: var(--shadow-sm);
  position: sticky;
  bottom: var(--space-4);
}

.progress-info {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  font-size: var(--text-sm);
  color: var(--text-secondary);
}

/* Result */
.result-card {
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-lg);
  overflow: hidden;
}

.result-header {
  text-align: center;
  padding: var(--space-10) var(--space-8);
  background: linear-gradient(180deg, var(--color-neutral-50) 0%, transparent 100%);
}

.score-circle {
  width: 120px;
  height: 120px;
  border-radius: var(--radius-full);
  margin: 0 auto var(--space-5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  box-shadow: var(--shadow-lg);
}

.score-excellent {
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-dark));
  color: white;
}

.score-good {
  background: linear-gradient(135deg, var(--color-secondary), var(--color-secondary-dark));
  color: white;
}

.score-poor {
  background: linear-gradient(135deg, var(--color-accent), var(--color-accent-dark));
  color: white;
}

.score-value {
  font-family: var(--font-heading);
  font-size: var(--text-4xl);
  font-weight: var(--font-bold);
  line-height: 1;
}

.score-unit {
  font-size: var(--text-sm);
  opacity: 0.8;
}

.result-title {
  font-family: var(--font-heading);
  font-size: var(--text-xl);
  font-weight: var(--font-bold);
  margin-bottom: var(--space-2);
}

.result-subtitle {
  font-size: var(--text-sm);
  color: var(--text-tertiary);
}

/* Review */
.review-section {
  padding: var(--space-6) var(--space-8);
}

.review-title {
  font-family: var(--font-heading);
  font-size: var(--text-lg);
  font-weight: var(--font-semibold);
  display: flex;
  align-items: center;
  gap: var(--space-2);
  margin-bottom: var(--space-5);
}

.review-item {
  padding: var(--space-4);
  border-radius: var(--radius-md);
  margin-bottom: var(--space-3);
  border-left: 3px solid var(--border-default);
}

.review-item.correct {
  background: var(--color-success-bg);
  border-left-color: var(--color-success);
}

.review-item.incorrect {
  background: var(--color-error-bg);
  border-left-color: var(--color-error);
}

.review-header {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  margin-bottom: var(--space-2);
}

.review-num {
  font-family: var(--font-heading);
  font-weight: var(--font-bold);
  color: var(--text-tertiary);
  font-size: var(--text-sm);
}

.review-question {
  font-size: var(--text-sm);
  font-weight: var(--font-medium);
  color: var(--text-primary);
  margin-bottom: var(--space-2);
}

.review-answers {
  font-size: var(--text-sm);
  color: var(--text-secondary);
}

.review-answers p {
  margin-bottom: var(--space-1);
}

.text-success {
  color: var(--color-success);
  font-weight: var(--font-semibold);
}

.text-error {
  color: var(--color-error);
  font-weight: var(--font-semibold);
}

.explanation {
  display: flex;
  align-items: flex-start;
  gap: var(--space-1);
  color: var(--text-tertiary);
  font-style: italic;
  margin-top: var(--space-2);
}

/* Result Actions */
.result-actions {
  padding: var(--space-5) var(--space-8);
  border-top: 1px solid var(--border-default);
  display: flex;
  justify-content: center;
  gap: var(--space-3);
}

@media (max-width: 768px) {
  .test-header {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--space-3);
  }

  .test-actions {
    flex-direction: column;
    gap: var(--space-3);
    position: static;
  }

  .result-header {
    padding: var(--space-6);
  }

  .review-section {
    padding: var(--space-4);
  }
}
</style>
