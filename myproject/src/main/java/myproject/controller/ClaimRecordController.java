package myproject.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import myproject.common.page.PageResult;
import myproject.common.request.RequestSingleParam;
import myproject.common.sysLog.SysLog;
import myproject.common.utils.Result;
import myproject.convert.ClaimRecordConvert;
import myproject.entity.ClaimRecordEntity;
import myproject.query.ClaimRecordQuery;
import myproject.service.ClaimRecordService;
import myproject.vo.ClaimRecordVO;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"claim_application", "claimtheitem"})
@Tag(name = "认领记录")
@AllArgsConstructor
public class ClaimRecordController {
    private final ClaimRecordService claimRecordService;

    @PostMapping("page")
    @Operation(summary = "分页")
    @SysLog(title = "查看认领记录分页")
    public Result<PageResult<ClaimRecordVO>> page(@RequestBody @Valid ClaimRecordQuery query) {
        PageResult<ClaimRecordVO> page = claimRecordService.page(query);
        return Result.ok(page);
    }

    @PostMapping("list")
    @Operation(summary = "列表")
    @SaIgnore
    @SysLog(title = "查看认领记录列表")
    public Result<List<ClaimRecordVO>> list(@RequestBody @Valid ClaimRecordQuery query) {
        List<ClaimRecordVO> list = claimRecordService.queryList(query);
        return Result.ok(list);
    }

    @PostMapping("/info")
    @Operation(summary = "信息")
    @SysLog(title = "查看认领记录信息")
    public Result<ClaimRecordVO> get(@RequestSingleParam(value = "id") Long id) {
        ClaimRecordEntity entity = claimRecordService.getById(id);
        return Result.ok(ClaimRecordConvert.INSTANCE.convert(entity));
    }

    @PostMapping("save")
    @Operation(summary = "保存")
    @SysLog(title = "保存认领记录信息")
    public Result<String> save(@RequestBody ClaimRecordVO vo) {
        claimRecordService.save(vo);
        return Result.ok();
    }

    @PostMapping("update")
    @Operation(summary = "修改")
    @SysLog(title = "修改认领记录信息")
    public Result<String> update(@RequestBody @Valid ClaimRecordVO vo) {
        claimRecordService.update(vo);
        return Result.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除")
    @SysLog(title = "删除认领记录信息")
    public Result<String> delete(@RequestBody List<Long> idList) {
        claimRecordService.delete(idList);
        return Result.ok();
    }

    @PostMapping("export")
    @Operation(summary = "导出")
    @SysLog(title = "导出认领记录列表")
    public void export(@RequestBody @Valid ClaimRecordQuery query) {
        claimRecordService.export(query);
    }

    @PostMapping("import")
    @Operation(summary = "导入")
    public Result<String> importClaimRecord(@RequestSingleParam(value = "file") String file) {
        if (file.isEmpty()) {
            return Result.error("请选择需要上传的文件");
        }
        file = file.replace("api/", "");
        File importFile = new File(file);
        claimRecordService.importClaimRecord(importFile);
        return Result.ok();
    }

    @SaIgnore
    @RequestMapping("/value/{xColumnName}/{yColumnName}")
    public Result value(@PathVariable("yColumnName") String yColumnName, @PathVariable("xColumnName") String xColumnName, HttpServletRequest request) {
        Map<String, Object> params = new HashMap<>();
        params.put("xColumn", xColumnName);
        params.put("yColumn", yColumnName);
        LambdaQueryWrapper<ClaimRecordEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = claimRecordService.selectValue(params, wrapper);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (Map<String, Object> m : result) {
            for (String k : m.keySet()) {
                if (m.get(k) instanceof Date) {
                    m.put(k, sdf.format((Date) m.get(k)));
                }
            }
        }
        return Result.ok(result);
    }

    @SaIgnore
    @RequestMapping("/value/{xColumnName}/{yColumnName}/{timeStatType}")
    public Result valueDay(@PathVariable("yColumnName") String yColumnName, @PathVariable("xColumnName") String xColumnName, @PathVariable("timeStatType") String timeStatType, HttpServletRequest request) {
        Map<String, Object> params = new HashMap<>();
        params.put("xColumn", xColumnName);
        params.put("yColumn", yColumnName);
        params.put("timeStatType", timeStatType);
        LambdaQueryWrapper<ClaimRecordEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = claimRecordService.selectTimeStatValue(params, wrapper);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (Map<String, Object> m : result) {
            for (String k : m.keySet()) {
                if (m.get(k) instanceof Date) {
                    m.put(k, sdf.format((Date) m.get(k)));
                }
            }
        }
        return Result.ok(result);
    }

    @SaIgnore
    @RequestMapping("/group/{columnName}")
    public Result group(@PathVariable("columnName") String columnName, HttpServletRequest request) {
        Map<String, Object> params = new HashMap<>();
        params.put("column", columnName);
        LambdaQueryWrapper<ClaimRecordEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = claimRecordService.selectGroup(params, wrapper);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (Map<String, Object> m : result) {
            for (String k : m.keySet()) {
                if (m.get(k) instanceof Date) {
                    m.put(k, sdf.format((Date) m.get(k)));
                }
            }
        }
        return Result.ok(result);
    }
}
