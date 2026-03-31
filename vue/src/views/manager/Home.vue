<template>
  <div class="music-score-platform">
    <!-- 导航栏 -->
    <nav class="navbar">
      <div class="container">
        <div class="navbar-logo">
          <span class="logo-icon">🎵</span>
          <h1 class="logo-text">乐韵 - 乐谱交流平台</h1>
        </div>
        <ul class="navbar-menu">
          <li class="menu-item"><a href="#home">首页</a></li>
          <li class="menu-item"><a href="#feature">核心功能</a></li>
          <li class="menu-item"><a href="#advantage">平台优势</a></li>
          <li class="menu-item"><a href="#about">关于系统</a></li>
          <li class="menu-item login-btn"><a href="/login">进入</a></li>
        </ul>
        <div class="mobile-menu-btn">☰</div>
      </div>
    </nav>

    <!-- 首页Banner -->
    <section id="home" class="banner">
      <div class="container banner-content">
        <div class="banner-text">
          <h2 class="banner-title">
            <span class="text-animate">乐韵</span> - 专业的乐谱交流社区
          </h2>
          <p class="banner-desc">
            基于Spring Boot构建的乐谱分享、交流、检索一体化平台<br>
            为音乐爱好者、创作者、学习者提供高效的乐谱交流解决方案
          </p>
          <button class="banner-btn">立即体验</button>
        </div>
        <div class="banner-img">
          <img src="https://picsum.photos/id/96/600/400" alt="乐谱交流平台展示" />
        </div>
      </div>
    </section>

    <!-- 核心功能区 -->
    <section id="feature" class="feature">
      <div class="container">
        <h3 class="section-title">核心功能</h3>
        <div class="feature-cards">
          <!-- 功能卡片1：乐谱检索 -->
          <div class="feature-card">
            <div class="card-icon">🔍</div>
            <h4 class="card-title">精准乐谱检索</h4>
            <p class="card-desc">
              支持按乐器类型、曲风、难度、作者等多维度检索乐谱，内置模糊匹配算法，快速找到目标乐谱
            </p>
          </div>
          <!-- 功能卡片2：在线交流 -->
          <div class="feature-card">
            <div class="card-icon">💬</div>
            <h4 class="card-title">乐谱在线交流</h4>
            <p class="card-desc">
              支持乐谱评论、点赞、收藏，可发布演奏心得、修改建议，构建互动式乐谱交流社区
            </p>
          </div>
          <!-- 功能卡片3：乐谱上传 -->
          <div class="feature-card">
            <div class="card-icon">📤</div>
            <h4 class="card-title">乐谱上传管理</h4>
            <p class="card-desc">
              支持多种格式乐谱（PDF/图片/MIDI）上传，自定义乐谱信息，管理个人上传的乐谱资源
            </p>
          </div>
          <!-- 功能卡片4：评分收藏 -->
          <div class="feature-card">
            <div class="card-icon">⭐</div>
            <h4 class="card-title">乐谱评分收藏</h4>
            <p class="card-desc">
              对优质乐谱进行评分、收藏，生成个人乐谱收藏夹，支持按评分排序展示热门乐谱
            </p>
          </div>
        </div>
      </div>
    </section>

    <!-- 平台优势区 -->
    <section id="advantage" class="advantage">
      <div class="container">
        <h3 class="section-title">平台优势</h3>
        <div class="advantage-list">
          <div class="advantage-item">
            <div class="advantage-icon">⚡</div>
            <h4>高性能后端</h4>
            <p>基于Spring Boot框架开发，整合MyBatis、Redis等技术，响应速度快，并发处理能力强</p>
          </div>
          <div class="advantage-item">
            <div class="advantage-icon">📱</div>
            <h4>响应式布局</h4>
            <p>适配PC、平板、手机等多终端，CSS3媒体查询+弹性布局，保证全设备流畅体验</p>
          </div>
          <div class="advantage-item">
            <div class="advantage-icon">🔒</div>
            <h4>安全可靠</h4>
            <p>实现用户权限控制、数据加密、请求校验，保障用户信息和乐谱资源安全</p>
          </div>
          <div class="advantage-item">
            <div class="advantage-icon">🎨</div>
            <h4>交互友好</h4>
            <p>CSS3动画+过渡效果，简化操作流程，降低用户学习成本，提升平台使用体验</p>
          </div>
        </div>
      </div>
    </section>

    <!-- 系统介绍区 -->
    <section id="about" class="about">
      <div class="container">
        <h3 class="section-title">系统开发说明</h3>
        <div class="about-content">
          <div class="about-text">
            <h4>基于Spring Boot的乐谱交流平台设计与实现</h4>
            <p>
              本系统是针对音乐爱好者、乐谱创作者打造的一站式乐谱交流平台，后端采用Spring Boot + MyBatis + MySQL构建核心业务层，
              前端基于Vue + CSS3实现响应式交互界面，整合ECharts实现乐谱数据可视化分析，
              解决传统乐谱交流方式分散、检索困难、互动性差等问题。
            </p>
            <p>
              <strong>开发环境：</strong>JDK 17 + Spring Boot 3.0 + MySQL 8.0 + Vue 3 + Node.js 16<br>
              <strong>核心技术：</strong>Spring MVC、MyBatis-Plus、Redis缓存、JWT鉴权、CSS3动画、响应式布局
            </p>
          </div>
          <div class="about-img">
            <img src="https://picsum.photos/id/175/500/300" alt="系统架构展示" />
          </div>
        </div>
      </div>
    </section>

    <!-- 底部 -->
    <footer class="footer">
      <div class="container">
        <div class="footer-content">
          <p>© 2025 乐韵 - 乐谱交流平台 | 基于Spring Boot的毕业设计作品</p>
          <p>联系方式：12345678901 | 邮箱：example@xxx.com</p>
        </div>
      </div>
    </footer>
  </div>
</template>

<style scoped>
/* 全局样式重置 + 基础样式 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: "Microsoft Yahei", "PingFang SC", sans-serif;
}
.container {
  width: 90%;
  max-width: 1200px;
  margin: 0 auto;
}
.section-title {
  font-size: 2.2rem;
  color: #2c3e50;
  text-align: center;
  margin-bottom: 2rem;
  position: relative;
}
.section-title::after {
  content: "";
  display: block;
  width: 80px;
  height: 4px;
  background: linear-gradient(90deg, #059669, #10b981);
  margin: 0.8rem auto;
  border-radius: 2px;
}

/* 导航栏样式 - CSS3弹性布局 + 过渡 */
.navbar {
  background: #fff;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 999;
}
.navbar .container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 0;
}
.navbar-logo {
  display: flex;
  align-items: center;
  gap: 0.8rem;
}
.logo-icon {
  font-size: 1.8rem;
}
.logo-text {
  font-size: 1.5rem;
  color: #059669;
  font-weight: 700;
}
.navbar-menu {
  display: flex;
  list-style: none;
  gap: 2rem;
  align-items: center;
}
.menu-item a {
  text-decoration: none;
  color: #34495e;
  font-size: 1rem;
  transition: all 0.3s ease; /* CSS3过渡 */
  padding: 0.5rem 0;
  border-bottom: 2px solid transparent;
}
.menu-item a:hover {
  color: #059669;
  border-bottom: 2px solid #059669;
}
.login-btn a {
  background: #059669;
  color: #fff !important;
  padding: 0.6rem 1.2rem !important;
  border-radius: 8px; /* CSS3 圆角 */
  border: none !important;
}
.login-btn a:hover {
  background: #047857;
  box-shadow: 0 4px 12px rgba(5, 150, 105, 0.3); /* CSS3 阴影 */
}
.mobile-menu-btn {
  display: none;
  font-size: 1.5rem;
  cursor: pointer;
}

/* Banner区域 - CSS3渐变 + 动画 */
.banner {
  background: linear-gradient(135deg, #f5f7fa 0%, #e4eaf5 100%); /* CSS3线性渐变 */
  padding: 4rem 0;
  margin-bottom: 3rem;
}
.banner-content {
  display: flex;
  align-items: center;
  gap: 4rem;
}
.banner-text {
  flex: 1;
}
.banner-title {
  font-size: 2.8rem;
  color: #2c3e50;
  margin-bottom: 1.2rem;
  line-height: 1.4;
}
.text-animate {
  color: #059669;
  position: relative;
  animation: fadeInUp 1s ease; /* CSS3 动画 */
}
@keyframes fadeInUp {
  0% {
    opacity: 0;
    transform: translateY(20px); /* CSS3变换 */
  }
  100% {
    opacity: 1;
    transform: translateY(0);
  }
}
.banner-desc {
  font-size: 1.1rem;
  color: #7f8c8d;
  line-height: 1.8;
  margin-bottom: 2rem;
}
.banner-btn {
  background: #059669;
  color: #fff;
  border: none;
  padding: 1rem 2rem;
  font-size: 1.1rem;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
}
.banner-btn:hover {
  background: #047857;
  transform: translateY(-3px); /* CSS3 上移变换 */
  box-shadow: 0 8px 16px rgba(5, 150, 105, 0.2);
}
.banner-img {
  flex: 1;
}
.banner-img img {
  width: 100%;
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

/* 核心功能区 - CSS3网格布局 + 卡片hover动画 */
.feature {
  padding: 3rem 0;
  margin-bottom: 3rem;
}
.feature-cards {
  display: grid; /* CSS3网格布局 */
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 2rem;
}
.feature-card {
  background: #fff;
  padding: 2rem;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  text-align: center;
}
.feature-card:hover {
  transform: scale(1.03); /* CSS3 缩放 */
  box-shadow: 0 8px 24px rgba(5, 150, 105, 0.1);
}
.card-icon {
  font-size: 2.5rem;
  color: #059669;
  margin-bottom: 1rem;
}
.card-title {
  font-size: 1.4rem;
  color: #2c3e50;
  margin-bottom: 1rem;
}
.card-desc {
  color: #7f8c8d;
  line-height: 1.6;
}

/* 平台优势区 */
.advantage {
  background: #f8f9fa;
  padding: 4rem 0;
  margin-bottom: 3rem;
}
.advantage-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 2rem;
}
.advantage-item {
  text-align: center;
  padding: 2rem 1rem;
}
.advantage-icon {
  font-size: 2.2rem;
  color: #059669;
  margin-bottom: 1rem;
}
.advantage-item h4 {
  font-size: 1.2rem;
  color: #2c3e50;
  margin-bottom: 0.8rem;
}
.advantage-item p {
  color: #7f8c8d;
  line-height: 1.6;
}

/* 系统介绍区 */
.about {
  padding: 3rem 0;
  margin-bottom: 3rem;
}
.about-content {
  display: flex;
  align-items: center;
  gap: 3rem;
}
.about-text {
  flex: 1;
}
.about-text h4 {
  font-size: 1.5rem;
  color: #2c3e50;
  margin-bottom: 1.2rem;
}
.about-text p {
  color: #7f8c8d;
  line-height: 1.8;
  margin-bottom: 1rem;
}
.about-img {
  flex: 1;
}
.about-img img {
  width: 100%;
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

/* 底部样式 */
.footer {
  background: #2c3e50;
  color: #fff;
  padding: 2rem 0;
  text-align: center;
}
.footer-content p {
  line-height: 1.8;
  font-size: 0.9rem;
  opacity: 0.8;
}

/* 响应式适配 - CSS3媒体查询 */
@media (max-width: 992px) {
  .banner-content {
    flex-direction: column;
    text-align: center;
    gap: 2rem;
  }
  .about-content {
    flex-direction: column;
    text-align: center;
    gap: 2rem;
  }
}
@media (max-width: 768px) {
  .navbar-menu {
    display: none;
  }
  .mobile-menu-btn {
    display: block;
  }
  .banner-title {
    font-size: 2.2rem;
  }
  .section-title {
    font-size: 1.8rem;
  }
}
@media (max-width: 576px) {
  .banner-btn {
    padding: 0.8rem 1.5rem;
    font-size: 1rem;
  }
  .feature-card {
    padding: 1.5rem;
  }
}
</style>