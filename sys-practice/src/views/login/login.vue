<template>
  <div class="login-page">
    <!-- 背景光晕 -->
    <div class="glow glow-1"></div>
    <div class="glow glow-2"></div>
    <div class="glow glow-3"></div>
    <!-- 3D 粒子背景 -->
    <canvas ref="particleCanvas" class="particle-canvas"></canvas>

    <div class="login-card">
      <div class="login-brand">
        <div class="brand-title">东奥律所管理系统</div>
        <div class="brand-slogan">专业 · 高效 · 责任</div>
      </div>
      <el-form
          class="login-form"
          :model="loginModel"
          ref="form"
          :rules="rules"
          :inline="false"
          size="large"
      >
        <el-form-item prop="username">
          <el-input
              placeholder="请输入账户"
              v-model="loginModel.username"
              :prefix-icon="User"
          ></el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input
              placeholder="请输入密码"
              v-model="loginModel.password"
              type="password"
              show-password
              :prefix-icon="Lock"
          ></el-input>
        </el-form-item>
        <el-form-item prop="code">
          <el-input
              placeholder="请输入验证码"
              v-model="loginModel.code"
              :prefix-icon="Key"
          >
            <template #append>
              <img class="captcha-img" @click="getImg" :src="imgsrc"/>
            </template>
          </el-input>
        </el-form-item>
        <el-button type="primary" class="login-btn" @click="commit">登 录</el-button>
      </el-form>
      <div class="login-footer">© 2026 山西东奥律师事务所</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { type FormInstance } from "element-plus";
import { onBeforeUnmount, onMounted, reactive, ref } from "vue";
import { User, Lock, Key } from "@element-plus/icons-vue";
import { getImgApi, loginApi } from "@/api/user/index.ts";
import { userStore } from "@/stores/user/index.ts";
import { useRouter } from "vue-router";

const router = useRouter()
const store = userStore()
//表单ref属性
const form = ref<FormInstance>();
//表单绑定对象
const loginModel = reactive({
  username: "admin",
  password: "123456",
  code: "",
});
//表单验证规则
const rules = reactive({
  username: [
    {
      required: true,
      trigger: ["blur", "change"],
      message: "请输入账户",
    },
  ],
  password: [
    {
      required: true,
      trigger: ["blur", "change"],
      message: "请输入密码",
    },
  ],
  code: [
    {
      required: true,
      trigger: ["blur", "change"],
      message: "请输入验证码",
    },
  ],
});
const imgsrc = ref("");
// ===== 3D 粒子背景 =====
const particleCanvas = ref<HTMLCanvasElement>();
let animId = 0;
let resizeHandler: () => void = () => {};

const startParticles = () => {
  const canvas = particleCanvas.value;
  if (!canvas) return;
  const ctx = canvas.getContext("2d");
  if (!ctx) return;
  const dpr = Math.min(window.devicePixelRatio || 1, 2);

  resizeHandler = () => {
    canvas.width = window.innerWidth * dpr;
    canvas.height = window.innerHeight * dpr;
    canvas.style.width = window.innerWidth + "px";
    canvas.style.height = window.innerHeight + "px";
  };
  resizeHandler();
  window.addEventListener("resize", resizeHandler);

  // 粒子铺满全屏：在 3D 体积内随机分布
  const halfW = window.innerWidth * 0.7;
  const halfH = window.innerHeight * 0.7;
  const depthRange = Math.max(window.innerWidth, window.innerHeight) * 0.55;
  const COUNT = 380;
  const particles = Array.from({ length: COUNT }, () => ({
    x: (Math.random() * 2 - 1) * halfW,
    y: (Math.random() * 2 - 1) * halfH,
    z: (Math.random() * 2 - 1) * depthRange,
    tw: Math.random() * Math.PI * 2, // 闪烁相位
  }));

  const fov = Math.max(window.innerWidth, window.innerHeight) * 0.8;

  const render = (time: number) => {
    animId = requestAnimationFrame(render);
    ctx.clearRect(0, 0, canvas.width, canvas.height);
    const cx = canvas.width / 2;
    const cy = canvas.height / 2;
    const t = time / 1000;
    // 绕 Y 轴 + 轻微绕 X 轴旋转
    const cosA = Math.cos(t * 0.18), sinA = Math.sin(t * 0.18);
    const cosB = Math.cos(t * 0.07), sinB = Math.sin(t * 0.07);

    for (const p of particles) {
      const x1 = p.x * cosA + p.z * sinA;
      const z1 = -p.x * sinA + p.z * cosA;
      const y1 = p.y * cosB - z1 * sinB;
      const z2 = p.y * sinB + z1 * cosB;

      // 透视投影：近大远小
      const scale = fov / (fov + z2);
      const px = cx + x1 * scale;
      const py = cy + y1 * scale;
      const depth = (z2 + depthRange) / (2 * depthRange);
      const alpha = 0.25 + depth * 0.6 + Math.sin(t * 1.2 + p.tw) * 0.08;
      const size = (1.4 + depth * 2.2) * dpr;

      // 屏幕外的粒子跳过绘制，节省性能
      if (px < -50 || px > canvas.width + 50 || py < -50 || py > canvas.height + 50) {
        continue;
      }

      ctx.beginPath();
      ctx.arc(px, py, size, 0, Math.PI * 2);
      ctx.fillStyle = `rgba(176, 205, 240, ${Math.max(0.05, Math.min(1, alpha))})`;
      ctx.fill();
    }
  };
  animId = requestAnimationFrame(render);
};

onBeforeUnmount(() => {
  cancelAnimationFrame(animId);
  window.removeEventListener("resize", resizeHandler);
});

//获取验证码
const getImg = async () => {
  let res = await getImgApi();
  if (res && res.code == 200) {
    imgsrc.value = res.data;
  }
};
//登录提交
const commit = () => {
  form.value?.validate(async (valid) => {
    if (valid) {
      let res = await loginApi(loginModel)
      if (res && res.code == 200) {
        //存储用户信息
        store.setUserId(res.data.userId)
        store.setNickName(res.data.nickName)
        // 存储token
        store.setToken(res.data.token)
        //跳转首页
        router.push({ path: '/' })
      }
    }
  })
}
onMounted(() => {
  startParticles();
  getImg();
});
</script>

<style scoped lang="scss">
.login-page {
  position: relative;
  height: 100%;
  overflow: hidden;
  display: flex;
  justify-content: center;
  align-items: center;
  background:
    radial-gradient(1200px 600px at 15% -10%, rgba(47, 109, 180, 0.45), transparent 60%),
    radial-gradient(1000px 500px at 110% 110%, rgba(15, 37, 66, 0.9), transparent 60%),
    linear-gradient(135deg, #0a1a30 0%, #0f2542 45%, #163f77 100%);
}

.particle-canvas {
  position: absolute;
  inset: 0;
  z-index: 0;
  pointer-events: none;
}

.glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.5;
  pointer-events: none;
}

.glow-1 {
  width: 300px;
  height: 300px;
  background: #2c6bb4;
  top: -80px;
  left: 15%;
}

.glow-2 {
  width: 240px;
  height: 240px;
  background: #1e4f8f;
  bottom: -60px;
  right: 12%;
}

.glow-3 {
  width: 180px;
  height: 180px;
  background: #3b7cc8;
  top: 40%;
  right: 32%;
  opacity: 0.35;
}

.login-card {
  position: relative;
  z-index: 1;
  width: 420px;
  padding: 40px 40px 24px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(14px);
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 24px 80px rgba(0, 0, 0, 0.35);
}

.login-brand {
  margin-bottom: 30px;
}

.brand-title {
  text-align: center;
  font-size: 26px;
  font-weight: 700;
  letter-spacing: 2px;
  background: linear-gradient(135deg, #1e4f8f, #2f6db4);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
}

.brand-slogan {
  text-align: center;
  color: #8a97a8;
  font-size: 13px;
  letter-spacing: 4px;
  margin-top: 8px;
}

.login-form :deep(.el-input__wrapper) {
  border-radius: 8px;
  padding: 2px 12px;
}

.login-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  letter-spacing: 8px;
  border-radius: 8px;
  margin-top: 6px;
}

.captcha-img {
  display: block;
  height: 34px;
  cursor: pointer;
}

.login-footer {
  text-align: center;
  color: #aab4c2;
  font-size: 12px;
  margin-top: 24px;
}
</style>
