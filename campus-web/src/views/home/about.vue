<template>
  <div class="about-section">
    <h2>关于平台</h2>
    <p>
      智慧校园综合服务平台面向高校管理者、教师、职工和学生，围绕校园日常管理与服务流程提供统一的数字化支撑。平台当前已覆盖认证授权、组织权限、学生教师管理、职工身份、请假审批、宿舍资源、日志审计、文件上传和 AI 问答等能力。
    </p>
    <p>
      迎新服务仍然是平台可以支撑的重要场景，但不再是唯一定位。平台会把迎新、宿舍生活、学生事务、教职工协同、校园资源和智能咨询等能力沉淀为可复用模块。
    </p>
    <p>如需合作，请将材料发送至 <a href="mailto:100000000001@xx.com">100000000001@xx.com</a></p>

    <h3>项目亮点</h3>
    <ul>
      <li>
        <strong>统一身份与权限：</strong> 支持账号、学生、教师、职工等身份解耦，并通过角色、菜单和按钮权限控制访问范围。
      </li>
      <li>
        <strong>校园业务管理：</strong> 支持学生、教师、职工、请假、部门组织和宿舍资源等基础业务管理。
      </li>
      <li>
        <strong>宿舍资源闭环：</strong> 支持楼栋、房间、床位、自选规则、自动分配、退宿、调宿和分配记录。
      </li>
      <li>
        <strong>日志与安全审计：</strong> 记录登录、在线用户和关键操作，便于追踪系统使用情况。
      </li>
      <li>
        <strong>AI 校园助手基础：</strong> 通过大语言模型和知识文件能力，为校园问答、业务查询和智能客服提供基础能力。
      </li>
    </ul>

    <h3>技术架构</h3>
    <p>
      前端基于 Vue 3、Vite、Vue Router、Pinia 和 Element Plus 构建；后端基于 Spring Boot、Spring Security、JWT、MyBatis-Plus、MySQL、Redis Stack、LangChain4j 和 x-file-storage 构建。
    </p>

    <h3>未来展望</h3>
    <p>
      后续平台将围绕统一门户、学生事务、宿舍生活、教职工协同、校园资源、消息通知、AI 校园助手和数据看板持续扩展，逐步形成覆盖高校多场景的智慧校园服务体系。
    </p>
  </div>
</template>

<style scoped>
.about-section {
  padding: 20px;
  background-color: #f9f9f9;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.about-section h2 {
  text-align: center;
  margin: 0 auto 16px auto;
  font-size: 24px;
  color: #333;
}

.about-section h3 {
  font-size: 20px;
  color: #4facfe;
  margin-top: 20px;
}

.about-section p {
  font-size: 16px;
  color: #666;
  line-height: 1.8;
}

.about-section ul {
  list-style-type: disc;
  padding-left: 20px;
  margin-top: 10px;
}

.about-section ul li {
  font-size: 16px;
  color: #666;
  margin-bottom: 10px;
}

.about-section ul li strong {
  color: #333;
}
</style>
