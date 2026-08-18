<template>
  <el-main>
    <el-form :model="searchParm" :inline="true" size="default">
      <el-form-item>
        <el-input placeholder="用印原因" v-model="searchParm.reason"></el-input>
      </el-form-item>
      <el-form-item>
        <el-select placeholder="经办律师" v-model="searchParm.lawyerId" clearable style="width: 150px">
          <el-option v-for="item in lawyerOptions" :key="item.id" :label="item.name" :value="item.id"/>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button icon="Search" @click="searchBtn">搜索</el-button>
        <el-button icon="Close" type="danger" plain @click="resetBtn">重置</el-button>
        <el-button icon="Plus" type="primary" @click="addBtn">用印登记</el-button>
      </el-form-item>
    </el-form>

    <el-table :height="tableHeight" :data="tableList" border stripe>
      <el-table-column prop="useDate" label="日期" align="center" min-width="110"></el-table-column>
      <el-table-column prop="reason" label="用印原因" align="center" min-width="180" show-overflow-tooltip></el-table-column>
      <el-table-column prop="copies" label="份数" align="center" width="70"></el-table-column>
      <el-table-column prop="sealType" label="公章种类" align="center" min-width="110"></el-table-column>
      <el-table-column label="经办人(律师)" align="center" min-width="110">
        <template #default="scope">{{ lawyerNameMap[scope.row.lawyerId] || '-' }}</template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" align="center" min-width="150" show-overflow-tooltip></el-table-column>
      <el-table-column label="操作" align="center" width="190">
        <template #default="scope">
          <el-button type="primary" icon="Edit" size="small" @click="editBtn(scope.row)">编辑</el-button>
          <el-button type="danger" icon="Delete" size="small" @click="deleteBtn(scope.row.id)">删除</el-button>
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

    <SysDialog :title="dialog.title" :width="dialog.width" :height="dialog.height" :visible="dialog.visible"
               @on-close="onClose" @on-confirm="commit">
      <template v-slot:content>
        <el-form :model="addModel" ref="addForm" :rules="rules" label-width="110px" size="default">
          <el-form-item label="日期：">
            <el-date-picker v-model="addModel.useDate" type="date" value-format="YYYY-MM-DD"
                            placeholder="请选择用印日期" style="width: 100%"/>
          </el-form-item>
          <el-form-item prop="reason" label="用印原因：">
            <el-input v-model="addModel.reason"></el-input>
          </el-form-item>
          <el-form-item label="份数：">
            <el-input v-model="addModel.copies" placeholder="如 2"></el-input>
          </el-form-item>
          <el-form-item label="公章种类：">
            <el-select v-model="addModel.sealType" style="width: 100%">
              <el-option v-for="item in SEAL_TYPES" :key="item" :label="item" :value="item"/>
            </el-select>
          </el-form-item>
          <el-form-item prop="lawyerId" label="经办人：">
            <el-select v-model="addModel.lawyerId" style="width: 100%">
              <el-option v-for="item in lawyerOptions" :key="item.id" :label="item.name" :value="item.id"/>
            </el-select>
          </el-form-item>
          <el-form-item label="备注：">
            <el-input type="textarea" :rows="2" v-model="addModel.remark"></el-input>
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
import {addSealApi, deleteSealApi, editSealApi, getSealListApi} from "@/api/sealUseLog/index.ts";
import {getListApi} from "@/api/lawyer/index.ts";

const {global} = useInstance();
const addForm = ref<FormInstance>();
const dialog = reactive({title: '', visible: false, width: 560, height: 380});
const onClose = () => { dialog.visible = false; };

// 公章种类
const SEAL_TYPES = ["公章", "合同专用章", "财务专用章", "发票专用章", "法人章", "其他"];

const searchParm = reactive({reason: "", lawyerId: undefined as number | undefined, currentPage: 1, pageSize: 10, total: 0});

const addModel = reactive({id: "", useDate: "", reason: "", copies: 1, sealType: "", lawyerId: "", remark: ""});
const tags = ref('0');

const rules = reactive({
  reason: [{required: true, trigger: ['blur', 'change'], message: '请输入用印原因'}],
  lawyerId: [{required: true, trigger: ['blur', 'change'], message: '请选择经办律师'}],
});

// 律师下拉数据
const lawyerOptions = ref<any[]>([]);
const lawyerNameMap = ref<Record<string, string>>({});
const getLawyers = async () => {
  const res = await getListApi({name: '', currentPage: 1, pageSize: 100});
  if (res && res.code == 200) {
    lawyerOptions.value = res.data.records;
    const map: Record<string, string> = {};
    res.data.records.forEach((item: any) => { map[item.id] = item.name; });
    lawyerNameMap.value = map;
  }
};

const tableList = ref<any[]>([]);
const getList = async () => {
  const res = await getSealListApi(searchParm);
  if (res && res.code == 200) {
    tableList.value = res.data.records;
    searchParm.total = res.data.total;
  }
};

const addBtn = () => {
  tags.value = '0';
  dialog.title = '用印登记';
  Object.assign(addModel, {id: "", useDate: "", reason: "", copies: 1, sealType: "", lawyerId: "", remark: ""});
  dialog.visible = true;
  addForm.value?.resetFields();
};

const editBtn = (row: any) => {
  tags.value = '1';
  dialog.title = '编辑登记';
  Object.assign(addModel, row);
  dialog.visible = true;
  addForm.value?.clearValidate();
};

const deleteBtn = async (id: string | number) => {
  const confirm = await global.$myconfirm('确定删除该登记吗?');
  if (confirm) {
    const res = await deleteSealApi(id);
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
      res = await addSealApi(addModel);
    } else {
      res = await editSealApi(addModel);
    }
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      await getList();
      onClose();
    }
  });
};

const searchBtn = () => { searchParm.currentPage = 1; getList(); };
const resetBtn = () => {
  searchParm.reason = "";
  searchParm.lawyerId = undefined;
  searchParm.currentPage = 1;
  getList();
};
const sizeChange = (size: number) => { searchParm.pageSize = size; getList(); };
const currentChange = (page: number) => { searchParm.currentPage = page; getList(); };

const tableHeight = ref(0);
onMounted(() => {
  getList();
  getLawyers();
  nextTick(() => {
    tableHeight.value = window.innerHeight - 240;
  });
});
</script>
