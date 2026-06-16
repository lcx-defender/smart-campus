<script setup>
import AboutSection from './about.vue';
</script>

<template>
  <div class="home-content">
    <h1>欢迎来到智慧校园综合服务平台</h1>
    <p>
      平台面向高校日常管理和校园服务，整合账号身份、权限菜单、学生教师、请假审批、宿舍资源、日志审计、文件服务和 AI 咨询等能力，帮助学校建设可持续扩展的数字化校园服务体系。
    </p>
  </div>

  <AboutSection />

  <div class="features">
    <h2>核心服务</h2>
    <div class="features-list">
      <div class="feature-item">
        <img src="@/assets/images/home/index/apply-mock.jpg" alt="学生事务" />
        <h3>学生事务</h3>
        <p>统一管理学生档案、请假审批、宿舍入住和入校服务等校园事务。</p>
      </div>
      <div class="feature-item">
        <img src="@/assets/images/home/index/message-manage.jpg" alt="校园管理" />
        <h3>校园管理</h3>
        <p>通过权限、菜单、组织、角色和日志能力支撑学校后台管理。</p>
      </div>
      <div class="feature-item">
        <img src="@/assets/images/home/index/mobile.jpg" alt="智能服务" />
        <h3>智能服务</h3>
        <p>结合 AI 问答和知识文件，为师生提供更便捷的校园咨询入口。</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.home-content {
  text-align: center;
  margin-top: 50px;
  background-image: url('@/assets/images/home/index/background.jpg');
  background-size: cover;
  background-position: center;
  padding: 50px 20px;
}

.home-content h1 {
  font-size: 32px;
  color: #333;
}

.home-content p {
  font-size: 16px;
  color: #666;
  margin: 20px auto;
  max-width: 900px;
  line-height: 1.8;
}

.features {
  margin-top: 50px;
  text-align: center;
}

.features h2 {
  font-size: 28px;
  color: #333;
  margin-bottom: 30px;
}

.features-list {
  display: flex;
  justify-content: center;
  gap: 20px;
}

.feature-item {
  width: 300px;
  text-align: center;
}

.feature-item img {
  width: 100%;
  height: auto;
  border-radius: 8px;
  margin-bottom: 15px;
}

.feature-item h3 {
  font-size: 20px;
  color: #333;
  margin-bottom: 10px;
}

.feature-item p {
  font-size: 14px;
  color: #666;
  line-height: 1.7;
}

@media (max-width: 960px) {
  .features-list {
    align-items: center;
    flex-direction: column;
  }
}
</style>
