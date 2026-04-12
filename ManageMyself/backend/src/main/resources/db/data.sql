USE finance_system;

-- 初始化预设分类数据
INSERT INTO account_category (category_name, category_type) VALUES
('餐饮', 2),
('交通', 2),
('住房', 2),
('购物', 2),
('娱乐', 2),
('办公', 2),
('其他', 2),
('工资', 1),
('奖金', 1),
('兼职', 1),
('投资收益', 1);

-- 初始化系统配置
INSERT INTO system_config (config_key, config_value, remark) VALUES
('page_size', '10', '默认分页大小'),
('default_expense_category', '7', '默认支出分类ID');
