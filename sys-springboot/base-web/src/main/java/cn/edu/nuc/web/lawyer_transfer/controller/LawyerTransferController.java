package cn.edu.nuc.web.lawyer_transfer.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import cn.edu.nuc.web.lawyer_transfer.entity.LawyerTransfer;
import cn.edu.nuc.web.lawyer_transfer.service.LawyerTransferService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/lawyerTransfer")
public class LawyerTransferController {

    @Autowired
    private LawyerTransferService lawyerTransferService;

    /**
     * 档案页转所Tab：按律师ID查询
     */
    @GetMapping("/getList")
    public ResultVo getList(@RequestParam("lawyerId") Long lawyerId) {
        LambdaQueryWrapper<LawyerTransfer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LawyerTransfer::getLawyerId, lawyerId)
                .eq(LawyerTransfer::getDelFlag, 0)
                .orderByDesc(LawyerTransfer::getCreateTime);
        List<LawyerTransfer> list = lawyerTransferService.list(wrapper);
        return ResultUtils.success("查询成功", list);
    }

    /**
     * 审批页：查询所有待审核的申请
     */
    @GetMapping("/getAuditList")
    @PreAuthorize("hasAuthority('sys:transfer:index')")
    public ResultVo getAuditList() {
        LambdaQueryWrapper<LawyerTransfer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LawyerTransfer::getDelFlag, 0)
                .eq(LawyerTransfer::getStatus, 1)
                .orderByDesc(LawyerTransfer::getCreateTime);
        List<LawyerTransfer> list = lawyerTransferService.list(wrapper);
        return ResultUtils.success("查询成功", list);
    }

    /**
     * 提交转所申请（状态固定为待审核）
     */
    @PostMapping
    public ResultVo add(@RequestBody LawyerTransfer lawyerTransfer) {
        lawyerTransfer.setCreateTime(new Date());
        lawyerTransfer.setDelFlag((byte) 0);
        lawyerTransfer.setStatus((byte) 1);
        boolean flag = lawyerTransferService.save(lawyerTransfer);
        return flag ? ResultUtils.success("提交成功，等待审核") : ResultUtils.error("提交失败");
    }

    /**
     * 修改申请：通过的不能改；驳回后修改会自动回到待审核
     */
    @PutMapping
    public ResultVo update(@RequestBody LawyerTransfer lawyerTransfer) {
        if (lawyerTransfer.getId() == null) {
            return ResultUtils.error("没有传入id");
        }
        LawyerTransfer db = lawyerTransferService.getById(lawyerTransfer.getId());
        if (db == null || db.getDelFlag() == 1) {
            return ResultUtils.error("记录不存在");
        }
        if (db.getStatus() != null && db.getStatus() == 2) {
            return ResultUtils.error("已通过的申请不能修改");
        }
        lawyerTransfer.setUpdateTime(new Date());
        lawyerTransfer.setStatus((byte) 1);
        boolean flag = lawyerTransferService.updateById(lawyerTransfer);
        return flag ? ResultUtils.success("修改成功，等待审核") : ResultUtils.error("修改失败");
    }

    /**
     * 删除申请：通过的不能删
     */
    @DeleteMapping("/{id}")
    public ResultVo remove(@PathVariable("id") Long id) {
        LawyerTransfer db = lawyerTransferService.getById(id);
        if (db != null && db.getStatus() != null && db.getStatus() == 2) {
            return ResultUtils.error("已通过的申请不能删除");
        }
        LawyerTransfer t = new LawyerTransfer();
        t.setId(id);
        t.setDelFlag((byte) 1);
        boolean flag = lawyerTransferService.updateById(t);
        return flag ? ResultUtils.success("删除成功") : ResultUtils.error("删除失败");
    }

    /**
     * 主任审核：通过(2)或驳回(3)，驳回必须填原因
     */
    @PutMapping("/audit")
    @PreAuthorize("hasAuthority('sys:transfer:audit')")
    public ResultVo audit(@RequestBody LawyerTransfer lawyerTransfer) {
        if (lawyerTransfer.getId() == null) {
            return ResultUtils.error("没有传入id");
        }
        if (lawyerTransfer.getStatus() == null
                || (lawyerTransfer.getStatus() != 2 && lawyerTransfer.getStatus() != 3)) {
            return ResultUtils.error("审核状态不正确");
        }
        if (lawyerTransfer.getStatus() == 3
                && (lawyerTransfer.getRejectReason() == null || lawyerTransfer.getRejectReason().isEmpty())) {
            return ResultUtils.error("驳回时必须填写驳回原因");
        }
        LawyerTransfer t = new LawyerTransfer();
        t.setId(lawyerTransfer.getId());
        t.setStatus(lawyerTransfer.getStatus());
        t.setRejectReason(lawyerTransfer.getRejectReason());
        t.setUpdateTime(new Date());
        boolean flag = lawyerTransferService.updateById(t);
        return flag ? ResultUtils.success("审核完成") : ResultUtils.error("审核失败");
    }
}