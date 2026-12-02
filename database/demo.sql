-- 可选演示数据。公司及职位均为虚构。演示发布者不允许通过注册或登录接口使用。
USE campus_job;
INSERT INTO campus_user (username, password_hash, role)
VALUES ('!demo', 'disabled', 'EMPLOYER')
ON DUPLICATE KEY UPDATE id = id;

INSERT INTO job (employer_id, title, company, city, type, salary_min, salary_max, description)
SELECT u.id, d.title, d.company, d.city, d.type, d.salary_min, d.salary_max, d.description
FROM campus_user u
CROSS JOIN (
    SELECT 'Java 后端实习生' AS title, '青禾科技' AS company, '杭州' AS city, 'INTERNSHIP' AS type, 5000 AS salary_min, 7000 AS salary_max, '参与校招产品的接口开发、数据建模与单元测试。熟悉 Java 和 MySQL，愿意参与代码评审和团队协作。' AS description
    UNION ALL SELECT '产品设计实习生', '拾光设计', '上海', 'INTERNSHIP', 4500, 6500, '通过用户访谈和原型设计梳理产品体验。欢迎提交个人作品集，并说明你的思考与迭代过程。'
    UNION ALL SELECT '数据分析师（校招）', '远山数据', '北京', 'FULL_TIME', 14000, 20000, '负责业务数据分析、可视化报表和指标建设。具备 SQL 基础，了解统计分析或 Python。'
    UNION ALL SELECT '前端开发实习生', '星河互联', '深圳', 'INTERNSHIP', 5500, 8000, '使用 Vue 开发面向学生的活动与招聘页面。掌握 JavaScript 和 CSS，关注可访问性与响应式布局。'
    UNION ALL SELECT '内容运营（校招）', '云帆传媒', '广州', 'FULL_TIME', 9000, 13000, '负责校园内容策划、渠道运营和活动复盘。具备文字表达及基本的数据分析能力。'
    UNION ALL SELECT '自动化测试实习生', '青禾科技', '杭州', 'INTERNSHIP', 4000, 6500, '维护自动化测试脚本与接口用例，协助排查质量问题。了解 Java、Python 或常见测试工具。'
    UNION ALL SELECT '品牌策划实习生', '澄明创意', '成都', 'INTERNSHIP', 3500, 5000, '参与青年品牌项目，整理竞品研究、撰写传播文案并协助执行线下活动。'
    UNION ALL SELECT '后端开发工程师（校招）', '星河互联', '深圳', 'FULL_TIME', 16000, 22000, '参与高并发业务接口开发与技术文档维护。掌握一门主流编程语言并熟悉关系型数据库。'
    UNION ALL SELECT '人力资源实习生', '新叶咨询', '上海', 'INTERNSHIP', 4000, 6000, '协助招聘排期、校企活动和候选人沟通。每周可到岗至少三天，持续三个月。'
    UNION ALL SELECT '商业分析（校招）', '远山数据', '北京', 'FULL_TIME', 12000, 18000, '与业务及产品团队一起分析增长机会，输出结构化洞察和方案并参与后续复盘。'
    UNION ALL SELECT '视觉设计实习生', '拾光设计', '上海', 'INTERNSHIP', 4500, 6500, '协助制作界面视觉、活动物料和设计规范。申请时可附带校园项目或个人作品。'
    UNION ALL SELECT '客户成功专员（校招）', '新叶咨询', '南京', 'FULL_TIME', 8000, 12000, '协助客户完成产品上线，收集反馈并跟进问题。重视沟通表达和跨团队协作。'
) d
WHERE u.username = '!demo'
  AND NOT EXISTS (SELECT 1 FROM job j WHERE j.employer_id = u.id AND j.title = d.title);
