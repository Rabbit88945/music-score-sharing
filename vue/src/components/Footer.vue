<template>
  <!-- 页脚根容器：渐变背景 + 音乐主题装饰 -->
  <footer class="footer">
    <div class="footer-container">
      <!-- 品牌展示区：平台名称 + 标语，强化品牌认知 -->
      <div class="footer-brand">
        <div class="footer-logo">
          <!-- 音符图标 + 品牌名称，搭配脉动动画 -->
          <i class="fa fa-music"></i>
          <h2>音谱派对</h2>
        </div>
        <p class="footer-slogan">汇聚全球乐谱资源，连接音乐爱好者的交流社区，让每一段旋律都能找到共鸣</p>
      </div>

      <!-- 核心功能导航区：网格布局，适配多端 -->
      <div class="footer-content">
        <!-- 平台导航：核心页面入口 -->
        <div class="footer-column">
          <h3>平台导航</h3>
          <ul class="footer-links">
            <!-- 注：实际项目中替换为 <router-link to="路径"> 路由跳转 -->
            <li><a href="/front/home">首页</a></li>
            <li><a href="/front/goods">乐谱库</a></li>
            <li><a href="#">音乐人入驻</a></li>
            <li><a href="#">交流社区</a></li>
          </ul>
        </div>

        <!-- 帮助支持：用户服务入口 -->
        <div class="footer-column">
          <h3>帮助支持</h3>
          <ul class="footer-links">
            <li><a href="#">新手指南</a></li>
            <li><a href="#">常见问题</a></li>
            <li><a href="#">乐谱上传规范</a></li>
            <li><a href="#">版权说明</a></li>
          </ul>
        </div>

        <!-- 联系我们：联系方式 + 社交账号（已修复图标显示） -->
        <div class="footer-column">
          <h3>联系我们</h3>
          <div class="contact-info">
            <i class="fa fa-envelope"></i>
            <span>contact@yinpuparty.com</span>
          </div>
          <div class="contact-info">
            <i class="fa fa-phone"></i>
            <span>400-888-9999</span>
          </div>
          <div class="contact-info">
            <i class="fa fa-map-marker"></i>
            <span>广东省广州市白云区广州理工学院33栋</span>
          </div>
        </div>

        <!-- 订阅专栏：修复语法错误，确保表单正常工作 -->
        <div class="footer-column">
          <h3>订阅专栏</h3>
          <p class="subscribe-desc">订阅我们的周刊，获取最新乐谱资源和音乐资讯</p>
          <!-- 订阅表单：规范属性写法，添加表单校验 -->
          <form class="subscribe-form" @submit.prevent="handleSubscribe">
            <input
                type="email"
                class="subscribe-input"
                placeholder="您的邮箱地址"
                v-model="email"
                required
            >
            <button type="submit" class="subscribe-btn">订阅</button>
          </form>
        </div>
      </div>

      <!-- 版权信息区：法律声明 + 备案信息 -->
      <div class="footer-bottom">
        <div class="copyright-links">
          <a href="#">用户协议</a>
          <a href="#">隐私政策</a>
          <a href="#">版权声明</a>
          <a href="#">网站地图</a>
        </div>
        <p>© 2025 音谱派对 All Rights Reserved. 京ICP备12345678号-1</p>
      </div>
    </div>
  </footer>
</template>

<script setup>
import { ref } from 'vue';

// 邮箱输入双向绑定变量（确保已声明，避免未定义报错）
const email = ref('');

// 订阅表单提交处理逻辑（含错误捕获和格式校验）
const handleSubscribe = () => {
  try {
    // 1. 验证邮箱是否为空
    if (!email.value.trim()) {
      alert('请输入您的邮箱地址');
      return;
    }

    // 2. 验证邮箱格式（正则表达式）
    const emailReg = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
    if (!emailReg.test(email.value.trim())) {
      alert('请输入正确的邮箱格式（例：xxx@xxx.com）');
      return;
    }

    // 3. 提交成功逻辑（实际项目中替换为接口请求）
    console.log('订阅成功，邮箱：', email.value.trim());
    alert('订阅成功！我们会定期向您发送乐谱资讯~');

    // 4. 清空输入框
    email.value = '';
  } catch (error) {
    // 错误捕获，避免页面崩溃
    console.error('订阅失败：', error);
    alert('订阅失败，请稍后再试');
  }
};
</script>

<style scoped>
/* 基础重置：避免与项目其他样式冲突 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

/* 页脚主容器：渐变背景（蓝绿色渐变贴合音乐艺术感）+ 相对定位用于装饰元素 */
.footer {
  background: linear-gradient(135deg, #0ea5e9 0%, #14b8a6 100%);
  color: #fff;
  padding: 20px 0 20px;
  position: relative;
  overflow: hidden;
}

/* 音符装饰元素：伪元素实现，增强音乐主题氛围 */
.footer::before,
.footer::after {
  content: "\f001"; /* FontAwesome 音符图标编码 */
  font-family: "FontAwesome" !important; /* 强制使用图标字体 */
  position: absolute;
  font-size: 200px;
  opacity: 0.05;
  z-index: 0;
  transform: rotate(-15deg);
}

.footer::before {
  top: -50px;
  left: -50px;
}

.footer::after {
  content: "\f002"; /* 不同音符图标 */
  bottom: -80px;
  right: -50px;
  transform: rotate(30deg);
}

/* 页脚内容容器：居中 + 限制最大宽度 */
.footer-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  position: relative;
  z-index: 1; /* 确保内容在装饰元素上方 */
}

/* 品牌区域样式 */
.footer-brand {
  text-align: center;
  margin-bottom: 20px;
}

.footer-logo {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 15px;
}

.footer-logo i {
  font-size: 32px;
  margin-right: 10px;
  animation: notePulse 3s infinite ease-in-out; /* 音符脉动动画 */
  font-family: "FontAwesome" !important; /* 确保图标字体生效 */
}

.footer-logo h2 {
  font-size: 28px;
  font-weight: 700;
  letter-spacing: 1px;
}

.footer-slogan {
  font-size: 16px;
  opacity: 0.8;
  max-width: 600px;
  margin: 0 auto;
  line-height: 1.6;
}

/* 内容区域：网格布局，自动适配不同屏幕宽度 */
.footer-content {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 40px;
}

.footer-column h3 {
  font-size: 18px;
  margin-bottom: 20px;
  position: relative;
  padding-bottom: 10px;
}

/* 标题下划线装饰 */
.footer-column h3::after {
  content: "";
  position: absolute;
  left: 0;
  bottom: 0;
  width: 40px;
  height: 3px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 3px;
}

/* 导航链接样式 */
.footer-links {
  list-style: none;
}

.footer-links li {
  margin-bottom: 12px;
}

.footer-links a {
  color: rgba(255, 255, 255, 0.9);
  text-decoration: none;
  font-size: 14px;
  transition: all 0.3s ease; /* 过渡动画 */
  display: inline-block;
  position: relative;
}

/* 链接下划线动画：hover 时展开 */
.footer-links a::after {
  content: "";
  position: absolute;
  width: 0;
  height: 1px;
  bottom: -2px;
  left: 0;
  background-color: #fff;
  transition: width 0.3s ease;
}

.footer-links a:hover {
  color: #fff;
  transform: translateX(5px); /* 轻微平移 */
}

.footer-links a:hover::after {
  width: 100%;
}

.social-links a {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
  transition: all 0.3s ease;
}

.social-links a i {
  font-family: "FontAwesome" !important; /* 强制图标字体 */
  font-size: 18px;
}

/* 联系信息样式 */
.contact-info {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
  font-size: 14px;
  opacity: 0.9;
}

.contact-info i {
  margin-right: 10px;
  width: 20px;
  text-align: center;
  font-family: "FontAwesome" !important;
}

/* 订阅区域样式 */
.subscribe-desc {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 10px;
}

.subscribe-form {
  display: flex;
  margin-top: 20px;
}

.subscribe-input {
  flex: 1;
  padding: 10px 15px;
  border: none;
  border-radius: 4px 0 0 4px;
  font-size: 14px;
  outline: none;
  color: #333;
}

/* 修复必填项默认样式 */
.subscribe-input:required {
  box-shadow: none;
}

.subscribe-input::placeholder {
  color: #999;
}

.subscribe-btn {
  background: #fff;
  color: #165DFF;
  border: none;
  padding: 0 20px;
  border-radius: 0 4px 4px 0;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s ease;
}

.subscribe-btn:hover {
  background: #f0f5ff;
  transform: scale(0.99, 0.99); /* 轻微变小 */
}

/* 底部版权样式 */
.footer-bottom {
  border-top: 1px solid rgba(255, 255, 255, 0.1); /* 分隔线 */
  padding-top: 20px;
  text-align: center;
  font-size: 13px;
  opacity: 0.7;
}

.copyright-links {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-bottom: 10px;
}

.copyright-links a {
  color: rgba(255, 255, 255, 0.8);
  text-decoration: none;
  transition: color 0.3s ease;
}

.copyright-links a:hover {
  color: #fff;
}

/* 音符脉动动画：呼吸效果 */
@keyframes notePulse {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.1);
    opacity: 0.8;
  }
}

/* 响应式适配：移动端优化 */
@media (max-width: 768px) {
  .footer {
    padding: 40px 0 20px;
  }

  .footer-content {
    gap: 30px;
  }

  .footer-logo h2 {
    font-size: 24px;
  }

  .footer-slogan {
    font-size: 14px;
  }

  .copyright-links {
    flex-wrap: wrap;
    gap: 10px;
  }
}

@media (max-width: 480px) {
  .footer-content {
    grid-template-columns: 1fr; /* 移动端单列布局 */
    text-align: center;
  }

  .footer-column h3::after {
    left: 50%;
    transform: translateX(-50%); /* 标题下划线居中 */
  }

  .social-links {
    justify-content: center; /* 社交图标居中 */
  }

  .subscribe-form {
    flex-direction: column; /* 订阅表单垂直排列 */
    gap: 10px;
  }

  .subscribe-input,
  .subscribe-btn {
    border-radius: 4px; /* 垂直排列时圆角统一 */
  }

  .contact-info {
    justify-content: center; /* 联系信息居中 */
  }
}
</style>

<!-- 🔴 重要提示：必须引入 FontAwesome 图标库才能显示图标 -->
<!-- 方案：CDN 引入（最简单，无需安装依赖） -->
<!-- 在 public/index.html 的 <head> 标签中添加以下代码： -->
<!-- <link rel="stylesheet" href="https://cdn.bootcdn.net/ajax/libs/font-awesome/4.7.0/css/font-awesome.min.css"> -->
