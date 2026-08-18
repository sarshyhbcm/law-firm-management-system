<template>
  <SysDialog title="证件材料" :width="dialog.width" :height="dialog.height" :visible="props.visible"
             @on-close="onClose" @on-confirm="onClose">
    <template v-slot:content>
      <div class="material-content">
        <!-- 9类材料，每类一个上传入口 -->
        <div v-for="type in MATERIAL_TYPES" :key="type" style="margin-bottom: 15px">
          <div style="font-weight: 600; margin-bottom: 5px">{{ type }}</div>
          <el-upload v-if="!props.readonly" :show-file-list="false" :http-request="(opt: any) => uploadFile(opt, type)" multiple>
            <el-button type="primary" size="small">上传{{ type }}</el-button>
          </el-upload>
          <div v-for="m in getByType(type)" :key="m.id" style="margin-top: 4px">
            <el-tag :closable="!props.readonly" @close="deleteFile(m.id)">
              <el-link type="primary" :href="m.fileUrl" target="_blank">{{ fileName(m.fileUrl) }}</el-link>
            </el-tag>
          </div>
        </div>
      </div>
    </template>
  </SysDialog>
</template>

<script setup lang="ts">
import {reactive, ref, watch} from "vue";
import SysDialog from "@/components/SysDialog.vue";
import {ElMessage} from "element-plus";
import {addMaterialApi, deleteMaterialApi, getMaterialListApi} from "@/api/joinMaterial/index.ts";
import {uploadImageApi} from "@/api/upload/index.ts";
import {MATERIAL_TYPES} from "@/utils/joinConst.ts";

const props = defineProps<{visible: boolean; applyId: string | number; readonly?: boolean}>();
const emit = defineEmits(['close']);

const dialog = reactive({width: 640, height: 520});
const materialList = ref<any[]>([]);

const onClose = () => emit('close');

// 取某一类材料
const getByType = (type: string) => {
  return materialList.value.filter((m: any) => m.materialType == type);
};

// 从地址里取文件名
const fileName = (url: string) => {
  const arr = url.split('/');
  return arr[arr.length - 1];
};

const loadList = async () => {
  if (!props.applyId) return;
  const res = await getMaterialListApi(props.applyId);
  if (res && res.code == 200) {
    materialList.value = res.data;
  }
};

// 上传一个文件 -> 直接存一条材料记录
const uploadFile = async (options: any, type: string) => {
  const res = await uploadImageApi(options.file);
  if (res && res.code == 200) {
    const addRes = await addMaterialApi({applyId: props.applyId, materialType: type, fileUrl: res.data});
    if (addRes && addRes.code == 200) {
      ElMessage.success('上传成功');
      await loadList();
    }
  }
};

const deleteFile = async (id: string | number) => {
  const res = await deleteMaterialApi(id);
  if (res && res.code == 200) {
    ElMessage.success(res.msg);
    await loadList();
  }
};

// 弹窗打开时重新加载材料
watch(() => props.visible, (val) => {
  if (val) loadList();
});
</script>

<style scoped>
.material-content {
  height: 100%;
  overflow-y: auto;
  padding-right: 8px;
}
</style>
