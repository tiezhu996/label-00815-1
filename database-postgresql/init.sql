-- ============================================================
-- 英语阅读+听力训练系统 - PostgreSQL 数据库初始化脚本
-- 编码: UTF-8
-- ============================================================

-- 扩展
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pg_trgm";

-- ============================================================
-- 1. 用户表
-- ============================================================
CREATE TABLE sys_user (
    id              BIGSERIAL PRIMARY KEY,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    password        VARCHAR(200) NOT NULL,
    nickname        VARCHAR(100),
    email           VARCHAR(100),
    phone           VARCHAR(20),
    avatar          VARCHAR(500),
    role            VARCHAR(20)  NOT NULL DEFAULT 'STUDENT',  -- ADMIN / STUDENT
    vocabulary_level VARCHAR(20) DEFAULT 'MIDDLE_SCHOOL',     -- ELEMENTARY / MIDDLE_SCHOOL / HIGH_SCHOOL / COLLEGE
    status          SMALLINT     NOT NULL DEFAULT 1,           -- 1=启用 0=禁用
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_user_role ON sys_user(role);
CREATE INDEX idx_user_status ON sys_user(status);

-- ============================================================
-- 2. 词汇分级表
-- ============================================================
CREATE TABLE vocabulary_level (
    id          BIGSERIAL PRIMARY KEY,
    code        VARCHAR(30)  NOT NULL UNIQUE,
    name        VARCHAR(50)  NOT NULL,
    description VARCHAR(200),
    sort_order  INT          NOT NULL DEFAULT 0,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- 3. 词库表
-- ============================================================
CREATE TABLE vocabulary (
    id              BIGSERIAL PRIMARY KEY,
    word            VARCHAR(100) NOT NULL,
    phonetic        VARCHAR(100),
    meaning         TEXT         NOT NULL,
    example_sentence TEXT,
    level_id        BIGINT       NOT NULL REFERENCES vocabulary_level(id),
    category        VARCHAR(50),
    difficulty      SMALLINT     NOT NULL DEFAULT 1,  -- 1-5 难度等级
    audio_url       VARCHAR(500),
    status          SMALLINT     NOT NULL DEFAULT 1,   -- 1=已审核 0=待审核
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_vocab_word ON vocabulary(word);
CREATE INDEX idx_vocab_level ON vocabulary(level_id);
CREATE INDEX idx_vocab_category ON vocabulary(category);
CREATE INDEX idx_vocab_difficulty ON vocabulary(difficulty);
CREATE INDEX idx_vocab_word_trgm ON vocabulary USING gin(word gin_trgm_ops);

-- ============================================================
-- 4. 分类表
-- ============================================================
CREATE TABLE category (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL,
    type        VARCHAR(20)  NOT NULL,  -- VOCABULARY / READING / LISTENING
    parent_id   BIGINT       DEFAULT 0,
    sort_order  INT          NOT NULL DEFAULT 0,
    description VARCHAR(500),
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_category_type ON category(type);
-- 若数据库已存在 category 表且无 description 列，请执行: ALTER TABLE category ADD COLUMN IF NOT EXISTS description VARCHAR(500);

-- ============================================================
-- 5. 阅读材料表
-- ============================================================
CREATE TABLE reading_material (
    id              BIGSERIAL PRIMARY KEY,
    title           VARCHAR(200) NOT NULL,
    content         TEXT         NOT NULL,
    summary         TEXT,
    cover_image     VARCHAR(500),
    category_id     BIGINT       REFERENCES category(id),
    level_id        BIGINT       NOT NULL REFERENCES vocabulary_level(id),
    difficulty      SMALLINT     NOT NULL DEFAULT 1,
    word_count      INT          NOT NULL DEFAULT 0,
    estimated_time  INT          NOT NULL DEFAULT 5,   -- 预估阅读时间(分钟)
    tags            VARCHAR(500),
    view_count      INT          NOT NULL DEFAULT 0,
    status          SMALLINT     NOT NULL DEFAULT 0,    -- 0=待审核 1=已发布 2=已下架
    created_by      BIGINT,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_reading_level ON reading_material(level_id);
CREATE INDEX idx_reading_category ON reading_material(category_id);
CREATE INDEX idx_reading_difficulty ON reading_material(difficulty);
CREATE INDEX idx_reading_status ON reading_material(status);
CREATE INDEX idx_reading_title_trgm ON reading_material USING gin(title gin_trgm_ops);

-- ============================================================
-- 6. 听力材料表
-- ============================================================
CREATE TABLE listening_material (
    id              BIGSERIAL PRIMARY KEY,
    title           VARCHAR(200) NOT NULL,
    description     TEXT,
    audio_url       VARCHAR(500) NOT NULL,
    transcript      TEXT,
    cover_image     VARCHAR(500),
    category_id     BIGINT       REFERENCES category(id),
    level_id        BIGINT       NOT NULL REFERENCES vocabulary_level(id),
    difficulty      SMALLINT     NOT NULL DEFAULT 1,
    duration        INT          NOT NULL DEFAULT 0,    -- 音频时长(秒)
    tags            VARCHAR(500),
    view_count      INT          NOT NULL DEFAULT 0,
    status          SMALLINT     NOT NULL DEFAULT 0,
    created_by      BIGINT,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_listening_level ON listening_material(level_id);
CREATE INDEX idx_listening_category ON listening_material(category_id);
CREATE INDEX idx_listening_difficulty ON listening_material(difficulty);
CREATE INDEX idx_listening_status ON listening_material(status);

-- ============================================================
-- 7. 测试题表
-- ============================================================
CREATE TABLE question (
    id              BIGSERIAL PRIMARY KEY,
    material_type   VARCHAR(20)  NOT NULL,  -- READING / LISTENING
    material_id     BIGINT       NOT NULL,
    question_text   TEXT         NOT NULL,
    question_type   VARCHAR(20)  NOT NULL DEFAULT 'SINGLE_CHOICE',  -- SINGLE_CHOICE / MULTI_CHOICE / FILL_BLANK / TRUE_FALSE
    options         TEXT,                    -- JSON 格式选项 [{"key":"A","value":"..."},...]
    correct_answer  VARCHAR(200) NOT NULL,
    explanation     TEXT,
    score           INT          NOT NULL DEFAULT 10,
    sort_order      INT          NOT NULL DEFAULT 0,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_question_material ON question(material_type, material_id);

-- ============================================================
-- 8. 学习记录表
-- ============================================================
CREATE TABLE learning_record (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT       NOT NULL REFERENCES sys_user(id),
    material_type   VARCHAR(20)  NOT NULL,   -- READING / LISTENING
    material_id     BIGINT       NOT NULL,
    progress        INT          NOT NULL DEFAULT 0,   -- 进度百分比 0-100
    duration        INT          NOT NULL DEFAULT 0,   -- 学习时长(秒)
    completed       BOOLEAN      NOT NULL DEFAULT FALSE,
    completed_at    TIMESTAMP,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_learning_user ON learning_record(user_id);
CREATE INDEX idx_learning_material ON learning_record(material_type, material_id);
CREATE INDEX idx_learning_user_type ON learning_record(user_id, material_type);

-- ============================================================
-- 9. 测试记录表
-- ============================================================
CREATE TABLE test_record (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT       NOT NULL REFERENCES sys_user(id),
    material_type   VARCHAR(20)  NOT NULL,
    material_id     BIGINT       NOT NULL,
    total_score     INT          NOT NULL DEFAULT 0,
    earned_score    INT          NOT NULL DEFAULT 0,
    total_questions INT          NOT NULL DEFAULT 0,
    correct_count   INT          NOT NULL DEFAULT 0,
    answers         TEXT,         -- JSON 格式答案记录
    time_spent      INT          NOT NULL DEFAULT 0,   -- 答题用时(秒)
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_test_user ON test_record(user_id);
CREATE INDEX idx_test_material ON test_record(material_type, material_id);

-- ============================================================
-- 10. 收藏词汇表
-- ============================================================
CREATE TABLE favorite_word (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT       NOT NULL REFERENCES sys_user(id),
    vocabulary_id   BIGINT       NOT NULL REFERENCES vocabulary(id),
    note            TEXT,
    mastered        BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, vocabulary_id)
);

CREATE INDEX idx_favorite_user ON favorite_word(user_id);

-- ============================================================
-- 11. 操作日志表
-- ============================================================
CREATE TABLE operation_log (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT,
    username        VARCHAR(50),
    operation       VARCHAR(200),
    method          VARCHAR(200),
    params          TEXT,
    ip              VARCHAR(50),
    duration        INT,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_log_user ON operation_log(user_id);
CREATE INDEX idx_log_created ON operation_log(created_at);

-- ============================================================
-- 12. 打卡记录表
-- ============================================================
CREATE TABLE check_in (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT       NOT NULL REFERENCES sys_user(id),
    check_date      DATE         NOT NULL,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, check_date)
);

CREATE INDEX idx_check_in_user ON check_in(user_id);
CREATE INDEX idx_check_in_date ON check_in(check_date);
CREATE INDEX idx_check_in_user_date ON check_in(user_id, check_date);

-- ============================================================
-- 种子数据
-- ============================================================

-- 词汇等级
INSERT INTO vocabulary_level (code, name, description, sort_order) VALUES
('ELEMENTARY', '小学', '小学阶段基础词汇，约800词', 1),
('MIDDLE_SCHOOL', '初中', '初中阶段核心词汇，约1600词', 2),
('HIGH_SCHOOL', '高中', '高中阶段进阶词汇，约3500词', 3),
('COLLEGE', '大学', '大学阶段高级词汇，约6000词', 4);

-- 测试账号 (BCrypt 加密密码)
-- admin / admin123
-- user  / user123
-- 密码使用 BCryptPasswordEncoder 加密，cost=10
INSERT INTO sys_user (username, password, nickname, email, role, vocabulary_level, status) VALUES
('admin', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36zQDz3XLRnkpM3kOP/RQy6', '系统管理员', 'admin@english-learning.com', 'ADMIN', 'COLLEGE', 1),
('user', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36zQDz3XLRnkpM3kOP/RQy6', '测试学员', 'user@english-learning.com', 'STUDENT', 'HIGH_SCHOOL', 1),
('student1', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36zQDz3XLRnkpM3kOP/RQy6', '李明', 'liming@example.com', 'STUDENT', 'MIDDLE_SCHOOL', 1),
('student2', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36zQDz3XLRnkpM3kOP/RQy6', '王芳', 'wangfang@example.com', 'STUDENT', 'HIGH_SCHOOL', 1),
('student3', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36zQDz3XLRnkpM3kOP/RQy6', '张伟', 'zhangwei@example.com', 'STUDENT', 'ELEMENTARY', 1);

-- 分类数据（含词汇/阅读/听力）
INSERT INTO category (name, type, sort_order) VALUES
('食物', 'VOCABULARY', 1),
('学习', 'VOCABULARY', 2),
('动物', 'VOCABULARY', 3),
('情感', 'VOCABULARY', 4),
('日常生活', 'READING', 1),
('科技创新', 'READING', 2),
('文化历史', 'READING', 3),
('自然环境', 'READING', 4),
('社会热点', 'READING', 5),
('日常对话', 'LISTENING', 1),
('新闻播报', 'LISTENING', 2),
('学术讲座', 'LISTENING', 3),
('影视原声', 'LISTENING', 4),
('歌曲英语', 'LISTENING', 5);

-- 词库数据 (每个等级至少5条)
INSERT INTO vocabulary (word, phonetic, meaning, example_sentence, level_id, category, difficulty, status) VALUES
-- 小学词汇
('apple', '/ˈæpl/', '苹果', 'I like to eat an apple every day.', 1, '食物', 1, 1),
('book', '/bʊk/', '书', 'She is reading a book in the library.', 1, '学习', 1, 1),
('cat', '/kæt/', '猫', 'The cat is sleeping on the sofa.', 1, '动物', 1, 1),
('happy', '/ˈhæpi/', '快乐的', 'I am very happy today.', 1, '情感', 1, 1),
('school', '/skuːl/', '学校', 'We go to school every morning.', 1, '学习', 1, 1),
('friend', '/frend/', '朋友', 'She is my best friend.', 1, '社交', 1, 1),
('water', '/ˈwɔːtər/', '水', 'Please give me a glass of water.', 1, '食物', 1, 1),
-- 初中词汇
('adventure', '/ədˈventʃər/', '冒险', 'The adventure began at dawn.', 2, '生活', 2, 1),
('beautiful', '/ˈbjuːtɪfl/', '美丽的', 'What a beautiful sunset!', 2, '描述', 2, 1),
('communicate', '/kəˈmjuːnɪkeɪt/', '交流', 'We need to communicate more effectively.', 2, '社交', 2, 1),
('discover', '/dɪˈskʌvər/', '发现', 'Scientists discover new species every year.', 2, '科学', 2, 1),
('environment', '/ɪnˈvaɪrənmənt/', '环境', 'We must protect our environment.', 2, '自然', 2, 1),
('knowledge', '/ˈnɒlɪdʒ/', '知识', 'Knowledge is power.', 2, '学习', 2, 1),
-- 高中词汇
('accommodate', '/əˈkɒmədeɪt/', '容纳；适应', 'The hotel can accommodate 500 guests.', 3, '生活', 3, 1),
('consequence', '/ˈkɒnsɪkwəns/', '后果', 'Every action has its consequences.', 3, '抽象', 3, 1),
('demonstrate', '/ˈdemənstreɪt/', '展示；证明', 'The experiment demonstrates the theory.', 3, '学术', 3, 1),
('enthusiasm', '/ɪnˈθjuːziæzəm/', '热情', 'She shows great enthusiasm for learning.', 3, '情感', 3, 1),
('perspective', '/pərˈspektɪv/', '观点；视角', 'Try to see things from a different perspective.', 3, '抽象', 3, 1),
('sophisticated', '/səˈfɪstɪkeɪtɪd/', '复杂的；精密的', 'This is a sophisticated piece of machinery.', 3, '描述', 3, 1),
-- 大学词汇
('ambiguous', '/æmˈbɪɡjuəs/', '模糊的；歧义的', 'The statement was deliberately ambiguous.', 4, '学术', 4, 1),
('comprehensive', '/ˌkɒmprɪˈhensɪv/', '全面的；综合的', 'We need a comprehensive analysis of the data.', 4, '学术', 4, 1),
('deteriorate', '/dɪˈtɪəriəreɪt/', '恶化', 'The patient''s condition began to deteriorate.', 4, '医学', 4, 1),
('eloquent', '/ˈeləkwənt/', '雄辩的', 'She gave an eloquent speech at the conference.', 4, '社交', 4, 1),
('fluctuate', '/ˈflʌktʃueɪt/', '波动', 'Stock prices fluctuate daily.', 4, '商业', 4, 1),
('indigenous', '/ɪnˈdɪdʒənəs/', '本土的', 'Indigenous cultures should be preserved.', 4, '文化', 4, 1);

-- 阅读材料 (5篇示例)
INSERT INTO reading_material (title, content, summary, category_id, level_id, difficulty, word_count, estimated_time, tags, status, created_by) VALUES
('The Power of Morning Routines',
'Morning routines have been a cornerstone of successful people throughout history. From Benjamin Franklin to modern-day CEOs, the way you start your day can significantly impact your productivity and overall well-being.

Research shows that establishing a consistent morning routine helps reduce decision fatigue. When you automate the first hour of your day, you preserve your willpower for more important decisions later. This is why many successful leaders wear the same outfit daily or eat the same breakfast.

A effective morning routine typically includes these elements: physical exercise, mindfulness or meditation, a healthy breakfast, and time for planning. Exercise increases blood flow to the brain and releases endorphins, making you more alert and positive. Even 15 minutes of stretching or a short walk can make a remarkable difference.

Mindfulness practices, such as meditation or journaling, help clear mental clutter and set your intentions for the day. Studies from Harvard Medical School have shown that regular meditation can actually change the structure of your brain, increasing areas associated with learning and emotional regulation.

Planning your day in advance is equally important. Take 10 minutes to review your calendar, prioritize your tasks, and identify your three most important goals for the day. This simple practice can increase your productivity by up to 25 percent.

Remember, the best morning routine is one that you can maintain consistently. Start small — perhaps just waking up 30 minutes earlier — and gradually add elements as the habit becomes automatic.',
'探讨晨间例程如何影响生产力和幸福感，包含练习、冥想和规划等元素。',
5, 3, 3, 280, 8, '生活习惯,效率,健康', 1, 1),

('Climate Change and Our Oceans',
'The world''s oceans are experiencing unprecedented changes due to global warming. As temperatures rise, the delicate balance of marine ecosystems is being disrupted in ways that scientists are only beginning to understand.

Ocean temperatures have increased by approximately 1.5 degrees Fahrenheit over the past century. While this may seem insignificant, even small temperature changes can have devastating effects on marine life. Coral reefs, which support roughly 25 percent of all marine species, are particularly vulnerable. When water temperatures rise just 1-2 degrees above the summer maximum, corals expel the algae living in their tissues, causing them to turn white — a phenomenon known as coral bleaching.

The absorption of carbon dioxide by oceans has led to a 30 percent increase in acidity since the Industrial Revolution. This ocean acidification makes it difficult for shellfish, coral, and other organisms to build their calcium carbonate shells and skeletons.

Rising sea levels, caused by thermal expansion and melting ice caps, threaten coastal communities worldwide. Scientists predict that by 2100, sea levels could rise by 1 to 4 feet, displacing millions of people and causing billions of dollars in damage to infrastructure.

However, there is hope. International efforts to reduce carbon emissions, protect marine areas, and develop sustainable fishing practices are gaining momentum. Individual actions, such as reducing plastic use and supporting clean energy, also contribute to ocean conservation.

The future of our oceans depends on the choices we make today. Every small action counts in the fight to preserve these vital ecosystems for future generations.',
'分析全球变暖对海洋生态系统的影响，包括珊瑚白化、海洋酸化和海平面上升。',
8, 4, 4, 290, 10, '环境,气候变化,海洋', 1, 1),

('A Day at the Zoo',
'Last Sunday, my family went to the zoo. It was a sunny and warm day. We were all very excited about the trip.

First, we visited the panda house. The giant pandas were eating bamboo. They looked so cute and fluffy. My little sister wanted to hug them, but of course we could only watch from behind the glass.

Next, we walked to the monkey area. The monkeys were jumping from tree to tree. Some of them were playing with each other, and one monkey was eating a banana. They made funny sounds that made everyone laugh.

After that, we saw the elephants. They were the biggest animals in the zoo. One elephant used its long trunk to spray water, and some water splashed on the visitors! Everyone screamed but then laughed together.

We also visited the bird house, where colorful parrots could say "Hello!" and "Good morning!" It was amazing to hear birds talk like people.

For lunch, we had sandwiches and juice in the park area. There were beautiful flowers everywhere, and butterflies were flying around us.

Before leaving, we went to the gift shop. I bought a small panda toy, and my sister got a monkey keychain. It was the best day ever!

I hope we can go to the zoo again soon. There are still many animals we did not see, like the lions, tigers, and penguins.',
'一个家庭的动物园一日游，参观了熊猫、猴子、大象和鸟类。',
5, 1, 1, 230, 5, '日常生活,动物,家庭', 1, 1),

('The Evolution of Artificial Intelligence',
'Artificial intelligence has evolved from a theoretical concept to a transformative technology that touches nearly every aspect of modern life. Understanding its history helps us appreciate both its potential and its limitations.

The foundations of AI were laid in the 1950s when Alan Turing proposed his famous test for machine intelligence. Early AI research focused on symbolic reasoning and rule-based systems. Programs like ELIZA (1966) simulated conversation, while expert systems in the 1980s attempted to encode human knowledge into decision-making software.

The first "AI winter" occurred in the 1970s when initial promises failed to materialize. Funding dried up, and many researchers abandoned the field. A second winter followed in the late 1980s when expert systems proved too brittle for real-world applications.

The breakthrough came with machine learning, particularly deep learning. Instead of programming explicit rules, researchers trained neural networks on vast amounts of data, allowing them to discover patterns independently. This approach, combined with exponential increases in computing power and data availability, led to remarkable achievements.

In 2012, a deep learning system won the ImageNet competition by a significant margin, marking the beginning of the current AI revolution. Since then, AI has achieved superhuman performance in image recognition, natural language processing, and strategic games like Go and chess.

Today, AI applications include virtual assistants, autonomous vehicles, medical diagnosis, language translation, and content recommendation. Large language models like GPT have demonstrated impressive capabilities in understanding and generating human language.

Yet challenges remain. AI systems can perpetuate biases present in training data, lack true understanding of context, and raise concerns about privacy and employment. The responsible development of AI requires collaboration between technologists, policymakers, and society at large.',
'回顾人工智能的演变历程，从图灵测试到深度学习革命，分析其成就与挑战。',
6, 4, 4, 310, 12, '科技,人工智能,历史', 1, 1),

('How to Make New Friends at School',
'Starting at a new school can be scary. You might not know anyone, and everything feels different. But do not worry — making new friends is easier than you think!

The first step is to smile and say hello. When you see someone in your class, give them a friendly smile. You can say something simple like, "Hi, my name is... What is yours?" Most people are happy when someone talks to them first.

Another good way to make friends is to join a club or a team. If you like sports, join the basketball or soccer team. If you enjoy music, try the school band or choir. When you do activities with other people, you naturally become friends because you share the same interests.

Listening is also very important. When someone is talking to you, pay attention and show that you care about what they say. Ask questions like, "That sounds interesting! Tell me more about it." Good listeners make great friends.

Being kind and helpful is another secret to making friends. If you see someone who needs help with homework, offer to help them. If someone drops their books, pick them up. Small acts of kindness can lead to lasting friendships.

Remember, making friends takes time. You might not find your best friend on the first day. Be patient and keep being friendly. Before you know it, you will have a wonderful group of friends who care about you.

The most important thing is to be yourself. True friends like you for who you really are, not for who you pretend to be.',
'为新生提供交友建议：微笑打招呼、参加社团、学会倾听和善良助人。',
5, 2, 2, 260, 7, '社交,学校,友谊', 1, 1);

-- 听力材料 (5条示例)
INSERT INTO listening_material (title, description, audio_url, transcript, category_id, level_id, difficulty, duration, tags, status, created_by) VALUES
('Daily English Conversation: At the Restaurant',
'一段关于在餐厅点餐的日常英语对话，适合初学者练习。',
'A1b.mp3',
'Waiter: Good evening! Welcome to our restaurant. How many people in your party?
Customer: Just two, please.
Waiter: Right this way. Here are your menus. Can I get you something to drink?
Customer: I will have a glass of water, please. And she will have orange juice.
Waiter: Sure. Are you ready to order, or do you need a few minutes?
Customer: I think we are ready. I would like the grilled chicken with vegetables, please.
Customer 2: And I will have the pasta with tomato sauce.
Waiter: Excellent choices. Would you like any appetizers?
Customer: No, thank you. Just the main courses.
Waiter: Your food will be ready in about 15 minutes. Enjoy your evening!',
6, 2, 2, 120, '日常对话,餐厅,点餐', 1, 1),

('BBC News: Technology Update',
'BBC新闻科技板块播报，涵盖最新科技动态，适合中高级学习者。',
'A1b.mp3',
'Good morning. This is the BBC World Service technology update. In today''s headlines:

Tech giant Apple has announced its latest iPhone model, featuring an advanced AI-powered camera system and improved battery life. The company says the new chip is forty percent faster than its predecessor.

In other news, researchers at MIT have developed a new type of solar panel that can generate electricity even on cloudy days. The technology uses a special coating that captures scattered light, potentially increasing solar energy output by thirty percent.

Meanwhile, the European Union has passed new regulations on artificial intelligence, requiring companies to disclose when content is generated by AI systems. The law is expected to take effect by the end of next year.

And finally, a startup in Japan has created a robot that can fold laundry. The machine uses computer vision and soft robotics to handle different types of clothing. While it currently takes about ten minutes per item, the company hopes to reduce that time significantly.

That''s all for today''s technology update. Stay tuned for more news.',
7, 3, 3, 180, '新闻,科技,BBC', 1, 1),

('Elementary English: Colors and Shapes',
'基础英语教学：颜色和形状的认知与表达。',
'A1b.mp3',
'Hello, boys and girls! Today we are going to learn about colors and shapes.

Let us start with colors. Can you see the sky? What color is it? Yes, the sky is blue! Now look at the grass. The grass is green. What about the sun? The sun is yellow!

Let me tell you about some more colors. Apples can be red or green. Oranges are... orange! Grapes can be purple. And clouds are white.

Now, let us learn about shapes. A ball is round — it is a circle. A book is a rectangle. A pizza slice is a triangle. And a window is often a square.

Can you find these shapes around you? Look at your desk. What shape is it? Most desks are rectangles. What about a clock? Many clocks are circles.

Let us play a game! I will say a color and a shape, and you try to think of something that matches.

Red circle — that could be an apple or a ball!
Yellow rectangle — maybe a school bus!
Blue square — perhaps a swimming pool from above!

Great job, everyone! Remember, colors and shapes are everywhere. Keep looking for them, and practice saying their names in English!',
6, 1, 1, 90, '基础英语,颜色,形状', 1, 1),

('Academic Lecture: Introduction to Economics',
'经济学入门讲座，介绍供需关系基本概念。',
'A1b.mp3',
'Welcome to Introduction to Economics. Today, we will explore one of the most fundamental concepts in our field: supply and demand.

Supply and demand is the backbone of a market economy. It describes the relationship between the quantity of a product that producers are willing to sell and the quantity that consumers are willing to buy.

Let us start with demand. The law of demand states that, all else being equal, as the price of a product increases, the quantity demanded decreases. Think of it this way: if your favorite coffee shop doubles its prices, you might buy coffee less frequently.

The demand curve slopes downward from left to right on a graph, with price on the vertical axis and quantity on the horizontal axis. Several factors can shift the entire demand curve, including changes in consumer income, preferences, the prices of related goods, and expectations about future prices.

Now, let us consider supply. The law of supply states that as the price of a product increases, the quantity supplied also increases. If coffee prices rise, more farmers will want to grow coffee because it becomes more profitable.

The supply curve slopes upward from left to right. Factors that can shift the supply curve include changes in production costs, technology, government policies, and the number of producers in the market.

Where the supply and demand curves intersect, we find the equilibrium price and quantity. At this point, the market is in balance — the quantity that producers want to sell equals the quantity that consumers want to buy.

In our next lecture, we will examine what happens when markets are not in equilibrium and how prices adjust to restore balance.',
8, 4, 4, 300, '学术,经济学,供需', 1, 1),

('Movie Scene: The Adventure Begins',
'电影原声片段：主角开启冒险之旅的经典场景。',
'A1b.mp3',
'Narrator: The morning mist covered the valley like a soft blanket. Jake stood at the edge of the cliff, looking down at the forest below.

Jake: I never thought I would actually do this. Leave everything behind and just... go.

Sarah: You are not leaving everything behind. You are taking the most important thing with you.

Jake: What is that?

Sarah: Your courage. That is all anyone needs to start a new adventure.

Jake: But what if I fail? What if I get lost out there?

Sarah: Then you will find a new path. That is the beauty of adventure — you never know where it will take you. The only real failure is never trying at all.

Jake: You sound like my grandmother. She always said that life begins at the edge of your comfort zone.

Sarah: Smart woman. Now, are you ready?

Jake: Ready as I will ever be.

Sarah: Then let us go. The world is waiting for us.

Narrator: And so, with nothing but a backpack and a dream, they took their first steps into the unknown. Sometimes the bravest thing you can do is simply begin.',
9, 3, 3, 150, '电影,冒险,励志', 1, 1);

-- 测试题 (阅读和听力各5题)
-- 阅读材料1: The Power of Morning Routines
INSERT INTO question (material_type, material_id, question_text, question_type, options, correct_answer, explanation, score, sort_order) VALUES
('READING', 1, 'According to the article, what is the main benefit of a consistent morning routine?', 'SINGLE_CHOICE',
'[{"key":"A","value":"It helps you sleep better at night"},{"key":"B","value":"It reduces decision fatigue"},{"key":"C","value":"It makes you more popular"},{"key":"D","value":"It increases your appetite"}]',
'B', 'The article states that establishing a consistent morning routine helps reduce decision fatigue.', 10, 1),
('READING', 1, 'How much can planning your day increase productivity according to the article?', 'SINGLE_CHOICE',
'[{"key":"A","value":"Up to 10 percent"},{"key":"B","value":"Up to 15 percent"},{"key":"C","value":"Up to 25 percent"},{"key":"D","value":"Up to 50 percent"}]',
'C', 'The article mentions that planning can increase productivity by up to 25 percent.', 10, 2),
('READING', 1, 'What does the article suggest as a starting point for building a morning routine?', 'SINGLE_CHOICE',
'[{"key":"A","value":"Wake up 2 hours earlier"},{"key":"B","value":"Start with intense exercise"},{"key":"C","value":"Wake up 30 minutes earlier"},{"key":"D","value":"Quit your job"}]',
'C', 'The article advises starting small, perhaps just waking up 30 minutes earlier.', 10, 3),
-- 阅读材料3: A Day at the Zoo
('READING', 3, 'What did the family visit first at the zoo?', 'SINGLE_CHOICE',
'[{"key":"A","value":"The monkey area"},{"key":"B","value":"The panda house"},{"key":"C","value":"The elephants"},{"key":"D","value":"The bird house"}]',
'B', 'The text says "First, we visited the panda house."', 10, 1),
('READING', 3, 'What did the narrator buy at the gift shop?', 'SINGLE_CHOICE',
'[{"key":"A","value":"A monkey keychain"},{"key":"B","value":"A bird toy"},{"key":"C","value":"A panda toy"},{"key":"D","value":"An elephant figurine"}]',
'C', 'The narrator says "I bought a small panda toy."', 10, 2);

-- 听力材料1: Restaurant Conversation
INSERT INTO question (material_type, material_id, question_text, question_type, options, correct_answer, explanation, score, sort_order) VALUES
('LISTENING', 1, 'How many people are in the customer''s party?', 'SINGLE_CHOICE',
'[{"key":"A","value":"One"},{"key":"B","value":"Two"},{"key":"C","value":"Three"},{"key":"D","value":"Four"}]',
'B', 'The customer says "Just two, please."', 10, 1),
('LISTENING', 1, 'What did the first customer order to drink?', 'SINGLE_CHOICE',
'[{"key":"A","value":"Coffee"},{"key":"B","value":"Tea"},{"key":"C","value":"Water"},{"key":"D","value":"Orange juice"}]',
'C', 'The customer says "I will have a glass of water, please."', 10, 2),
('LISTENING', 1, 'What main course did the second customer order?', 'SINGLE_CHOICE',
'[{"key":"A","value":"Grilled chicken"},{"key":"B","value":"Pasta with tomato sauce"},{"key":"C","value":"Steak"},{"key":"D","value":"Fish and chips"}]',
'B', 'Customer 2 says "I will have the pasta with tomato sauce."', 10, 3),
-- 听力材料4: Economics Lecture
('LISTENING', 4, 'What does the law of demand state?', 'SINGLE_CHOICE',
'[{"key":"A","value":"As price increases, quantity demanded increases"},{"key":"B","value":"As price increases, quantity demanded decreases"},{"key":"C","value":"Price has no effect on demand"},{"key":"D","value":"Demand always stays the same"}]',
'B', 'The law of demand states that as the price increases, the quantity demanded decreases.', 10, 1),
('LISTENING', 4, 'Where do the supply and demand curves meet?', 'SINGLE_CHOICE',
'[{"key":"A","value":"At the maximum price"},{"key":"B","value":"At zero quantity"},{"key":"C","value":"At the equilibrium point"},{"key":"D","value":"They never meet"}]',
'C', 'Where the supply and demand curves intersect, we find the equilibrium price and quantity.', 10, 2);

-- 学习记录 (示例数据 - 含近30天数据，供仪表盘每日活跃用户图表展示)
INSERT INTO learning_record (user_id, material_type, material_id, progress, duration, completed, completed_at, created_at) VALUES
-- 早期记录
(2, 'READING', 1, 100, 480, TRUE, '2026-02-10 09:30:00', '2026-02-10 09:00:00'),
(2, 'READING', 3, 100, 300, TRUE, '2026-02-10 14:20:00', '2026-02-10 14:00:00'),
(2, 'READING', 5, 60, 240, FALSE, NULL, '2026-02-11 10:00:00'),
(2, 'LISTENING', 1, 100, 180, TRUE, '2026-02-11 15:10:00', '2026-02-11 15:00:00'),
(2, 'LISTENING', 3, 100, 120, TRUE, '2026-02-12 09:15:00', '2026-02-12 09:00:00'),
(3, 'READING', 3, 100, 350, TRUE, '2026-02-09 10:30:00', '2026-02-09 10:00:00'),
(3, 'LISTENING', 3, 80, 90, FALSE, NULL, '2026-02-10 11:00:00'),
(4, 'READING', 1, 100, 500, TRUE, '2026-02-08 16:30:00', '2026-02-08 16:00:00'),
(4, 'READING', 2, 40, 300, FALSE, NULL, '2026-02-09 09:00:00'),
(4, 'LISTENING', 2, 100, 200, TRUE, '2026-02-10 14:20:00', '2026-02-10 14:00:00'),
(5, 'READING', 3, 100, 400, TRUE, '2026-02-11 08:30:00', '2026-02-11 08:00:00'),
(5, 'LISTENING', 3, 100, 100, TRUE, '2026-02-12 10:15:00', '2026-02-12 10:00:00'),
-- 近期记录 (近30天，动态基于 CURRENT_DATE 插入，确保仪表盘图表有数据)
(2, 'READING', 2, 100, 420, TRUE, CURRENT_DATE - INTERVAL '27 days' + TIME '10:30:00', CURRENT_DATE - INTERVAL '27 days' + TIME '10:00:00'),
(3, 'LISTENING', 1, 100, 150, TRUE, CURRENT_DATE - INTERVAL '25 days' + TIME '14:20:00', CURRENT_DATE - INTERVAL '25 days' + TIME '14:00:00'),
(4, 'READING', 4, 80, 360, FALSE, NULL, CURRENT_DATE - INTERVAL '23 days' + TIME '09:00:00'),
(5, 'READING', 1, 100, 490, TRUE, CURRENT_DATE - INTERVAL '21 days' + TIME '16:30:00', CURRENT_DATE - INTERVAL '21 days' + TIME '16:00:00'),
(2, 'LISTENING', 2, 100, 190, TRUE, CURRENT_DATE - INTERVAL '20 days' + TIME '11:15:00', CURRENT_DATE - INTERVAL '20 days' + TIME '11:00:00'),
(3, 'READING', 5, 100, 270, TRUE, CURRENT_DATE - INTERVAL '18 days' + TIME '09:30:00', CURRENT_DATE - INTERVAL '18 days' + TIME '09:00:00'),
(4, 'LISTENING', 3, 100, 130, TRUE, CURRENT_DATE - INTERVAL '17 days' + TIME '15:00:00', CURRENT_DATE - INTERVAL '17 days' + TIME '14:45:00'),
(5, 'READING', 2, 60, 310, FALSE, NULL, CURRENT_DATE - INTERVAL '15 days' + TIME '10:00:00'),
(2, 'READING', 4, 100, 510, TRUE, CURRENT_DATE - INTERVAL '14 days' + TIME '08:30:00', CURRENT_DATE - INTERVAL '14 days' + TIME '08:00:00'),
(3, 'READING', 2, 100, 460, TRUE, CURRENT_DATE - INTERVAL '13 days' + TIME '14:00:00', CURRENT_DATE - INTERVAL '13 days' + TIME '13:30:00'),
(4, 'READING', 5, 100, 280, TRUE, CURRENT_DATE - INTERVAL '12 days' + TIME '10:30:00', CURRENT_DATE - INTERVAL '12 days' + TIME '10:00:00'),
(5, 'LISTENING', 2, 100, 175, TRUE, CURRENT_DATE - INTERVAL '11 days' + TIME '15:20:00', CURRENT_DATE - INTERVAL '11 days' + TIME '15:00:00'),
(2, 'LISTENING', 4, 100, 220, TRUE, CURRENT_DATE - INTERVAL '10 days' + TIME '09:00:00', CURRENT_DATE - INTERVAL '10 days' + TIME '08:40:00'),
(3, 'READING', 4, 100, 300, TRUE, CURRENT_DATE - INTERVAL '9 days' + TIME '11:00:00', CURRENT_DATE - INTERVAL '9 days' + TIME '10:30:00'),
(4, 'LISTENING', 4, 80, 160, FALSE, NULL, CURRENT_DATE - INTERVAL '8 days' + TIME '14:00:00'),
(5, 'READING', 4, 100, 330, TRUE, CURRENT_DATE - INTERVAL '7 days' + TIME '09:30:00', CURRENT_DATE - INTERVAL '7 days' + TIME '09:00:00'),
(3, 'LISTENING', 4, 100, 260, TRUE, CURRENT_DATE - INTERVAL '6 days' + TIME '10:15:00', CURRENT_DATE - INTERVAL '6 days' + TIME '10:00:00'),
(3, 'LISTENING', 2, 100, 185, TRUE, CURRENT_DATE - INTERVAL '5 days' + TIME '14:30:00', CURRENT_DATE - INTERVAL '5 days' + TIME '14:10:00'),
(4, 'READING', 3, 100, 350, TRUE, CURRENT_DATE - INTERVAL '4 days' + TIME '08:00:00', CURRENT_DATE - INTERVAL '4 days' + TIME '07:40:00'),
(5, 'LISTENING', 1, 100, 140, TRUE, CURRENT_DATE - INTERVAL '3 days' + TIME '11:30:00', CURRENT_DATE - INTERVAL '3 days' + TIME '11:10:00'),
(2, 'LISTENING', 5, 100, 210, TRUE, CURRENT_DATE - INTERVAL '2 days' + TIME '16:00:00', CURRENT_DATE - INTERVAL '2 days' + TIME '15:40:00'),
(3, 'READING', 1, 100, 480, TRUE, CURRENT_DATE - INTERVAL '1 day' + TIME '09:00:00', CURRENT_DATE - INTERVAL '1 day' + TIME '08:30:00'),
(5, 'LISTENING', 4, 100, 195, TRUE, CURRENT_DATE - INTERVAL '1 day' + TIME '14:00:00', CURRENT_DATE - INTERVAL '1 day' + TIME '13:40:00'),
(2, 'READING', 3, 100, 310, TRUE, CURRENT_DATE + TIME '09:30:00', CURRENT_DATE + TIME '09:00:00'),
(4, 'LISTENING', 1, 100, 165, TRUE, CURRENT_DATE + TIME '14:00:00', CURRENT_DATE + TIME '13:45:00');

-- 测试记录 (示例数据)
INSERT INTO test_record (user_id, material_type, material_id, total_score, earned_score, total_questions, correct_count, answers, time_spent, created_at) VALUES
(2, 'READING', 1, 30, 30, 3, 3, '[{"questionId":1,"answer":"B","correct":true},{"questionId":2,"answer":"C","correct":true},{"questionId":3,"answer":"C","correct":true}]', 180, '2026-02-10 09:35:00'),
(2, 'READING', 3, 20, 20, 2, 2, '[{"questionId":4,"answer":"B","correct":true},{"questionId":5,"answer":"C","correct":true}]', 90, '2026-02-10 14:25:00'),
(2, 'LISTENING', 1, 30, 20, 3, 2, '[{"questionId":6,"answer":"B","correct":true},{"questionId":7,"answer":"C","correct":true},{"questionId":8,"answer":"A","correct":false}]', 150, '2026-02-11 15:15:00'),
(3, 'READING', 3, 20, 10, 2, 1, '[{"questionId":4,"answer":"B","correct":true},{"questionId":5,"answer":"A","correct":false}]', 120, '2026-02-09 10:40:00'),
(4, 'READING', 1, 30, 20, 3, 2, '[{"questionId":1,"answer":"B","correct":true},{"questionId":2,"answer":"A","correct":false},{"questionId":3,"answer":"C","correct":true}]', 200, '2026-02-08 16:40:00'),
(4, 'LISTENING', 2, 20, 20, 2, 2, '[{"questionId":9,"answer":"B","correct":true},{"questionId":10,"answer":"C","correct":true}]', 160, '2026-02-10 14:30:00');

-- 收藏词汇 (示例数据)
INSERT INTO favorite_word (user_id, vocabulary_id, note, mastered, created_at) VALUES
(2, 8, '冒险 - 这个词在阅读中经常遇到', FALSE, '2026-02-10 09:20:00'),
(2, 14, '容纳；适应 - 多义词需要记住', FALSE, '2026-02-10 09:25:00'),
(2, 15, '后果 - 很重要的词', TRUE, '2026-02-10 09:28:00'),
(2, 20, '全面的 - 学术写作常用', FALSE, '2026-02-11 10:15:00'),
(3, 1, '苹果 - 已经掌握', TRUE, '2026-02-09 10:10:00'),
(3, 4, '快乐的 - 基础词汇', TRUE, '2026-02-09 10:12:00'),
(4, 16, '展示；证明 - 考试常考', FALSE, '2026-02-08 16:20:00'),
(4, 17, '热情 - 需要多练习发音', FALSE, '2026-02-09 09:10:00'),
(5, 2, '书 - 已掌握', TRUE, '2026-02-11 08:10:00');

-- 操作日志 (示例数据)
INSERT INTO operation_log (user_id, username, operation, method, ip, duration, created_at) VALUES
(1, 'admin', '管理员登录', 'POST /api/auth/login', '127.0.0.1', 45, '2026-02-10 08:00:00'),
(1, 'admin', '发布阅读材料', 'PUT /api/admin/reading/1/publish', '127.0.0.1', 32, '2026-02-10 08:15:00'),
(1, 'admin', '审核听力材料', 'PUT /api/admin/listening/1/publish', '127.0.0.1', 28, '2026-02-10 08:20:00'),
(2, 'user', '学员登录', 'POST /api/auth/login', '192.168.1.100', 38, '2026-02-10 09:00:00'),
(2, 'user', '完成阅读训练', 'POST /api/learning/record', '192.168.1.100', 55, '2026-02-10 09:30:00'),
(3, 'student1', '学员注册', 'POST /api/auth/register', '192.168.1.101', 120, '2026-02-09 08:00:00');

-- 打卡记录（基于已有完成的学习记录回填，确保上线即有真实数据）
INSERT INTO check_in (user_id, check_date, created_at)
SELECT user_id, DATE(completed_at) AS check_date, MIN(completed_at) AS created_at
FROM learning_record
WHERE completed = TRUE AND completed_at IS NOT NULL
GROUP BY user_id, DATE(completed_at)
ON CONFLICT (user_id, check_date) DO NOTHING;
