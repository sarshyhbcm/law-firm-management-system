<template>
  <el-main>
    <el-form :model="searchParm" :inline="true" size="default">
      <el-form-item>
        <el-select placeholder="合同类型" v-model="searchParm.contractType" clearable style="width: 180px">
          <el-option v-for="item in CONTRACT_TYPES" :key="item" :label="item" :value="item"/>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button icon="Search" @click="getList">搜索</el-button>
        <el-button icon="Plus" type="primary" @click="addBtn">新增模板</el-button>
      </el-form-item>
    </el-form>

    <el-table :height="tableHeight" :data="tableList" border stripe>
      <el-table-column prop="templateName" label="模板名称" align="center" min-width="180"></el-table-column>
      <el-table-column prop="contractType" label="适用合同类型" align="center" min-width="120"></el-table-column>
      <el-table-column label="模板文件" align="center" min-width="150">
        <template #default="scope">
          <el-link v-if="scope.row.fileUrl" type="primary" :href="scope.row.fileUrl" target="_blank">下载/查看</el-link>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="160">
        <template #default="scope">
          <el-button type="primary" icon="Edit" size="small" @click="editBtn(scope.row)">编辑</el-button>
          <el-button type="danger" icon="Delete" size="small" @click="deleteBtn(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <SysDialog :title="dialog.title" :width="dialog.width" :height="dialog.height" :visible="dialog.visible"
               @on-close="onClose" @on-confirm="commit">
      <template v-slot:content>
        <el-form :model="addModel" ref="addForm" :rules="rules" label-width="110px" size="default">
          <el-form-item prop="templateName" label="模板名称：">
            <el-input v-model="addModel.templateName"></el-input>
          </el-form-item>
          <el-form-item label="适用合同类型：">
            <el-select v-model="addModel.contractType" style="width: 100%">
              <el-option v-for="item in CONTRACT_TYPES" :key="item" :label="item" :value="item"/>
            </el-select>
          </el-form-item>
          <el-form-item prop="fileUrl" label="模板文件：">
            <el-upload :show-file-list="false" :http-request="uploadFile">
              <el-button type="primary" size="small">上传模板</el-button>
            </el-upload>
            <span v-if="addModel.fileUrl" style="margin-left: 10px">
              <el-link type="primary" :href="addModel.fileUrl" target="_blank">查看已上传</el-link>
            </span>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>
  </el-main>
</template>

<script setup lang="ts">
import {nextTick, onMounted, reactive, ref} from "vue";
import SysDialog from "@/components/SysDialog.vue";
import {ElMessage, type FormInstance} from "element-plus";
import useInstance from "@/hooks/useInstance";
import {addTemplateApi, deleteTemplateApi, editTemplateApi, getTemplateListApi} from "@/api/contractTemplate/index.ts";
import {uploadImageApi} from "@/api/upload/index.ts";
import {CONTRACT_TYPES} from "@/utils/contractConst.ts";

const {global} = useInstance();
const addForm = ref<FormInstance>();
const dialog = reactive({title: '', visible: false, width: 560, height: 280});
const onClose = () => { dialog.visible = false; };

const searchParm = reactive({contractType: ""});

const addModel = reactive({id: "", templateName: "", contractType: "", fileUrl: ""});
const tags = ref('0');

const rules = reactive({
  templateName: [{required: true, trigger: ['blur', 'change'], message: '请输入模板名称'}],
  fileUrl: [{required: true, trigger: ['blur', 'change'], message: '请上传模板文件'}],
});

const tableList = ref<any[]>([]);
const getList = async () => {
  const res = await getTemplateListApi(searchParm.contractType || undefined);
  if (res && res.code == 200) {
    tableList.value = res.data;
  }
};

const addBtn = () => {
  tags.value = '0';
  dialog.title = '新增模板';
  Object.assign(addModel, {id: "", templateName: "", contractType: "", fileUrl: ""});
  dialog.visible = true;
  addForm.value?.resetFields();
};

const editBtn = (row: any) => {
  tags.value = '1';
  dialog.title = '编辑模板';
  Object.assign(addModel, row);
  dialog.visible = true;
  addForm.value?.clearValidate();
};

const deleteBtn = async (id: string | number) => {
  const confirm = await global.$myconfirm('确定删除该模板吗?');
  if (confirm) {
    const res = await deleteTemplateApi(id);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      await getList();
    }
  }
};

const uploadFile = async (options: any) => {
  const res = await uploadImageApi(options.file);
  if (res && res.code == 200) {
    addModel.fileUrl = res.data;
    ElMessage.success('模板上传成功');
  }
};

const commit = () => {
  addForm.value?.validate(async (valid) => {
    if (!valid) return;
    let res = null;
    if (tags.value == '0') {
      res = await addTemplateApi(addModel);
    } else {
      res = await editTemplateApi(addModel);
    }
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      await getList();
      onClose();
    }
  });
};

const tableHeight = ref(0);
onMounted(() => {
  getList();
  nextTick(() => {
    tableHeight.value = window.innerHeight - 240;
  });
});
</script>
