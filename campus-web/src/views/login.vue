<script setup>
import { ref } from 'vue';
import {useRouter} from 'vue-router';
import { loginByUsername, getCodeImg } from "@/api/login.js";
import { useUserStore } from '@/store/user.js';
import { setToken } from '@/utils/token.js';

const userStore = useUserStore();
const router = useRouter();
const codeUrl = ref("");
// 加载状态
const loading = ref(false);

// 登录表单数据
const loginForm = ref({
  username: "",
  password: "",
  code: "",
  uuid: ""
});

const loginRules = {
  username: [{ required: true, trigger: "blur", message: "请输入您的账号" }],
  password: [{ required: true, trigger: "blur", message: "请输入您的密码" }],
  code: [{ required: true, trigger: "change", message: "请输入验证码" }]
};

// 获取登录验证码
const getCode = async () => {
  let res = await getCodeImg();
  codeUrl.value = "data:image/gif;base64," + res.data.img;
  loginForm.value.uuid = res.data.uuid;
}
getCode();

// 登录函数
const handleLogin = async () => {
  try {
    let res = await loginByUsername(loginForm.value);
    await setToken(res.data); // 设置token
    // 登录成功后，跳转
    router.push({ path: "/service" });
  } catch (error) {
    // 登录失败时处理
    // 自动刷新验证码
    getCode();
  }
};
</script>

<template>
  <div class="login">
    <el-form ref="loginRef" :model="loginForm" :rules="loginRules" class="login-form">
      <h3 class="title">智慧校园综合服务平台</h3>
      <el-form-item prop="username">
        <el-input
          v-model="loginForm.username"
          type="text"
          size="large"
          auto-complete="off"
          placeholder="账号"
        >
          <template #prefix>
            <svg-icon icon-class="user" class="el-input__icon input-icon" />
          </template>
        </el-input>
      </el-form-item>
      <el-form-item prop="password">
        <el-input
          v-model="loginForm.password"
          type="password"
          size="large"
          auto-complete="off"
          placeholder="密码"
          @keyup.enter="handleLogin"
        >
          <template #prefix>
            <svg-icon icon-class="password" class="el-input__icon input-icon" />
          </template>
        </el-input>
      </el-form-item>
      <el-form-item prop="code">
        <el-input
          v-model="loginForm.code"
          size="large"
          auto-complete="off"
          placeholder="验证码"
          style="width: 63%"
          @keyup.enter="handleLogin"
        >
          <template #prefix>
            <svg-icon icon-class="validCode" class="el-input__icon input-icon" />
          </template>
        </el-input>
        <div class="login-code">
          <img :src="codeUrl" @click="getCode" class="login-code-img" />
        </div>
      </el-form-item>
      <el-checkbox v-model="loginForm.rememberMe" style="margin: 0px 0px 25px 0px;">记住密码</el-checkbox>
      <el-form-item style="width: 100%;">
        <el-button
          :loading="loading"
          size="large"
          type="primary"
          style="width: 100%;"
          @click.prevent="handleLogin"
        >
          <span v-if="!loading">登 录</span>
          <span v-else>登 录 中...</span>
        </el-button>
      </el-form-item>
    </el-form>
    <!-- 底部 -->
    <div class="el-login-footer">
      <span>© 2025 智慧校园综合服务平台. 版权所有.</span>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.login {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  background-image: url("../assets/images/login_background.jpg");
  background-size: cover;
}
.title {
  margin: 0px auto 30px auto;
  text-align: center;
  color: #707070;
}

.login-form {
  border-radius: 6px;
  background: #ffffff;
  width: 400px;
  padding: 25px 25px 5px 25px;
  .el-input {
    height: 40px;
    input {
      height: 40px;
    }
  }
  .input-icon {
    height: 39px;
    width: 14px;
    margin-left: 0px;
  }
}
.login-code {
  width: 37%;
  height: 40px;
  float: right;
  img {
    height: 40px;
    width:auto;
    cursor: pointer;
    vertical-align: middle;
  }
}
.login-code-img {
  height: 45px;
  width:auto;
  padding-left: 12px;
}
.el-login-footer {
  height: 40px;
  line-height: 40px;
  position: fixed;
  bottom: 0;
  width: 100%;
  text-align: center;
  color: #fff;
  font-family: Arial;
  font-size: 12px;
  letter-spacing: 1px;
}

</style>
