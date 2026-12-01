package org.twiglau.lease.web.admin.controller.lease;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.twiglau.lease.model.entity.LeaseAgreement;
import org.twiglau.lease.model.enums.LeaseStatus;
import org.twiglau.lease.result.Result;
import org.twiglau.lease.web.admin.service.ILeaseAgreementService;
import org.twiglau.lease.web.admin.vo.agreement.AgreementQueryVo;
import org.twiglau.lease.web.admin.vo.agreement.AgreementVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.twiglau.lease.web.admin.vo.apartment.ApartmentItemVo;

/**
 * <p>
 * 租约管理
 * </p>
 *
 * @author zjw
 * @since 2024-06-05
 */
@Tag(name = "租约管理")
@RestController
@RequestMapping("/admin/agreement")
@RequiredArgsConstructor
public class LeaseAgreementController {

    private final ILeaseAgreementService leaseAgreementService;

    @Operation(summary = "保存或修改租约信息")
    @PostMapping("saveOrUpdate")
    public Result<Void> saveOrUpdate(@RequestBody LeaseAgreement leaseAgreement) {
        leaseAgreementService.saveOrUpdate(leaseAgreement);
        return Result.ok();
    }

    @Operation(summary = "根据条件分页查询租约列表")
    @GetMapping("page")
    public Result<IPage<AgreementVo>> page(
            @RequestParam long current,
            @RequestParam long size,
            AgreementQueryVo queryVo) {
        IPage<AgreementVo> page = new Page<>(current, size);
        IPage<AgreementVo> result = leaseAgreementService.pageAgreementByQuery(page, queryVo);
        return Result.ok(result);
    }

    @Operation(summary = "根据id查询租约信息")
    @GetMapping(name = "getById")
    public Result<AgreementVo> getById(@RequestParam Long id) {
        AgreementVo agreementVo = leaseAgreementService.getAgreementVoById(id);
        return Result.ok(agreementVo);
    }

    @Operation(summary = "根据id删除租约信息")
    @DeleteMapping("removeById")
    public Result<Void> removeById(@RequestParam Long id) {
        leaseAgreementService.removeById(id);
        return Result.ok();
    }

    @Operation(summary = "根据id更新租约状态")
    @PostMapping("updateStatusById")
    public Result<Void> updateStatusById(@RequestParam Long id, @RequestParam LeaseStatus status) {
        leaseAgreementService.updateStatusById(id, status);
        return Result.ok();
    }

}

