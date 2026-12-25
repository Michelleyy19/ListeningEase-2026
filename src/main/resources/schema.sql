-- 英语听力精听站 数据库初始化脚本（可重复执行，幂等）
-- 逻辑外键通过索引维护，兼容 MySQL 8 与 TiDB Cloud

CREATE TABLE IF NOT EXISTS `user` (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(100) NOT NULL,
    email       VARCHAR(100) DEFAULT '',
    role        VARCHAR(20)  NOT NULL DEFAULT 'user',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS category (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL,
    description VARCHAR(200) DEFAULT ''
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS lesson (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(150) NOT NULL,
    subtitle    VARCHAR(200) DEFAULT '',
    level       VARCHAR(20)  DEFAULT '入门',
    category_id BIGINT,
    author_id   BIGINT,
    intro_cn    TEXT,
    cover_color VARCHAR(20)  DEFAULT '#2f6f6d',
    view_count  INT          DEFAULT 0,
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_lesson_category (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS sentence (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    lesson_id BIGINT,
    seq_no   INT NOT NULL,
    en_text  TEXT NOT NULL,
    cn_text  TEXT,
    tip      VARCHAR(300) DEFAULT '',
    INDEX idx_sentence_lesson (lesson_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS word (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT,
    sentence_id BIGINT,
    word        VARCHAR(100) NOT NULL,
    phonetic    VARCHAR(100) DEFAULT '',
    meaning     VARCHAR(200) DEFAULT '',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_word_user (user_id),
    INDEX idx_word_sentence (sentence_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS comment (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    lesson_id   BIGINT,
    user_id     BIGINT,
    content     TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_comment_lesson (lesson_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 场景分类
INSERT IGNORE INTO category (id, name, description) VALUES
(1, '日常对话', '点单、问路、闲聊等高频生活场景'),
(2, '校园生活', '选课、图书馆、社团等校园场景'),
(3, '出行与就医', '机场、车站、看医生等实用场景'),
(4, '影视与闲聊', '周末计划、电影、朋友聊天');

-- 听力材料（6 段入门级精听素材）
INSERT IGNORE INTO lesson (id, title, subtitle, level, category_id, author_id, intro_cn, cover_color, view_count, create_time) VALUES
(1, 'At the Coffee Shop', '在咖啡店点一杯拿铁', '入门', 1, 1, '最经典的点单对话。重点听礼貌请求的说法：Could I have...? 以及杯子大小、堂食外带的表达。', '#2f6f6d', 128, '2026-12-01 09:00:00'),
(2, 'Asking for Directions', '在街上问路', '入门', 1, 1, '问路时最常听到的就是 turn left / go straight / on your right。跟着逐句慢速听，抓住方向词。', '#3b6ea5', 96, '2026-12-03 10:20:00'),
(3, 'Choosing a Course', '选课咨询', '入门', 2, 1, '和教务老师聊选课。留意 credit、register、prerequisite 等校园高频词，以及委婉提问的语气。', '#8a5a44', 84, '2026-12-06 14:15:00'),
(4, 'Checking In at the Airport', '机场值机', '入门', 3, 1, '登机前的标准流程：出示护照、托运行李、选座位、拿登机牌。多听几遍对出国旅行很有用。', '#6b5b95', 112, '2026-12-09 11:00:00'),
(5, 'Seeing a Doctor', '看医生', '入门', 3, 1, '描述症状和听医嘱。重点感受医生询问病情的句式：What seems to be the problem?', '#a05252', 75, '2026-12-12 16:30:00'),
(6, 'Weekend Plans', '聊周末计划', '入门', 4, 1, '朋友之间约周末。口语里常把 going to 读成 gonna，盲听时别被连读卡住。', '#4a7c59', 103, '2026-12-15 08:40:00');

-- 逐句对照文本（英文原句 | 中文翻译 | 听力小贴士）
INSERT IGNORE INTO sentence (id, lesson_id, seq_no, en_text, cn_text, tip) VALUES
(1, 1, 1, 'Hi, welcome to Bean Coffee. What can I get for you?', '你好，欢迎来到豆子咖啡。请问要点什么？', 'What can I get for you 是店员最常用开场白'),
(2, 1, 2, 'Could I have a medium latte, please?', '请给我一杯中杯拿铁，好吗？', 'Could I have... 比 I want... 更礼貌'),
(3, 1, 3, 'Would you like that hot or iced?', '您要热的还是冰的？', 'hot or iced 是选择疑问句，前半句升调、后半句降调'),
(4, 1, 4, 'Hot, please. And can I get it to go?', '要热的。另外可以打包带走吗？', 'to go = 外带，和 for here（堂食）相对'),
(5, 1, 5, 'Sure. That will be four dollars and fifty cents.', '好的，一共四美元五十美分。', '注意数字连读：four dollars and fifty cents'),
(6, 1, 6, 'Here is your receipt. Have a nice day!', '这是您的小票。祝您一天愉快！', '店员结束语，听到后回一句 Thank you 就好'),

(7, 2, 1, 'Excuse me, could you tell me how to get to the train station?', '打扰一下，能告诉我怎么去火车站吗？', '问路先说 Excuse me 更礼貌'),
(8, 2, 2, 'Sure. Go straight for two blocks.', '当然。直走两个街区。', 'Go straight 中的 t 常弱读，别听成 go strait'),
(9, 2, 3, 'Then turn left at the traffic lights.', '然后在红绿灯处左转。', 'traffic lights 常连读成一个词群'),
(10, 2, 4, 'Is it far from here?', '离这儿远吗？', 'Is it far 的 it 常弱读成 /ɪt/'),
(11, 2, 5, 'No, about five minutes on foot.', '不远，走路大概五分钟。', 'on foot = 步行，不用 by foot'),
(12, 2, 6, 'Great, thank you so much for your help.', '太好了，非常感谢你的帮助。', '对方帮完忙后的标准感谢语'),

(13, 3, 1, 'Hi, I am thinking about taking English Literature this term.', '你好，我这学期想选英国文学课。', 'thinking about 表示“正在考虑”，语气委婉'),
(14, 3, 2, 'That is a popular course. Have you taken the prerequisite?', '这门课很热门。你修过先修课了吗？', 'prerequisite = 先修课程'),
(15, 3, 3, 'Yes, I took Introduction to Literature last year.', '修过，我去年上了文学导论。', 'take a course = 选课/上课，过去式 took'),
(16, 3, 4, 'Then you can register online before Friday.', '那你可以在周五前在线注册。', 'register 重音在第一个音节 /ˈredʒɪstə/'),
(17, 3, 5, 'How many credits is the course worth?', '这门课算几个学分？', 'credit = 学分，worth 在这里表示“值”'),
(18, 3, 6, 'Three credits, with one essay due at the end of term.', '三个学分，学期末交一篇论文。', 'due = 到期、截止提交'),

(19, 4, 1, 'Good morning. May I see your passport and ticket, please?', '早上好。请出示护照和机票。', '值机柜台第一句，May I see... 很正式'),
(20, 4, 2, 'Here you go. I have one suitcase to check in.', '给您。我有一件行李要托运。', 'Here you go = 给你；check in = 托运/办理登机'),
(21, 4, 3, 'Do you have any bags to carry on?', '您有随身行李吗？', 'carry-on bag 指带上飞机的包'),
(22, 4, 4, 'Just this backpack. Could I have a window seat?', '只有这个背包。可以给我靠窗的座位吗？', 'window seat 靠窗 / aisle seat 靠过道'),
(23, 4, 5, 'A window seat is available. Here is your boarding pass.', '还有靠窗的座位。这是您的登机牌。', 'boarding pass = 登机牌'),
(24, 4, 6, 'Thank you. Which gate should I go to?', '谢谢。我该去哪个登机口？', 'gate = 登机口，听力中常报 gate number'),

(25, 5, 1, 'Hello, what seems to be the problem today?', '你好，今天哪里不舒服？', '医生问诊固定句式，比 What is wrong 更温和'),
(26, 5, 2, 'I have had a sore throat and a headache since yesterday.', '从昨天起我嗓子疼，还头疼。', 'since + 时间点，配合现在完成时 have had'),
(27, 5, 3, 'Do you have a fever or any difficulty breathing?', '你发烧或者呼吸困难吗？', 'difficulty doing sth = 做某事有困难'),
(28, 5, 4, 'No fever, but I feel a bit tired.', '不发烧，不过觉得有点累。', 'a bit = 一点儿，口语里很常用'),
(29, 5, 5, 'It sounds like a cold. Get plenty of rest and drink warm water.', '听起来像感冒。多休息，多喝温水。', 'It sounds like... = 听起来像是……'),
(30, 5, 6, 'Take this medicine twice a day after meals.', '这个药一天两次，饭后服用。', 'twice a day 一天两次；after meals 饭后'),

(31, 6, 1, 'Do you have any plans for the weekend?', '周末有什么安排吗？', '口语里 Do you 常连读成 /dəju/'),
(32, 6, 2, 'I am going to watch a new movie with my roommate.', '我打算和室友去看一部新电影。', 'going to 在快语速里常读成 gonna'),
(33, 6, 3, 'Oh, nice! What kind of movie is it?', '哦，不错！是什么类型的电影？', 'What kind of... 用来问类别'),
(34, 6, 4, 'A science fiction film. I hear the visuals are amazing.', '科幻片。我听说画面特别棒。', 'I hear... = 我听说……，转述信息常用'),
(35, 6, 5, 'Sounds fun. Could I join you?', '听起来挺有意思，我能一起吗？', 'Could I join you 是加入邀约的礼貌说法'),
(36, 6, 6, 'Of course! Let us meet at the cinema at two.', '当然！我们两点在电影院见吧。', 'Let us 口语常缩成 Let''s，注意听 /lets/');
