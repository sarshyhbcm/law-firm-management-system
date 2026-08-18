<template>
  <el-main>
    <el-form :model="searchParm" :inline="true" size="default">
      <el-form-item>
        <el-input placeholder="姓名" v-model="searchParm.name"></el-input>
      </el-form-item>
      <el-form-item>
        <el-select placeholder="状态" v-model="searchParm.status" clearable style="width: 120px">
          <el-option label="待确认" :value="1"></el-option>
          <el-option label="通过" :value="2"></el-option>
          <el-option label="驳回" :value="3"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button icon="Search" @click="searchBtn">搜索</el-button>
        <el-button icon="Close" type="danger" plain @click="resetBtn">重置</el-button>
        <el-button icon="Plus" type="primary" @click="addBtn">新增申请</el-button>
        <el-link type="primary" :href="'/template/入所表模板.docx'" target="_blank" style="margin-left: 5px">下载入所表模板</el-link>
      </el-form-item>
    </el-form>

    <el-table :data="tableList" border stripe>
      <el-table-column prop="name" label="姓名" align="center" min-width="90"></el-table-column>
      <el-table-column label="性别" align="center" width="70">
        <template #default="scope">{{ scope.row.gender == 1 ? '男' : (scope.row.gender == 0 ? '女' : '-') }}</template>
      </el-table-column>
      <el-table-column prop="age" label="年龄" align="center" width="70"></el-table-column>
      <el-table-column prop="education" label="学历" align="center" width="80"></el-table-column>
      <el-table-column prop="applyType" label="入所类别" align="center" width="90"></el-table-column>
      <el-table-column label="状态" align="center" width="90">
        <template #default="scope">
          <el-tag v-if="scope.row.status == 1" type="warning">待确认</el-tag>
          <el-tag v-else-if="scope.row.status == 2" type="success">通过</el-tag>
          <el-tag v-else type="danger">驳回</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="rejectReason" label="驳回原因" align="center" min-width="130" show-overflow-tooltip></el-table-column>
      <el-table-column label="操作" align="center" width="280">
        <template #default="scope">
          <template v-if="scope.row.status != 2">
            <el-button type="primary" icon="Edit" size="small" @click="editBtn(scope.row)">编辑</el-button>
            <el-button type="danger" icon="Delete" size="small" @click="deleteBtn(scope.row.id)">删除</el-button>
          </template>
          <el-button type="success" icon="FolderOpened" size="small" @click="materialBtn(scope.row.id)">材料</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
        @size-change="sizeChange"
        @current-change="currentChange"
        :current-page.sync="searchParm.currentPage"
        :page-sizes="[10, 20, 40, 80, 100]"
        :page-size="searchParm.pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="searchParm.total"
        background
    ></el-pagination>

    <!-- 申请表单弹窗 -->
    <SysDialog :title="dialog.title" :width="dialog.width" :height="dialog.height" :visible="dialog.visible"
               @on-close="onClose" @on-confirm="commit">
      <template v-slot:content>
        <el-form :model="addModel" ref="addForm" :rules="rules" label-width="120px" size="default" class="dialog-form">
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item prop="name" label="姓名：">
                <el-input v-model="addModel.name"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item label="性别：">
                <el-radio-group v-model="addModel.gender">
                  <el-radio :label="1">男</el-radio>
                  <el-radio :label="0">女</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item label="年龄：">
                <el-input v-model="addModel.age"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item label="学历：">
                <el-select v-model="addModel.education" style="width: 100%">
                  <el-option label="专科" value="专科"></el-option>
                  <el-option label="本科" value="本科"></el-option>
                  <el-option label="硕士" value="硕士"></el-option>
                  <el-option label="博士" value="博士"></el-option>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item label="毕业院校：">
                <el-input v-model="addModel.graduateSchool"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item prop="applyType" label="入所类别：">
                <el-select v-model="addModel.applyType" style="width: 100%">
                  <el-option v-for="item in JOIN_TYPES" :key="item" :label="item" :value="item"/>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item label="指导老师：">
                <el-input v-model="addModel.tutor"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item label="实习考察期：">
                <el-input v-model="addModel.internPeriod"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item label="法律资格考试：">
                <el-radio-group v-model="addModel.isPassedLawExam">
                  <el-radio :label="1">通过</el-radio>
                  <el-radio :label="0">未通过</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item label="证书类别：">
                <el-select v-model="addModel.certCategory" style="width: 100%">
                  <el-option label="A" value="A"></el-option>
                  <el-option label="C" value="C"></el-option>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item label="资格证号：">
                <el-input v-model="addModel.qualificationNo"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="24" :offset="0">
              <el-form-item label="个人简介：">
                <el-input type="textarea" :rows="4" v-model="addModel.resumeText" placeholder="从大学阶段开始撰写"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </template>
    </SysDialog>

    <!-- 材料弹窗（复用公共组件） -->
    <JoinMaterialDialog :visible="materialDialog.visible" :apply-id="currentApplyId" @close="materialDialog.visible = false"/>
  </el-main>
</template>

<script setup lang="ts">
import {onMounted, reactive, ref} from "vue";
import SysDialog from "@/components/SysDialog.vue";
import JoinMaterialDialog from "@/views/join/JoinMaterialDialog.vue";
import {ElMessage, type FormInstance} from "element-plus";
import useInstance from "@/hooks/useInstance";
import {addJoinApi, deleteJoinApi, editJoinApi, getJoinListApi} from "@/api/joinApply/index.ts";
import {type JoinApply} from "@/api/joinApply/JoinApply.ts";
import {JOIN_TYPES} from "@/utils/joinConst.ts";

const {global} = useInstance();
const addForm = ref<FormInstance>();
const dialog = reactive({title: '', visible: false, width: 720, height: 560});
const onClose = () => { dialog.visible = false; };

const searchParm = reactive({name: "", status: undefined as number | undefined, currentPage: 1, pageSize: 10, total: 0});

const addModel = reactive({
  id: "", name: "", gender: 1, age: "", education: "", graduateSchool: "",
  applyType: "", tutor: "", internPeriod: "", isPassedLawExam: 0,
  certCategory: "", qualificationNo: "", resumeText: "",
});
const tags = ref('0');

const rules = reactive({
  name: [{required: true, trigger: ['blur', 'change'], message: '请输入姓名'}],
  applyType: [{required: true, trigger: ['blur', 'change'], message: '请选择入所类别'}],
});

const tableList = ref<JoinApply[]>([]);
const getList = async () => {
  const res = await getJoinListApi(searchParm);
  if (res && res.code == 200) {
    tableList.value = res.data.records;
    searchParm.total = res.data.total;
  }
};

const addBtn = () => {
  tags.value = '0';
  dialog.title = '新增入所申请';
  Object.assign(addModel, {
    id: "", name: "", gender: 1, age: "", education: "", graduateSchool: "",
    applyType: "", tutor: "", internPeriod: "", isPassedLawExam: 0,
    certCategory: "", qualificationNo: "", resumeText: "",
  });
  dialog.visible = true;
  addForm.value?.resetFields();
};

const editBtn = (row: JoinApply) => {
  tags.value = '1';
  dialog.title = '编辑入所申请';
  Object.assign(addModel, row);
  dialog.visible = true;
  addForm.value?.clearValidate();
};

const deleteBtn = async (id: string | number) => {
  const confirm = await global.$myconfirm('确定删除该申请吗?');
  if (confirm) {
    const res = await deleteJoinApi(id);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      await getList();
    }
  }
};

const commit = () => {
  addForm.value?.validate(async (valid) => {
    if (!valid) return;
    let res = null;
    if (tags.value == '0') {
      res = await addJoinApi(addModel);
    } else {
      res = await editJoinApi(addModel);
    }
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      dialog.visible = false;
      await getList();
    }
  });
};

// 材料弹窗
const materialDialog = reactive({visible: false});
const currentApplyId = ref('');
const materialBtn = (id: string | number) => {
  currentApplyId.value = String(id);
  materialDialog.visible = true;
};

const searchBtn = () => { searchParm.currentPage = 1; getList(); };
const resetBtn = () => {
  searchParm.name = "";
  searchParm.status = undefined;
  searchParm.currentPage = 1;
  getList();
};
const sizeChange = (size: number) => { searchParm.pageSize = size; getList(); };
const currentChange = (page: number) => { searchParm.currentPage = page; getList(); };

onMounted(() => {
  getList();
});
</script>

<style scoped>
.dialog-form {
  height: 100%;
  overflow-y: auto;
  padding-right: 8px;
}
</style>
