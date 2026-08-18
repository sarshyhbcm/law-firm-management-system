<template>
  <el-main>
    <el-page-header @back="goBack" content="完善档案"></el-page-header>

    <el-tabs v-model="activeTab" style="margin-top: 10px">
      <!-- 基本信息 -->
      <el-tab-pane label="基本信息" name="base">
        <el-descriptions :column="2" border v-if="lawyer.name">
          <el-descriptions-item label="姓名">{{ lawyer.name }}</el-descriptions-item>
          <el-descriptions-item label="性别">{{ lawyer.gender == 1 ? '男' : (lawyer.gender == 0 ? '女' : '-') }}</el-descriptions-item>
          <el-descriptions-item label="民族">{{ lawyer.nation || '-' }}</el-descriptions-item>
          <el-descriptions-item label="学历">{{ lawyer.education || '-' }}</el-descriptions-item>
          <el-descriptions-item label="政治面貌">{{ lawyer.politicalStatus || '-' }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ lawyer.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ lawyer.email || '-' }}</el-descriptions-item>
          <el-descriptions-item label="执业证号">{{ lawyer.practiceCertNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="律师类型">{{ lawyer.lawyerType == 1 ? '专职律师' : '兼职律师' }}</el-descriptions-item>
          <el-descriptions-item label="在职状态">{{ lawyer.workStatus == 1 ? '在职' : '离职' }}</el-descriptions-item>
        </el-descriptions>
      </el-tab-pane>

      <!-- 证书资质 -->
      <el-tab-pane label="证书资质" name="certificate">
        <el-button icon="Plus" type="primary" @click="addCertBtn">新增证书</el-button>
        <el-table :data="certList" border stripe style="margin-top: 10px">
          <el-table-column prop="certName" label="证书名称" align="center" min-width="160"></el-table-column>
          <el-table-column label="证书文件" align="center" min-width="220">
            <template #default="scope">
              <el-tag v-for="(url, index) in splitUrls(scope.row.fileUrl)" :key="index" style="margin: 2px" type="info">
                <el-link type="primary" :href="url" target="_blank">文件{{ index + 1 }}</el-link>
              </el-tag>
              <span v-if="!scope.row.fileUrl">-</span>
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" align="center" min-width="150" show-overflow-tooltip></el-table-column>
          <el-table-column label="操作" align="center" width="180">
            <template #default="scope">
              <el-button type="primary" icon="Edit" size="small" @click="editCertBtn(scope.row)">编辑</el-button>
              <el-button type="danger" icon="Delete" size="small" @click="deleteCertBtn(scope.row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 学术成果 -->
      <el-tab-pane label="学术成果" name="academic">
        <el-button icon="Plus" type="primary" @click="addAcademicBtn">新增论文</el-button>
        <el-table :data="academicList" border stripe style="margin-top: 10px">
          <el-table-column prop="paperTitle" label="论文题目" align="center" min-width="180" show-overflow-tooltip></el-table-column>
          <el-table-column prop="publishDate" label="发表日期" align="center" min-width="120"></el-table-column>
          <el-table-column prop="journalIssue" label="期刊期数" align="center" min-width="120"></el-table-column>
          <el-table-column prop="publisher" label="出版社" align="center" min-width="160"></el-table-column>
          <el-table-column prop="remark" label="备注" align="center" min-width="150" show-overflow-tooltip></el-table-column>
          <el-table-column label="操作" align="center" width="180">
            <template #default="scope">
              <el-button type="primary" icon="Edit" size="small" @click="editAcademicBtn(scope.row)">编辑</el-button>
              <el-button type="danger" icon="Delete" size="small" @click="deleteAcademicBtn(scope.row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      <!-- 其他履历 -->
      <el-tab-pane label="其他履历" name="history">
        <el-divider content-position="left">常年法律顾问服务单位</el-divider>
        <el-button icon="Plus" type="primary" @click="addCounselBtn">新增顾问单位</el-button>
        <el-table :data="counselList" border stripe style="margin-top: 10px">
          <el-table-column prop="unitName" label="服务单位" align="center" min-width="180"></el-table-column>
          <el-table-column prop="startDate" label="开始日期" align="center" min-width="110"></el-table-column>
          <el-table-column prop="endDate" label="结束日期" align="center" min-width="110"></el-table-column>
          <el-table-column prop="remark" label="备注" align="center" min-width="150" show-overflow-tooltip></el-table-column>
          <el-table-column label="操作" align="center" width="180">
            <template #default="scope">
              <el-button type="primary" icon="Edit" size="small" @click="editCounselBtn(scope.row)">编辑</el-button>
              <el-button type="danger" icon="Delete" size="small" @click="deleteCounselBtn(scope.row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-divider content-position="left">社会职务（其他组织任职信息）</el-divider>
        <el-button icon="Plus" type="primary" @click="addDutyBtn">新增社会职务</el-button>
        <el-table :data="dutyList" border stripe style="margin-top: 10px">
          <el-table-column prop="orgName" label="组织名称" align="center" min-width="180"></el-table-column>
          <el-table-column prop="dutyName" label="职务名称" align="center" min-width="120"></el-table-column>
          <el-table-column prop="startDate" label="开始日期" align="center" min-width="110"></el-table-column>
          <el-table-column prop="endDate" label="结束日期" align="center" min-width="110"></el-table-column>
          <el-table-column prop="remark" label="备注" align="center" min-width="150" show-overflow-tooltip></el-table-column>
          <el-table-column label="操作" align="center" width="180">
            <template #default="scope">
              <el-button type="primary" icon="Edit" size="small" @click="editDutyBtn(scope.row)">编辑</el-button>
              <el-button type="danger" icon="Delete" size="small" @click="deleteDutyBtn(scope.row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="转所记录" name="transfer">
        <el-button icon="Plus" type="primary" @click="addTransferBtn">新增转所申请</el-button>
        <el-link type="primary" :href="'/template/律师转出申请表.docx'" target="_blank" style="margin-left: 10px">下载审批表模板</el-link>
        <el-table :data="transferList" border stripe style="margin-top: 10px">
          <el-table-column label="转所类型" align="center" width="90">
            <template #default="scope">{{ scope.row.transferType == 1 ? '转入' : (scope.row.transferType == 2 ? '转出' : '-') }}</template>
          </el-table-column>
          <el-table-column prop="oldOrg" label="原执业机构" align="center" min-width="150" show-overflow-tooltip></el-table-column>
          <el-table-column prop="newOrg" label="拟执业机构" align="center" min-width="150" show-overflow-tooltip></el-table-column>
          <el-table-column prop="transferDate" label="转所日期" align="center" min-width="110"></el-table-column>
          <el-table-column label="审批表" align="center" min-width="100">
            <template #default="scope">
              <el-link v-if="scope.row.approvalFileUrl" type="primary" :href="scope.row.approvalFileUrl" target="_blank">查看</el-link>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" align="center" width="90">
            <template #default="scope">
              <el-tag v-if="scope.row.status == 1" type="warning">待审核</el-tag>
              <el-tag v-else-if="scope.row.status == 2" type="success">通过</el-tag>
              <el-tag v-else type="danger">驳回</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="rejectReason" label="驳回原因" align="center" min-width="130" show-overflow-tooltip></el-table-column>
          <el-table-column label="操作" align="center" width="160">
            <template #default="scope">
              <template v-if="scope.row.status != 2">
                <el-button type="primary" icon="Edit" size="small" @click="editTransferBtn(scope.row)">编辑</el-button>
                <el-button type="danger" icon="Delete" size="small" @click="deleteTransferBtn(scope.row.id)">删除</el-button>
              </template>
              <span v-else>-</span>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <!-- 证书新增/编辑弹窗 -->
    <SysDialog :title="certDialog.title" :width="certDialog.width" :height="certDialog.height"
               :visible="certDialog.visible" @on-close="certOnClose" @on-confirm="certCommit">
      <template v-slot:content>
        <el-form :model="certModel" ref="certForm" :rules="certRules" label-width="100px" size="default">
          <el-form-item prop="certName" label="证书名称：">
            <el-input v-model="certModel.certName" placeholder="如：法律职业资格证书"></el-input>
          </el-form-item>
          <el-form-item label="证书文件：">
            <el-upload :show-file-list="false" :http-request="uploadCertFile" multiple>
              <el-button type="primary" size="small">上传文件</el-button>
            </el-upload>
            <div v-for="(url, index) in certFileList" :key="index" style="margin-top: 5px">
              <el-tag closable @close="removeCertFile(index)">
                <el-link type="primary" :href="url" target="_blank">文件{{ index + 1 }}</el-link>
              </el-tag>
            </div>
          </el-form-item>
          <el-form-item label="备注：">
            <el-input type="textarea" :rows="3" v-model="certModel.remark"></el-input>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>

    <!-- 学术成果新增/编辑弹窗 -->
    <SysDialog :title="academicDialog.title" :width="academicDialog.width" :height="academicDialog.height"
               :visible="academicDialog.visible" @on-close="academicOnClose" @on-confirm="academicCommit">
      <template v-slot:content>
        <el-form :model="academicModel" ref="academicForm" :rules="academicRules" label-width="110px" size="default">
          <el-form-item prop="paperTitle" label="论文题目：">
            <el-input v-model="academicModel.paperTitle"></el-input>
          </el-form-item>
          <el-form-item label="发表日期：">
            <el-date-picker v-model="academicModel.publishDate" type="date" value-format="YYYY-MM-DD"
                            placeholder="请选择发表日期" style="width: 100%"/>
          </el-form-item>
          <el-form-item label="期刊期数：">
            <el-input v-model="academicModel.journalIssue"></el-input>
          </el-form-item>
          <el-form-item label="出版社：">
            <el-input v-model="academicModel.publisher"></el-input>
          </el-form-item>
          <el-form-item label="备注：">
            <el-input type="textarea" :rows="2" v-model="academicModel.remark"></el-input>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>

    <!-- 顾问单位新增/编辑弹窗 -->
    <SysDialog :title="counselDialog.title" :width="counselDialog.width" :height="counselDialog.height"
               :visible="counselDialog.visible" @on-close="counselOnClose" @on-confirm="counselCommit">
      <template v-slot:content>
        <el-form :model="counselModel" ref="counselForm" :rules="counselRules" label-width="110px" size="default">
          <el-form-item prop="unitName" label="服务单位：">
            <el-input v-model="counselModel.unitName" placeholder="如：山西某某公司"></el-input>
          </el-form-item>
          <el-form-item label="开始日期：">
            <el-date-picker v-model="counselModel.startDate" type="date" value-format="YYYY-MM-DD"
                            placeholder="请选择开始日期" style="width: 100%"/>
          </el-form-item>
          <el-form-item label="结束日期：">
            <el-date-picker v-model="counselModel.endDate" type="date" value-format="YYYY-MM-DD"
                            placeholder="请选择结束日期（在任可留空）" style="width: 100%"/>
          </el-form-item>
          <el-form-item label="备注：">
            <el-input type="textarea" :rows="2" v-model="counselModel.remark"></el-input>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>

    <!-- 社会职务新增/编辑弹窗 -->
    <SysDialog :title="dutyDialog.title" :width="dutyDialog.width" :height="dutyDialog.height"
               :visible="dutyDialog.visible" @on-close="dutyOnClose" @on-confirm="dutyCommit">
      <template v-slot:content>
        <el-form :model="dutyModel" ref="dutyForm" :rules="dutyRules" label-width="110px" size="default">
          <el-form-item prop="orgName" label="组织名称：">
            <el-input v-model="dutyModel.orgName" placeholder="如：市律师协会"></el-input>
          </el-form-item>
          <el-form-item label="职务名称：">
            <el-input v-model="dutyModel.dutyName" placeholder="如：理事"></el-input>
          </el-form-item>
          <el-form-item label="开始日期：">
            <el-date-picker v-model="dutyModel.startDate" type="date" value-format="YYYY-MM-DD"
                            placeholder="请选择开始日期" style="width: 100%"/>
          </el-form-item>
          <el-form-item label="结束日期：">
            <el-date-picker v-model="dutyModel.endDate" type="date" value-format="YYYY-MM-DD"
                            placeholder="请选择结束日期（现任可留空）" style="width: 100%"/>
          </el-form-item>
          <el-form-item label="备注：">
            <el-input type="textarea" :rows="2" v-model="dutyModel.remark"></el-input>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>

    <!-- 转所申请新增/编辑弹窗 -->
    <SysDialog :title="transferDialog.title" :width="transferDialog.width" :height="transferDialog.height"
               :visible="transferDialog.visible" @on-close="transferOnClose" @on-confirm="transferCommit">
      <template v-slot:content>
        <el-form :model="transferModel" ref="transferForm" :rules="transferRules" label-width="110px" size="default">
          <el-form-item prop="transferType" label="转所类型：">
            <el-radio-group v-model="transferModel.transferType">
              <el-radio :label="1">转入</el-radio>
              <el-radio :label="2">转出</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="原执业机构：">
            <el-input v-model="transferModel.oldOrg" placeholder="转入本所前的执业机构"></el-input>
          </el-form-item>
          <el-form-item label="拟执业机构：">
            <el-input v-model="transferModel.newOrg" placeholder="转出后的执业机构"></el-input>
          </el-form-item>
          <el-form-item label="转所日期：">
            <el-date-picker v-model="transferModel.transferDate" type="date" value-format="YYYY-MM-DD"
                            placeholder="请选择转所日期" style="width: 100%"/>
          </el-form-item>
          <el-form-item label="审批表PDF：">
            <el-upload :show-file-list="false" :http-request="uploadTransferFile" accept=".pdf">
              <el-button type="primary" size="small">上传签字扫描件</el-button>
            </el-upload>
            <span v-if="transferModel.approvalFileUrl" style="margin-left: 10px">
          <el-link type="primary" :href="transferModel.approvalFileUrl" target="_blank">查看已上传文件</el-link>
        </span>
          </el-form-item>
          <el-form-item label="备注：">
            <el-input type="textarea" :rows="2" v-model="transferModel.remark"></el-input>
          </el-form-item>
        </el-form>
      </template>
    </SysDialog>
  </el-main>
</template>

<script setup lang="ts">
import {onMounted, reactive, ref} from "vue";
import {useRoute, useRouter} from "vue-router";
import SysDialog from "@/components/SysDialog.vue";
import {ElMessage, type FormInstance} from "element-plus";
import useInstance from "@/hooks/useInstance";
import {getLawyerApi} from "@/api/lawyer/index.ts";
import {addCertificateApi, deleteCertificateApi, editCertificateApi, getCertificateListApi} from "@/api/lawyerCertificate/index.ts";
import {type LawyerCertificate} from "@/api/lawyerCertificate/LawyerCertificate.ts";
import {uploadImageApi} from "@/api/upload/index.ts";
import {addAcademicApi, deleteAcademicApi, editAcademicApi, getAcademicListApi} from "@/api/lawyerAcademic/index.ts";
import {type LawyerAcademic} from "@/api/lawyerAcademic/LawyerAcademic.ts";
import {addCounselApi, deleteCounselApi, editCounselApi, getCounselListApi} from "@/api/lawyerCounsel/index.ts";
import {type LawyerCounsel} from "@/api/lawyerCounsel/LawyerCounsel.ts";
import {addDutyApi, deleteDutyApi, editDutyApi, getDutyListApi} from "@/api/lawyerSocialDuty/index.ts";
import {type LawyerSocialDuty} from "@/api/lawyerSocialDuty/LawyerSocialDuty.ts";
import {addTransferApi, auditTransferApi, deleteTransferApi, editTransferApi, getTransferListApi} from "@/api/lawyerTransfer/index.ts";
import {type LawyerTransfer} from "@/api/lawyerTransfer/LawyerTransfer.ts";

const {global} = useInstance();
const route = useRoute();
const router = useRouter();
// 从路由参数拿到律师ID
const lawyerId = route.params.id as string;

const activeTab = ref('base');
// 律师基本信息
const lawyer = reactive<any>({});

// ============ 证书资质 ============
const certList = ref<LawyerCertificate[]>([]);
const certDialog = reactive({title: '', visible: false, width: 620, height: 320});
const certForm = ref<FormInstance>();
const certModel = reactive({id: '', lawyerId: '', certName: '', fileUrl: '', remark: ''});
// 本次编辑中的文件地址数组
const certFileList = ref<string[]>([]);
const certTags = ref('0');

const certRules = reactive({
  certName: [{required: true, trigger: ['blur', 'change'], message: '请输入证书名称'}],
});

// 返回上一页
const goBack = () => {
  router.back();
};

// 查询律师基本信息
const getLawyer = async () => {
  const res = await getLawyerApi(lawyerId);
  if (res && res.code == 200) {
    Object.assign(lawyer, res.data);
  }
};

// 查询证书列表
const getCertList = async () => {
  const res = await getCertificateListApi(lawyerId);
  if (res && res.code == 200) {
    certList.value = res.data;
  }
};

// 逗号分隔字符串 -> 数组（列表展示用）
const splitUrls = (urls: string) => {
  return urls ? urls.split(',').filter(Boolean) : [];
};

// 新增证书
const addCertBtn = () => {
  certTags.value = '0';
  certDialog.title = '新增证书';
  Object.assign(certModel, {id: '', lawyerId, certName: '', fileUrl: '', remark: ''});
  certFileList.value = [];
  certDialog.visible = true;
  certForm.value?.resetFields();
};

// 编辑证书
const editCertBtn = (row: LawyerCertificate) => {
  certTags.value = '1';
  certDialog.title = '编辑证书';
  Object.assign(certModel, row);
  certModel.lawyerId = lawyerId;
  certFileList.value = row.fileUrl ? String(row.fileUrl).split(',').filter(Boolean) : [];
  certDialog.visible = true;
  // 注意这里用 clearValidate 而不是 resetFields：resetFields 会把刚回显的数据清掉
  certForm.value?.clearValidate();
};

// 关闭弹窗
const certOnClose = () => {
  certDialog.visible = false;
};

// 上传证书文件（每选一个文件调一次）
const uploadCertFile = async (options: any) => {
  const res = await uploadImageApi(options.file);
  if (res && res.code == 200) {
    certFileList.value.push(res.data);
    ElMessage.success('文件上传成功');
  }
};

// 移除本次编辑里的一个文件（只是从记录里移除，磁盘文件还在）
const removeCertFile = (index: number) => {
  certFileList.value.splice(index, 1);
};

// 提交证书
const certCommit = () => {
  certForm.value?.validate(async (valid) => {
    if (!valid) return;
    // 文件数组拼成逗号分隔字符串存库
    certModel.fileUrl = certFileList.value.join(',');
    let res = null;
    if (certTags.value == '0') {
      res = await addCertificateApi(certModel);
    } else {
      res = await editCertificateApi(certModel);
    }
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      certDialog.visible = false;
      await getCertList();
    }
  });
};

// 删除证书（逻辑删除）
const deleteCertBtn = async (id: number) => {
  const confirm = await global.$myconfirm('确定删除该证书吗?');
  if (confirm) {
    const res = await deleteCertificateApi(id);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      await getCertList();
    }
  }
};

// ============ 学术成果 ============
const academicList = ref<LawyerAcademic[]>([]);
const academicDialog = reactive({title: '', visible: false, width: 620, height: 360});
const academicForm = ref<FormInstance>();
const academicModel = reactive({id: '', lawyerId: '', paperTitle: '', publishDate: '', journalIssue: '', publisher: '', remark: ''});
const academicTags = ref('0');

const academicRules = reactive({
  paperTitle: [{required: true, trigger: ['blur', 'change'], message: '请输入论文题目'}],
});

// 查询论文列表
const getAcademicList = async () => {
  const res = await getAcademicListApi(lawyerId);
  if (res && res.code == 200) {
    academicList.value = res.data;
  }
};

// 新增论文
const addAcademicBtn = () => {
  academicTags.value = '0';
  academicDialog.title = '新增论文';
  Object.assign(academicModel, {id: '', lawyerId, paperTitle: '', publishDate: '', journalIssue: '', publisher: '', remark: ''});
  academicDialog.visible = true;
  academicForm.value?.resetFields();
};

// 编辑论文
const editAcademicBtn = (row: LawyerAcademic) => {
  academicTags.value = '1';
  academicDialog.title = '编辑论文';
  Object.assign(academicModel, row);
  academicModel.lawyerId = lawyerId;
  academicDialog.visible = true;
  // 和证书一样：编辑用 clearValidate，避免 resetFields 清掉回显数据
  academicForm.value?.clearValidate();
};

// 关闭弹窗
const academicOnClose = () => {
  academicDialog.visible = false;
};

// 提交论文
const academicCommit = () => {
  academicForm.value?.validate(async (valid) => {
    if (!valid) return;
    let res = null;
    if (academicTags.value == '0') {
      res = await addAcademicApi(academicModel);
    } else {
      res = await editAcademicApi(academicModel);
    }
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      academicDialog.visible = false;
      await getAcademicList();
    }
  });
};

// 删除论文（逻辑删除）
const deleteAcademicBtn = async (id: number) => {
  const confirm = await global.$myconfirm('确定删除该论文记录吗?');
  if (confirm) {
    const res = await deleteAcademicApi(id);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      await getAcademicList();
    }
  }
};

// ============ 常年法律顾问服务单位 ============
const counselList = ref<LawyerCounsel[]>([]);
const counselDialog = reactive({title: '', visible: false, width: 620, height: 320});
const counselForm = ref<FormInstance>();
const counselModel = reactive({id: '', lawyerId: '', unitName: '', startDate: '', endDate: '', remark: ''});
const counselTags = ref('0');

const counselRules = reactive({
  unitName: [{required: true, trigger: ['blur', 'change'], message: '请输入服务单位名称'}],
});

// 查询顾问单位列表
const getCounselList = async () => {
  const res = await getCounselListApi(lawyerId);
  if (res && res.code == 200) {
    counselList.value = res.data;
  }
};

// 新增顾问单位
const addCounselBtn = () => {
  counselTags.value = '0';
  counselDialog.title = '新增顾问单位';
  Object.assign(counselModel, {id: '', lawyerId, unitName: '', startDate: '', endDate: '', remark: ''});
  counselDialog.visible = true;
  counselForm.value?.resetFields();
};

// 编辑顾问单位
const editCounselBtn = (row: LawyerCounsel) => {
  counselTags.value = '1';
  counselDialog.title = '编辑顾问单位';
  Object.assign(counselModel, row);
  counselModel.lawyerId = lawyerId;
  counselDialog.visible = true;
  counselForm.value?.clearValidate();
};

// 关闭弹窗
const counselOnClose = () => {
  counselDialog.visible = false;
};

// 提交顾问单位
const counselCommit = () => {
  counselForm.value?.validate(async (valid) => {
    if (!valid) return;
    let res = null;
    if (counselTags.value == '0') {
      res = await addCounselApi(counselModel);
    } else {
      res = await editCounselApi(counselModel);
    }
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      counselDialog.visible = false;
      await getCounselList();
    }
  });
};

// 删除顾问单位（逻辑删除）
const deleteCounselBtn = async (id: number) => {
  const confirm = await global.$myconfirm('确定删除该顾问单位记录吗?');
  if (confirm) {
    const res = await deleteCounselApi(id);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      await getCounselList();
    }
  }
};

// ============ 社会职务 ============
const dutyList = ref<LawyerSocialDuty[]>([]);
const dutyDialog = reactive({title: '', visible: false, width: 620, height: 380});
const dutyForm = ref<FormInstance>();
const dutyModel = reactive({id: '', lawyerId: '', orgName: '', dutyName: '', startDate: '', endDate: '', remark: ''});
const dutyTags = ref('0');

const dutyRules = reactive({
  orgName: [{required: true, trigger: ['blur', 'change'], message: '请输入组织名称'}],
});

// 查询社会职务列表
const getDutyList = async () => {
  const res = await getDutyListApi(lawyerId);
  if (res && res.code == 200) {
    dutyList.value = res.data;
  }
};

// 新增社会职务
const addDutyBtn = () => {
  dutyTags.value = '0';
  dutyDialog.title = '新增社会职务';
  Object.assign(dutyModel, {id: '', lawyerId, orgName: '', dutyName: '', startDate: '', endDate: '', remark: ''});
  dutyDialog.visible = true;
  dutyForm.value?.resetFields();
};

// 编辑社会职务
const editDutyBtn = (row: LawyerSocialDuty) => {
  dutyTags.value = '1';
  dutyDialog.title = '编辑社会职务';
  Object.assign(dutyModel, row);
  dutyModel.lawyerId = lawyerId;
  dutyDialog.visible = true;
  dutyForm.value?.clearValidate();
};

// 关闭弹窗
const dutyOnClose = () => {
  dutyDialog.visible = false;
};

// 提交社会职务
const dutyCommit = () => {
  dutyForm.value?.validate(async (valid) => {
    if (!valid) return;
    let res = null;
    if (dutyTags.value == '0') {
      res = await addDutyApi(dutyModel);
    } else {
      res = await editDutyApi(dutyModel);
    }
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      dutyDialog.visible = false;
      await getDutyList();
    }
  });
};

// 删除社会职务（逻辑删除）
const deleteDutyBtn = async (id: number) => {
  const confirm = await global.$myconfirm('确定删除该社会职务记录吗?');
  if (confirm) {
    const res = await deleteDutyApi(id);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      await getDutyList();
    }
  }
};

// ============ 转所记录 ============
const transferList = ref<LawyerTransfer[]>([]);
const transferDialog = reactive({title: '', visible: false, width: 620, height: 420});
const transferForm = ref<FormInstance>();
const transferModel = reactive({id: '', lawyerId: '', transferType: 1, oldOrg: '', newOrg: '', transferDate: '', approvalFileUrl: '', status: 1, rejectReason: '', remark: ''});
const transferTags = ref('0');

const transferRules = reactive({
  transferType: [{required: true, trigger: ['blur', 'change'], message: '请选择转所类型'}],
});

// 查询转所列表
const getTransferList = async () => {
  const res = await getTransferListApi(lawyerId);
  if (res && res.code == 200) {
    transferList.value = res.data;
  }
};

// 新增转所申请
const addTransferBtn = () => {
  transferTags.value = '0';
  transferDialog.title = '新增转所申请';
  Object.assign(transferModel, {id: '', lawyerId, transferType: 1, oldOrg: '', newOrg: '', transferDate: '', approvalFileUrl: '', status: 1, rejectReason: '', remark: ''});
  transferDialog.visible = true;
  transferForm.value?.resetFields();
};

// 编辑转所申请
const editTransferBtn = (row: LawyerTransfer) => {
  transferTags.value = '1';
  transferDialog.title = '编辑转所申请';
  Object.assign(transferModel, row);
  transferModel.lawyerId = lawyerId;
  transferDialog.visible = true;
  transferForm.value?.clearValidate();
};

// 关闭弹窗
const transferOnClose = () => {
  transferDialog.visible = false;
};

// 上传审批表PDF（复用通用上传接口）
const uploadTransferFile = async (options: any) => {
  const res = await uploadImageApi(options.file);
  if (res && res.code == 200) {
    transferModel.approvalFileUrl = res.data;
    ElMessage.success('审批表上传成功');
  }
};

// 提交转所申请
const transferCommit = () => {
  transferForm.value?.validate(async (valid) => {
    if (!valid) return;
    let res = null;
    if (transferTags.value == '0') {
      res = await addTransferApi(transferModel);
    } else {
      res = await editTransferApi(transferModel);
    }
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      transferDialog.visible = false;
      await getTransferList();
    }
  });
};

// 删除转所申请
const deleteTransferBtn = async (id: number) => {
  const confirm = await global.$myconfirm('确定删除该转所申请吗?');
  if (confirm) {
    const res = await deleteTransferApi(id);
    if (res && res.code == 200) {
      ElMessage.success(res.msg);
      await getTransferList();
    }
  }
};

onMounted(() => {
  getLawyer();
  getCertList();
  getAcademicList();
  getCounselList();
  getDutyList();
  getTransferList();
});
</script>
