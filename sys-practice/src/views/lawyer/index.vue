<template>
  <el-main>
    <!-- 搜索栏 -->
    <el-form :model="searchParm" :inline="true" size="default">
      <el-form-item>
        <el-input
            placeholder="请输入律师姓名"
            v-model="searchParm.name"
        ></el-input>
      </el-form-item>
      <el-form-item>
        <el-button icon="Search" @click="searchBtn">搜索</el-button>
        <el-button icon="Close" @click="resetBtn" type="danger" plain
        >重置
        </el-button>
        <el-button v-if="global.$hasPerm(['sys:lawyer:add'])" icon="Plus" type="primary" @click="addBtn">新增
        </el-button>
      </el-form-item>
    </el-form>
    <!-- 表格 -->
    <el-table :height="tableHeight" :data="tableList" border stripe>
      <el-table-column prop="name" label="姓名" align="center"></el-table-column>
      <el-table-column prop="gender" label="性别" align="center" min-width="60">
        <template #default="scope">
          <el-tag v-if="scope.row.gender == 1" type="primary" size="default" effect="dark">男</el-tag>
          <el-tag v-else-if="scope.row.gender == 0" type="danger" size="default" effect="dark">女</el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <!-- 新增：民族 -->
      <el-table-column prop="nation" label="民族" align="center" min-width="60">
        <template #default="scope">{{ scope.row.nation || '-' }}</template>
      </el-table-column>
      <!-- 新增：学历 -->
      <el-table-column prop="education" label="学历" align="center" min-width="60">
        <template #default="scope">{{ scope.row.education || '-' }}</template>
      </el-table-column>
      <!-- 新增：政治面貌 -->
      <el-table-column prop="politicalStatus" label="政治面貌" align="center" min-width="90">
        <template #default="scope">{{ scope.row.politicalStatus || '-' }}</template>
      </el-table-column>
      <el-table-column prop="practiceCertNo" label="执业证号" align="center" min-width="130"></el-table-column>
      <el-table-column prop="lawyerType" label="律师类型" align="center" min-width="90">
        <template #default="scope">
          {{ scope.row.lawyerType === 1 ? '专职律师' : (scope.row.lawyerType === 2 ? '兼职律师' : '-') }}
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号码" align="center" min-width="120"></el-table-column>
      <!-- 新增：是否合伙人 -->
      <el-table-column prop="isPartner" label="是否合伙人" align="center" min-width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.isPartner == 1" type="success" size="small">是</el-tag>
          <el-tag v-else-if="scope.row.isPartner == 0" type="info" size="small">否</el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <!-- 新增：业务特长（字段较长，给个最小宽度） -->
      <el-table-column prop="businessSpecialty" label="业务特长" align="center" min-width="180">
        <template #default="scope">{{ scope.row.businessSpecialty || '-' }}</template>
      </el-table-column>
      <el-table-column prop="workStatus" label="在职状态" align="center" min-width="90">
        <template #default="scope">
          <el-tag v-if="scope.row.workStatus == 1" type="primary" size="default" effect="dark">在职</el-tag>
          <el-tag v-else-if="scope.row.workStatus == 0" type="danger" size="default" effect="dark">离职</el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column v-if="global.$hasPerm(['sys:lawyer:edit','sys:lawyer:delete'])" align="center" width="350"
                       label="操作">
        <template #default="scope">
          <el-button v-if="global.$hasPerm(['sys:lawyer:edit'])" type="primary" icon="Edit" size="default"
                     @click="editBtn(scope.row)">编辑
          </el-button>
          <el-button v-if="global.$hasPerm(['sys:lawyer:record'])" type="success" icon="Setting" size="default"
                     @click="completeBtn(scope.row.id)">完善档案
          </el-button>
          <el-button v-if="global.$hasPerm(['sys:lawyer:delete'])" type="danger" icon="Delete" size="default"
                     @click="deleteBtn(scope.row.id)">删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <!-- 分页 -->
    <el-pagination
        @size-change="sizeChange"
        @current-change="currentChange"
        :current-page.sync="searchParm.currentPage"
        :page-sizes="[10, 20, 40, 80, 100]"
        :page-size="searchParm.pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="searchParm.total"
        background
    >
    </el-pagination>

    <!-- 新增编辑 -->
    <SysDialog
        :title="dialog.title"
        :width="dialog.width"
        :height="dialog.height"
        :visible="dialog.visible"
        @on-close="onClose"
        @on-confirm="commit"
    >
      <template v-slot:content>
        <el-form
            :model="addModel"
            ref="addForm"
            :rules="rules"
            label-width="140px"
            :inline="false"
            size="default"
            class="dialog-form"
        >
          <el-divider content-position="left">基本信息</el-divider>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item prop="name" label="姓名：">
                <el-input v-model="addModel.name"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item prop="gender" label="性别：">
                <el-radio-group v-model="addModel.gender">
                  <el-radio :label="1">男</el-radio>
                  <el-radio :label="0">女</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item label="民族：">
                <el-input v-model="addModel.nation"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item label="出生日期：">
                <el-date-picker v-model="addModel.birthDate" type="date" value-format="YYYY-MM-DD"
                                placeholder="请选择出生日期" style="width: 100%"/>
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
              <el-form-item label="专业：">
                <el-input v-model="addModel.major"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item label="学历：">
                <el-select v-model="addModel.education" style="width: 100%">
                  <el-option v-for="item in educationOptions" :key="item" :label="item" :value="item"/>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item label="政治面貌：">
                <el-select v-model="addModel.politicalStatus" style="width: 100%">
                  <el-option v-for="item in politicalOptions" :key="item" :label="item" :value="item"/>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item label="入党时间：">
                <el-date-picker v-model="addModel.partyTime" type="date" value-format="YYYY-MM-DD"
                                placeholder="请选择入党时间" style="width: 100%"/>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item prop="idCard" label="身份证号：">
                <el-input v-model="addModel.idCard"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item prop="phone" label="手机号码：">
                <el-input v-model="addModel.phone"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item prop="email" label="邮箱：">
                <el-input v-model="addModel.email"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="24" :offset="0">
              <el-form-item label="现居住地：">
                <el-input v-model="addModel.address"></el-input>
              </el-form-item>
            </el-col>
          </el-row>

          <el-divider content-position="left">执业信息</el-divider>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item prop="practiceCertNo" label="执业证号：">
                <el-input v-model="addModel.practiceCertNo"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item label="取得职业资格日期：">
                <el-date-picker v-model="addModel.qualificationGetDate" type="date" value-format="YYYY-MM-DD"
                                placeholder="请选择日期" style="width: 100%"/>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item label="律师类型：">
                <el-select v-model="addModel.lawyerType" style="width: 100%">
                  <el-option label="专职律师" :value="1"/>
                  <el-option label="兼职律师" :value="2"/>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item label="兼职律师工作单位：">
                <el-input v-model="addModel.partTimeCompany"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item label="是否合伙人：">
                <el-radio-group v-model="addModel.isPartner">
                  <el-radio :label="1">是</el-radio>
                  <el-radio :label="0">否</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item label="聘用日期：">
                <el-date-picker v-model="addModel.hireDate" type="date" value-format="YYYY-MM-DD"
                                placeholder="请选择聘用日期" style="width: 100%"/>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item label="人大代表/政协委员：" label-width="150px">
                <el-radio-group v-model="addModel.isCpcOrCommittee">
                  <el-radio :label="1">是</el-radio>
                  <el-radio :label="0">否</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item label="在职状态：">
                <el-select v-model="addModel.workStatus" style="width: 100%">
                  <el-option label="在职" :value="1"/>
                  <el-option label="离职" :value="0"/>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="24" :offset="0">
              <el-form-item label="业务特长：">
                <el-select v-model="addModel.businessSpecialtyList" multiple style="width: 100%">
                  <el-option v-for="item in specialtyOptions" :key="item" :label="item" :value="item"/>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-divider content-position="left">其他信息</el-divider>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item label="受过的奖励：">
                <el-input type="textarea" :rows="3" v-model="addModel.awardRecord"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item label="受过的处分：">
                <el-input type="textarea" :rows="3" v-model="addModel.punishRecord"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="24" :offset="0">
              <el-form-item label="备注：">
                <el-input type="textarea" :rows="3" v-model="addModel.remark"></el-input>
              </el-form-item>
            </el-col>
          </el-row>

          <el-divider content-position="left">补充信息</el-divider>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item label="首次社保缴费日期：">
                <el-date-picker v-model="addModel.firstSocialDate" type="date" value-format="YYYY-MM-DD"
                                placeholder="请选择日期" style="width: 100%"/>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item label="社保编号：">
                <el-input v-model="addModel.socialNo"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="12" :offset="0">
              <el-form-item label="蓝底一寸照片：">
                <el-upload
                    :show-file-list="false"
                    :http-request="uploadPhoto"
                    accept="image/*"
                    list-type="picture-card"
                >
                  <img v-if="addModel.photoUrl" :src="addModel.photoUrl"
                       style="width:100%;height:100%;object-fit:cover"/>
                  <span v-else>+</span>
                </el-upload>
              </el-form-item>
            </el-col>
            <el-col :span="12" :offset="0">
              <el-form-item label="个人简历：">
                <el-upload
                    :show-file-list="false"
                    :http-request="uploadResume"
                    accept=".pdf,.doc,.docx"
                >
                  <el-button type="primary" size="small">上传简历</el-button>
                </el-upload>
                <span v-if="addModel.resumeUrl" style="margin-left:10px">
                  <el-link type="primary" :href="addModel.resumeUrl" target="_blank">查看简历</el-link>
                </span>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </template>
    </SysDialog>
  </el-main>
</template>

<script setup lang="ts">
import {nextTick, onMounted, reactive, ref} from "vue";
import SysDialog from "@/components/SysDialog.vue";
import useDialog from "@/hooks/useDialog";
import {ElMessage, type FormInstance} from "element-plus";
import {addApi, editApi, deleteApi, getListApi} from "@/api/lawyer/index.ts";
import {type Lawyer} from "@/api/lawyer/Lawyer.ts";
import useInstance from "@/hooks/useInstance";
import {uploadImageApi} from "@/api/upload";

import {useRouter} from "vue-router";
const router = useRouter();

const {global} = useInstance()

//表单ref属性
const addForm = ref<FormInstance>();
//弹框属性
const {dialog, onClose, onShow} = useDialog();
//搜索栏绑定对象
const searchParm = reactive({
  name: "",
  currentPage: 1,
  pageSize: 10,
  total: 0,
});
//新增绑定对象
const addModel = reactive({
  id: "",
  name: "",
  gender: "" as string | number,          // 单选 1男/0女
  nation: "",
  birthDate: "",
  graduateSchool: "",
  major: "",
  education: "",
  politicalStatus: "",
  partyTime: "",
  idCard: "",
  phone: "",
  email: "",
  address: "",
  practiceCertNo: "",
  qualificationGetDate: "",
  businessSpecialty: "",
  businessSpecialtyList: [] as string[],
  isPartner: "" as string | number,       // 是否合伙人 1是/0否
  hireDate: "",
  lawyerType: 1 as number,                // 默认专职，类型放宽成 number
  partTimeCompany: "",
  isCpcOrCommittee: "" as string | number, // 是否人大代表/政协委员
  awardRecord: "",
  punishRecord: "",
  workStatus: 1 as number,                // 默认在职，类型放宽成 number
  remark: "",
  photoUrl: "",
  resumeUrl: "",
  firstSocialDate: "",
  socialNo: "",
});
//表单验证规则
const rules = reactive({
  name: [
    {
      required: true,
      trigger: ["blur", "change"],
      message: "请输入姓名",
    },
  ],
  gender: [
    {
      required: true,
      trigger: ["blur", "change"],
      message: "请选择性别",
    },
  ],
  phone: [
    {required: true, trigger: ["blur", "change"], message: "请输入电话"},
    {pattern: /^1\d{10}$/, trigger: ["blur", "change"], message: "请输入正确的11位手机号"},
  ],
  email: [
    {required: true, trigger: ["blur", "change"], message: "请输入email"},
    {type: "email", trigger: ["blur", "change"], message: "邮箱格式不正确"},
  ],
  idCard: [
    {pattern: /^\d{17}[\dXx]$/, trigger: ["blur", "change"], message: "身份证号格式不正确"},
  ]

});

// 业务特长（需求固定的 7 类）
const specialtyOptions = ["刑事案件", "民事案件", "行政案件", "经济案件", "公益案件", "破产案件", "法援案件"];
const educationOptions = ["专科", "本科", "硕士", "博士"];
const politicalOptions = ["中共党员", "共青团员", "群众", "民主党派"];

const tags = ref('')

//新增按钮
const addBtn = () => {
  tags.value = '0'
  dialog.title = "新增";
  dialog.height = 600;
  dialog.width = 700;
  // 手动清空所有字段（resetFields 只重置带 prop 的字段，所以这里要全清）
  Object.assign(addModel, {
    id: "",
    name: "",
    gender: "",
    nation: "",
    birthDate: "",
    graduateSchool: "",
    major: "",
    education: "",
    politicalStatus: "",
    partyTime: "",
    idCard: "",
    phone: "",
    email: "",
    address: "",
    practiceCertNo: "",
    qualificationGetDate: "",
    businessSpecialty: "",
    businessSpecialtyList: [],
    isPartner: "",
    hireDate: "",
    lawyerType: 1,
    partTimeCompany: "",
    isCpcOrCommittee: "",
    awardRecord: "",
    punishRecord: "",
    workStatus: 1,
    remark: "",
    photoUrl: "",
    resumeUrl: "",
    firstSocialDate: "",
    socialNo: "",
  });
  //显示弹框
  onShow();
  // 只用来清掉上一次的校验红字提示
  addForm.value?.resetFields();
};

//编辑
const editBtn = async (row: Lawyer) => {
  tags.value = '1'
  dialog.title = "编辑";
  dialog.height = 600;
  //显示弹框
  onShow();
  nextTick(() => {
    //数据回显
    Object.assign(addModel, row);
    addModel.businessSpecialtyList = row.businessSpecialty
        ? String(row.businessSpecialty).split(/[，,]/)
        : [];
  });
  //清空表单
  addForm.value?.resetFields();
}

// 完善档案（转所记录）
// 完善档案（跳转到详情页）
const completeBtn = (id: number) => {
  router.push(`/lawyerDetail/${id}`);
};
//删除
const deleteBtn = async (id: number) => {
  console.log(id);
  const confirm = await global.$myconfirm('确定删除该数据吗?')
  if (confirm) {
    let res = await deleteApi(id)
    if (res && res.code == 200) {
      ElMessage.success(res.msg)
      await getList()
    }
  }
};

// 照片上传
const uploadPhoto = async (options: any) => {
  const res = await uploadImageApi(options.file);
  if (res && res.code == 200) {
    addModel.photoUrl = res.data;
    ElMessage.success("照片上传成功");
  }
};

// 简历上传
const uploadResume = async (options: any) => {
  const res = await uploadImageApi(options.file);
  if (res && res.code == 200) {
    addModel.resumeUrl = res.data;
    ElMessage.success("简历上传成功");
  }
};

//提交表单
const commit = () => {
  addModel.businessSpecialty = addModel.businessSpecialtyList.join(",");
  //验证表单
  addForm.value?.validate(async (valid) => {
    console.log(addModel)
    if (valid) {
      let res = null;
      if (tags.value == '0') {
        res = await addApi(addModel);
      } else {
        res = await editApi(addModel)
      }
      if (res && res.code == 200) {
        ElMessage.success(res.msg);
        await getList()
        onClose();
      }
    }
  });
};
//表格数据
const tableList = ref([]);
//查询表格数据
const getList = async () => {
  let res = await getListApi(searchParm);
  if (res && res.code == 200) {
    tableList.value = res.data.records;
    searchParm.total = res.data.total;
  }
};
//页容量改变时触发
const sizeChange = (size: number) => {
  searchParm.pageSize = size;
  getList();
};
//页数改变时触发
const currentChange = (page: number) => {
  searchParm.currentPage = page;
  getList();
};
//表格高度
const tableHeight = ref(0);
//搜索按钮点击事件
const searchBtn = () => {
  getList();
};
//重置按钮点击事件
const resetBtn = () => {
  searchParm.name = "";
  searchParm.currentPage = 1;
  getList();
};
onMounted(() => {
  getList();
  nextTick(() => {
    tableHeight.value = window.innerHeight - 240;
  });
});
</script>

<style scoped>
.dialog-form {
  height: 100%;
  overflow-y: auto;
  padding-right: 8px;
}
</style>
