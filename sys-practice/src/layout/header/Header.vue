<template>
  <div class="header-container">
    <div class="left">
      <Collapse></Collapse>
      <BreadCrumb></BreadCrumb>
    </div>
    <div class="right">
      <span class="welcome-text">欢迎您，<b class="welcome-name">{{ name }}</b></span>
      <LoginOut></LoginOut>
    </div>
  </div>
</template>

<script setup lang="ts">
import Collapse from "./Collapse.vue";
import BreadCrumb from "./BreadCrumb.vue";
import LoginOut from "./LoginOut.vue";
import { userStore } from "@/stores/user";
import { computed,ref,nextTick } from "vue";
const store = userStore()
const name = computed(()=>{
  return store.getNickName
})
//头部背景色
let headerbg = ref("");
nextTick(() => {
  let box = document.getElementById("mymenu") as HTMLElement;
  headerbg.value = getComputedStyle(box).getPropertyValue("--el-color-mymenu");
  // document.documentElement.style.setProperty('--el-color-mymenu')
});
</script>

<style scoped lang="scss">
.header-container {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  .left{
    display: flex;
    justify-content: center;
    align-items: center;
  }
  .right{
    display: flex;
    align-items: center;
  }
}
.welcome-text {
  padding-right: 18px;
  margin-right: 12px;
  border-right: 1px solid #e3e9f2;
  font-size: 14px;
  color: var(--el-text-color-bred);
  letter-spacing: 1px;
}
.welcome-name {
  font-weight: 600;
  background: linear-gradient(135deg, #1e4f8f, #2f6db4);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
}
// :deep(.el-dropdown-link:focus){
//     outline: none;
// }
</style>
