# 基于SpringBoot+微信小程序的外卖点餐系统

**项目编号** `A-221`  
**技术栈** SpringBoot

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-221，基于SpringBoot+微信小程序的外卖点餐系统」。具体材料以回复为准。

## 项目简介

**微信小程序端（用户端）**　面向消费者，提供浏览菜品、下单点餐、订单管理、用户评价等功能。

**Vue3管理后台（商家/管理员端）**　面向商家和平台管理员，提供菜品管理、订单管理、数据统计、系统配置等功能。

**SpringBoot后端服务**　提供统一的API接口，处理业务逻辑、数据存储。

为管理员提供仪表盘、用户、食品、商家、优惠券、订单等后台管理能力，保证基础数据可维护、业务记录可追溯。

#### 适用角色

- **管理员（admin）**　系统超级管理员，拥有所有权限。
- **商家（merchant）**　餐饮商家，管理自己的店铺、菜品、订单。
- **用户（user）**　小程序端消费者，浏览菜品、下单点餐。
- 菜单根据角色权限动态获取。

#### 核心功能

登录页面样式优化（专业商业化风格）。

**首页数据统计（Dashboard）**

- **今日订单趋势图（折线图）**　展示今日24小时订单数量变化。
- **本周营收统计（柱状图）**　展示近7天的营收数据。
- **菜品分类销量占比（饼图）**　各分类菜品的销量占比。
- **订单状态分布（环形图）**　各状态订单数量分布。
- **热销菜品TOP10（水平柱状图）**　销量前10的菜品排名。
- **用户增长趋势（面积图）**　近30天新增用户趋势。
- **数据概览卡片**　今日订单数、今日营收、总用户数、总商家数。

**店铺管理**

店铺信息管理（名称、地址、电话、营业时间）。店铺图片上传（使用上传组件）。店铺状态管理（营业中/休息中）。

**菜品管理**

- 菜品列表（分页、按分类筛选、按名称搜索）。
- **菜品信息**　名称、价格、原价、描述、分类、库存、销量、图片。

**订单管理**

订单列表（分页、按状态筛选、按订单号搜索、按时间筛选）。订单状态流转（待支付→待接单→制作中→配送中→已完成/已取消）。

菜单管理选项在菜单管理和分配菜单中隐藏。

**个人信息管理**

修改个人信息（昵称、手机号、邮箱等）。上传头像（使用上传组件），上传后同步在右上角显示。

用户注册（手机号+验证码模拟）。

菜品详情（图片、价格、描述、销量、评价）。

确认订单（选择地址、备注、优惠券）。

- **展示列**　订单编号 / 下单用户ID / 商家ID / 收货地址ID / 联系人 / 联系电话 / 配送地址 / 订单总金额。

- **展示列**　用户名 / 密码（加密存储） / 昵称 / 头像路径 / 手机号 / 邮箱 / 角色ID / 状态：1-启用 0-禁用。

该模块的接口由框架路由直接映射到处理函数，核心逻辑集中在服务端对数据表的读写与参数校验上。请求参数与返回结构遵循第 2 章 3.4 节的统一约定。

**性能优化**

- **分页查询**　列表接口统一使用分页参数（pageNum / pageSize），数据库层 LIMIT，避免全表返回。
- **索引**　主键与常用查询字段（如 sys_menu、sys_role、sys_role_menu）建立索引，18 张表带显式索引定义。
- **静态资源**　图片统一存放于 uploads / static 目录，由服务端直接返回，避免重复读写数据库。

#### 系统设计

- **小程序端**　微信原生语法（WXML/WXSS/JS）。

请求自上而下穿过各层，返回值再自下而上封装。跨域、登录态校验等横切逻辑放在拦截器 / 中间件中统一处理，避免在每个接口里重复编写。

## 界面截图

[![系统首页](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-221/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-221/01.jpg)
[![项目界面 2](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-221/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-221/02.jpg)

[![项目界面 3](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-221/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-221/03.jpg)
[![项目界面 4](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-221/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-221/04.jpg)

[![项目界面 5](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-221/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-221/05.jpg)
[![点餐运营看板](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-221/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-221/06.jpg)

[![商家管理](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-221/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-221/07.jpg)
[![商家管理新增表单](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-221/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-221/08.jpg)

[![餐品分类](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-221/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-221/09.jpg)
[![餐品分类新增表单](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-221/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/2bbd4da5b869526daf01dd79e614c5148ea5bb65/assets/project-details/a-221/10.jpg)

图片来自项目原始截图、项目文档中的界面图、本地运行截图（演示数据）。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-221」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
